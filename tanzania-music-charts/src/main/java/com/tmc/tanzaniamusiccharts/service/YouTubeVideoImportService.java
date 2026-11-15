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
        JsonNode response = youTubeApiService.getVideoDetails(videoId);

        JsonNode items = response.get("items");

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                "YouTube video was not found: " + videoId
            );
        }

        JsonNode item = items.get(0);
        JsonNode snippet = item.get("snippet");
        JsonNode statisticsNode = item.get("statistics");

        // Extract YouTube channel ID
        String channelId = snippet.get("channelId").asString();

        // Find the artist in PostgreSQL
        Artist artist = artistRepository.findByChannelId(channelId) 
            .orElseThrow(() -> new IllegalArgumentException(
                "Artist not found. Register channel first: " + channelId
            ));

        // Find existing video or create a new one
        Video video = videoRepository.findByVideoId(videoId)
            .orElseGet(Video::new);

        video.setVideoId(videoId);
        video.setTitle(snippet.get("title").asString());
        video.setArtist(artist);

        // Convert YouTube publication date to UTC LocalDateTime
        String publishedAt = snippet.get("publishedAt").asString();

        video.setPublishedAt(
            LocalDateTime.ofInstant(
                Instant.parse(publishedAt),
                ZoneOffset.UTC
            )
        );

        // Get thumbnail URL
        JsonNode thumbnails = snippet.get("thumbnails");
        JsonNode thumbnail = thumbnails.get("high");

        if (thumbnail == null) {
            thumbnail = thumbnails.get("default");
        }

        if (thumbnail != null && thumbnail.get("url") != null) {
            video.setThumbnailUrl(thumbnail.get("url").asString());
        }

        // Save video
        video = videoRepository.save(video);

        // Create a new statistics record
        VideoStatistics videoStatistics = new VideoStatistics();

        videoStatistics.setVideo(video);
        videoStatistics.setViewCount(
            readCount(statisticsNode, "viewCount")
        );
        videoStatistics.setLikeCount(
            readCount(statisticsNode, "likeCount")
        );

        videoStatistics.setCollectedAt(LocalDateTime.now(ZoneOffset.UTC));

        videoStatisticsRepository.save(videoStatistics);

        return video;
    }

    private Long readCount(JsonNode statistics, String field) {
        if (statistics == null || statistics.get(field) == null 
        || statistics.get(field).isNull()) {
            return null;
        }

        return statistics.get(field).asLong();
    }
}
