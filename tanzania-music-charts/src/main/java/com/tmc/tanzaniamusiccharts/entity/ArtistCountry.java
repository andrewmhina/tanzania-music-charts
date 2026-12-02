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

    // Getters and Setters
    public ArtistCountryId getId() {
        return id;
    }

    public void setId(ArtistCountryId id) {
        this.id = id;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }
}
