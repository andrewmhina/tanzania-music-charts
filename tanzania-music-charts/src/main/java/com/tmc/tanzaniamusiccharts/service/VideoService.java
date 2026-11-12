package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VideoService {
    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    // Get all videos
    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    // Get video by database ID
    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id);
    }

    // Get video by YouTube video ID
    public Optional<Video> getVideoByVideoId(String videoId) {
        return videoRepository.findByVideoId(videoId);
    }

    // Add a new video
    public Video saveVideo(Video video) {
        return videoRepository.save(video);
    }

    // Delete video by database ID
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }
}
