package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.service.YouTubeVideoDiscoveryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/youtube/discovery")
public class YouTubeVideoDiscoveryController {
    private final YouTubeVideoDiscoveryService discoveryService;

    public YouTubeVideoDiscoveryController(
            YouTubeVideoDiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @PostMapping("/search")
    public List<Video> discoverVideos(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int maxResults) {

        return discoveryService.discoverAndImport(query, maxResults);
    }
}
