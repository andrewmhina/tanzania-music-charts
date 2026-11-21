package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Artist;
import com.tmc.tanzaniamusiccharts.entity.ChannelStatistics;
import com.tmc.tanzaniamusiccharts.repository.ArtistRepository;
import com.tmc.tanzaniamusiccharts.repository.ChannelStatisticsRepository;
import com.tmc.tanzaniamusiccharts.dto.ChannelStatisticsHistoryDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Objects;

@Service
@Transactional
public class ChannelStatisticsService {

    private final ChannelStatisticsRepository channelStatisticsRepository;
    private final ArtistRepository artistRepository;
    private final YouTubeApiService youTubeApiService;

    public ChannelStatisticsService(
            ChannelStatisticsRepository channelStatisticsRepository,
            ArtistRepository artistRepository,
            YouTubeApiService youTubeApiService) {

        this.channelStatisticsRepository = channelStatisticsRepository;
        this.artistRepository = artistRepository;
        this.youTubeApiService = youTubeApiService;
    }

    public List<ChannelStatistics> getAllChannelStatistics() {
        return channelStatisticsRepository.findAll();
    }

    public Optional<ChannelStatistics> getChannelStatisticsById(Long id) {
        return channelStatisticsRepository.findById(id);
    }

    public ChannelStatistics saveChannelStatistics(
            ChannelStatistics statistics) {
        return channelStatisticsRepository.save(statistics);
    }

    public void deleteChannelStatistics(Long id) {
        channelStatisticsRepository.deleteById(id);
    }

    // Get the latest statistics record for every artist channel.
    @Transactional(readOnly = true)
    public List<ChannelStatistics> getLatestChannelStatistics() {
        return channelStatisticsRepository
                .findLatestStatisticsForEachChannel();
    }

    // Get paginated historical statistics for one artist channel.
    @Transactional(readOnly = true)
    public List<ChannelStatistics> getChannelStatisticsHistory(
            Long artistId, int page, int size) {

        return channelStatisticsRepository
                .findByArtist_IdOrderByCollectedAtDescIdDesc(
                        artistId,
                        PageRequest.of(
                                Math.max(page, 0),
                                Math.max(size, 1)));
    }

    // Count historical statistics records for one artist channel.
    @Transactional(readOnly = true)
    public long countChannelStatisticsHistory(Long artistId) {
        return channelStatisticsRepository.countByArtist_Id(artistId);
    }

    // Collect and save current statistics for all registered channels.
    public void collectAllChannelStatistics() {

        List<Artist> artists = artistRepository.findAll();

        for (Artist artist : artists) {
            try {
                JsonNode response = youTubeApiService
                        .getChannelDetails(artist.getChannelId());

                JsonNode items = response.path("items");

                if (!items.isArray() || items.isEmpty()) {
                    continue;
                }

                JsonNode channel = items.get(0);

                JsonNode snippet = channel.path("snippet");
                JsonNode statistics = channel.path("statistics");

                // Update artist information.
                String channelName = snippet.path("title").asText(null);

                String thumbnailUrl = snippet
                        .path("thumbnails")
                        .path("high")
                        .path("url")
                        .asText(null);

                if (thumbnailUrl == null) {
                    thumbnailUrl = snippet
                            .path("thumbnails")
                            .path("default")
                            .path("url")
                            .asText(null);
                }

                if (channelName != null) {
                    artist.setChannelName(channelName);
                }

                if (thumbnailUrl != null) {
                    artist.setThumbnailUrl(thumbnailUrl);
                }

                artistRepository.save(artist);

                // Save channel statistics.
                ChannelStatistics channelStatistics = new ChannelStatistics();

                channelStatistics.setArtist(artist);

                channelStatistics.setSubscriberCount(
                        readCount(statistics.path("subscriberCount")));

                channelStatistics.setViewCount(
                        readCount(statistics.path("viewCount")));

                channelStatistics.setVideoCount(
                        readCount(statistics.path("videoCount")));

                channelStatistics.setCollectedAt(
                        LocalDateTime.now(ZoneOffset.UTC));

                channelStatisticsRepository.save(channelStatistics);

            } catch (Exception exception) {
                System.err.println(
                        "Failed to collect channel statistics for "
                                + artist.getChannelName()
                                + ": " + exception.getMessage());
            }
        }
    }

    private Long readCount(JsonNode value) {

        if (value == null || value.isMissingNode()
                || value.isNull() || value.asText().isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(value.asText());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
