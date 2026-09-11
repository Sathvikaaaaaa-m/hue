import { create } from 'zustand';

const useBoardStore = create((set) => ({
  boards: [],
  currentBoard: null,
  loading: false,
  error: null,

  setBoards: (boards) => set({ boards }),

  setCurrentBoard: (board) => set({ currentBoard: board }),

  addBoard: (board) =>
    set((state) => ({ boards: [...state.boards, board] })),

  updateBoard: (updatedBoard) =>
    set((state) => ({
      boards: state.boards.map((b) =>
        b.id === updatedBoard.id ? updatedBoard : b
      ),
      currentBoard:
        state.currentBoard?.id === updatedBoard.id
          ? updatedBoard
          : state.currentBoard,
    })),

  removeBoard: (boardId) =>
    set((state) => ({
      boards: state.boards.filter((b) => b.id !== boardId),
    })),

  setLoading: (loading) => set({ loading }),
  setError: (error) => set({ error }),
}));

export default useBoardStore;