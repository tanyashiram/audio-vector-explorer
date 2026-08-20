package com.projects.audiovectorexplorer.search;

import com.projects.audiovectorexplorer.model.SongEntity;
import com.projects.audiovectorexplorer.repository.SongRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

public class SongEntityPersistenceTest {
    @Autowired
    private SongRepository songRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void featuresRoundTripTest() {

        SongEntity songEntity = new SongEntity("1", "Song A", "Artist A", "Genre A", new double[]{1, 0});
        songRepository.save(songEntity);
        songRepository.save(songEntity);
        entityManager.flush();
        entityManager.clear();

        SongEntity reloaded = songRepository.findById("1").orElseThrow();
        assertArrayEquals(songEntity.getFeatures(), songRepository.findById("1").get().getFeatures());
    }
}
