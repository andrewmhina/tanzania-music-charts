package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.dto.VideoStatisticsSummary;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
@Transactional
public class VideoStatisticsService {

    private final VideoStatisticsRepository videoStatisticsRepository;

    public VideoStatisticsService(
            VideoStatisticsRepository videoStatisticsRepository) {
        this.videoStatisticsRepository = videoStatisticsRepository;
    }

    // Get all historical video statistics.
    @Transactional(readOnly = true)
    public List<VideoStatistics> getAllVideoStatistics() {
        return videoStatisticsRepository.findAll();
    }

    // Get video statistics by record ID.
    @Transactional(readOnly = true)
    public Optional<VideoStatistics> getVideoStatisticsById(Long id) {
        return videoStatisticsRepository.findById(id);
    }

    // Save a video statistics record.
    public VideoStatistics saveVideoStatistics(VideoStatistics statistics) {
        return videoStatisticsRepository.save(statistics);
    }

    // Delete a video statistics record.
    public void deleteVideoStatistics(Long id) {
        videoStatisticsRepository.deleteById(id);
    }

    // Get the latest statistics record for every video.
    @Transactional(readOnly = true)
    public List<VideoStatistics> getLatestVideoStatistics() {
        return videoStatisticsRepository.findLatestStatisticsForEachVideo();
    }

    // Get paginated historical statistics for one video.
    @Transactional(readOnly = true)
    public List<VideoStatistics> getVideoStatisticsHistory(
            Long videoId, int page, int size) {

        return videoStatisticsRepository
                .findByVideo_IdOrderByCollectedAtDescIdDesc(
                        videoId,
                        PageRequest.of(Math.max(page, 0), Math.max(size, 1)));
    }

    // Count historical statistics records for one video.
    @Transactional(readOnly = true)
    public long countVideoStatisticsHistory(Long videoId) {
        return videoStatisticsRepository.countByVideo_Id(videoId);
    }
}
