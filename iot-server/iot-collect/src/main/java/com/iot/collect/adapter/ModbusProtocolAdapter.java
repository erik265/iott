package com.iot.collect.adapter;

import com.iot.collect.service.CollectService;
import com.iot.common.entity.DeviceData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Modbus TCP/RTU 协议适配器 (桩实现)
 * 生产环境中使用 j2mod 库完成实际 Modbus 通讯
 */
@Slf4j
@Component("modbusAdapter")
@RequiredArgsConstructor
public class ModbusProtocolAdapter implements ProtocolAdapter {
    private final CollectService collectService;

    @Override
    public String getProtocol() { return "modbus"; }

    @Override
    public void start() { log.info("Modbus adapter initialized (simulation mode)"); }

    @Override
    public void stop() { log.info("Modbus adapter stopped"); }

    @Override
    public void handleMessage(String deviceSn, DeviceData data) {
        collectService.processData(deviceSn, data);
    }
}
