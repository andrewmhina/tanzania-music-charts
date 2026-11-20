package com.tmc.tanzaniamusiccharts.dto;

import java.time.LocalDateTime;

public record VideoStatisticsSummary(
        Long id,
        Long videoDatabaseId,
        String videoId,
        String title,
        String thumbnailUrl,
        String artistName,
        Long totalViews,
        Long totalLikes,
        Long viewsToday,
        Long likesToday,
        LocalDateTime collectedAt) {
}
