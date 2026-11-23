package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.repository.ChartEntryRepository;
import com.tmc.tanzaniamusiccharts.repository.ChartSnapshotRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import org.springframework.stereotype.Service;

@Service
public class ChartRankingService {
    private final ChartEntryRepository chartEntryRepository;
    private final ChartSnapshotRepository chartSnapshotRepository;
    private final VideoStatisticsRepository videoStatisticsRepository;
    private final ChannelStatisticsRepository channelStatisticsRepository;

    public ChartRankingService(
            ChartEntryRepository chartEntryRepository,
            ChartSnapshotRepository chartSnapshotRepository,
            VideoStatisticsRepository videoStatisticsRepository,
            ChannelStatisticsRepository channelStatisticsRepository) {

        this.chartEntryRepository = chartEntryRepository;
        this.chartSnapshotRepository = chartSnapshotRepository;
        this.videoStatisticsRepository = videoStatisticsRepository;
        this.channelStatisticsRepository = channelStatisticsRepository;
    }
}
