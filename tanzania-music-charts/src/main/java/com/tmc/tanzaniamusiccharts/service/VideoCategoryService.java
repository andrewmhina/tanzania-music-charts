package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.entity.Category;
import com.tmc.tanzaniamusiccharts.entity.VideoCategory;
import com.tmc.tanzaniamusiccharts.entity.VideoCategoryId;
import com.tmc.tanzaniamusiccharts.repository.VideoCategoryRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import com.tmc.tanzaniamusiccharts.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VideoCategoryService {
    private final VideoCategoryRepository videoCategoryRepository;
    private final VideoRepository videoRepository;
    private final CategoryRepository categoryRepository;

    public VideoCategoryService(
            VideoCategoryRepository videoCategoryRepository,
            VideoRepository videoRepository,
            CategoryRepository categoryRepository) {

        this.videoCategoryRepository = videoCategoryRepository;
        this.videoRepository = videoRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all video-category relationships
    public List<VideoCategory> getAllVideoCategories() {
        return videoCategoryRepository.findAll();
    }

    // Get video-category relationship by composite ID
    public Optional<VideoCategory> getVideoCategoryById(VideoCategoryId id) {
        return videoCategoryRepository.findById(id);
    }

    // Add a video-category relationship
    public VideoCategory saveVideoCategory(VideoCategory videoCategory) {

        if (videoCategory.getVideo() == null
                || videoCategory.getVideo().getId() == null) {
            throw new IllegalArgumentException(
                    "A valid video database ID must be provided.");
        }

        if (videoCategory.getCategory() == null
                || videoCategory.getCategory().getId() == null) {
            throw new IllegalArgumentException(
                    "A valid category database ID must be provided.");
        }

        Long videoId = videoCategory.getVideo().getId();
        Long categoryId = videoCategory.getCategory().getId();

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Video not found with ID: " + videoId));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found with ID: " + categoryId));

        VideoCategoryId id = new VideoCategoryId(videoId, categoryId);

        // Prevent duplicate assignments
        Optional<VideoCategory> existing = videoCategoryRepository.findById(id);

        if (existing.isPresent()) {
            return existing.get();
        }

        VideoCategory newAssignment = new VideoCategory(video, category);

        return videoCategoryRepository.save(newAssignment);
    }

    // Delete video-category relationship by composite ID
    public void deleteVideoCategory(VideoCategoryId id) {
        videoCategoryRepository.deleteById(id);
    }
}
