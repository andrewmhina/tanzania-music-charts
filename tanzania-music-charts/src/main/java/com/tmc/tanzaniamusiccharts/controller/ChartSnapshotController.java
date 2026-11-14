package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ChartSnapshot;
import com.tmc.tanzaniamusiccharts.service.ChartSnapshotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chart-snapshots")
public class ChartSnapshotController {
    private final ChartSnapshotService chartSnapshotService;

    public ChartSnapshotController(ChartSnapshotService chartSnapshotService) {
        this.chartSnapshotService = chartSnapshotService;
    }

    @GetMapping
    public List<ChartSnapshot> getAllChartSnapshots() {
        return chartSnapshotService.getAllChartSnapshots();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChartSnapshot> getChartSnapshotById(
            @PathVariable Long id) {

        return chartSnapshotService.getChartSnapshotById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ChartSnapshot createChartSnapshot(
            @RequestBody ChartSnapshot chartSnapshot) {

        return chartSnapshotService.saveChartSnapshot(chartSnapshot);
    }

    @DeleteMapping("/{id}")
    public void deleteChartSnapshot(@PathVariable Long id) {
        chartSnapshotService.deleteChartSnapshot(id);
    }
}
