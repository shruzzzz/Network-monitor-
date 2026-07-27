package com.networkmonitor.controller;

import com.networkmonitor.dto.MessageResponse;
import com.networkmonitor.model.NetworkStat;
import com.networkmonitor.repository.NetworkStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final NetworkStatRepository networkStatRepository;

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<List<NetworkStat>> getStatsForDevice(@PathVariable Long deviceId) {
        return ResponseEntity.ok(networkStatRepository.findTop50ByDeviceIdOrderByRecordedAtDesc(deviceId));
    }

    @GetMapping("/device/{deviceId}/latest")
    public ResponseEntity<?> getLatestStatForDevice(@PathVariable Long deviceId) {
        return networkStatRepository.findFirstByDeviceIdOrderByRecordedAtDesc(deviceId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("No stats found for device id: " + deviceId)));
    }

    @GetMapping
    public ResponseEntity<List<NetworkStat>> getAllStats() {
        return ResponseEntity.ok(networkStatRepository.findAll());
    }
}
