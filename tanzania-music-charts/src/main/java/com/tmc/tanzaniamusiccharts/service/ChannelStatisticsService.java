package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Artist;
import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import com.tmc.tanzaniamusiccharts.repository.ArtistRepository;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ChannelStatisticsService {
    private final ChannelStatisticsRepository channelStatisticsRepository;
    private final ArtistRepository artistRepository;
    private final YouTubeApiService youTubeApiService;

    public ChannelStatisticsService(
            ChannelStatisticsRepository channelStatisticsRepository,
            ArtistRepository artistRepository,
            YouTubeApiService youTubeApiService) {
        this.channelStatisticsRepository = channelStatisticsRepository;
        this.artistRepository = artistRepository;
        this.youTubeApiService = youTubeApiService;
    }

    // Get all channel statistics
    public List<ChannelStatistics> getAllChannelStatistics() {
        return channelStatisticsRepository.findAll();
    }

    // Get channel statistics by ID
    public Optional<ChannelStatistics> getChannelStatisticsById(Long id) {
        return channelStatisticsRepository.findById(id);
    }

    // Save channel statistics
    public ChannelStatistics saveChannelStatistics(
            ChannelStatistics channelStatistics) {
        return channelStatisticsRepository.save(channelStatistics);
    }

    // Delete channel statistics by ID
    public void deleteChannelStatistics(Long id) {
        channelStatisticsRepository.deleteById(id);
    }

    // Collect statistics for all registered artists
    public List<ChannelStatistics> collectAllChannelStatistics() {
        List<Artist> artists = artistRepository.findAll();
        List<ChannelStatistics> collectedStatistics = new ArrayList<>();
        for (Artist artist : artists) {
            JsonNode response = youTubeApiService.getChannelDetails(artist.getChannelId());
            JsonNode items = response.get("items");
            if (items == null || items.isEmpty()) {
                continue;
            }
            JsonNode statistics = items.get(0).get("statistics");
            if (statistics == null) {
                continue;
            }
            ChannelStatistics channelStatistics = new ChannelStatistics();
            channelStatistics.setArtist(artist);
            channelStatistics.setSubscriberCount(
                readCount(statistics, "subscriberCount")
            );
            channelStatistics.setViewCount(
                readCount(statistics, "viewCount")
            );  
            channelStatistics.setVideoCount(
                readCount(statistics, "videoCount")
            );
            channelStatistics.setCollectedAt(
                LocalDateTime.now(ZoneOffset.UTC)
            );
            collectedStatistics.add(
                channelStatisticsRepository.save(channelStatistics)
            );
        }
        return collectedStatistics;
    }

    // Read a numeric value from YouTube statistics
    private Long readCount(JsonNode statistics, String field) {
        JsonNode value = statistics.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return Long.parseLong(value.asString());
    }
}
