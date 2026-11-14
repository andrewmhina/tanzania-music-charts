package com.tmc.tanzaniamusiccharts.controller;

import com.tmc.tanzaniamusiccharts.entity.CollectionLog;
import com.tmc.tanzaniamusiccharts.service.CollectionLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/collection-logs")
public class CollectionLogController {
    private final CollectionLogService collectionLogService;

    public CollectionLogController(CollectionLogService collectionLogService) {
        this.collectionLogService = collectionLogService;
    }

    @GetMapping
    public List<CollectionLog> getAllCollectionLogs() {
        return collectionLogService.getAllCollectionLogs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CollectionLog> getCollectionLogById(
            @PathVariable Long id) {

        return collectionLogService.getCollectionLogById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CollectionLog createCollectionLog(
            @RequestBody CollectionLog collectionLog) {

        return collectionLogService.saveCollectionLog(collectionLog);
    }

    @DeleteMapping("/{id}")
    public void deleteCollectionLog(@PathVariable Long id) {
        collectionLogService.deleteCollectionLog(id);
    }
}
