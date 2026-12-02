package com.tmc.tanzaniamusiccharts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ArtistCountryId {
    
    @Column(name = "artist_id")
    private Long artistId;

    @Column(name = "country_id")
    private Long countryId;

    public ArtistCountryId() {
    }

    public ArtistCountryId(Long artistId, Long countryId) {
        this.artistId = artistId;
        this.countryId = countryId;
    }

    public Long getArtistId() {
        return artistId;
    }

    public void setArtistId(Long artistId) {
        this.artistId = artistId;
    }

    public Long getCountryId() {
        return countryId;
    }

    public void setCountryId(Long countryId) {
        this.countryId = countryId;
    }

    @Override 
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof ArtistCountryId)) return false;

        ArtistCountryId that = (ArtistCountryId) object;

        return Objects.equals(artistId, that.artistId)
                && Objects.equals(countryId, that.countryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(artistId, countryId);
    }
}
