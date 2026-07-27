package com.networkmonitor.repository;

import com.networkmonitor.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByResolvedFalseOrderByCreatedAtDesc();

    List<Alert> findByDeviceIdOrderByCreatedAtDesc(Long deviceId);

    List<Alert> findByDeviceIdAndAlertTypeAndResolvedFalse(Long deviceId, Alert.AlertType alertType);

    List<Alert> findAllByOrderByCreatedAtDesc();
}
