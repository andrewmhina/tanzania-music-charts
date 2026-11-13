package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.ChartSnapshot;
import com.tmc.tanzaniamusiccharts.repository.ChartSnapshotRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ChartSnapshotService {
    private final ChartSnapshotRepository chartSnapshotRepository;

    public ChartSnapshotService(
            ChartSnapshotRepository chartSnapshotRepository) {
        this.chartSnapshotRepository = chartSnapshotRepository;
    }

    // Get all chart snapshots
    public List<ChartSnapshot> getAllChartSnapshots() {
        return chartSnapshotRepository.findAll();
    }

    // Get chart snapshot by ID
    public Optional<ChartSnapshot> getChartSnapshotById(Long id) {
        return chartSnapshotRepository.findById(id);
    }

    // Save a chart snapshot
    public ChartSnapshot saveChartSnapshot(ChartSnapshot chartSnapshot) {
        return chartSnapshotRepository.save(chartSnapshot);
    }

    // Delete chart snapshot by ID
    public void deleteChartSnapshot(Long id) {
        chartSnapshotRepository.deleteById(id);
    }
}
