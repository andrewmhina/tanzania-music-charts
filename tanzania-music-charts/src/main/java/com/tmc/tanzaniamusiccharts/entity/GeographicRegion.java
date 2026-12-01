package com.tmc.tanzaniamusiccharts.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "geographic_regions")
public class GeographicRegion {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "name", nullable = false)
    private String name;

    @Column (name = "region_type", nullable = false)
    private String regionType;

    @ManyToOne 
    @JoinColumn (name = "parent_region_id")
    private GeographicRegion parentRegion;

    // Default constructor
    public GeographicRegion() {
        
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
