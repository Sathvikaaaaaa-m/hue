import { useState } from 'react';
import { searchImages } from '../api/unsplash';
import { getMyBoards } from '../api/boards';
import { addBoardImage, toImagePayload } from '../api/boardImages';
import styles from './BrowsePage.module.css';

export default function BrowsePage() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [searching, setSearching] = useState(false);
  const [boards, setBoards] = useState([]);
  const [selectedImage, setSelectedImage] = useState(null);
  const [showBoardPicker, setShowBoardPicker] = useState(false);
  const [toast, setToast] = useState('');

  const showToast = (message) => {
    setToast(message);
    setTimeout(() => setToast(''), 2500);
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) return;
    setSearching(true);
    try {
      const res = await searchImages(query, 1, 24);
      setResults(res.data.results || []);
    } catch (err) {
      showToast('Search failed. Try again.');
    } finally {
      setSearching(false);
    }
  };

  const handleAddToBoard = async (image) => {
    setSelectedImage(image);
    try {
      const res = await getMyBoards();
      setBoards(res.data);
      setShowBoardPicker(true);
    } catch (err) {
      showToast('Could not load your boards.');
    }
  };

  const handleBoardSelect = async (board) => {
    setShowBoardPicker(false);
    try {
      await addBoardImage(board.id, toImagePayload(selectedImage));
      showToast(`Added to ${board.title}`);
    } catch (err) {
      if (err.response?.status === 409) {
        showToast(`Already on ${board.title}`);
      } else {
        showToast('Could not add image. Try again.');
      }
    }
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

      {toast && <div className={styles.toast}>{toast}</div>}

      {results.length === 0 && !searching && (
        <div className={styles.empty}>
          <p>Search for anything: rain, neon city, soft light, film grain...</p>
        </div>
      )}

      <div className={styles.grid}>
        {results.map((img) => (
          <div key={img.id} className={styles.gridItem}>
            <img src={img.urls.small} alt={img.alt_description || 'image'} />
            <button className={styles.addBtn} onClick={() => handleAddToBoard(img)}>
              + Add to board
            </button>
          </div>
        ))}
      </div>

      {showBoardPicker && (
        <div className={styles.modalOverlay} onClick={() => setShowBoardPicker(false)}>
          <div className={styles.modal} onClick={(e) => e.stopPropagation()}>
            <h3 className={styles.modalTitle}>Add to which board?</h3>
            {boards.length === 0 && (
              <p className={styles.modalHint}>No boards yet. Create one first.</p>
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