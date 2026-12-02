package com.tmc.tanzaniamusiccharts.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "artist_countries")
public class ArtistCountry {

    @EmbeddedId 
    private ArtistCountryId id;

    @ManyToOne(optional = false)
    @MapsId ("artistId")
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @ManyToOne(optional = false)
    @MapsId ("countryId")
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    // Default constructor
    public ArtistCountry() {
    }

    // Constructor 
    public ArtistCountry(Artist artist, Country country) {
        this.artist = artist;
        this.country = country;
        this.id = new ArtistCountryId(
            artist.getId(),
            country.getId()
        );
    }
}
