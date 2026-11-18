package com.tmc.tanzaniamusiccharts.service;

import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;

@Service
public class YouTubeApiService {
    private final RestClient restClient;
    private final String apiKey;

    public YouTubeApiService(
            @Value("${youtube.api.key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl("https://www.googleapis.com/youtube/v3")
                .build();

        this.apiKey = apiKey;
    }

    public JsonNode searchMusicVideos(String query, int maxResults) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty.");
        }

        if (maxResults < 1 || maxResults > 50) {
            throw new IllegalArgumentException(
                    "Maximum results must be between 1 and 50.");
        }

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("part", "snippet")
                        .queryParam("q", query)
                        .queryParam("type", "video")
                        .queryParam("videoCategoryId", "10")
                        .queryParam("regionCode", "TZ")
                        .queryParam("maxResults", maxResults)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getVideoDetails(String videoId) {
        if (videoId == null || videoId.isBlank()) {
            throw new IllegalArgumentException("Video ID cannot be empty.");
        }

        return restClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/videos")
                .queryParam("part", "snippet,statistics,contentDetails")
                .queryParam("id", videoId)
                .queryParam("key", apiKey)
                .build())
            .retrieve()
            .body(JsonNode.class);
    }

    public JsonNode getVideosDetails(List<String> videoIds) {
        if (videoIds == null || videoIds.isEmpty()) {
            throw new IllegalArgumentException(
                "Video IDs cannot be empty."
            );
        }

        if (videoIds.size() > 50) {
            throw new IllegalArgumentException(
                "A maximum of 50 video IDs is allowed per request."
            );
        }

        String ids = String.join(",", videoIds);

        return restClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/videos")
                .queryParam("part", "snippet,statistics,contentDetails")
                .queryParam("id", ids)
                .queryParam("key", apiKey)
                .build())
            .retrieve()
            .body(JsonNode.class);
    }

    public JsonNode getChannelDetails(String channelId) {
        if (channelId == null || channelId.isBlank()) {
            throw new IllegalArgumentException(
                "Channel ID cannot be empty."
            );
        }

        return restClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/channels")
                .queryParam("part", "snippet,statistics")
                .queryParam("id", channelId)
                .queryParam("key", apiKey)
                .build())
            .retrieve() 
            .body(JsonNode.class);
    }
}
