package com.projects.audiovectorexplorer.repository;

import com.projects.audiovectorexplorer.model.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SongRepository extends JpaRepository<SongEntity, String> {

    Optional<SongEntity> findByNameIgnoreCase(String name);
}