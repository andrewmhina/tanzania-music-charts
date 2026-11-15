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
}
