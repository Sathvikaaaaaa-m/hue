import { useEffect } from 'react';
import useAuthStore from '../store/authStore';
import useBoardStore from '../store/boardStore';
import { getMyBoards } from '../api/boards';
import styles from './DashboardPage.module.css';
import { useNavigate } from 'react-router-dom';

export default function DashboardPage() {
  const { user, logout } = useAuthStore();
  const { boards, setBoards, loading, setLoading } = useBoardStore();
  const navigate = useNavigate();

  useEffect(() => {
    const fetchBoards = async () => {
      setLoading(true);
      try {
        const res = await getMyBoards();
        setBoards(res.data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchBoards();
  }, []);

  return (
    <div className={styles.container}>
      <main className={styles.main}>
        <div className={styles.topRow}>
          <h2 className={styles.heading}>Your boards</h2>
          <button className={styles.newBtn} onClick={() => navigate('/board/new')}>
            + New board
          </button>
        </div>

        {loading && <p className={styles.hint}>Loading...</p>}

        {!loading && boards.length === 0 && (
          <p className={styles.hint}>No boards yet. Create your first one.</p>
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
                <p className={styles.visibility}>{board.isPublic ? 'Public' : 'Private'}</p>
                {board.moodLabel && (
                  <span className={styles.moodTag}>{board.moodLabel}</span>
                )}
              </div>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}