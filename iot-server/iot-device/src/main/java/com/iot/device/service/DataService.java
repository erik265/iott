package com.iot.device.service;

import com.iot.common.entity.DeviceData;
import org.springframework.data.domain.Page;

public interface DataService {
    Page<DeviceData> query(com.iot.common.dto.DataQuery query);
    void save(DeviceData data);
}
