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

    // Validate chart entry
    private void validateChartEntry(ChartEntry chartEntry) {
        if (chartEntry == null) {
            throw new IllegalArgumentException(
                "Chart entry cannot be null."
            );
        }

        boolean hasVideo = chartEntry.getVideo() != null;
        boolean hasArtist = chartEntry.getArtist() != null;

        if (hasVideo == hasArtist) {
            throw new IllegalArgumentException(
                "A chart entry contain either a video or an artist, not both."
            );
        }
    }

    // Save a chart entry
    public ChartEntry saveChartEntry(ChartEntry chartEntry) {
        validateChartEntry(chartEntry);
        return chartEntryRepository.save(chartEntry);
    }

    // Delete chart entry by ID
    public void deleteChartEntry(Long id) {
        chartEntryRepository.deleteById(id);
    }
}
