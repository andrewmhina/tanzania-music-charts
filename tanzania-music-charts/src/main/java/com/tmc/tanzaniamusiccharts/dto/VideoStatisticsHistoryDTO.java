package com.tmc.tanzaniamusiccharts.dto;

import java.time.LocalDateTime;

public record VideoStatisticsHistoryDTO (
    Long id,
    Long viewCount,
    Long likeCount,
    LocalDateTime collectedAt,
    boolean viewsChanged,
    boolean likesChanged
) {
}
