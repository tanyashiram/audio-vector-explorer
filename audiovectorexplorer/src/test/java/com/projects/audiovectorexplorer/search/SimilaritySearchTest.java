package com.projects.audiovectorexplorer.search;

import com.projects.audiovectorexplorer.model.SongEntity;
import com.projects.audiovectorexplorer.repository.SongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SimilaritySearchTest {

    @InjectMocks
    private SimilaritySearchService similaritySearchService;

    @Mock
    private SongRepository songRepository;

    @BeforeEach
    void setUp() {

    }

    @Test
    void findSimilarOrderingTest() {

        when(songRepository.findAll()).thenReturn(List.of(
                new SongEntity("1", "Song A", "Artist A", "Genre A", new double[]{1, 0}),
                new SongEntity("2", "Song B", "Artist B", "Genre B", new double[]{0, 1}),
                new SongEntity("3", "Song C", "Artist C", "Genre C", new double[]{1, 1})
        ));

        List<ScoredSong> scoredSongList = similaritySearchService.findSimilar(new double[]{1, 0}, 5, new HashSet<>(Set.of()));
        List<String> actualOrder = scoredSongList.stream().map(r -> r.song().getId()).toList();
        assertEquals(List.of("1", "3", "2"), actualOrder);
    }



    @Test
    void findSimilarExclusionTest() {

        when(songRepository.findAll()).thenReturn(List.of(
                new SongEntity("1", "Song A", "Artist A", "Genre A", new double[]{1, 0}),
                new SongEntity("2", "Song B", "Artist B", "Genre B", new double[]{0, 1}),
                new SongEntity("3", "Song C", "Artist C", "Genre C", new double[]{1, 1})
        ));

        List<ScoredSong> scoredSongList = similaritySearchService.findSimilar(new double[]{1, 0}, 5, new HashSet<>(Set.of("1")));
        boolean excludedSongStillPresent = scoredSongList.stream()
                .anyMatch(scoredSong -> scoredSong.song().getId().equals("1"));
        assertFalse(excludedSongStillPresent, "Excluded song should not appear in results");

    }

    @Test
    void computeCentroidTest() {
        List<double[]> vectors = new ArrayList<>();
        vectors.add(new double[]{0, 1});
        vectors.add(new double[]{1, 0});
        assertArrayEquals(new double[]{0.5, 0.5}, similaritySearchService.computeCentroid(vectors));
    }

    @Test
    void cosineSimilaritySelfTest() {

        double[] a = new double[]{1, 2, 3};

        assertEquals(1.0, similaritySearchService.cosineSimilarity(a, a));

    }

    @Test
    void cosineSimilarityOrthogonalTest() {

        double[] c = new double[]{0, 1};
        double[] d = new double[]{1, 0};

        assertEquals(0, similaritySearchService.cosineSimilarity(c, d));
    }

    @Test
    void cosineSimilaritySelfOppositeTest() {

        double[] a = new double[]{1, 2, 3};
        double[] b = new double[]{-1, -2, -3};

        assertEquals(-1.0, similaritySearchService.cosineSimilarity(a, b));
    }




}