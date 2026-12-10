import api from './axios';

export const searchImages = (query, page = 1, perPage = 12) =>
  api.get('/unsplash/search', {
    params: { query, page, perPage }
  });

export const searchImagesByColour = (query, colour, page = 1) =>
  api.get('/unsplash/search/colour', {
    params: { query, colour, page }
  });