package com.tmc.tanzaniamusiccharts.repository;

import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ChannelStatisticsRepository
        extends JpaRepository<ChannelStatistics, Long> {

    // Get the latest statistics record for each artist channel.
    @Query("""
            SELECT statistics
            FROM ChannelStatistics statistics
            WHERE statistics.id = (
                SELECT MAX(candidate.id)
                FROM ChannelStatistics candidate
                WHERE candidate.artist = statistics.artist
                AND candidate.collectedAt = (
                    SELECT MAX(latest.collectedAt)
                    FROM ChannelStatistics latest
                    WHERE latest.artist = statistics.artist
                )
            )
            """)
    List<ChannelStatistics> findLatestStatisticsForEachChannel();

    // Get historical records for one channel, newest first.
    List<ChannelStatistics> findByArtist_IdOrderByCollectedAtDescIdDesc(
            Long artistId,
            Pageable pageable);

    // Count all historical records for one channel.
    long countByArtist_Id(Long artistId);
}
