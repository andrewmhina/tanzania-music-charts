package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.VideoCategory;
import com.tmc.tanzaniamusiccharts.entity.VideoCategoryId;
import com.tmc.tanzaniamusiccharts.repository.VideoCategoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VideoCategoryService {
    private final VideoCategoryRepository videoCategoryRepository;

    public VideoCategoryService(VideoCategoryRepository videoCategoryRepository) {
        this.videoCategoryRepository = videoCategoryRepository;
    }

    // Get all video-category relationships
    public List<VideoCategory> getAllVideoCategories() {
        return videoCategoryRepository.findAll();
    }

    // Get video-category relationship by composite ID
    public Optional<VideoCategory> getVideoCategoryById(VideoCategoryId id) {
        return videoCategoryRepository.findById(id);
    }

    // Add or update a video-category relationship
    public VideoCategory saveVideoCategory(VideoCategory videoCategory) {
        return videoCategoryRepository.save(videoCategory);
    }

    // Delete video-category relationship by composite ID
    public void deleteVideoCategory(VideoCategoryId id) {
        videoCategoryRepository.deleteById(id);
    }
}
