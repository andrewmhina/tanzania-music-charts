package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.repository.VideoStatisticsRepository;
import com.tmc.tanzaniamusiccharts.dto.VideoStatisticsSummary;
import com.tmc.tanzaniamusiccharts.dto.VideoStatisticsHistoryDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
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
    public List<VideoStatisticsHistoryDTO> getVideoStatisticsHistory(
            Long videoId, int page, int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);

        List<VideoStatistics> currentPage = 
                videoStatisticsRepository
                    .findByVideo_IdOrderByCollectedAtDescIdDesc(
                        videoId,
                        PageRequest.of(safePage, safeSize)
                    );
        List<VideoStatistics> nextPage = 
                videoStatisticsRepository 
                    .findByVideo_IdOrderByCollectedAtDescIdDesc(
                        videoId,
                        PageRequest.of(safePage + 1, safeSize)
                    );
        List<VideoStatisticsHistoryDTO> history = new ArrayList<>();
        for (int i = 0; i < currentPage.size(); i++) {
            VideoStatistics current = currentPage.get(i);
            VideoStatistics older = null;
            if (i + 1 < currentPage.size()) {
                older = currentPage.get(i + 1);
            } else if (!nextPage.isEmpty()) {
                older = nextPage.get(0);
            }
            boolean viewsChanged = older != null
                && !Objects.equals(
                    current.getViewCount(),
                    older.getViewCount()
                );
            boolean likesChanged = older != null 
                && !Objects.equals(
                    current.getLikeCount(),
                    older.getLikeCount()
                );
            history.add(new VideoStatisticsHistoryDTO(
                current.getId(),
                current.getViewCount(),
                current.getLikeCount(),
                current.getCollectedAt(),
                viewsChanged,
                likesChanged
            ));
        }
        return history;
    }

    // Count historical statistics records for one video.
    @Transactional(readOnly = true)
    public long countVideoStatisticsHistory(Long videoId) {
        return videoStatisticsRepository.countByVideo_Id(videoId);
    }

    // Count all historical video statistics records.
    @Transactional(readOnly = true)
    public long countAllVideoStatistics() {
        return videoStatisticsRepository.count();
    }

    // Get the latest video statistics with daily metrics.
    @Transactional(readOnly = true)
    public List<VideoStatisticsSummary> getLatestVideoStatisticsWithDailyMetrics() {

        List<VideoStatistics> latestRecords = videoStatisticsRepository.findLatestStatisticsForEachVideo();

        List<VideoStatisticsSummary> summaries = new ArrayList<>();

        for (VideoStatistics latest : latestRecords) {

            Video video = latest.getVideo();

            // Calculate the target time: 24 hours before the latest snapshot.
            LocalDateTime comparisonTime = latest.getCollectedAt().minusHours(24);

            // Find the closest snapshot at or before the target time.
            Optional<VideoStatistics> before = videoStatisticsRepository
                    .findTopByVideo_IdAndCollectedAtLessThanEqualOrderByCollectedAtDescIdDesc(
                            video.getId(),
                            comparisonTime);

            // Find the closest snapshot at or after the target time.
            Optional<VideoStatistics> after = videoStatisticsRepository
                    .findTopByVideo_IdAndCollectedAtGreaterThanEqualOrderByCollectedAtAscIdAsc(
                            video.getId(),
                            comparisonTime);

            VideoStatistics older = null;

            // Compare the available snapshots and choose the closest one.
            if (before.isPresent() && after.isPresent()) {

                VideoStatistics beforeRecord = before.get();
                VideoStatistics afterRecord = after.get();

                Duration beforeDifference = Duration.between(
                        beforeRecord.getCollectedAt(),
                        comparisonTime);

                Duration afterDifference = Duration.between(
                        comparisonTime,
                        afterRecord.getCollectedAt());

                older = beforeDifference.compareTo(afterDifference) <= 0
                        ? beforeRecord
                        : afterRecord;

            } else if (before.isPresent()) {
                older = before.get();

            } else if (after.isPresent()) {
                older = after.get();
            }

            Long viewsToday = null;
            Long likesToday = null;

            // Accept the comparison only when it is within 30 minutes.
            if (older != null) {

                Duration difference = Duration.between(
                        comparisonTime,
                        older.getCollectedAt()).abs();

                if (difference.compareTo(Duration.ofMinutes(30)) <= 0) {

                    // Calculate views independently.
                    if (latest.getViewCount() != null
                            && older.getViewCount() != null) {

                        viewsToday = latest.getViewCount()
                                - older.getViewCount();
                    }

                    // Calculate likes independently.
                    if (latest.getLikeCount() != null
                            && older.getLikeCount() != null) {

                        likesToday = latest.getLikeCount()
                                - older.getLikeCount();
                    }
                }
            }

            String artistName = video.getArtist() != null
                    ? video.getArtist().getChannelName()
                    : "Unknown";

            summaries.add(new VideoStatisticsSummary(
                    latest.getId(),
                    video.getId(),
                    video.getVideoId(),
                    video.getTitle(),
                    video.getThumbnailUrl(),
                    artistName,
                    latest.getViewCount(),
                    latest.getLikeCount(),
                    viewsToday,
                    likesToday,
                    latest.getCollectedAt()));
        }

        return summaries;
    }
}
