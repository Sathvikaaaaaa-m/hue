import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import useAuthStore from '../store/authStore';
import { getBoardById } from '../api/boards';

import {
  getBoardImages,
  addBoardImage,
  removeBoardImage,
  toImagePayload,
} from '../api/boardImages';
import { searchImages } from '../api/unsplash';
import styles from './BoardPage.module.css';

const COLUMN_COUNT = 3;

// Pinterest-style: each image goes into whichever column is currently shortest
const getColumns = (images) => {
  const cols = Array.from({ length: COLUMN_COUNT }, () => ({ items: [], height: 0 }));
  images.forEach((img) => {
    const target = cols.reduce((a, b) => (b.height < a.height ? b : a));
    target.items.push(img);
    target.height += img.width && img.height ? img.height / img.width : 1;
  });
  return cols.map((c) => c.items);
};

export default function BoardPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [board, setBoard] = useState(null);
  const [images, setImages] = useState([]);
  const [tracks] = useState([]);
  const [imageQuery, setImageQuery] = useState('');
  const [imageResults, setImageResults] = useState([]);
  const [searching, setSearching] = useState(false);
  const [activePanel, setActivePanel] = useState('images');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const addedIds = new Set(images.map((img) => img.externalId));

  useEffect(() => {
    const load = async () => {
      try {
        const [boardRes, imagesRes] = await Promise.all([
          getBoardById(id),
          getBoardImages(id),
        ]);
        setBoard(boardRes.data);
        setImages(imagesRes.data);
      } catch (err) {
        navigate('/dashboard');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  const handleImageSearch = async (e) => {
    e.preventDefault();
    if (!imageQuery.trim()) return;
    setSearching(true);
    setError('');
    try {
      const res = await searchImages(imageQuery);
      setImageResults(res.data.results || []);
    } catch (err) {
      setError('Search failed. Try again.');
    } finally {
      setSearching(false);
    }
  };

  const addImageToBoard = async (photo) => {
    if (addedIds.has(photo.id)) return;
    setError('');
    try {
      const res = await addBoardImage(id, toImagePayload(photo));
      setImages((prev) => [...prev, res.data]);
    } catch (err) {
      if (err.response?.status !== 409) setError('Could not add image. Try again.');
    }
  };

  const removeImage = async (imageId) => {
    setError('');
    try {
      await removeBoardImage(id, imageId);
      setImages((prev) => prev.filter((img) => img.id !== imageId));
    } catch (err) {
      setError('Could not remove image. Try again.');
    }
  };

  if (loading) return <div className={styles.loading}>Loading...</div>;
  if (!board) return null;

  // Usernames are unique, so this identifies the owner. The backend enforces ownership on every write.
  const isOwner = user?.username === board.username;

  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <button className={styles.back} onClick={() => navigate(-1)}>← Back</button>
        <div className={styles.boardMeta}>
          <h1 className={styles.boardTitle}>{board.title}</h1>
          {board.moodLabel && <span className={styles.moodTag}>{board.moodLabel}</span>}
          {!isOwner && <span className={styles.byline}>by {board.username}</span>}
        </div>
        {isOwner && (
          <div className={styles.headerActions}>
            <button
              className={`${styles.panelToggle} ${activePanel === 'images' ? styles.active : ''}`}
              onClick={() => setActivePanel('images')}
            >
              Images
            </button>
            <button
              className={`${styles.panelToggle} ${activePanel === 'tracks' ? styles.active : ''}`}
              onClick={() => setActivePanel('tracks')}
            >
              Tracks
            </button>
          </div>
        )}
      </header>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.workspace}>
        <div className={styles.canvas}>
          {images.length === 0 && (
            <div className={styles.emptyCanvas}>
              <p>Your canvas is empty.</p>
              <p>{isOwner ? 'Search for images in the panel →' : 'Nothing here yet.'}</p>
            </div>
          )}
          {images.length > 0 && (
            <div className={styles.masonry}>
              {getColumns(images).map((col, ci) => (
                <div key={ci} className={styles.masonryCol}>
                  {col.map((img) => (
                    <div key={img.id} className={styles.masonryItem}>
                      <img src={img.thumbUrl} alt={img.altText || 'image'} />
                      {isOwner && (
                        <button
                          className={styles.removeBtn}
                          onClick={() => removeImage(img.id)}
                          aria-label="Remove image"
                        >×</button>
                      )}
                    </div>
                  ))}
                </div>
              ))}
            </div>
          )}
        </div>

        {isOwner && (
          <aside className={styles.panel}>
            {activePanel === 'images' && (
              <div className={styles.panelContent}>
                <form onSubmit={handleImageSearch} className={styles.searchForm}>
                  <input
                    type="text"
                    value={imageQuery}
                    onChange={(e) => setImageQuery(e.target.value)}
                    placeholder="Search images..."
                    className={styles.searchInput}
                  />
                  <button type="submit" className={styles.searchBtn} disabled={searching}>
                    {searching ? '...' : 'Search'}
                  </button>
                </form>

                {imageResults.length === 0 && (
                  <p className={styles.panelHint}>Search for images to add to your board.</p>
                )}

                <div className={styles.pinGrid}>
                  {imageResults.map((photo) => (
                    <div key={photo.id} className={styles.pinItem}>
                      <img src={photo.urls.small} alt={photo.alt_description || 'image'} />
                      <button
                        className={`${styles.pinAddBtn} ${addedIds.has(photo.id) ? styles.pinAdded : ''}`}
                        onClick={() => addImageToBoard(photo)}
                        disabled={addedIds.has(photo.id)}
                        aria-label="Add to board"
                      >
                        {addedIds.has(photo.id) ? '✓' : '+'}
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {activePanel === 'tracks' && (
              <div className={styles.panelContent}>
                <h3 className={styles.panelHeading}>Tracks</h3>
                <p className={styles.panelHint}>
                  Spotify search is coming soon. Tracks you add will play while you view this board.
                </p>
                {tracks.map((track) => (
                  <div key={track.id} className={styles.trackItem}>
                    <img src={track.albumArtUrl} alt={track.title} className={styles.trackArt} />
                    <div>
                      <p className={styles.trackTitle}>{track.title}</p>
                      <p className={styles.trackArtist}>{track.artist}</p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </aside>
        )}
      </div>
    </div>
  );
}