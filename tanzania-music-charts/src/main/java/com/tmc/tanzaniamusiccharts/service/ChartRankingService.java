package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.repository.ChartEntryRepository;
import com.tmc.tanzaniamusiccharts.repository.ChartSnapshotRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import com.tmc.tanzaniamusiccharts.repository.CategoryRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoCategoryRepository;
import com.tmc.tanzaniamusiccharts.entity.ChartEntry;
import com.tmc.tanzaniamusiccharts.entity.ChartSnapshot;
import com.tmc.tanzaniamusiccharts.entity.Category;
import com.tmc.tanzaniamusiccharts.entity.VideoCategory;
import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
