package com.networkmonitor.controller;

import com.networkmonitor.dto.DeviceRequest;
import com.networkmonitor.dto.MessageResponse;
import com.networkmonitor.model.Device;
import com.networkmonitor.model.User;
import com.networkmonitor.repository.DeviceRepository;
import com.networkmonitor.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Device>> getAllDevices() {
        return ResponseEntity.ok(deviceRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDevice(@PathVariable Long id) {
        return deviceRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Device not found with id: " + id)));
    }

    @PostMapping
    public ResponseEntity<Device> createDevice(@Valid @RequestBody DeviceRequest request, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);

        Device device = Device.builder()
                .name(request.getName())
                .ipAddress(request.getIpAddress())
                .deviceType(request.getDeviceType())
                .location(request.getLocation())
                .status(Device.DeviceStatus.ONLINE)
                .addedBy(user)
                .build();

        Device saved = deviceRepository.save(device);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        return deviceRepository.findById(id)
                .<ResponseEntity<?>>map(device -> {
                    device.setName(request.getName());
                    device.setIpAddress(request.getIpAddress());
                    device.setDeviceType(request.getDeviceType());
                    device.setLocation(request.getLocation());
                    return ResponseEntity.ok(deviceRepository.save(device));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Device not found with id: " + id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDevice(@PathVariable Long id) {
        if (!deviceRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Device not found with id: " + id));
        }
        deviceRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Device deleted successfully"));
    }
}
