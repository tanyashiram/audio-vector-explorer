package com.projects.audiovectorexplorer.search;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.projects.audiovectorexplorer.repository.SongRepository;
import com.projects.audiovectorexplorer.model.SongEntity;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;


@Service
public class SimilaritySearchService {

    private static final Logger log = LoggerFactory.getLogger(SimilaritySearchService.class);

    private final SongRepository songRepository;

    public SimilaritySearchService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    public List<ScoredSong> findSimilar(double[] featureVector, int topN, Set<String> excludeIds) {

        List<ScoredSong> topSimilar = songRepository.findAll().stream()
                .filter(x -> !excludeIds.contains(x.getId()))
                .map(x -> new ScoredSong(x, cosineSimilarity(featureVector, x.getFeatures())))
                .sorted((a, b) -> Double.compare(b.similarity(), a.similarity()))
                .limit(topN)
                .toList();

        topSimilar.forEach(x -> log.info("Song: {} ({}) — similarity: {}", x.song().getName(), x.song().getId(), x.similarity()));
        return topSimilar;
    }

    public List<ScoredSong> findSimilarToTag(String tagName, int topN) {

        Map<String, List<String>> vibes = new HashMap<>();
        vibes.put("angsty vibez", new ArrayList<>());
        vibes.get("angsty vibez").add("0YJ9FWWHn9EfnN0lHwbzvV");
        vibes.get("angsty vibez").add("2u0CelO5c81XS7z3dGpHbS");

        List<double[]> featureVectors = new ArrayList<>();
        Set<String> idsWithVibeTag = new HashSet<>();

        vibes.get(tagName).forEach(songId -> {
            SongEntity songEntity = songRepository.findById(songId).orElseThrow(() -> new IllegalArgumentException("No song found with id: " + songId));
            featureVectors.add(songEntity.getFeatures());
            idsWithVibeTag.add(songId);
        });

        double[] avgFeatureVector = computeCentroid(featureVectors);
        return findSimilar(avgFeatureVector, topN, idsWithVibeTag);

    }

    public double[] computeCentroid(List<double[]> vectors) {

        if (vectors.isEmpty())
            throw new IllegalArgumentException("Cannot compute centroid of an empty list of vectors.");

        int dimension = vectors.get(0).length;
        double[] centroid = new double[dimension];

        for (double[] vector : vectors) {
            if (vector.length != dimension)
                throw new IllegalArgumentException("All vectors must have the same dimension.");

            for (int i = 0; i < dimension; i++) {
                centroid[i] += vector[i];
            }
        }

        for (int i = 0; i < dimension; i++) {
            centroid[i] /= vectors.size();
        }

        return centroid;
    }

    public List<ScoredSong> findSimilarToSongName(String songName, int topN) {

        SongEntity songEntity = songRepository.findByNameIgnoreCase(songName).orElseThrow(() -> new IllegalArgumentException("No song found with name: " + songName));
        return findSimilar(songEntity.getFeatures(), topN, Set.of(songEntity.getId()));

    }



    public List<ScoredSong> findSimilarToSong(String songId, int topN) {

        SongEntity songEntity = songRepository.findById(songId).orElseThrow(() -> new IllegalArgumentException("No song found with id: " + songId));
        return findSimilar(songEntity.getFeatures(), topN, Set.of(songId));

    }



    public double cosineSimilarity(double[] a, double[] b) {
        // Your turn — the whole method, from scratch. Recall the formula
        // from earlier: (A · B) / (||A|| * ||B||) — dot product divided by
        // the product of the two magnitudes.

        double dotProduct = 0.0;
        double squareSumA = 0.0;
        double squareSumB = 0.0;
        for (int i  = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            squareSumA += a[i] * a[i];
            squareSumB += b[i] * b[i];
        }

        double magnitudeA = Math.sqrt(squareSumA);
        double magnitudeB = Math.sqrt(squareSumB);

        double result = dotProduct / (magnitudeA * magnitudeB);

        if (Double.isNaN(result))
            return 0.0;

        return result;
    }
}
