# AudioVectorExplorer — Project Brief

_Read this file at the start of every session for context._

## Who I am

Experienced backend/data engineer, not new to software — new to *this* kind of
project. Professional background:

- Architected self-service REST APIs (Spring Boot) that generate pipeline
  config files and open automated GitHub PRs, cutting onboarding turnaround
  from 4 days to under 2 hours.
- Built an event-driven microservice layer (Spring Boot + Kafka) integrating
  comms channels with a centralized RAG AI pipeline, handling async event
  streaming.
- Optimized high-throughput ETL pipelines ingesting ~1.5B events/day across
  multi-regional clusters.
- Led core application upgrades and automated integration testing on
  high-availability Java services.

Strong in: Java, Spring Boot, Kafka, REST APIs, ETL/data pipelines, testing
discipline at scale.

New to / explicitly here to learn: implementing similarity search /
vector math from scratch (not just calling a library), shipping a personal
project live on the internet end-to-end (not internal tooling), basic
frontend.

Stack choice: **Java** (deliberate — not defaulting to Python's ML ecosystem).
Time budget: **12-14 hours/week**.

## The problem

Mood/vibe-based music discovery is hard to get right from existing tools.
Searching "rainy day vibes" or "crashing out in your 20s" and browsing
playlists with those names is unreliable — other people's emotional
interpretation of a mood doesn't match yours, and Spotify's own generated
recommendations mostly resurface songs already known or ones that don't fit
the vibe. This needs to be personalized to the individual, not
crowd-sourced.

## The project

A personal, self-hosted music similarity search engine over the user's own
Spotify library:

1. Ingest tracks from a chosen public Spotify playlist via the Web API
   (`GET /me/playlists` to list, `GET /playlists/{id}/tracks` for the
   selected one — playlist ID hardcoded for now, real selection UI comes
   later), and join them by track ID against a Kaggle dataset ("Spotify
   Tracks Dataset", yashdev01 — ~114k tracks) for precomputed audio
   features (tempo, energy, valence, danceability, acousticness, etc.).
   Spotify's own `audio-features` endpoint is deprecated/restricted for
   new apps (confirmed 2026-08-10), so the dataset is the audio-feature
   source instead of a second live API call — playlist tracks not present
   in the dataset simply won't have vibe data. Scoped to public playlists
   only, deliberately — no `playlist-read-private` was requested during
   authorization.
2. Store each song as a numeric feature vector.
3. Implement cosine similarity / k-NN search **by hand** (the core learning
   goal — this is applied linear algebra / information retrieval, not
   training an ML model; Spotify already did the ML to produce the features).
4. Layer on manual vibe tagging: user tags some songs with labels ("rainy
   day," "crash out"); querying a label averages those vectors and finds
   nearest neighbors — a cheap stand-in for full NLP mood parsing.
5. Deploy it live on a public URL, not just running on a laptop.

Sizing note: an agentic-AI approach (LLM tool-calls Spotify/web search and
reasons about results) was considered and rejected for this phase — it would
outsource exactly the skill this project exists to build (the similarity
search implementation). Revisit only as an optional v2 layer on top of a
working engine, not a replacement for it.

## In the MVP

The smallest version that is genuinely useful end-to-end, live on the
internet:

- One-time/manual sync: pull tracks from a chosen public playlist via the
  Spotify Web API for **one hardcoded personal account** (token stored as
  a server secret; no login flow, no multi-user auth), and audio features
  from the Kaggle "Spotify Tracks Dataset," joined by track ID.
- Persist songs as feature vectors in a hosted database (Postgres or
  equivalent — not SQLite on a laptop).
- Hand-written cosine similarity / k-NN search over the stored vectors.
- Song-to-song query: give a song, get top-N similar songs from your own
  library.
- Manual vibe tagging: tag a fixed, small set of songs with vibe labels
  yourself; querying a known label returns nearest neighbors to that label's
  centroid vector.
- A minimal web page (plain HTML/Spring MVC or a single simple frontend
  page) with a search box and a results list — no styling requirements.
- Deployed to a real public URL (e.g., Railway/Render/Fly.io free tier, or a
  small VPS) — reachable from any browser, not `localhost`.

## Parking lot (v2)

Written down so it stops nagging. Not in scope until the MVP is live and
working:

- Free-text mood parsing (e.g., typing "crashing out in your 20s" and having
  it understood via embeddings/NLP) instead of matching a fixed tag.
- Personalized/learned weighting model based on feedback over time (e.g., a
  small model fit on your own tag/listening data).
- Raw audio DSP — extracting your own features (MFCCs, chroma, tempo) from
  audio files via a Java DSP library (TarsosDSP), instead of relying on
  Spotify's precomputed features.
- Automatic/scheduled library sync (cron, webhooks) instead of a manual
  trigger.
- Multi-user support and a real auth/login flow.
- UI polish, styling, mobile responsiveness.
- Exporting generated matches back to Spotify as a playlist.
- Listening-habit analytics/dashboard.
- Optional agentic-AI layer on top of the working engine for fuzzier
  natural-language queries.
- CI/CD, monitoring, observability for the deployed app.

## Core components to learn and build (end-to-end roadmap)

The major pieces needed to take this from nothing to live-on-the-internet.
Roughly in the order you'll touch them, though some overlap.

1. **Version control — Git & GitHub.** Git tracks every change to the code
   over time (an undo history with labeled checkpoints called commits);
   GitHub hosts that history online. Needed as the safety net for
   everything else, and because hosting platforms typically deploy straight
   from a GitHub repo.
2. **The language itself — Java fundamentals.** Variables (named storage
   for data), functions/methods (reusable blocks of instructions),
   classes/objects (bundles of related data + behavior — e.g. a `Song`),
   control flow (if/else, loops). The raw material everything else is built
   from.
3. **Talking to Spotify — APIs & authentication.** An API is an agreed way
   for one program to ask another for data/actions, usually over HTTP (the
   protocol browsers use). Authentication proves to Spotify who you are so
   it hands over your data. This is how playlist tracks + audio features
   get into the program at all.
4. **Storing data — a database.** A program built specifically to hold
   data permanently and searchably, unlike in-program variables which
   vanish when the program stops. Needed so songs/vectors persist between
   runs and are reachable by the deployed app.
5. **Connecting code to the database — a persistence layer.** The
   translation layer between a Java object and a database row — in both
   directions: object → row when saving, row → object when loading. Glues
   pieces 2 and 4 together so you're not hand-writing raw queries
   everywhere.
6. **The core algorithm — vectors & similarity search.** A vector is just a
   list of numbers describing one song (tempo, energy, etc.) — picture it
   as a point in space. Similarity search is the math that measures how
   close two such points are, answering "what's near this song?" This is
   the actual product; everything else is plumbing around it.
7. **Making it reachable — a web server & minimal front end.** A web server
   listens for incoming requests over the internet and sends back answers;
   the front end is the page a person actually looks at (search box +
   results). Without this the program only works when run privately on
   your own machine.
8. **Deployment — putting it on a live server.** Moving the finished
   program off the laptop onto a separate always-on computer with a public
   address, usually rented from a cloud host. This is the literal "live on
   the internet, not a laptop demo" requirement.
9. **Secrets & configuration management.** A secret (e.g. the Spotify
   access token) must never be typed into the code or pushed to GitHub.
   Standard fix: environment variables — values fed in from outside at
   runtime, kept out of source. Needed to talk to Spotify without exposing
   credentials once the code and the app are both public/live.

Understanding check (2026-07-27): confirmed for #1 (version control) and #5
(persistence layer, plus the two-way-translation nuance).