import api from './axios';

export const getBoardTracks = (boardId) => api.get(`/boards/${boardId}/tracks`);

export const addBoardTrack = (boardId, data) => api.post(`/boards/${boardId}/tracks`, data);

export const removeBoardTrack = (boardId, trackId) =>
  api.delete(`/boards/${boardId}/tracks/${trackId}`);

// Converts a search result into what the backend expects
export const toTrackPayload = (track) => ({
  spotifyTrackId: track.spotifyTrackId,
  title: track.title,
  artist: track.artist,
  albumArtUrl: track.albumArtUrl || null,
});