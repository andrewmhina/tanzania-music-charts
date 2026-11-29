package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.Artist;
import com.tmc.tanzaniamusiccharts.entity.Video;
import com.tmc.tanzaniamusiccharts.repository.ArtistRepository;
import com.tmc.tanzaniamusiccharts.repository.VideoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final ArtistRepository artistRepository;

    public VideoService(
            VideoRepository videoRepository,
            ArtistRepository artistRepository) {
        this.videoRepository = videoRepository;
        this.artistRepository = artistRepository;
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

        if (video.getArtist() == null || video.getArtist().getId() == null) {
            throw new IllegalArgumentException(
                    "An existing artist ID must be provided for the video.");
        }

        Artist artist = artistRepository.findById(video.getArtist().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Artist not found with ID: " + video.getArtist().getId()));

        video.setArtist(artist);

        return videoRepository.save(video);
    }

    // Delete video by database ID
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }

    // Search videos with pagination
    public Page<Video> searchVideos(String searchTerm, Pageable pageable) {

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return videoRepository.findAll(pageable);
        }

        return videoRepository.searchVideos(searchTerm.trim(), pageable);
    }
}
