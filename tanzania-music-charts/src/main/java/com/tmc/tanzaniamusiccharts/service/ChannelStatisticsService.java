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
    public List<ChannelStatisticsHistoryDTO> getChannelStatisticsHistory(
            Long artistId, int page, int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);

        List<ChannelStatistics> currentPage = channelStatisticsRepository
                .findByArtist_IdOrderByCollectedAtDescIdDesc(
                        artistId,
                        PageRequest.of(safePage, safeSize));

        List<ChannelStatistics> nextPage = channelStatisticsRepository
                .findByArtist_IdOrderByCollectedAtDescIdDesc(
                        artistId,
                        PageRequest.of(safePage + 1, safeSize));

        List<ChannelStatisticsHistoryDTO> history = new ArrayList<>();

        for (int i = 0; i < currentPage.size(); i++) {

            ChannelStatistics current = currentPage.get(i);
            ChannelStatistics older = null;

            if (i + 1 < currentPage.size()) {
                older = currentPage.get(i + 1);
            } else if (!nextPage.isEmpty()) {
                older = nextPage.get(0);
            }

            boolean subscribersChanged = older != null
                && !Objects.equals(
                        current.getSubscriberCount(),
                        older.getSubscriberCount()
                );

            boolean viewsChanged = older != null
                && !Objects.equals(
                        current.getViewCount(),
                        older.getViewCount()
                );

            boolean videosChanged = older != null
                && !Objects.equals(
                        current.getVideoCount(),
                        older.getVideoCount()
                );

            history.add(new ChannelStatisticsHistoryDTO(
                current.getId(),
                current.getSubscriberCount(),
                current.getViewCount(),
                current.getVideoCount(),
                current.getCollectedAt(),
                subscribersChanged,
                viewsChanged,
                videosChanged
            ));
        }
        return history;
    }

    // Count historical statistics records for one artist channel.
    @Transactional(readOnly = true)
    public long countChannelStatisticsHistory(Long artistId) {
        return channelStatisticsRepository.countByArtist_Id(artistId);
    }

    // Count all historical channel statistics records.
    @Transactional(readOnly = true)
    public long countAllChannelStatistics() {
        return channelStatisticsRepository.count();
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
