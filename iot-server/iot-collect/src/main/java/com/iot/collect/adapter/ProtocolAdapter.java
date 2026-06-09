package com.iot.collect.adapter;

import com.iot.common.entity.DeviceData;

public interface ProtocolAdapter {
    String getProtocol();
    void start();
    void stop();
    void handleMessage(String deviceSn, DeviceData data);
}
