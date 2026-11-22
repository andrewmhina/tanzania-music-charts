package com.tmc.tanzaniamusiccharts.repository;

import com.tmc.tanzaniamusiccharts.entity.VideoStatistics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VideoStatisticsRepository
        extends JpaRepository<VideoStatistics, Long> {

    // Get the latest statistics record for each video.
    @Query("""
            SELECT statistics
            FROM VideoStatistics statistics
            WHERE statistics.id = (
                SELECT MAX(candidate.id)
                FROM VideoStatistics candidate
                WHERE candidate.video = statistics.video
                AND candidate.collectedAt = (
                    SELECT MAX(latest.collectedAt)
                    FROM VideoStatistics latest
                    WHERE latest.video = statistics.video
                )
            )
            """)
    List<VideoStatistics> findLatestStatisticsForEachVideo();

    // Get historical records for one video, newest first.
    List<VideoStatistics> findByVideo_IdOrderByCollectedAtDescIdDesc(
            Long videoId,
            Pageable pageable);

    // Count all historical records for one video.
    long countByVideo_Id(Long videoId);

    // Get the latest snapshot for one video.
    Optional<VideoStatistics> findTopByVideo_IdOrderByCollectedAtDescIdDesc(Long videoId);

    // Get the snapshot at or before a specified time.
    Optional<VideoStatistics> findTopByVideo_IdAndCollectedAtLessThanEqualOrderByCollectedAtDescIdDesc(
            Long videoId,
            LocalDateTime collectedAt);

    // Get the closest snapshot at or after a specified time.
    Optional<VideoStatistics> findTopByVideo_IdAndCollectedAtGreaterThanEqualOrderByCollectedAtAscIdAsc(
            Long videoId,
            LocalDateTime collectedAt);
}
