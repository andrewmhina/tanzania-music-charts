package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.service.ChannelStatisticsService;
import tools.jackson.databind.JsonNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class YouTubeStatisticsCollectionService {
    private static final Logger logger = 
        LoggerFactory.getLogger(YouTubeStatisticsCollectionService.class);
    private final ChannelStatisticsService channelStatisticsService;
    private final YouTubeApiService youTubeApiService;
    private final VideoRepository videoRepository;
    private final VideoStatisticsRepository videoStatisticsRepository;

    public YouTubeStatisticsCollectionService(
            YouTubeApiService youTubeApiService,
            VideoRepository videoRepository,
            VideoStatisticsRepository videoStatisticsRepository,
            ChannelStatisticsService channelStatisticsService) {

        this.youTubeApiService = youTubeApiService;
        this.videoRepository = videoRepository;
        this.videoStatisticsRepository = videoStatisticsRepository;
        this.channelStatisticsService = channelStatisticsService;
    }

    // Automatically collect statistics every 30 minutes
    @Scheduled(
        fixedRate = 30 * 60 * 1000,
        initialDelay = 30 * 60 * 1000
    )
    public void collectStatistics() {
        // Collect channel statistics
        try {
            channelStatisticsService.collectAllChannelStatistics();
            logger.info("Channel statistics collection completed.");
        } catch (Exception e) {
            logger.error("Channel statistics collection failed.", e);
        }

        List<Video> videos = videoRepository.findAll();

        if (videos.isEmpty()) {
            return;
        }

        // Map YouTube video IDs to existing database videos
        Map<String, Video> videoMap = new HashMap<>();

        for (Video video : videos) {
            videoMap.put(video.getVideoId(), video);
        }

        List<String> videoIds = new ArrayList<>(videoMap.keySet());

        // Process videos in batches of 50
        for (int i = 0; i < videoIds.size(); i += 50) {

            List<String> batch = videoIds.subList(
                    i,
                    Math.min(i + 50, videoIds.size()));

            JsonNode response =
                    youTubeApiService.getVideosDetails(batch);

            JsonNode items = response.get("items");

            if (items == null || items.isEmpty()) {
                continue;
            }

            List<VideoStatistics> statisticsRecords =
                    new ArrayList<>();

            LocalDateTime collectedAt =
                    LocalDateTime.now(ZoneOffset.UTC);

            for (JsonNode item : items) {

                String videoId = item.get("id").asString();

                Video video = videoMap.get(videoId);

                if (video == null) {
                    continue;
                }

                JsonNode statistics = item.get("statistics");

                VideoStatistics record = new VideoStatistics();

                record.setVideo(video);
                record.setViewCount(
                        readCount(statistics, "viewCount"));
                record.setLikeCount(
                        readCount(statistics, "likeCount"));
                record.setCollectedAt(collectedAt);

                statisticsRecords.add(record);
            }

            // Save new historical statistics records
            videoStatisticsRepository.saveAll(statisticsRecords);
        }
    }

    private Long readCount(JsonNode statistics, String field) {

        if (statistics == null
                || statistics.get(field) == null
                || statistics.get(field).isNull()) {
            return null;
        }

        return statistics.get(field).asLong();
    }
}
