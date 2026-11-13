package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.ChartEntry;
import com.tmc.tanzaniamusiccharts.repository.ChartEntryRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ChartEntryService {
    private final ChartEntryRepository chartEntryRepository;

    public ChartEntryService(ChartEntryRepository chartEntryRepository) {
        this.chartEntryRepository = chartEntryRepository;
    }

    // Get all chart entries
    public List<ChartEntry> getAllChartEntries() {
        return chartEntryRepository.findAll();
    }

    // Get chart entry by ID
    public Optional<ChartEntry> getChartEntryById(Long id) {
        return chartEntryRepository.findById(id);
    }

    // Save a chart entry
    public ChartEntry saveChartEntry(ChartEntry chartEntry) {
        return chartEntryRepository.save(chartEntry);
    }

    // Delete chart entry by ID
    public void deleteChartEntry(Long id) {
        chartEntryRepository.deleteById(id);
    }
}
