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

    @Transactional
    public ChartSnapshot generateAllTimeVideoChart(String categoryName) {

        // Step 1: Find the selected category.
        Category category = null;

        if (categoryName != null
                && !categoryName.equalsIgnoreCase("All")) {

            category = categoryRepository.findByName(categoryName)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Category not found: " + categoryName));
        }

        // Step 2: Get the latest statistics for every video.
        List<VideoStatistics> statistics =
                videoStatisticsRepository.findLatestStatisticsForEachVideo();

        // Step 3: Filter videos if a specific category was selected.
        if (category != null) {

            Set<Long> categoryVideoIds =
                    videoCategoryRepository
                            .findByCategory_Id(category.getId())
                            .stream()
                            .map(videoCategory -> videoCategory.getVideo().getId())
                            .collect(Collectors.toSet());

            statistics = statistics.stream()
                    .filter(stat -> categoryVideoIds.contains(
                            stat.getVideo().getId()))
                    .collect(Collectors.toList());
        }

        // Step 4: Sort by cumulative views, highest first.
        List<VideoStatistics> rankedVideos = statistics.stream()
                .filter(stat -> stat.getViewCount() != null)
                .sorted(Comparator.comparing(
                        VideoStatistics::getViewCount,
                        Comparator.reverseOrder()))
                .limit(200)
                .collect(Collectors.toList());

        // Step 5: Create and save the chart snapshot.
        ChartSnapshot snapshot = new ChartSnapshot();
        snapshot.setChartType("ALL_TIME");
        snapshot.setCategory(category);
        snapshot.setPeriod(null);
        snapshot.setSnapshotAt(LocalDateTime.now(ZoneOffset.UTC));

        chartSnapshotRepository.save(snapshot);

        // Step 6: Save each video with its ranking position.
        List<ChartEntry> entries = new java.util.ArrayList<>();

        for (int i = 0; i < rankedVideos.size(); i++) {

            ChartEntry entry = new ChartEntry();

            entry.setChartSnapshot(snapshot);
            entry.setVideo(rankedVideos.get(i).getVideo());
            entry.setRank(i + 1);

            entries.add(entry);
        }

        chartEntryRepository.saveAll(entries);

        return snapshot;
    }
}
