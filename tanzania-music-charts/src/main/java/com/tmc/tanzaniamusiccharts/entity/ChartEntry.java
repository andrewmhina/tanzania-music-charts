package com.tmc.tanzaniamusiccharts.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;

@Entity 
@Table(name = "chart_entries")
@Getter 
@Setter
@Check(constraints = 
    "(video_id IS NOT NULL AND artist_id IS NULL) OR " +
    "(video_id IS NULL AND artist_id IS NOT NULL)"
)
public class ChartEntry {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne 
    @JoinColumn(name = "chart_snapshot_id", nullable = false)
    private ChartSnapshot chartSnapshot;

    @ManyToOne 
    @JoinColumn(name = "video_id")
    private Video video;

    @ManyToOne 
    @JoinColumn(name = "artist_id")
    private Artist artist;

    @Column(nullable = false)
    private Integer rank;
}
