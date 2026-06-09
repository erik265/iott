package com.iot.common.dto;

import lombok.Data;

@Data
public class DeviceQuery {
    private String deviceSn;
    private String deviceName;
    private String deviceType;
    private String protocol;
    private String status;
    private Long groupId;
    private int page = 1;
    private int size = 20;
}
