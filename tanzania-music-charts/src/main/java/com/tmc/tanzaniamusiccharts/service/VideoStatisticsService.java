package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VideoStatisticsService {
    private final VideoStatisticsRepository videoStatisticsRepository;

    public VideoStatisticsService(
            VideoStatisticsRepository videoStatisticsRepository) {
        this.videoStatisticsRepository = videoStatisticsRepository;
    }

    // Get all video statistics
    public List<VideoStatistics> getAllVideoStatistics() {
        return videoStatisticsRepository.findAll();
    }

    // Get video statistics by ID
    public Optional<VideoStatistics> getVideoStatisticsById(Long id) {
        return videoStatisticsRepository.findById(id);
    }

    // Save video statistics
    public VideoStatistics saveVideoStatistics(VideoStatistics videoStatistics) {
        return videoStatisticsRepository.save(videoStatistics);
    }

    // Delete video statistics by ID
    public void deleteVideoStatistics(Long id) {
        videoStatisticsRepository.deleteById(id);
    }
}
