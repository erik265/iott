package com.iot.collect.service;

import com.iot.common.entity.DeviceData;

public interface CollectService {
    void processData(String deviceSn, DeviceData data);
    void processHeartbeat(String deviceSn);
}
