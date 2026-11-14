package com.tmc.tanzaniamusiccharts.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.tmc.tanzaniamusiccharts.service.YouTubeApiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/youtube")
public class YouTubeApiController {
    private final YouTubeApiService youTubeApiService;

    public YouTubeApiController(YouTubeApiService youTubeApiService) {
        this.youTubeApiService = youTubeApiService;
    }

    @GetMapping("/search")
    public JsonNode searchMusicVideos(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int maxResults) {

        return youTubeApiService.searchMusicVideos(query, maxResults);
    }
}
