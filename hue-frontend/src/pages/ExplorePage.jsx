import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getPublicBoards } from '../api/boards';
import styles from './ExplorePage.module.css';

const PAGE_SIZE = 24;

export default function ExplorePage() {
  const navigate = useNavigate();
  const [boards, setBoards] = useState([]);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadPage = async (pageNum) => {
    setLoading(true);
    setError('');
    try {
      const res = await getPublicBoards(pageNum, PAGE_SIZE);
      setBoards((prev) => (pageNum === 0 ? res.data : [...prev, ...res.data]));
      setHasMore(res.data.length === PAGE_SIZE);
      setPage(pageNum);
    } catch (err) {
      setError('Could not load boards. Try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPage(0);
  }, []);

  return (
    <div className={styles.container}>
      <h1 className={styles.heading}>Explore</h1>
      <p className={styles.sub}>Boards other people have made public.</p>

      {error && <p className={styles.error}>{error}</p>}

      {!loading && boards.length === 0 && !error && (
        <p className={styles.hint}>No public boards yet. Make one of yours public to get things started.</p>
      )}

      <div className={styles.grid}>
        {boards.map((board) => (
          <div
            key={board.id}
            className={styles.card}
            onClick={() => navigate(`/board/${board.id}`)}
          >
            {board.coverImageUrl ? (
              <img src={board.coverImageUrl} alt={board.title} className={styles.cover} />
            ) : (
              <div className={styles.coverPlaceholder} />
            )}
            <div className={styles.cardInfo}>
              <p className={styles.cardTitle}>{board.title}</p>
              <div className={styles.meta}>
                <span className={styles.author}>by {board.username}</span>
                <span className={styles.count}>
                  {board.imageCount} {board.imageCount === 1 ? 'image' : 'images'}
                </span>
              </div>
              {board.moodLabel && <span className={styles.moodTag}>{board.moodLabel}</span>}
            </div>
          </div>
        ))}
      </div>

      {loading && <p className={styles.hint}>Loading...</p>}

      {!loading && hasMore && boards.length > 0 && (
        <button className={styles.moreBtn} onClick={() => loadPage(page + 1)}>
          Load more
        </button>
      )}
    </div>
  );
}