package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ChartSnapshot;
import com.tmc.tanzaniamusiccharts.service.ChartRankingService;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequestMapping("/api/charts")
public class ChartController {
    private final ChartRankingService chartRankingService;
    public ChartController(ChartRankingService chartRankingService) {
        this.chartRankingService = chartRankingService;
    }

    // Generate an all-time video chart
    @PostMapping("/all-time")
    public ChartSnapshot generateAllTimeVideoChart(
        @RequestParam(defaultValue = "All") String category
    ) {
        return chartRankingService.generateAllTimeVideoChart(category);
    }
}
