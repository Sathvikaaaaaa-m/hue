import { useEffect, useRef, useState } from 'react';
import useAuthStore from '../store/authStore';
import { searchImages } from '../api/unsplash';
import { getMyBoards } from '../api/boards';
import { addBoardImage, toImagePayload } from '../api/boardImages';
import { getPosts, createPost, deletePost, savePostToBoard } from '../api/posts';
import styles from './BrowsePage.module.css';

const COLUMN_COUNT = 4;
const PAGE_SIZE = 24;
const MAX_UPLOAD_BYTES = 5 * 1024 * 1024;
const UPLOADS_ENABLED = import.meta.env.VITE_UPLOADS_ENABLED !== 'false';

// Pinterest-style: each item goes into whichever column is currently shortest
const getColumns = (items) => {
  const cols = Array.from({ length: COLUMN_COUNT }, () => ({ items: [], height: 0 }));
  items.forEach((item) => {
    const target = cols.reduce((a, b) => (b.height < a.height ? b : a));
    target.items.push(item);
    target.height += item.width && item.height ? item.height / item.width : 1;
  });
  return cols.map((c) => c.items);
};

export default function BrowsePage() {
  const { user } = useAuthStore();
  const [tab, setTab] = useState(UPLOADS_ENABLED ? 'creators' : 'unsplash');

  // creators feed
  const [posts, setPosts] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [feedLoading, setFeedLoading] = useState(UPLOADS_ENABLED);

  // unsplash search
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [searching, setSearching] = useState(false);

  // save to board
  const [boards, setBoards] = useState([]);
  const [pending, setPending] = useState(null); // { kind: 'post' | 'unsplash', item }

  // upload
  const [showUpload, setShowUpload] = useState(false);
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [caption, setCaption] = useState('');
  const [uploading, setUploading] = useState(false);
  const [uploadError, setUploadError] = useState('');

  const [toast, setToast] = useState('');
  const toastTimer = useRef(null);

  const showToast = (message) => {
    setToast(message);
    clearTimeout(toastTimer.current);
    toastTimer.current = setTimeout(() => setToast(''), 2500);
  };

  useEffect(() => () => clearTimeout(toastTimer.current), []);

  // ---------- creators feed ----------

  const loadFeed = async (pageNum) => {
    setFeedLoading(true);
    try {
      const res = await getPosts(pageNum, PAGE_SIZE);
      setPosts((prev) => {
        if (pageNum === 0) return res.data;
        const seen = new Set(prev.map((p) => p.id));
        return [...prev, ...res.data.filter((p) => !seen.has(p.id))];
      });
      setHasMore(res.data.length === PAGE_SIZE);
      setPage(pageNum);
    } catch (err) {
      showToast('Could not load posts.');
    } finally {
      setFeedLoading(false);
    }
  };

  useEffect(() => {
    if (UPLOADS_ENABLED) loadFeed(0);
  }, []);

  const removePost = async (post) => {
    if (!window.confirm('Delete this post? It will also disappear from boards that saved it.')) return;
    try {
      await deletePost(post.id);
      setPosts((prev) => prev.filter((p) => p.id !== post.id));
      showToast('Post deleted');
    } catch (err) {
      showToast('Could not delete the post.');
    }
  };

  // ---------- upload ----------

  useEffect(() => {
    if (!file) {
      setPreview(null);
      return undefined;
    }
    const url = URL.createObjectURL(file);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [file]);

  const closeUpload = () => {
    setShowUpload(false);
    setFile(null);
    setCaption('');
    setUploadError('');
  };

  const chooseFile = (e) => {
    const picked = e.target.files?.[0];
    setUploadError('');
    if (!picked) return;
    if (!['image/jpeg', 'image/png'].includes(picked.type)) {
      setUploadError('Choose a JPEG or PNG image.');
      return;
    }
    if (picked.size > MAX_UPLOAD_BYTES) {
      setUploadError('That image is over 5 MB.');
      return;
    }
    setFile(picked);
  };

  const submitUpload = async (e) => {
    e.preventDefault();
    if (!file) {
      setUploadError('Choose an image first.');
      return;
    }
    setUploading(true);
    setUploadError('');
    try {
      const form = new FormData();
      form.append('file', file);
      if (caption.trim()) form.append('caption', caption.trim());
      const res = await createPost(form);
      setPosts((prev) => [res.data, ...prev]);
      closeUpload();
      setTab('creators');
      showToast('Posted');
    } catch (err) {
      const status = err.response?.status;
      const data = err.response?.data;
      if (status === 413) setUploadError('That image is over 5 MB.');
      else if (typeof data === 'string') setUploadError(data);
      else setUploadError('Upload failed. Try again.');
    } finally {
      setUploading(false);
    }
  };

  // ---------- unsplash ----------

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) return;
    setSearching(true);
    try {
      const res = await searchImages(query, 1, 24);
      setResults(res.data.results || []);
    } catch (err) {
      showToast(
        typeof err.response?.data === 'string' ? err.response.data : 'Search failed. Try again.'
      );
    } finally {
      setSearching(false);
    }
  };

  // ---------- save to board ----------

  const openPicker = async (kind, item) => {
    try {
      const res = await getMyBoards();
      setBoards(res.data);
      setPending({ kind, item });
    } catch (err) {
      showToast('Could not load your boards.');
    }
  };

  const chooseBoard = async (board) => {
    const current = pending;
    setPending(null);
    try {
      if (current.kind === 'post') {
        await savePostToBoard(current.item.id, board.id);
      } else {
        await addBoardImage(board.id, toImagePayload(current.item));
      }
      showToast(`Saved to ${board.title}`);
    } catch (err) {
      showToast(err.response?.status === 409 ? `Already on ${board.title}` : 'Could not save. Try again.');
    }
  };

  const creatorItems = posts.map((post) => ({
    key: post.id,
    src: post.imageUrl,
    alt: post.caption || `Post by ${post.username}`,
    width: post.width,
    height: post.height,
    post,
  }));

  const unsplashItems = results.map((photo) => ({
    key: photo.id,
    src: photo.urls.small,
    alt: photo.alt_description || 'image',
    width: photo.width,
    height: photo.height,
    photo,
  }));

  return (
    <div className={styles.container}>
      <div className={styles.topBar}>
        <h1 className={styles.heading}>Browse</h1>

        <div className={styles.tabs}>
          {UPLOADS_ENABLED && (
            <button
              className={`${styles.tab} ${tab === 'creators' ? styles.tabActive : ''}`}
              onClick={() => setTab('creators')}
            >
              Creators
            </button>
          )}
          <button
            className={`${styles.tab} ${tab === 'unsplash' ? styles.tabActive : ''}`}
            onClick={() => setTab('unsplash')}
          >
            Unsplash
          </button>
        </div>

        {tab === 'unsplash' && (
          <form onSubmit={handleSearch} className={styles.searchForm}>
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search for any image..."
              className={styles.searchInput}
            />
            <button type="submit" className={styles.searchBtn} disabled={searching}>
              {searching ? 'Searching...' : 'Search'}
            </button>
          </form>
        )}

        {tab === 'creators' && UPLOADS_ENABLED && (
          <button className={styles.postBtn} onClick={() => setShowUpload(true)}>
            + New post
          </button>
        )}
      </div>

      {toast && <div className={styles.toast}>{toast}</div>}

      {tab === 'creators' && UPLOADS_ENABLED && (
        <>
          {!feedLoading && posts.length === 0 && (
            <div className={styles.empty}>
              <p>No posts yet. Be the first to share an image.</p>
            </div>
          )}

          <div className={styles.masonry}>
            {getColumns(creatorItems).map((col, ci) => (
              <div key={ci} className={styles.masonryCol}>
                {col.map((item) => (
                  <div key={item.key} className={styles.card}>
                    <div className={styles.imageWrap}>
                      <img
                        src={item.src}
                        alt={item.alt}
                        loading="lazy"
                        style={{ aspectRatio: `${item.width} / ${item.height}` }}
                      />
                      <button
                        className={styles.saveBtn}
                        onClick={() => openPicker('post', item.post)}
                      >
                        Save
                      </button>
                      {item.post.username === user?.username && (
                        <button
                          className={styles.deleteBtn}
                          onClick={() => removePost(item.post)}
                          aria-label="Delete post"
                        >×</button>
                      )}
                    </div>
                    <div className={styles.meta}>
                      <span className={styles.author}>{item.post.username}</span>
                      {item.post.caption && <span className={styles.caption}>{item.post.caption}</span>}
                    </div>
                  </div>
                ))}
              </div>
            ))}
          </div>

          {feedLoading && <p className={styles.hint}>Loading...</p>}

          {!feedLoading && hasMore && posts.length > 0 && (
            <button className={styles.moreBtn} onClick={() => loadFeed(page + 1)}>
              Load more
            </button>
          )}
        </>
      )}

      {tab === 'unsplash' && (
        <>
          {results.length === 0 && !searching && (
            <div className={styles.empty}>
              <p>Search for anything: rain, neon city, soft light, film grain...</p>
            </div>
          )}

          <div className={styles.masonry}>
            {getColumns(unsplashItems).map((col, ci) => (
              <div key={ci} className={styles.masonryCol}>
                {col.map((item) => (
                  <div key={item.key} className={styles.card}>
                    <div className={styles.imageWrap}>
                      <img
                        src={item.src}
                        alt={item.alt}
                        loading="lazy"
                        style={{ aspectRatio: `${item.width} / ${item.height}` }}
                      />
                      <button
                        className={styles.saveBtn}
                        onClick={() => openPicker('unsplash', item.photo)}
                      >
                        Save
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            ))}
          </div>
        </>
      )}

      {pending && (
        <div className={styles.modalOverlay} onClick={() => setPending(null)}>
          <div className={styles.modal} onClick={(e) => e.stopPropagation()}>
            <h3 className={styles.modalTitle}>Save to which board?</h3>
            {boards.length === 0 && (
              <p className={styles.modalHint}>No boards yet. Create one first.</p>
            )}
            <div className={styles.boardList}>
              {boards.map((board) => (
                <button
                  key={board.id}
                  className={styles.boardItem}
                  onClick={() => chooseBoard(board)}
                >
                  {board.title}
                </button>
              ))}
            </div>
            <button className={styles.cancelBtn} onClick={() => setPending(null)}>
              Cancel
            </button>
          </div>
        </div>
      )}

      {showUpload && (
        <div className={styles.modalOverlay} onClick={closeUpload}>
          <form className={styles.modal} onClick={(e) => e.stopPropagation()} onSubmit={submitUpload}>
            <h3 className={styles.modalTitle}>New post</h3>

            <input
              type="file"
              accept="image/jpeg,image/png"
              onChange={chooseFile}
              className={styles.fileInput}
            />
            <p className={styles.modalHint}>JPEG or PNG, up to 5 MB.</p>

            {preview && <img src={preview} alt="Preview" className={styles.previewImg} />}

            <textarea
              value={caption}
              onChange={(e) => setCaption(e.target.value)}
              placeholder="Add a caption (optional)"
              maxLength={300}
              rows={2}
              className={styles.captionInput}
            />

            {uploadError && <p className={styles.error}>{uploadError}</p>}

            <div className={styles.uploadActions}>
              <button type="submit" className={styles.searchBtn} disabled={uploading || !file}>
                {uploading ? 'Posting...' : 'Post'}
              </button>
              <button type="button" className={styles.cancelBtn} onClick={closeUpload}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}