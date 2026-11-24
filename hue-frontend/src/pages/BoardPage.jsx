import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getBoardById } from '../api/boards';
import { searchImages } from '../api/unsplash';
import styles from './BoardPage.module.css';

export default function BoardPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [board, setBoard] = useState(null);
  const [images, setImages] = useState([]);
  const [tracks, setTracks] = useState([]);
  const [imageQuery, setImageQuery] = useState('');
  const [imageResults, setImageResults] = useState([]);
  const [addedIds, setAddedIds] = useState(new Set());
  const [searching, setSearching] = useState(false);
  const [activePanel, setActivePanel] = useState('images');
  const [loading, setLoading] = useState(true);

 useEffect(() => {
  const fetchBoard = async () => {
    try {
      const res = await getBoardById(id);
      setBoard(res.data);

      // Load any images added from Browse page
      const key = `board_images_${id}`;
      const saved = JSON.parse(localStorage.getItem(key) || '[]');
      if (saved.length > 0) setImages(saved);
    } catch (err) {
      navigate('/dashboard');
    } finally {
      setLoading(false);
    }
  };
  fetchBoard();
  }, [id]);
   

  const handleImageSearch = async (e) => {
    e.preventDefault();
    if (!imageQuery.trim()) return;
    setSearching(true);
    try {
      const res = await searchImages(imageQuery);
      setImageResults(res.data.results || []);
    } catch (err) {
      console.error(err);
    } finally {
      setSearching(false);
    }
  };

  const addImageToCanvas = (image) => {
  const newImage = {
    id: image.id,
    url: image.urls.regular,
    small: image.urls.small,
    alt: image.alt_description || 'image',
    width: image.width,
    height: image.height,
  };
  setImages((prev) => {
    const updated = [...prev, newImage];
    localStorage.setItem(`board_images_${id}`, JSON.stringify(updated));
    return updated;
  });
  };
  

  if (loading) return <div className={styles.loading}>Loading...</div>;
  if (!board) return null;

  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <button className={styles.back} onClick={() => navigate('/dashboard')}>← Back</button>
        <div className={styles.boardMeta}>
          <h1 className={styles.boardTitle}>{board.title}</h1>
          {board.moodLabel && <span className={styles.moodTag}>{board.moodLabel}</span>}
        </div>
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
      </header>

      <div className={styles.workspace}>
        {/* Canvas */}
        <div className={styles.canvas}>
          {images.length === 0 && (
            <div className={styles.emptyCanvas}>
              <p>Your canvas is empty.</p>
              <p>Search for images in the panel →</p>
            </div>
          )}
          {images.length > 0 && (
            <div className={styles.masonry}>
              {images.map((img) => (
                <div
                  key={img.id}
                  className={styles.masonryItem}
                  ref={(el) => {
                    if (el) {
                      const aspectRatio = img.height / img.width;
                      const itemWidth = el.offsetWidth;
                      const itemHeight = aspectRatio * itemWidth;
                      el.style.gridRowEnd = `span ${Math.ceil((itemHeight + 12) / 20)}`;
                    }
                  }}
                >
                  <img src={img.small} alt={img.alt} />
                  <button
                    className={styles.removeBtn}
                    onClick={() => {
                      setImages((prev) => prev.filter((i) => i.id !== img.id));
                      setAddedIds((prev) => {
                        const next = new Set(prev);
                        next.delete(img.id);
                        return next;
                      });
                    }}
                  >×</button>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Side Panel */}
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
                {imageResults.map((img) => (
                  <div key={img.id} className={styles.pinItem}>
                    <img src={img.urls.small} alt={img.alt_description || 'image'} />
                    <button
                      className={`${styles.pinAddBtn} ${addedIds.has(img.id) ? styles.pinAdded : ''}`}
                      onClick={() => addImageToCanvas(img)}
                      disabled={addedIds.has(img.id)}
                    >
                      {addedIds.has(img.id) ? '✓' : '+'}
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
                Spotify integration coming soon. Tracks you add will play while you view this board.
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
      </div>
    </div>
  );
}