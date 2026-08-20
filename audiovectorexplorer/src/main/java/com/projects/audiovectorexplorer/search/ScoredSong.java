package com.projects.audiovectorexplorer.search;

import com.projects.audiovectorexplorer.model.SongEntity;

public record ScoredSong(SongEntity song, double similarity) {
}
