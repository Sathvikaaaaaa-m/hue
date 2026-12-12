# Hue

*Where visuals find their soundtrack.*

A space to curate what you see, what you hear, and what you feel.

Built for curators, music lovers, and creative minds, Hue brings visual discovery, moodboards, and music together in a single creative space.

**[Explore Hue](https://huee.onrender.com)**

*Hosted on a free tier, so the initial load may take a moment.*

## Features

- Create and personalize visual moodboards.
- Discover and collect images through Unsplash.
- Curate soundtracks for your boards using Spotify.
- Get mood suggestions based on image colour palettes.
- Create public or private boards.
- Explore boards curated by others.
- Share and collect community images when uploads are enabled.

## Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, CSS Modules, Axios |
| Backend | Java 17, Spring Boot, Spring Security |
| Database | PostgreSQL |
| Authentication | JWT, BCrypt |
| External APIs | Unsplash API, Spotify Web API |
| Deployment | Docker, Render |

## Run Locally

### Prerequisites

- Java 17
- Node.js and npm
- PostgreSQL
- Spotify and Unsplash API credentials

Clone the repository and configure `application-local.properties` inside `huepro/src/main/resources/` with your database credentials, Base64 JWT secret, and API keys.

Keep your credentials out of version control.

### Backend

```bash
cd huepro
./mvnw spring-boot:run
```

For Windows, use `mvnw.cmd spring-boot:run`.

### Frontend

```bash
cd hue-frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

## A Work in Progress

Hue is still in its early stages, with plenty of room to grow, both creatively and technically.

Some areas for future improvement include:

- A cleaner and more refined visual experience.
- Improved aesthetics, colour palettes, and responsive layouts.
- Greater creative freedom and moodboard customization.
- Richer music and visual discovery experiences.
- Community interactions and collaborative features.
- Persistent image storage and performance improvements.
- Complete Unsplash attribution and download tracking.

The current version focuses on establishing the core experience. Free-tier hosting may result in slower initial loading times, and certain features, such as community uploads, may be limited.

There's a lot more that Hue could become, but this is where it begins.

## Acknowledgements

Powered by the Unsplash API and Spotify Web API.

Hue is an independent project built around creative expression, curation, and discovery.

---
