package com.tmc.tanzaniamusiccharts.dto;

import java.time.LocalDateTime;

public record ChannelStatisticsHistoryDTO (
    Long id,
    Long subscriberCount,
    Long viewCount,
    Long videoCount,
    LocalDateTime collectedAt,
    boolean subscribersChanged,
    boolean viewsChanged,
    boolean videosChanged
) {
}
