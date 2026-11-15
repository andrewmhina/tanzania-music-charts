package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Artist;
import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.repository.ArtistRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class YouTubeVideoDiscoveryService {
    private final YouTubeApiService youTubeApiService;
    private final ArtistRepository artistRepository;
    private final VideoRepository videoRepository;
    private final YouTubeVideoImportService importService;

    public YouTubeVideoDiscoveryService(
            YouTubeApiService youTubeApiService,
            ArtistRepository artistRepository,
            VideoRepository videoRepository,
            YouTubeVideoImportService importService) {

        this.youTubeApiService = youTubeApiService;
        this.artistRepository = artistRepository;
        this.videoRepository = videoRepository;
        this.importService = importService;
    }

    public List<Video> discoverAndImport(String query, int maxResults) {

        // Search YouTube for music videos
        JsonNode response = youTubeApiService.searchMusicVideos(query, maxResults);

        JsonNode items = response.get("items");

        List<Video> importedVideos = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return importedVideos;
        }

        for (JsonNode item : items) {

            JsonNode idNode = item.get("id");
            JsonNode snippet = item.get("snippet");

            if (idNode == null || snippet == null) {
                continue;
            }

            JsonNode videoIdNode = idNode.get("videoId");
            JsonNode channelIdNode = snippet.get("channelId");
            JsonNode channelNameNode = snippet.get("channelTitle");

            if (videoIdNode == null
                    || channelIdNode == null
                    || channelNameNode == null) {
                continue;
            }

            String videoId = videoIdNode.asString();
            String channelId = channelIdNode.asString();
            String channelName = channelNameNode.asString();

            // Skip videos already stored in PostgreSQL
            if (videoRepository.findByVideoId(videoId).isPresent()) {
                continue;
            }

            // Register the artist if the channel is not registered
            artistRepository.findByChannelId(channelId)
                    .orElseGet(() -> {
                        Artist artist = new Artist();
                        artist.setChannelId(channelId);
                        artist.setChannelName(channelName);

                        return artistRepository.save(artist);
                    });

            // Import video metadata and initial statistics
            Video video = importService.importVideo(videoId);

            importedVideos.add(video);
        }

        return importedVideos;
    }
}
