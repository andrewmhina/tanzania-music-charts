package com.tmc.tanzaniamusiccharts.repository;

import com.tmc.tanzaniamusiccharts.entity.CollectionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionLogRepository extends JpaRepository<CollectionLog, Long> {
    
}
