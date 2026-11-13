package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.service.VideoStatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/video-statistics")
public class VideoStatisticsController {
    private final VideoStatisticsService videoStatisticsService;

    public VideoStatisticsController(VideoStatisticsService videoStatisticsService) {
        this.videoStatisticsService = videoStatisticsService;
    }

    // Get all video statistics
    @GetMapping
    public List<VideoStatistics> getAllVideoStatistics() {
        return videoStatisticsService.getAllVideoStatistics();
    }

    // Get statistics by database ID
    @GetMapping("/{id}")
    public ResponseEntity<VideoStatistics> getVideoStatisticsById(
            @PathVariable Long id) {

        return videoStatisticsService.getVideoStatisticsById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Add video statistics
    @PostMapping
    public VideoStatistics createVideoStatistics(
            @RequestBody VideoStatistics statistics) {

        return videoStatisticsService.saveVideoStatistics(statistics);
    }

    // Delete video statistics
    @DeleteMapping("/{id}")
    public void deleteVideoStatistics(@PathVariable Long id) {
        videoStatisticsService.deleteVideoStatistics(id);
    }
}
