package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.ArtistFeature;
import com.tmc.tanzaniamusiccharts.repository.ArtistFeatureRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ArtistFeatureService {
    private final ArtistFeatureRepository artistFeatureRepository;

    public ArtistFeatureService(ArtistFeatureRepository artistFeatureRepository) {
        this.artistFeatureRepository = artistFeatureRepository;
    }

    // Get all artist features
    public List<ArtistFeature> getAllArtistFeatures() {
        return artistFeatureRepository.findAll();
    }

    // Get artist feature by ID
    public Optional<ArtistFeature> getArtistFeatureById(Long id) {
        return artistFeatureRepository.findById(id);
    }

    // Save an artist feature
    public ArtistFeature saveArtistFeature(ArtistFeature artistFeature) {
        return artistFeatureRepository.save(artistFeature);
    }

    // Delete artist feature by ID
    public void deleteArtistFeature(Long id) {
        artistFeatureRepository.deleteById(id);
    }
}
