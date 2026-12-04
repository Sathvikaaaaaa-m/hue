import api from './axios';

export const searchTracks = (q) => api.get('/spotify/search', { params: { q, limit: 10 } });