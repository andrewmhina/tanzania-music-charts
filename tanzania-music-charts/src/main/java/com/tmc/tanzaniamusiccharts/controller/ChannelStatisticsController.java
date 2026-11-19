package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import com.tmc.tanzaniamusiccharts.service.ChannelStatisticsService;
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

    @GetMapping
    public List<ChannelStatistics> getAllChannelStatistics() {
        return channelStatisticsService.getAllChannelStatistics();
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ChannelStatistics> getChannelStatisticsById(
            @PathVariable Long id) {

        return channelStatisticsService.getChannelStatisticsById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ChannelStatistics createChannelStatistics(
            @RequestBody ChannelStatistics statistics) {

        return channelStatisticsService.saveChannelStatistics(statistics);
    }

    @PostMapping("/collect")
    public ResponseEntity<String> collectChannelStatistics() {

        channelStatisticsService.collectAllChannelStatistics();

        return ResponseEntity.ok(
                "Channel statistics collection completed.");
    }

    @DeleteMapping("/{id:\\d+}")
    public void deleteChannelStatistics(@PathVariable Long id) {
        channelStatisticsService.deleteChannelStatistics(id);
    }
}
