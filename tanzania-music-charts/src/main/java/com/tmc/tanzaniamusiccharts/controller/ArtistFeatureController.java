package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.ArtistFeature;
import com.tmc.tanzaniamusiccharts.service.ArtistFeatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/artist-features")
public class ArtistFeatureController {
    private final ArtistFeatureService artistFeatureService;

    public ArtistFeatureController(ArtistFeatureService artistFeatureService) {
        this.artistFeatureService = artistFeatureService;
    }

    @GetMapping
    public List<ArtistFeature> getAllArtistFeatures() {
        return artistFeatureService.getAllArtistFeatures();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistFeature> getArtistFeatureById(
            @PathVariable Long id) {

        return artistFeatureService.getArtistFeatureById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ArtistFeature createArtistFeature(
            @RequestBody ArtistFeature artistFeature) {

        return artistFeatureService.saveArtistFeature(artistFeature);
    }

    @DeleteMapping("/{id}")
    public void deleteArtistFeature(@PathVariable Long id) {
        artistFeatureService.deleteArtistFeature(id);
    }
}
