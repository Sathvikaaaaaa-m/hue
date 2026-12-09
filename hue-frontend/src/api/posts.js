
import api from "./axios";

// Get posts
export const getPosts = (page = 0, size = 24) =>
  api.get("/posts", {
    params: { page, size },
  });

// Create post (receives FormData from BrowsePage)
export const createPost = (formData) =>
  api.post("/posts", formData);

// Delete post
export const deletePost = (id) =>
  api.delete(`/posts/${id}`);

// Save post to board
export const savePostToBoard = (id, boardId) =>
  api.post(`/posts/${id}/save`, { boardId });
