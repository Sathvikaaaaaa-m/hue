import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createBoard } from '../api/boards';
import useBoardStore from '../store/boardStore';
import styles from './NewBoardPage.module.css';

export default function NewBoardPage() {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [isPublic, setIsPublic] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { addBoard } = useBoardStore();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await createBoard({ title, description, isPublic });
      addBoard(res.data);
      navigate(`/board/${res.data.id}`);
    } catch (err) {
      setError('Failed to create board');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.container}>
      <div className={styles.card}>
        <button className={styles.back} onClick={() => navigate('/dashboard')}>
          ← Back
        </button>
        <h2 className={styles.heading}>New board</h2>
        <p className={styles.sub}>Give your board a name to get started.</p>

        <form onSubmit={handleSubmit} className={styles.form}>
          <div className={styles.field}>
            <label>Title</label>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g. Late night drives"
              required
            />
          </div>
          <div className={styles.field}>
            <label>Description <span className={styles.optional}>(optional)</span></label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="What's the vibe?"
              rows={3}
            />
          </div>
          <div className={styles.toggle}>
            <label className={styles.toggleLabel}>
              <input
                type="checkbox"
                checked={isPublic}
                onChange={(e) => setIsPublic(e.target.checked)}
              />
              <span>Make this board public</span>
            </label>
            <p className={styles.toggleHint}>Public boards appear in Explore</p>
          </div>
          {error && <p className={styles.error}>{error}</p>}
          <button type="submit" className={styles.btn} disabled={loading}>
            {loading ? 'Creating...' : 'Create board'}
          </button>
        </form>
      </div>
    </div>
  );
}
