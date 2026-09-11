import api from './axios';

export const searchImages = (query, page = 1, perPage = 12) =>
  api.get(`/unsplash/search?query=${query}&page=${page}&perPage=${perPage}`);

export const searchImagesByColour = (query, colour, page = 1) =>
  api.get(`/unsplash/search/colour?query=${query}&colour=${colour}&page=${page}`);