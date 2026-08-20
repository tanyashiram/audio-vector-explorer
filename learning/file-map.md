# AudioVectorExplorer — File Map

_Every file and folder in the repo, one line each. Nothing in here should ever_
_be a mystery box._

**Status key:** `known` (explained in my own words) · `parked` (honest
one-liner for now, deep dive scheduled) · `generated` (machine-made, never
hand-edit).

## learning/ — the project's living documentation

| Path | Status | What it is & why it exists |
|---|---|---|
| `learning/project.md` | known | Who I am, the problem this project solves, the project idea, the MVP vs. v2 ("parking lot") scope, and the 9 core components to learn end to end. Read at the start of every session. |
| `learning/plan.md` | known | The 5 locked design decisions (language, backend, frontend, database, hosting) with their alternatives and tradeoffs, plus the 8-section build sequence, each ending in a concrete deliverable. |
| `learning/knowledge-graph.md` | known | Living map of every concept this project will teach, with a status per concept (seed/introduced/practicing/understood) and evidence for each — decides what I get quizzed on. |
| `learning/file-map.md` | known | This file. Map of every file/folder in the repo and why it exists, so nothing here is unexplained. |

## Project root

| Path | Status | What it is & why it exists |
|---|---|---|
| `.gitignore` | parked | Tells Git which files/folders to never track (IDE junk, OS files like `.DS_Store`, build output folders). Currently IntelliJ's default template — haven't walked through what each line actually excludes and why. |
| `AudioVectorExplorer.iml` | generated | IntelliJ's module descriptor. Leftover from before the Spring Boot project existed; the real module now lives under `audiovectorexplorer/`. |
| `audiovectorexplorer/` | known | The actual Spring Boot project (Maven), generated via Spring Initializr with the Thymeleaf and Web dependencies. Section 3 of the build plan. See its own table below. |

## audiovectorexplorer/ — the Spring Boot project (Maven root)

| Path | Status | What it is & why it exists |
|---|---|---|
| `pom.xml` | known | Maven's project descriptor — dependencies (`spring-boot-starter-thymeleaf`, `spring-boot-starter-webmvc`, `commons-csv`, `spring-boot-starter-data-jpa` + the `postgresql` JDBC driver for persistence, `lombok` for entity boilerplate, `mockito-core`/`mockito-junit-jupiter` for test mocking, `spring-boot-starter-data-jpa-test` for `@DataJpaTest`), the Spring Boot parent (pins compatible dependency versions), Java 21, and the Spring Boot Maven plugin (enables `./mvnw spring-boot:run`). |
| `mvnw` / `mvnw.cmd` | generated | The Maven Wrapper — scripts that download and run the exact Maven version this project expects, so you don't need Maven installed globally. Never hand-edit. |
| `.mvn/` | generated | Config backing the Maven Wrapper (which Maven version/URL to fetch). Never hand-edit. |
| `HELP.md` | generated | Spring Initializr's default boilerplate readme (links to Spring docs). Not project-specific. |
| `.gitignore` | generated | Spring Initializr's default ignore rules for this subproject (`target/`, IDE files, etc.). |
| `.gitattributes` | parked | Spring Initializr default: forces `mvnw` to always use Unix line endings and `.cmd` files to always use Windows line endings, regardless of what OS/editor touches them. Prevents the wrapper scripts from breaking if edited cross-platform. |
| `src/main/java/com/projects/audiovectorexplorer/AudiovectorexplorerApplication.java` | known | The `@SpringBootApplication` entry point — `main()` boots the embedded Tomcat server. Also defines the base package that Spring's component scan walks. |
| `src/main/java/com/projects/audiovectorexplorer/controller/UIController.java` | known | `@Controller`. `/` renders the page (still carries some leftover section-4/6 test/debug calls, candidate for cleanup). `/search` is the real route — takes `songName` or `tag` via `@RequestParam`, calls the matching `SimilaritySearchService` method, and passes the results into the Thymeleaf model. First real parameterized route in the project. |
| `src/main/java/com/projects/audiovectorexplorer/service/SpotifyAuthService.java` | known | `@Service` — exchanges the stored refresh token for a short-lived access token via `RestClient`, hitting Spotify's token endpoint. Used by other services needing an access token; never logs the token itself, only safe proxies like its length. |
| `src/main/java/com/projects/audiovectorexplorer/service/SpotifyPlaylistService.java` | known | `@Service` — depends on `SpotifyAuthService`, `AudioFeatureDatasetService`, and now `SongRepository` (service-to-service dependency injection). Each matched track becomes a `Song`, then a `SongEntity`, saved via `songRepository.save(...)` — confirmed as a real upsert (by `track_id`), not a duplicate-inserting call, since the id is assigned rather than database-generated. Tempo is scaled (÷250) before entering the feature vector, so its much larger raw magnitude (vs. the other 0-1 range features) doesn't dominate similarity calculations. Calls `GET /playlists/{id}/items` (Spotify removed the old `/tracks` path in a February 2026 restructuring; each entry's real track data now nests under an `"item"` key, discovered by logging one raw response item rather than trusting docs alone). Playlist ID is hardcoded for now; real selection UI comes later. For each track, looks up its audio features and logs a match or "no vibe data" via `Optional`. |
| `src/main/java/com/projects/audiovectorexplorer/service/AudioFeatureDatasetService.java` | known | `@Service` — loads the Kaggle CSV once at startup (Apache Commons CSV) into an in-memory `Map<track_id, CSVRecord>`. `getFeaturesByTrackId(id)` returns `Optional<CSVRecord>` — idiomatic modern-Java shape for "might not find one," used instead of returning a raw nullable value. |
| `src/main/java/com/projects/audiovectorexplorer/search/SimilaritySearchService.java` | known | `@Service` in the `search` package. Hand-written `cosineSimilarity(double[], double[])` — the core learning goal of the project. A shared `findSimilar(featureVector, topN, excludeIds)` core does k-NN ranking; `findSimilarToSong`/`findSimilarToSongName`/`findSimilarToTag` are thin wrappers — the last one resolves a hardcoded tag to song ids, then calls `computeCentroid(List<double[]>)` (extracted as its own pure, testable method) to average them. Fully covered by real tests now (section 7). |
| `src/main/java/com/projects/audiovectorexplorer/search/ScoredSong.java` | known | `record ScoredSong(SongEntity song, double similarity)` — pairs a song with its similarity score for ranking/display, returned by `findSimilar`. |
| `src/main/java/com/projects/audiovectorexplorer/model/SongEntity.java` | known | `@Entity` mapped to the `songs` table — the persistence-layer counterpart to the `Song` record (deliberately a separate class; JPA needs mutability + a no-arg constructor, which a record can't provide). Uses Lombok (`@Getter @Setter @NoArgsConstructor`) for plain field access, with hand-written `getFeatures()`/`setFeatures()` converting `double[]` to/from a delimited string column (`featuresCsv`) — no native Postgres array type, since nothing here needs to query inside the vector in SQL. |
| `src/main/java/com/projects/audiovectorexplorer/repository/SongRepository.java` | known | `interface SongRepository extends JpaRepository<SongEntity, String>` — `save()`/`findById()`/`findAll()`/etc. free from `JpaRepository`, plus a derived query method `findByNameIgnoreCase(String)` (Spring Data parses the method name itself into a real query — no body needed here either). |
| `src/main/java/com/projects/audiovectorexplorer/model/Song.java` | known | First plain data class in the project (a `record`: `id`, `name`, `artist`, `genre`, `features: double[]`) — no Spring involvement, unlike every class before it. Built through two structural fixes (missing package declaration, an accidental duplicate-named outer class wrapping the record). |
| `src/main/resources/data/spotify-tracks-dataset.csv` | known | The Kaggle "Spotify Tracks Dataset" (yashdev01) — 114,000 tracks with precomputed audio features (danceability, energy, valence, tempo, etc.), replacing Spotify's own deprecated `audio-features` endpoint as the feature source. 20.8MB; committed directly (well under GitHub's size limits, no LFS needed). |
| `src/main/resources/templates/index.html` | known | The real search page: two forms (song name / vibe tag, both GET to `/search`) and `th:each` rendering real `ScoredSong` results from the model. Replaced the original hardcoded example list and click-only JS from sections 1-2, now that there's a real backend behind it. |
| `src/main/resources/application.properties` | known | Spring Boot's config file. Holds `spotify.client-id`/`spotify.client-secret`/`spotify.refresh-token` as `${...}` env-var references (fail-fast if unset), and `spring.datasource.url`/`username`/`password` for the local Postgres connection — the password uses `${DB_PASSWORD:}` (default-to-empty variant) since local trust auth doesn't need one. No literal secret values ever live in this file. |
| `src/main/resources/static/` | parked | Where truly static assets (served byte-for-byte, no Thymeleaf processing) would go — e.g. CSS/JS files if pulled out of the HTML later. Currently empty. |
| `src/test/java/.../AudiovectorexplorerApplicationTests.java` | parked | Initializr's default smoke test (`@SpringBootTest`, boots the whole app). Still not looked at closely — briefly caused confusion when its own stale-build CSV-loading failure was mistaken for a different test's problem. |
| `src/test/java/com/projects/audiovectorexplorer/search/SongEntityPersistenceTest.java` | known | `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = NONE)` (real local Postgres, not an embedded DB) — proves `SongEntity`'s `features` `double[]` ↔ string round-trip is genuinely lossless via `TestEntityManager.flush()`/`clear()`, not just a persistence-context cache hit. |
| `src/test/java/com/projects/audiovectorexplorer/search/SimilaritySearchTest.java` | known | Six tests: three `cosineSimilarity` cases, `findSimilar` ordering + exclusion (Mockito-backed, stubbing scoped per-test), and `computeCentroid` (pure, no mocking needed) — caught a reference-vs-content array equality bug, fixed via `assertArrayEquals`. |
| `target/` | generated | Maven's build output (compiled `.class` files, packaged jar). Gitignored; regenerated on every build. |
| `.idea/` | generated | A second, nested set of IntelliJ project files for this module specifically (duplicates the root `.idea/` in purpose). IDE-managed, never hand-edit. |

Note: `audiovectorexplorer/` briefly had its own nested `.git` repo (auto-created by the project generator), which would have made Git treat the whole folder as an opaque, untracked unit instead of tracking its files. Removed since it had zero commits — nothing lost.

## .idea/ — IntelliJ's own project settings

All of `.idea/` is IDE-managed configuration, regenerated automatically by
IntelliJ as the project changes. None of it should be hand-edited.

| Path | Status | What it is & why it exists |
|---|---|---|
| `.idea/.gitignore` | generated | IntelliJ's own ignore rules for files inside `.idea/` itself (e.g. per-user workspace state) that shouldn't be shared via Git even though the rest of `.idea/` is tracked. |
| `.idea/misc.xml` | generated | Project-level settings such as which JDK (Java version) the project uses. |
| `.idea/modules.xml` | generated | Lists which module files (like `AudioVectorExplorer.iml`) belong to this project. |
| `.idea/vcs.xml` | generated | Tells IntelliJ which version-control system (Git) is managing this project, so the IDE's Git integration knows where to look. |
| `.idea/workspace.xml` | generated | Per-user IDE state — open tabs, window layout, recent files. Purely local convenience state, not project logic. |