# AudioVectorExplorer — Build Plan

_Read alongside `learning/project.md`. Primary objective for this project is_
_understanding, not delivery speed — every decision below was chosen and_
_confirmed for that reason, not for convenience._

## Locked design decisions

Each was chosen as the popular, well-documented, "boring" option — biggest
community, most beginner material — with the real alternatives and their
tradeoffs recorded so they don't need re-litigating later.

1. **Language — Java.** Already deliberately chosen (see project.md) over
   Python's default ML/audio ecosystem. Confirmed reasoning: Java's
   community size means more tutorials and more places to get unstuck.

2. **Backend framework — Spring Boot.** The dominant Java web framework;
   official guides are the most-followed beginner path, huge community, and
   the user already has some professional exposure to it.
   - Alt: Javalin — smaller, more explicit, but tiny community/few beginner
     docs.
   - Alt: Micronaut/Quarkus — modern, cloud-native, but niche communities
     compared to Spring.
   - Confirmed reasoning: widely used + existing exposure lowers the
     learning curve for the genuinely new parts of the project.

3. **Frontend — Thymeleaf.** Spring Boot's default server-side templating
   engine — Java data is rendered directly into HTML on the server before
   it reaches the browser. Standard pairing in beginner Spring tutorials;
   keeps everything in one language/toolchain.
   - Alt: Static HTML/JS + JSON API — closer to real-world architecture,
     but doubles concepts being learned at once (frontend JS on top of
     everything else).
   - Alt: React — most popular frontend tool industry-wide, but drags in a
     whole separate ecosystem (Node, npm, JSX) for what's just a search box.
   - Note: switching to React later is cheap *if* core logic stays in Java
     service classes, never inside templates — Thymeleaf templates are
     disposable presentation code, not business logic.
   - Confirmed reasoning: translates Java data to HTML directly, keeping
     one stack instead of two while still learning everything else.

4. **Database — PostgreSQL.** Full-featured, open-source relational
   database (tables of rows/columns, tables linkable to each other). Most
   common current pairing with Spring Boot, and — since deployment is
   already a locked requirement — the database most free hosting platforms
   offer out of the box.
   - Alt: MySQL — equally huge community, arguably more historical
     tutorials, but fewer modern free hosts default to it.
   - Alt: H2/SQLite — embedded, zero-setup, easiest local start, but not
     built to back a live public web app — would need migrating off right
     before deployment anyway.
   - Confirmed reasoning: most common Spring Boot pairing; also the
     practical fit for the deployment requirement.

5. **Hosting — Render.** A platform-as-a-service: point it at the GitHub
   repo, it builds and runs the app — no server administration. Best
   current beginner documentation for "Spring Boot + Postgres" deploys;
   free web service tier + free Postgres instance.
   - Known gotcha: free-tier services "spin down" after inactivity and take
     a few seconds to wake on the next request — expected behavior, not a
     bug.
   - Alt: Railway — similarly beginner-friendly, but moved off an unlimited
     free tier to a small monthly usage credit.
   - Alt: Raw VPS (e.g. DigitalOcean droplet) — teaches real server
     administration, but piles on unrelated new concepts (Linux,
     networking, systemd) disproportionate to this project's learning
     goals.
   - Explicitly rejected: Kubernetes as required infrastructure — it
     solves orchestration across many containers/machines under real
     concurrent traffic; this is a single-user app with no such traffic,
     so it would be a large, disproportionate distraction from this
     project's actual learning goals.
   - **Correction (2026-08-20):** originally recorded Docker as optional
     ("Render builds directly from the repo without one") — turns out
     wrong. Render has no native Java/Maven runtime at all; Docker is
     required for any Java deployment there, regardless of platform
     choice. Still a proportionate addition, not a Kubernetes-style
     detour: one small Dockerfile for one service, Render still handles
     all actual hosting/scaling.
   - Confirmed reasoning: no server administration required, keeping focus
     on the concepts this project actually set out to teach.
   - Caveat: hosting free-tier terms shift over time — double-check
     Render's current terms when deployment is actually reached.

## Build sequence (sections)

Each section ends in something visibly working, and builds directly on the
layer before it. No task-level breakdown yet — that comes later, section by
section.

1. **Basic page rendering** — A plain static HTML file (no Java yet) with
   the search UI mocked up. *Deliverable:* a "Vibe Search" page opens
   directly in a browser, no server involved.
   - [x] Create `index.html` with minimal HTML boilerplate (doctype,
     `<html>`, `<head>` with a `<title>`, empty `<body>`) and confirm it
     opens in a browser showing the right browser-tab title.
   - [x] Add a heading and short description to the page body.
   - [x
     - ] Add the search input box and a button (non-functional placeholder
       — no server exists yet to respond to it).
   - [x] Add a hardcoded example results list, to preview what real search
     results will eventually look like.
2. **Styling & interactivity** — Add CSS and a bit of plain JavaScript so
   the page looks real and responds to clicks/typing — still no backend.
   *Deliverable:* a page that feels alive, entirely client-side.
   - [x] Add basic page-wide CSS (font, background) so it looks
     intentional instead of default browser styling.
   - [x] Style the search box and button so they read as a real UI
     control, not raw defaults.
   - [x] Style the results list (remove default bullets, add spacing) so
     it reads as a results panel.
   - [x] Add a bit of plain JavaScript so clicking the button visibly
     changes something on the page, with no reload and no server.
3. **A simple local server** — Stand up Spring Boot; move the same page
   into a Thymeleaf template served by Java code. *Deliverable:* the
   identical page now served from `localhost` by code you wrote.
   - [x] Generate the Spring Boot project (Spring Initializr) with the
     Thymeleaf and Web dependencies, and confirm it boots on `localhost`
     with `./mvnw spring-boot:run`.
   - [x] Move `index.html` into `src/main/resources/templates/` so
     Thymeleaf can resolve it as a view.
   - [x] Add a `@Controller` class with a `@GetMapping("/")` method
     returning the view name, in the app's base package
     (`com.projects.audiovectorexplorer.controller`) so Spring's
     component scan picks it up.
   - [x] Confirm `localhost:8080/` serves the identical page, now via
     Java code instead of opening the file directly.
4. **APIs & dataset ingestion** — Connect to Spotify's Web API for tracks
   from one of your public playlists; get their audio features from a
   Kaggle dataset instead of Spotify's API (see below). *Deliverable:*
   real tracks from a chosen playlist, enriched with real audio-feature
   vectors, visible in logs or on the page.
   - [x] Register a Spotify Developer app to get a Client ID + Secret, then
     do the simplest possible auth (Client Credentials grant — no user
     login) and call the audio-features endpoint for one known track ID,
     to confirm *before building anything else* that this MVP's core data
     source is actually reachable. **Result: blocked** — `audio-features`
     is deprecated/restricted for new apps. Pivoted (2026-08-10) to
     sourcing audio features from a Kaggle dataset ("Spotify Tracks
     Dataset", yashdev01 — ~114k tracks, includes real `track_id` values)
     instead, joined against your own liked songs by track ID.
     `GET /me/tracks` itself is unaffected — still open, still the source
     of your actual library.
   - [x] Store the Client ID/Secret as environment variables (never in
     code or git) and wire Spring Boot to read them via
     `application.properties`. Took two corrections to land on the
     `${SPOTIFY_CLIENT_ID}`/`${SPOTIFY_CLIENT_SECRET}` reference syntax
     instead of the literal values; both accidental literal-value saves
     were treated as burned and rotated in the Spotify dashboard.
     Confirmed working: app boots cleanly with real env vars set,
     correctly predicted it would fail fast without them.
   - [x] Do a one-time manual Authorization Code OAuth flow for your own
     account (scope: `user-library-read`) to get a refresh token, and
     save it somewhere safe outside the codebase. Hit two real gotchas
     along the way: Spotify banned the `localhost` hostname as a
     redirect URI in 2025 (only literal loopback IPs like
     `http://127.0.0.1:8080` are allowed now), and an unquoted `&` in a
     pasted authorization code split the curl command via shell job
     control, burning that code (fixed by quoting every `-d` value and
     getting a fresh code). Refresh token obtained and saved as an env
     var (`SPOTIFY_REFRESH_TOKEN`), not committed to any file.
   - [x] Write a small Spring service/class that exchanges that refresh
     token for a short-lived access token over HTTP. `SpotifyAuthService`
     (`@Service`) built with `RestClient`, wired into `UIController` via
     constructor injection. Confirmed working: hitting `/` logs a real
     token length (238 chars) with the token value itself never printed.
   - [x] Grab a public playlist's ID directly from Spotify (Share → Copy
     Link) and hardcode it, then log real track names + `track_id`s from
     it. Hit a real API-drift surprise along the way: Spotify removed
     `GET /playlists/{id}/tracks` in a February 2026 restructuring in
     favor of `/items`, and also now restricts full item data to
     playlists you own (other public playlists return metadata only —
     confirmed this one is owned). Resolved the new nested response shape
     (`item` → `"item"` → `name`/`id`/`type`) by logging one raw item and
     reading the real structure rather than trusting docs alone. Also
     relearned the hard way that this project has no hot-reload
     (`spring-boot-devtools` isn't installed) — every source change needs
     a full stop/restart.
   - [x] Download the Kaggle "Spotify Tracks Dataset" CSV (114k rows,
     20.8MB) and write a one-time loader that matches the playlist's
     `track_id`s against dataset rows, pulling in the real audio-feature
     vector for each match. Used Apache Commons CSV rather than hand-
     rolling a parser (never scoped as a "build it yourself" learning
     goal, unlike the similarity search). Loaded once at startup into an
     in-memory `Map<trackId, CSVRecord>` — no database needed yet, that's
     section 5. Missing matches handled via `Optional<CSVRecord>` +
     `ifPresentOrElse`, logging "no vibe data" instead of crashing.
     Confirmed working: real matched audio features now log for real
     playlist tracks.
   - [x] Model the joined result into a plain Java class (e.g. `Song`,
     holding name/artist plus the audio-feature vector) instead of
     working with raw rows/JSON. Built as a `record` (`id`, `name`,
     `artist`, `genre`, `features: double[]`) in a new `model` package —
     first plain data class in the project, distinct from the
     Spring-managed `@Service`/`@Controller` classes so far. Confirmed
     working: real `Song` objects logging with matched feature vectors
     pulled from the Kaggle CSV.

**Section 4 complete** — real playlist tracks, enriched with real audio
features, modeled as proper objects, all confirmed working end to end.
5. **A database** — Stand up Postgres; persist fetched songs via the
   persistence layer. *Deliverable:* restart the app and the library is
   still there, loaded from Postgres, not re-fetched from Spotify.
   - [x] Install and start a local PostgreSQL server, create a database +
     user for this app. Docker deliberately not used (already rejected as
     required infra in the locked design decisions) — a native local
     install is the simpler path for local dev. Installed Postgres 18 via
     Homebrew, running as a background service. Dedicated
     `audiovectorexplorer` role + database created (not reusing the
     superuser), using local trust auth (no password) rather than
     generating one — local and Render's eventual deployed Postgres will
     be two entirely separate instances with independent credentials
     either way, so a local password wouldn't save deployment work later.
     Config will still be wired through env-var placeholders (next task)
     so swapping to Render's real credentials at deploy time needs no
     code changes.
   - [x] Add Spring Data JPA + the PostgreSQL driver to `pom.xml`; wire
     connection settings (url/username/password) into
     `application.properties` as env vars, same pattern as the Spotify
     credentials. Confirm the app boots cleanly and connects. Introduced
     `${VAR:default}` placeholder syntax for `DB_PASSWORD` (empty
     default, since local trust auth needs none) — deliberately different
     from the Spotify credentials' fail-fast-on-missing pattern. Confirmed
     working: clean boot with HikariCP/Hibernate initializing, no entities
     yet so nothing to persist.
   - [x] Define a `SongEntity` (`@Entity`) and a
     `SongRepository extends JpaRepository<SongEntity, String>`. Note:
     this is deliberately a *separate* class from the `Song` record —
     JPA entities need mutable fields and a no-arg constructor, which
     doesn't fit a record; domain model and persistence model diverging
     like this is normal in real apps. Adopted Lombok
     (`@Getter @Setter @NoArgsConstructor`, explicitly not `@Data` —
     JPA + generated `equals`/`hashCode`/`toString` on all fields is a
     known footgun) given prior professional familiarity with the
     boilerplate it replaces. `features` (`double[]`) stored as a
     delimited string column rather than a native Postgres array — this
     app never queries inside the vector in SQL, all similarity math
     happens in Java, so the simpler mapping is correctly scoped, not a
     shortcut. Hit two real gaps confirmed by checking Postgres directly
     rather than trusting a clean boot: `ddl-auto` defaults to `none`
     for real (non-embedded) databases, not `create-drop`; and without
     an explicit `@Table(name = "songs")`, Hibernate names the table
     after the class (`song_entity`), not anything meaningful.
   - [x] Wire the existing pipeline to actually save each built `Song` via
     the repository. Confirm by querying Postgres directly (`psql`) and
     seeing real rows after hitting `/`. Predicted `save()` would insert
     duplicates on repeat runs — self-contradicted, since "insert or
     update by id" (what was actually described) is the definition of an
     upsert, not duplication. Confirmed empirically: 2 real rows after
     the first run, still 2 after a second run — `save()` calls `merge()`
     rather than `persist()` here because `SongEntity`'s id is assigned
     (the real Spotify `track_id`), not database-generated.
   - [x] Add a "don't re-fetch if already loaded" check, so the app reads
     from Postgres when data already exists instead of hitting
     Spotify+Kaggle every time. Confirm by restarting the app and seeing
     songs load from Postgres in the logs — this section's actual stated
     deliverable. Correctly identified this assumes a static playlist
     (matches `project.md`'s deliberate "one-time/manual sync" MVP scope
     — auto-refresh is explicitly v2). Found and removed vestigial
     scaffolding in `UIController` (a leftover direct
     `spotifyAuthService.getAccessToken()` call from section 4) that
     would've made the skip-fetch behavior look broken from the outside
     even though the real logic was correct. Confirmed via Postgres row
     count staying at 2 across the restart, and the access-token log line
     genuinely disappearing once the vestigial call was removed.
     `AudioFeatureDatasetService` still reloads the Kaggle CSV
     unconditionally at every startup — a known, accepted smaller gap,
     not solved here.

**Section 5 complete** — songs persist for real across restarts, verified
via Postgres directly at every step, not just trusted from console output.
6. **Core features** — Hand-write the similarity search (vectors, cosine
   similarity/k-NN) and the vibe-tagging personalization layer.
   *Deliverable:* pick a song or a saved vibe label and get back real,
   ranked, similar songs from your own library.
   - [x] Hand-write cosine similarity between two feature vectors. Verify
     correctness on known cases (a vector against itself → 1.0; two very
     different vectors → noticeably lower). This is the actual core
     learning goal of the whole project — minimal scaffolding on purpose.
     Written independently, correctly, including an unprompted `NaN`
     guard (division by zero when either vector has zero magnitude).
     Predicted self=1.0 and orthogonal=0.0 correctly; predicted direct
     opposites=1.0 (actually -1.0 — cosine similarity ranges -1 to 1 by
     angle, not 0-to-1), corrected via the geometric explanation.
     Verified against real output: `1.0, 0.0, -1.0` — exact match.
     Noted for later: real audio-feature vectors are all non-negative, so
     negative similarity will never actually occur with this project's
     data, even though the math supports it.
   - [x] Hand-write k-NN: given a query song, rank every other song in the
     library by similarity and return the top N. Builds directly on the
     first task. First real use of Java Streams in the project
     (filter/map/sorted/limit/toList), reached after several rounds of
     real compile-error debugging (wrong constructor name, missing
     declarations, `!=` vs `.equals()` on Strings, `Optional` misuse).
     Caught a real, important bug during verification: the first result
     came back a suspicious ~0.9999 similarity between two genuinely
     different songs. Root cause — tempo (raw BPM, ~100+) is on a wildly
     different scale than the other four features (all `0`–`1`), so it
     silently dominated the entire similarity calculation, drowning out
     a huge real valence difference (0.807 vs 0.105). Fixed by scaling
     tempo into a comparable `[0,1]`-ish range (÷250) in
     `SpotifyPlaylistService`; had to manually clear stale Postgres rows
     for the fix to actually take effect, given the section 5 skip-fetch
     logic. Re-verified: 0.875 similarity, confirmed correct by hand
     recomputing the dot product and magnitudes.
   - [x] Manual vibe tagging: a small hardcoded tag → song-ids mapping,
     averaged into a centroid vector, searched the same way as a song
     query (reusing the k-NN logic from above, not rebuilding it).
     Required refactoring `findSimilar` first — extracted a shared
     vector-based core method, generalizing "exclude the query song"
     (one id) into "exclude a set of ids" (works for both a single song
     and a whole tagged set) rather than duplicating the ranking logic.
     Hit a real Java rule head-on: two methods with identical parameter
     *types* collide even with different parameter *names* and different
     purposes (`findSimilar(String tagName, int)` vs.
     `findSimilar(String songId, int)`) — parameter names aren't part of
     a method's signature. Resolved by renaming to
     `findSimilarToTag`/`findSimilarToSong`. Correctly predicted an empty
     result for the current data (both of the only 2 songs tagged, so
     both excluded, nothing left to rank) — confirmed via real output,
     not just assumed.
   - [x] Wire both query types into the real web UI — the search box +
     results list mocked up all the way back in section 1 finally does
     something real, instead of logs-only. Chose two separate inputs
     (song name vs. vibe tag) over one auto-detecting box, for UX
     clarity. Added a Spring Data derived query method
     (`findByNameIgnoreCase`) to resolve a typed song name to an id;
     introduced `@RequestParam`/`Model` for the first real parameterized
     route in the project. Hit the exact same method-overload-collision
     bug as task 3 a second time (two `findSimilarToSong` methods with
     identical signatures) — resolved the same way, by renaming. Both
     paths verified for real, through the actual browser: song-name
     search correctly returned the other song; vibe-tag search correctly
     rendered an empty list (both songs tagged, both excluded) — both
     matched predictions made *before* running.

**Section 6 complete.** The actual point of this project — hand-written
cosine similarity and k-NN, plus vibe-tag centroid search — works end to
end through a real page in a real browser, not just logs or curl.

**Known deferred improvement (2026-08-19):** every `/search` request calls
`songRepository.findAll()` to re-rank the whole library, plus per-song
lookups — redundant given the library only changes on a manual sync.
Discussed the fix (in-memory cache in `SimilaritySearchService`, same
pattern as `AudioFeatureDatasetService`'s CSV loading, with a manual
refresh hook after `SpotifyPlaylistService` saves new songs) and how real
vector DBs solve the harder related problem (ANN indexing, e.g. HNSW,
which caching alone doesn't address) — deliberately not implemented yet,
parked for later.
7. **Tests** — Automated tests for the similarity search and persistence
   logic. *Deliverable:* a test suite proving the core logic works, that
   will catch regressions later.
   - [x] Write real JUnit tests for `cosineSimilarity`, formalizing the
     three cases already manually verified back in section 6 (self=1.0,
     orthogonal=0.0, opposite=-1.0) into an automated, repeatable test —
     first real test in the project. Split into three separate `@Test`
     methods rather than one combined method, reasoning correctly about
     why: JUnit stops at the first failed assertion within a method, so
     separate methods mean every case reports independently. Used
     `@BeforeEach` for setup; passed `null` for the unused `SongRepository`
     constructor dependency rather than pulling in mocking for a method
     that doesn't touch it. All three pass.
   - [x] Write tests for the k-NN ranking logic (`findSimilar`'s core) —
     correct ordering and exclusion — using controlled test data rather
     than the real Postgres, which means introducing test doubles/mocking
     for `SongRepository`. Added Mockito (`mockito-core` +
     `mockito-junit-jupiter`) — not previously on the classpath, confirmed
     via `dependency:tree` before assuming. Asked genuinely good
     test-design questions rather than just writing code: why test
     exclusion at all (answer: it already silently broke once via the
     `!=`/`.equals()` bug — a test would've caught it automatically), and
     why test the shared core directly instead of only through the
     wrapper methods (answer: avoids re-verifying the same ranking logic
     three times through more complex mocking, and gives precise
     per-layer failure diagnosis). Ordering test asserts the *exact*
     expected order from hand-calculated similarities, not just "is it
     sorted" — a stronger test than the pairwise-comparison approach
     first considered. Hit and understood two real bugs: `assert(false)`
     instead of a real JUnit assertion (silently inert without the JVM's
     `-ea` flag — many IDE run configs don't set it, unlike Maven
     Surefire's default), and Mockito's strict-stubbing mode failing the
     `cosineSimilarity` tests because a shared `@BeforeEach` stub went
     unused by them — fixed by moving stubbing into only the tests that
     actually need it.
   - [x] Write a test for the vibe-tag centroid averaging math specifically
     (known input vectors → known expected average). Recognized the same
     "extract for testability" pattern from section 6's `findSimilar`
     refactor without being walked through it again — pulled
     `computeCentroid(List<double[]>)` out of `findSimilarToTag` into its
     own pure, mock-free method, adding unprompted validation (empty list,
     dimension mismatch) beyond what was asked. Hit a real bug in the test
     itself: `assertEquals` on two `double[]` arrays compares by
     reference, not content — the same underlying gotcha as the earlier
     String `!=` bug, just via `.equals()`'s default behavior instead of
     `!=`. Fixed with JUnit's dedicated `assertArrayEquals`.
   - [x] Write a persistence test verifying `SongEntity`'s `features`
     `double[]` ↔ delimited-string round-trip is lossless (save, reload,
     compare) — the actual custom translation logic from section 5, not
     just Spring Data's generated boilerplate. Used `@DataJpaTest` +
     `@AutoConfigureTestDatabase(replace = Replace.NONE)` (real local
     Postgres, no embedded DB dependency) + `TestEntityManager`
     (`flush()`/`clear()`) to force a genuine fresh read rather than
     risk Hibernate's persistence-context cache silently making the test
     tautological. Worked through several real environment issues along
     the way, not code bugs: initial "cannot resolve symbol" was IDE
     Maven-sync lag, not a missing dependency; Spring Boot 4.1
     reorganized `@DataJpaTest`/`TestEntityManager` into their own
     per-feature test module (`spring-boot-starter-data-jpa-test`),
     matching the project's existing per-feature test-starter pattern;
     an "IllegalArgumentException: 'url' must start with jdbc" traced to
     IntelliJ's auto-generated test run configuration not inheriting env
     vars from the app's own run configuration; a CSV header error
     traced to a *different*, unrelated pre-existing test
     (`AudiovectorexplorerApplicationTests`, `@SpringBootTest`, which
     boots the whole app) failing due to a stale compiled class in
     IntelliJ's build cache, resolved via a full rebuild.

**Section 7 complete.** Real automated coverage now exists for the
similarity search core, the k-NN ranking, vibe-tag centroid math, and the
persistence round-trip — the stated goal of "a test suite proving the core
logic works, that will catch regressions later."
8. **Live deployment** — Push app + Postgres to Render, wire up secrets via
   environment variables, get a public URL. *Deliverable:* open the app on
   a phone over cellular data, away from home wifi, and run a real search.
   - [x] Get the project into real git history and onto GitHub — first
     actual commit(s) of the whole project (nothing had been committed
     until now), plus a remote to deploy from. `.gitignore` already
     looked reasonable (excludes `target/`, IDE files); the CSV and
     `application.properties` were both fine to commit (no literal
     secrets, env vars only) — confirmed with a full repo-wide grep for
     leaked secrets before pushing, given this was the first time
     anything touched a public remote. Repo:
     https://github.com/tanyashiram/audio-vector-explorer (public).
     Hit a real GitHub PAT scoping issue on first push attempt (token
     lacked write permission — classic tokens need the `repo` scope,
     fine-grained ones need Contents: Read+write and the repo explicitly
     selected) — resolved by regenerating the token with correct scope.
   - [ ] Create a Render web service connected to the GitHub repo, confirm
     it builds successfully (not expected to boot cleanly yet — no DB or
     secrets configured there).
   - [ ] Provision Render's managed Postgres, and set every required env
     var (`DB_URL`/`DB_USERNAME`/`DB_PASSWORD`, `SPOTIFY_CLIENT_ID`/
     `SPOTIFY_CLIENT_SECRET`/`SPOTIFY_REFRESH_TOKEN`) directly in Render's
     dashboard — never typed into this chat, same discipline as local
     setup. Confirm the deployed app boots cleanly via Render's logs.
   - [ ] The actual deliverable: open the public URL on a phone over
     cellular data (not home wifi) and run a real search successfully.

## Definition of done

By the end of this project, the user should be able to explain how the app
works end to end — every layer above, not just "it works."