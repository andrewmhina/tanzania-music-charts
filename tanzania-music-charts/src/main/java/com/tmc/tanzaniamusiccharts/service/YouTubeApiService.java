package com.tmc.tanzaniamusiccharts.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class YouTubeApiService {
    private final RestClient restClient;
    private final String apiKey;

    public YouTubeApiService(
            RestClient.Builder restClientBuilder,
            @Value("${youtube.api.key}") String apiKey) {

        this.restClient = restClientBuilder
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
}
