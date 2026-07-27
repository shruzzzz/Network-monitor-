package com.networkmonitor.dto;

import com.networkmonitor.model.Device;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceRequest {

    @NotBlank(message = "Device name is required")
    private String name;

    @NotBlank(message = "IP address is required")
    private String ipAddress;

    @NotNull(message = "Device type is required")
    private Device.DeviceType deviceType;

    private String location;
}
