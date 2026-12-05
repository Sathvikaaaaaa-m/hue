import api from './axios';

export const getBoardImages = (boardId) => api.get(`/boards/${boardId}/images`);

export const addBoardImage = (boardId, data) => api.post(`/boards/${boardId}/images`, data);

export const removeBoardImage = (boardId, imageId) =>
  api.delete(`/boards/${boardId}/images/${imageId}`);

// Converts an Unsplash search result into what the backend expects
export const toImagePayload = (photo) => ({
  externalId: photo.id,
  imageUrl: photo.urls.regular,
  thumbUrl: photo.urls.small,
  altText: photo.alt_description ? photo.alt_description.slice(0, 500) : null,
  source: 'UNSPLASH',
  width: photo.width,
    height: photo.height,
  color: photo.color || null,
});
