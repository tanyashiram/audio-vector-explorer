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
    // no database needed for this step.
    private final Map<String, CSVRecord> featuresByTrackId = new HashMap<>();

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
                featuresByTrackId.put(record.get("track_id"), record);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load audio feature dataset", e);
        }
    }

    // TODO(you): write a method here — findFeatures(String trackId) — that
    // looks trackId up in featuresByTrackId and returns whatever's there.
    // Map.get(...) already returns null on a miss, which is exactly the
    // "no vibe data yet" signal we'll need when we wire this in.


    public Optional<CSVRecord> getFeaturesByTrackId(String trackId) {
        return Optional.ofNullable(featuresByTrackId.get(trackId));
    }
}
