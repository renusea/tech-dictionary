# Tech Pictionary (Spring Boot + MVC + PostgreSQL + Liquibase)

Big-screen friendly Tech Pictionary game.

## Features
- Main page with two sections: **Login/Play** (30%) and **Leaderboard** (70%)
- Header: company logo (left), Game name (center), Project name (right)
- Play supports minimum **1 player** (Team + Player 1 required; Player 2 optional)
- Leaderboard shows top 10 scores from database
- Liquibase-managed schema + sample DML for images
- Single-image round with per-image timer pulled from DB
- Auto-end when timer hits zero; score = time remaining on correct answer

## Run locally
1. Start PostgreSQL (example via Docker):
   ```bash
   docker run --name tp-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=techpictionary -p 5432:5432 -d postgres:16
   ```
2. Update `src/main/resources/application.yml` if needed.
3. Build & run:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open http://localhost:8080

## Add images
Replace `src/main/resources/static/images/*.png` with your images. The Liquibase DML points to `/images/<file>`.

## Liquibase DML for images
See `src/main/resources/db/changelog/db.changelog-master.yaml` changeSet `002-seed-images`.

## Notes
- Matching is case-insensitive and punctuation-insensitive.
- Tune styles in `static/css/style.css` for your display.
