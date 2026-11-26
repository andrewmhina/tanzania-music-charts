package com.tmc.tanzaniamusiccharts.repository;

import com.tmc.tanzaniamusiccharts.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {
    // Find video by YouTube video ID
    Optional<Video> findByVideoId(String videoId);

    // Search videos by title, YouTube video ID, or artist/channel name
    @Query("""
            SELECT v
            FROM Video v
            JOIN v.artist a
            WHERE
                LOWER(v.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
                OR LOWER(v.videoId) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
                OR LOWER(a.channelName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            """)
    Page<Video> searchVideos(
            @Param("searchTerm") String searchTerm,
            Pageable pageable);
}
