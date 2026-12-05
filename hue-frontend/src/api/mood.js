import api from './axios';

export const getMoods = () => api.get('/moods');

export const getBoardMood = (boardId) => api.get(`/boards/${boardId}/mood`);

export const applyBoardMood = (boardId, mood) => api.put(`/boards/${boardId}/mood`, { mood });