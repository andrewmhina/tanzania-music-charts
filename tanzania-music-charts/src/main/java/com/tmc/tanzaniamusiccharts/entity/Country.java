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
}
