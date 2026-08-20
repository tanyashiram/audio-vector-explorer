package com.projects.audiovectorexplorer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.apache.commons.csv.CSVRecord;

import com.projects.audiovectorexplorer.model.Song;
import com.projects.audiovectorexplorer.repository.SongRepository;
import com.projects.audiovectorexplorer.model.SongEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SpotifyPlaylistService {

    private static final Logger log = LoggerFactory.getLogger(SpotifyPlaylistService.class);

    // Temporary hardcode — grabbed from Spotify's Share -> Copy Link.
    // Real playlist selection comes later; this just proves the pipeline.
    private static final String PLAYLIST_ID = "0APr5aaerfhx76cOm8K6PT";

    private final RestClient restClient = RestClient.create();
    private final SpotifyAuthService spotifyAuthService;
    private final AudioFeatureDatasetService audioFeatureDatasetService;
    private final SongRepository songRepository;

    public SpotifyPlaylistService(SpotifyAuthService spotifyAuthService, AudioFeatureDatasetService audioFeatureDatasetService, SongRepository songRepository) {
        this.audioFeatureDatasetService = audioFeatureDatasetService;
        this.spotifyAuthService = spotifyAuthService;
        this.songRepository = songRepository;
    }

    public void logPlaylistTracks() {

        List<SongEntity> existing = songRepository.findAll();
        if (!existing.isEmpty()) {
            log.info("Loaded {} songs from Postgres, skipping Spotify fetch", existing.size());
            existing.forEach(song -> log.info("{}", song));
            return;
        }

        String accessToken = spotifyAuthService.getAccessToken();

        Map response = restClient.get()
                .uri("https://api.spotify.com/v1/playlists/{playlistId}/items", PLAYLIST_ID)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(Map.class);

        List<Map> items = (List<Map>) response.get("items");

        // TODO(you): loop over `items`, and for each one pull out
        // item.get("track") (also a Map), then that track's "name" and
        // "id" fields. Log each track's name + id — same log.info(...)
        // pattern as UIController, just with two values this time:
        // log.info("Track: {} ({})", name, trackId);

        for (Map itemResponse : items) {

            // skipping over podcast episodes, if any in the playlist
            Map item = (Map) itemResponse.get("item");

            if (!((String) item.get("type")).equals("track"))
                continue;

            String trackName = (String) item.get("name");
            String trackId = (String) item.get("id");

            log.info("name: " + trackName + " id: " + trackId);
            Optional<CSVRecord> audioFeatures = audioFeatureDatasetService.getFeaturesByTrackId(trackId);

            audioFeatures.ifPresentOrElse(
                    record -> {
                        List<Map> artists = (List<Map>) item.get("artists");
                        String artist = (String) artists.get(0).get("name");
                        String genre = record.get("track_genre");
                        double[] features = new double[5];
                        features[0] = Double.parseDouble(record.get("danceability"));
                        features[1] = Double.parseDouble(record.get("energy"));
                        features[2] = Double.parseDouble(record.get("acousticness"));
                        features[3] = Double.parseDouble(record.get("valence"));
                        features[4] = Double.parseDouble(record.get("tempo")) / 250;

                        Song song = new Song(trackId, trackName, artist, genre, features);
                        log.info("{}", song);

                        SongEntity songEntity = new SongEntity(song.id(), song.name(), song.artist(), song.genre(), song.features());
                        songRepository.save(songEntity);
                    },
                    () -> System.out.println("No vibes for this track. Cannot tonyfy")
            );
        }





    }
}
