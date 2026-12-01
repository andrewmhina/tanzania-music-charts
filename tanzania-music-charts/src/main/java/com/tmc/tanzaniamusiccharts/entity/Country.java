package com.tmc.tanzaniamusiccharts.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "countries")
public class Country {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "country_code", nullable = false, unique = true, length = 2)
    private String countryCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "region_id", nullable = false) 
    private GeographicRegion region;

    // Default constructor
    public Country() {

    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public GeographicRegion getRegion() {
        return region;
    }

    public void setRegion(GeographicRegion region) {
        this.region = region;
    }
}
