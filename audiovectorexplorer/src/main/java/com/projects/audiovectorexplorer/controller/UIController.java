package com.projects.audiovectorexplorer.controller;

import com.projects.audiovectorexplorer.service.SpotifyAuthService;
import com.projects.audiovectorexplorer.service.SpotifyPlaylistService;
import com.projects.audiovectorexplorer.search.SimilaritySearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class UIController {

    private static final Logger log = LoggerFactory.getLogger(UIController.class);

    private final SpotifyPlaylistService spotifyPlaylistService;

    private final SimilaritySearchService similaritySearchService;

    public UIController(SpotifyPlaylistService spotifyPlaylistService, SimilaritySearchService similaritySearchService) {
        this.spotifyPlaylistService = spotifyPlaylistService;
        this.similaritySearchService = similaritySearchService;
    }

    @GetMapping("/")
    public String getUi() {
        spotifyPlaylistService.logPlaylistTracks();
        //log.info("Result: {}", similaritySearchService.findSimilar("0YJ9FWWHn9EfnN0lHwbzvV", 5));
        log.info("Result: {}", similaritySearchService.findSimilarToTag("angsty vibez", 5));


        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String songName,
                         @RequestParam(required = false) String tag,
                         Model model) {

        if (songName != null && !songName.isBlank()) {
            model.addAttribute("results", similaritySearchService.findSimilarToSongName(songName, 5));
       }
        else if (tag != null && !tag.isBlank()) {
            model.addAttribute("results", similaritySearchService.findSimilarToTag(tag, 5));
        }

        return "index";
    }
}
