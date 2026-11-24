import { useState } from 'react';
import { searchImages } from '../api/unsplash';
import { getMyBoards } from '../api/boards';
import styles from './BrowsePage.module.css';

export default function BrowsePage() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [searching, setSearching] = useState(false);
  const [boards, setBoards] = useState([]);
  const [selectedImage, setSelectedImage] = useState(null);
  const [showBoardPicker, setShowBoardPicker] = useState(false);
  const [added, setAdded] = useState(null);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) return;
    setSearching(true);
    try {
      const res = await searchImages(query, 1, 24);
      setResults(res.data.results || []);
    } catch (err) {
      console.error(err);
    } finally {
      setSearching(false);
    }
  };

  const handleAddToBoard = async (image) => {
    setSelectedImage(image);
    try {
      const res = await getMyBoards();
      setBoards(res.data);
    } catch (err) {
      console.error(err);
    }
    setShowBoardPicker(true);
  };

  const handleBoardSelect = (board) => {
    // Store in localStorage for the board page to pick up
    const key = `board_images_${board.id}`;
    const existing = JSON.parse(localStorage.getItem(key) || '[]');
    const newImage = {
      id: selectedImage.id,
      url: selectedImage.urls.regular,
      small: selectedImage.urls.small,
      alt: selectedImage.alt_description || 'image',
      width: selectedImage.width,
      height: selectedImage.height,
    };
    localStorage.setItem(key, JSON.stringify([...existing, newImage]));
    setAdded(board.title);
    setShowBoardPicker(false);
    setTimeout(() => setAdded(null), 2000);
  };

  return (
    <div className={styles.container}>
      <div className={styles.topBar}>
        <h1 className={styles.heading}>Browse</h1>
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
      </div>

      {added && (
        <div className={styles.toast}>Added to {added}</div>
      )}

      {results.length === 0 && !searching && (
        <div className={styles.empty}>
          <p>Search for anything — rain, neon city, soft light, film grain...</p>
        </div>
      )}

      <div className={styles.grid}>
        {results.map((img) => (
          <div key={img.id} className={styles.gridItem}>
            <img src={img.urls.small} alt={img.alt_description || 'image'} />
            <button
              className={styles.addBtn}
              onClick={() => handleAddToBoard(img)}
            >
              + Add to board
            </button>
          </div>
        ))}
      </div>

      {/* Board Picker Modal */}
      {showBoardPicker && (
        <div className={styles.modalOverlay} onClick={() => setShowBoardPicker(false)}>
          <div className={styles.modal} onClick={(e) => e.stopPropagation()}>
            <h3 className={styles.modalTitle}>Add to which board?</h3>
            {boards.length === 0 && (
              <p className={styles.modalHint}>No boards yet — create one first.</p>
            )}
            <div className={styles.boardList}>
              {boards.map((board) => (
                <button
                  key={board.id}
                  className={styles.boardItem}
                  onClick={() => handleBoardSelect(board)}
                >
                  {board.title}
                </button>
              ))}
            </div>
            <button className={styles.cancelBtn} onClick={() => setShowBoardPicker(false)}>
              Cancel
            </button>
          </div>
        </div>
      )}
    </div>
  );
}