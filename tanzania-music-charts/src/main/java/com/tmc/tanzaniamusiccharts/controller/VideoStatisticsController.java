package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.dto.VideoStatisticsSummary;
import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.service.VideoStatisticsService;
import com.tmc.tanzaniamusiccharts.dto.VideoStatisticsHistoryDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/video-statistics")
public class VideoStatisticsController {

    private final VideoStatisticsService videoStatisticsService;

    public VideoStatisticsController(
            VideoStatisticsService videoStatisticsService) {
        this.videoStatisticsService = videoStatisticsService;
    }

    // Get all historical video statistics.
    @GetMapping
    public List<VideoStatistics> getAllVideoStatistics() {
        return videoStatisticsService.getAllVideoStatistics();
    }

    // Get one statistics record by ID.
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<VideoStatistics> getVideoStatisticsById(
            @PathVariable Long id) {

        return videoStatisticsService.getVideoStatisticsById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get the latest statistics snapshot for every video.
    @GetMapping("/latest")
    public List<VideoStatisticsSummary> getLatestVideoStatistics() {
        return videoStatisticsService
                .getLatestVideoStatisticsWithDailyMetrics();
    }

    // Count all historical video statistics records.
    @GetMapping("/count")
    public long countAllVideoStatistics() {
        return videoStatisticsService.countAllVideoStatistics();
    }

    // Get paginated historical statistics for one video.
    @GetMapping("/history/{videoId}")
    public List<VideoStatisticsHistoryDTO> getVideoStatisticsHistory(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return videoStatisticsService.getVideoStatisticsHistory(
                videoId, page, size);
    }

    // Count all historical records for one video.
    @GetMapping("/history/{videoId}/count")
    public long countVideoStatisticsHistory(
            @PathVariable Long videoId) {

        return videoStatisticsService
                .countVideoStatisticsHistory(videoId);
    }

    // Create a video statistics record.
    @PostMapping
    public VideoStatistics createVideoStatistics(
            @RequestBody VideoStatistics statistics) {

        return videoStatisticsService.saveVideoStatistics(statistics);
    }

    // Delete a video statistics record.
    @DeleteMapping("/{id:\\d+}")
    public void deleteVideoStatistics(@PathVariable Long id) {
        videoStatisticsService.deleteVideoStatistics(id);
    }
}
