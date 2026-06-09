package com.iot.common.dto;

import lombok.Data;

@Data
public class AlertQuery {
    private String deviceSn;
    private String alertLevel;
    private String status;
    private String startTime;
    private String endTime;
    private int page = 1;
    private int size = 20;
}
