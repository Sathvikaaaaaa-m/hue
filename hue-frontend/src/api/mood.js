import api from './axios';

export const getMoodLabel = (energy, valence, acousticness) =>
  api.get(`/mood/label?energy=${energy}&valence=${valence}&acousticness=${acousticness}`);

export const coloursToTracks = (boardId, dominantColours, spotifyAccessToken) =>
  api.post(`/mood/colours-to-tracks?boardId=${boardId}`, {
    dominantColours,
    spotifyAccessToken,
  });
  