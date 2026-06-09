package com.iot.common.dto;

import lombok.Data;

@Data
public class DataQuery {
    private String deviceSn;
    private String deviceName;
    private String dataType;
    private String dataKey;
    private String startTime;
    private String endTime;
    private int page = 1;
    private int size = 20;
}