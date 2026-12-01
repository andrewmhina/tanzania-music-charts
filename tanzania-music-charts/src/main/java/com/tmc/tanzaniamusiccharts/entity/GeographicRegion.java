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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegionType() {
        return regionType;
    }

    public void setRegionType(String regionType) {
        this.regionType = regionType;
    }

    public GeographicRegion getParentRegion() {
        return parentRegion;
    }

    public void setParentRegion(GeographicRegion parentRegion) {
        this.parentRegion = parentRegion;
    }
}
