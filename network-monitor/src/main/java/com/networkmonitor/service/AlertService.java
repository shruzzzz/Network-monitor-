package com.networkmonitor.service;

import com.networkmonitor.model.Alert;
import com.networkmonitor.model.Device;
import com.networkmonitor.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;

    /**
     * Raises a new alert for a device, unless an unresolved alert of the same
     * type already exists for that device (avoids duplicate alert spam).
     */
    public void raiseAlertIfNeeded(Device device, Alert.AlertType type, Alert.Severity severity, String message) {
        List<Alert> existing = alertRepository.findByDeviceIdAndAlertTypeAndResolvedFalse(device.getId(), type);
        if (!existing.isEmpty()) {
            return;
        }

        Alert alert = Alert.builder()
                .device(device)
                .alertType(type)
                .severity(severity)
                .message(message)
                .resolved(false)
                .build();

        alertRepository.save(alert);
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Alert> getActiveAlerts() {
        return alertRepository.findByResolvedFalseOrderByCreatedAtDesc();
    }

    public List<Alert> getAlertsForDevice(Long deviceId) {
        return alertRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);
    }

    public Alert resolveAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found with id: " + alertId));
        alert.setResolved(true);
        alert.setResolvedAt(LocalDateTime.now());
        return alertRepository.save(alert);
    }
}
