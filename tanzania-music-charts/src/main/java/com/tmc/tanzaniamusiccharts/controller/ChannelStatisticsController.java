package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import com.tmc.tanzaniamusiccharts.service.ChannelStatisticsService;
import com.tmc.tanzaniamusiccharts.dto.ChannelStatisticsHistoryDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/channel-statistics")
public class ChannelStatisticsController {

    private final ChannelStatisticsService channelStatisticsService;

    public ChannelStatisticsController(
            ChannelStatisticsService channelStatisticsService) {
        this.channelStatisticsService = channelStatisticsService;
    }

    // Get all historical channel statistics.
    @GetMapping
    public List<ChannelStatistics> getAllChannelStatistics() {
        return channelStatisticsService.getAllChannelStatistics();
    }

    // Get a channel statistics record by ID.
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ChannelStatistics> getChannelStatisticsById(
            @PathVariable Long id) {

        return channelStatisticsService.getChannelStatisticsById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get the latest statistics snapshot for every artist channel.
    @GetMapping("/latest")
    public List<ChannelStatistics> getLatestChannelStatistics() {
        return channelStatisticsService.getLatestChannelStatistics();
    }

    // Count all historical channel statistics records.
    @GetMapping("/count")
    public long countAllChannelStatistics() {
        return channelStatisticsService.countAllChannelStatistics();
    }

    // Get paginated historical statistics for one artist.
    @GetMapping("/history/{artistId}")
    public List<ChannelStatisticsHistoryDTO> getChannelStatisticsHistory(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return channelStatisticsService.getChannelStatisticsHistory(
                artistId, page, size);
    }

    // Count all historical records for one artist.
    @GetMapping("/history/{artistId}/count")
    public long countChannelStatisticsHistory(
            @PathVariable Long artistId) {

        return channelStatisticsService
                .countChannelStatisticsHistory(artistId);
    }

    // Create a channel statistics record.
    @PostMapping
    public ChannelStatistics createChannelStatistics(
            @RequestBody ChannelStatistics statistics) {

        return channelStatisticsService.saveChannelStatistics(statistics);
    }

    // Collect current statistics from YouTube.
    @PostMapping("/collect")
    public ResponseEntity<String> collectChannelStatistics() {

        channelStatisticsService.collectAllChannelStatistics();

        return ResponseEntity.ok(
                "Channel statistics collection completed.");
    }

    // Delete a channel statistics record.
    @DeleteMapping("/{id:\\d+}")
    public void deleteChannelStatistics(@PathVariable Long id) {
        channelStatisticsService.deleteChannelStatistics(id);
    }
}
