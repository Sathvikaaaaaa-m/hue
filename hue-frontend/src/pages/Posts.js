import api from './axios';

export const getPosts = (page = 0, size = 24) => api.get('/posts', { params: { page, size } });

// formData holds the file and an optional caption. Axios sets the multipart header itself.
export const createPost = (formData) => api.post('/posts', formData);

export const deletePost = (id) => api.delete(`/posts/${id}`);

export const savePostToBoard = (id, boardId) => api.post(`/posts/${id}/save`, { boardId });