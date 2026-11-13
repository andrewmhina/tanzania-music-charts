package com.tmc.tanzaniamusiccharts.service;

import com.tmc.tanzaniamusiccharts.entity.CollectionLog;
import com.tmc.tanzaniamusiccharts.repository.CollectionLogRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CollectionLogService {
    private final CollectionLogRepository collectionLogRepository;

    public CollectionLogService(CollectionLogRepository collectionLogRepository) {
        this.collectionLogRepository = collectionLogRepository;
    }

    // Get all collection logs
    public List<CollectionLog> getAllCollectionLogs() {
        return collectionLogRepository.findAll();
    }

    // Get collection log by ID
    public Optional<CollectionLog> getCollectionLogById(Long id) {
        return collectionLogRepository.findById(id);
    }

    // Save a collection log
    public CollectionLog saveCollectionLog(CollectionLog collectionLog) {
        return collectionLogRepository.save(collectionLog);
    }

    // Delete collection log by ID
    public void deleteCollectionLog(Long id) {
        collectionLogRepository.deleteById(id);
    }
}
