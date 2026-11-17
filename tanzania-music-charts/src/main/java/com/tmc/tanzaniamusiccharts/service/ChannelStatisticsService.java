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
}
