package com.projects.audiovectorexplorer.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AudioFeatureDatasetService {

    // Loaded once, at startup — 114k rows is small enough to hold in memory,
    // no database needed for this step. Only the 6 fields actually used are
    // extracted and kept; the other ~15 columns per row are discarded
    // immediately rather than retained as full CSVRecords — matters under
    // Render's free-tier 512MB memory limit, where holding onto every
    // column for all 114k rows was enough to cause a real OutOfMemoryError.
    private final Map<String, AudioFeatures> featuresByTrackId = new HashMap<>();

    public AudioFeatureDatasetService() {
        try (InputStream in = new ClassPathResource("data/spotify-tracks-dataset.csv").getInputStream();
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setAllowMissingColumnNames(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : parser) {
                String trackId = record.get("track_id");
                String genre = record.get("track_genre");
                double[] features = new double[5];
                features[0] = Double.parseDouble(record.get("danceability"));
                features[1] = Double.parseDouble(record.get("energy"));
                features[2] = Double.parseDouble(record.get("acousticness"));
                features[3] = Double.parseDouble(record.get("valence"));
                features[4] = Double.parseDouble(record.get("tempo")) / 250;

                featuresByTrackId.put(trackId, new AudioFeatures(genre, features));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load audio feature dataset", e);
        }
    }

    public Optional<AudioFeatures> getFeaturesByTrackId(String trackId) {
        return Optional.ofNullable(featuresByTrackId.get(trackId));
    }
}
