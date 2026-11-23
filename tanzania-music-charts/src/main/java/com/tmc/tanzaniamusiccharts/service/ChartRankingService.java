package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.repository.ChartEntryRepository;
import com.tmc.tanzaniamusiccharts.repository.ChartSnapshotRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import com.tmc.tanzaniamusiccharts.repository.CategoryRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoCategoryRepository;
import org.springframework.stereotype.Service;

@Service
public class ChartRankingService {
    private final ChartEntryRepository chartEntryRepository;
    private final ChartSnapshotRepository chartSnapshotRepository;
    private final VideoStatisticsRepository videoStatisticsRepository;
    private final ChannelStatisticsRepository channelStatisticsRepository;
    private final CategoryRepository categoryRepository;
    private final VideoCategoryRepository videoCategoryRepository;

    public ChartRankingService(
            ChartEntryRepository chartEntryRepository,
            ChartSnapshotRepository chartSnapshotRepository,
            VideoStatisticsRepository videoStatisticsRepository,
            ChannelStatisticsRepository channelStatisticsRepository,
            CategoryRepository categoryRepository,
            VideoCategoryRepository videoCategoryRepository) {

        this.chartEntryRepository = chartEntryRepository;
        this.chartSnapshotRepository = chartSnapshotRepository;
        this.videoStatisticsRepository = videoStatisticsRepository;
        this.channelStatisticsRepository = channelStatisticsRepository;
        this.categoryRepository = categoryRepository;
        this.videoCategoryRepository = videoCategoryRepository;
    }
}
