package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.service.YouTubeVideoImportService;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequestMapping("/api/youtube/import")
public class YouTubeVideoImportController {
    private final YouTubeVideoImportService importService;

    public YouTubeVideoImportController(
        YouTubeVideoImportService importService
    ) {
        this.importService = importService;
    }

    @PostMapping("/{videoId}")
    public Video importVideo(@PathVariable String videoId) {
        return importService.importVideo(videoId);
    }
}
