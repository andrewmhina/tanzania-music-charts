package com.tmc.tanzaniamusiccharts.repository;

import com.tmc.tanzaniamusiccharts.entity.VideoCategory;
import com.tmc.tanzaniamusiccharts.entity.VideoCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VideoCategoryRepository extends JpaRepository<VideoCategory, VideoCategoryId> {
    // Find all videos assigned to a particular category
    List<VideoCategory> findByCategory_Id(Long categoryId);
}
