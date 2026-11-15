package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Artist;
import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.repository.ArtistRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class YouTubeVideoImportService {
    private final YouTubeApiService youTubeApiService;
    private final ArtistRepository artistRepository;
    private final VideoRepository videoRepository;
    private final VideoStatisticsRepository videoStatisticsRepository;

    public YouTubeVideoImportService(
        YouTubeApiService youTubeApiService,
        ArtistRepository artistRepository,
        VideoRepository videoRepository,
        VideoStatisticsRepository videoStatisticsRepository
    ) {
        this.youTubeApiService = youTubeApiService;
        this.artistRepository = artistRepository;
        this.videoRepository = videoRepository;
        this.videoStatisticsRepository = videoStatisticsRepository;
    }

    @Transactional 
    public Video importVideo(String videoId) {
        // Retrieve video details from YouTube
        JsonNode response = youTubeApiService.getVideDetails(videoId);

        JsonNode items = response.get("items");

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                "YouTube video was not found: " + videoId
            );
        }

        JsonNode item = items.get(0);
        JsonNode snippet = item.get("snippet");
        JsonNode statisticsNode = item.get("statistics");
    }
}
