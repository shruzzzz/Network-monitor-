package com.networkmonitor.service;

import com.networkmonitor.model.Alert;
import com.networkmonitor.model.Device;
import com.networkmonitor.model.NetworkStat;
import com.networkmonitor.repository.DeviceRepository;
import com.networkmonitor.repository.NetworkStatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates real network devices reporting telemetry.
 * On a fixed schedule, generates a randomized (but realistic-looking) reading
 * for every device in the database, persists it, and raises alerts for any
 * reading that crosses a defined threshold.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceSimulatorService {

    private final DeviceRepository deviceRepository;
    private final NetworkStatRepository networkStatRepository;
    private final AlertService alertService;

    @Value("${simulator.enabled:true}")
    private boolean simulatorEnabled;

    // ---- Thresholds used to decide when a reading should raise an alert ----
    private static final double LATENCY_THRESHOLD_MS = 150.0;
    private static final double PACKET_LOSS_THRESHOLD_PERCENT = 5.0;
    private static final double CPU_THRESHOLD_PERCENT = 85.0;
    private static final double MEMORY_THRESHOLD_PERCENT = 90.0;
    private static final double MIN_BANDWIDTH_MBPS = 5.0;

    @Scheduled(fixedRateString = "${simulator.interval-ms:15000}")
    public void simulateAllDevices() {
        if (!simulatorEnabled) {
            return;
        }

        List<Device> devices = deviceRepository.findAll();
        for (Device device : devices) {
            try {
                simulateDevice(device);
            } catch (Exception e) {
                log.warn("Failed to simulate stats for device {}: {}", device.getId(), e.getMessage());
            }
        }
    }

    private void simulateDevice(Device device) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // Small chance a device randomly goes offline / recovers, to keep things interesting.
        if (device.getStatus() == Device.DeviceStatus.OFFLINE) {
            if (random.nextDouble() < 0.3) {
                device.setStatus(Device.DeviceStatus.ONLINE);
                deviceRepository.save(device);
            } else {
                return; // stays offline this cycle, no stat generated
            }
        } else if (random.nextDouble() < 0.02) {
            device.setStatus(Device.DeviceStatus.OFFLINE);
            deviceRepository.save(device);
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.DEVICE_OFFLINE, Alert.Severity.CRITICAL,
                    device.getName() + " (" + device.getIpAddress() + ") has gone offline");
            return;
        }

        double bandwidth = round(random.nextDouble(2, 1000));
        double latency = round(random.nextDouble(1, 200));
        double packetLoss = round(random.nextDouble(0, 8));
        double cpu = round(random.nextDouble(5, 100));
        double memory = round(random.nextDouble(10, 100));

        NetworkStat stat = NetworkStat.builder()
                .device(device)
                .bandwidthMbps(bandwidth)
                .latencyMs(latency)
                .packetLossPercent(packetLoss)
                .cpuUsagePercent(cpu)
                .memoryUsagePercent(memory)
                .build();

        networkStatRepository.save(stat);

        checkThresholds(device, stat);

        // Update device status based on how it's doing overall.
        Device.DeviceStatus newStatus = (latency > LATENCY_THRESHOLD_MS || packetLoss > PACKET_LOSS_THRESHOLD_PERCENT
                || cpu > CPU_THRESHOLD_PERCENT || memory > MEMORY_THRESHOLD_PERCENT)
                ? Device.DeviceStatus.WARNING
                : Device.DeviceStatus.ONLINE;

        if (device.getStatus() != newStatus) {
            device.setStatus(newStatus);
            deviceRepository.save(device);
        }
    }

    private void checkThresholds(Device device, NetworkStat stat) {
        if (stat.getLatencyMs() > LATENCY_THRESHOLD_MS) {
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.HIGH_LATENCY, Alert.Severity.HIGH,
                    String.format("High latency detected on %s: %.1f ms", device.getName(), stat.getLatencyMs()));
        }
        if (stat.getPacketLossPercent() > PACKET_LOSS_THRESHOLD_PERCENT) {
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.PACKET_LOSS, Alert.Severity.HIGH,
                    String.format("Packet loss detected on %s: %.1f%%", device.getName(), stat.getPacketLossPercent()));
        }
        if (stat.getCpuUsagePercent() > CPU_THRESHOLD_PERCENT) {
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.HIGH_CPU, Alert.Severity.MEDIUM,
                    String.format("High CPU usage on %s: %.1f%%", device.getName(), stat.getCpuUsagePercent()));
        }
        if (stat.getMemoryUsagePercent() > MEMORY_THRESHOLD_PERCENT) {
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.HIGH_MEMORY, Alert.Severity.MEDIUM,
                    String.format("High memory usage on %s: %.1f%%", device.getName(), stat.getMemoryUsagePercent()));
        }
        if (stat.getBandwidthMbps() < MIN_BANDWIDTH_MBPS) {
            alertService.raiseAlertIfNeeded(device, Alert.AlertType.LOW_BANDWIDTH, Alert.Severity.LOW,
                    String.format("Low bandwidth on %s: %.1f Mbps", device.getName(), stat.getBandwidthMbps()));
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
