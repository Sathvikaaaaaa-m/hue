import api from './axios';

export const createBoard = (data) => api.post('/boards', data);
export const getMyBoards = () => api.get('/boards/my');
export const getPublicBoards = (page = 0, size = 24) => api.get(`/boards/public?page=${page}&size=${size}`);
export const getBoardById = (id) => api.get(`/boards/${id}`);
export const updateBoard = (id, data) => api.put(`/boards/${id}`, data);
export const deleteBoard = (id) => api.delete(`/boards/${id}`);