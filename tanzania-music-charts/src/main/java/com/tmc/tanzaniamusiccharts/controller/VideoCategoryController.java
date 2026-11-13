package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.VideoCategory;
import com.tmc.tanzaniamusiccharts.entity.VideoCategoryId;
import com.tmc.tanzaniamusiccharts.service.VideoCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/video-categories")
public class VideoCategoryController {
    private final VideoCategoryService videoCategoryService;

    public VideoCategoryController(VideoCategoryService videoCategoryService) {
        this.videoCategoryService = videoCategoryService;
    }

    // Get all video-category relationships
    @GetMapping
    public List<VideoCategory> getAllVideoCategories() {
        return videoCategoryService.getAllVideoCategories();
    }

    // Get relationship by video ID and category ID
    @GetMapping("/{videoId}/{categoryId}")
    public ResponseEntity<VideoCategory> getVideoCategoryById(
            @PathVariable Long videoId,
            @PathVariable Long categoryId) {

        VideoCategoryId id = new VideoCategoryId(videoId, categoryId);

        return videoCategoryService.getVideoCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create a video-category relationship
    @PostMapping
    public VideoCategory createVideoCategory(
            @RequestBody VideoCategory videoCategory) {
        return videoCategoryService.saveVideoCategory(videoCategory);
    }

    // Delete a video-category relationship
    @DeleteMapping("/{videoId}/{categoryId}")
    public void deleteVideoCategory(
            @PathVariable Long videoId,
            @PathVariable Long categoryId) {

        VideoCategoryId id = new VideoCategoryId(videoId, categoryId);
        videoCategoryService.deleteVideoCategory(id);
    }
}
