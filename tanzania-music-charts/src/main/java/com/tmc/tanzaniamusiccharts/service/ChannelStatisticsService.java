package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ChannelStatisticsService {
    private final ChannelStatisticsRepository channelStatisticsRepository;

    public ChannelStatisticsService(
            ChannelStatisticsRepository channelStatisticsRepository) {
        this.channelStatisticsRepository = channelStatisticsRepository;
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
