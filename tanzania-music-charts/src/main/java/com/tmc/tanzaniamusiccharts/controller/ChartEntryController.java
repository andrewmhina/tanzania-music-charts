package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ChartEntry;
import com.tmc.tanzaniamusiccharts.service.ChartEntryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chart-entries")
public class ChartEntryController {
    private final ChartEntryService chartEntryService;

    public ChartEntryController(ChartEntryService chartEntryService) {
        this.chartEntryService = chartEntryService;
    }

    @GetMapping
    public List<ChartEntry> getAllChartEntries() {
        return chartEntryService.getAllChartEntries();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChartEntry> getChartEntryById(@PathVariable Long id) {
        return chartEntryService.getChartEntryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ChartEntry createChartEntry(@RequestBody ChartEntry chartEntry) {
        return chartEntryService.saveChartEntry(chartEntry);
    }

    @DeleteMapping("/{id}")
    public void deleteChartEntry(@PathVariable Long id) {
        chartEntryService.deleteChartEntry(id);
    }
}
