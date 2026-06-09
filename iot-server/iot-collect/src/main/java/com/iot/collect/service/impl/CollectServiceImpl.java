package com.iot.collect.service.impl;

import com.iot.alert.service.AlertService;
import com.iot.collect.service.CollectService;
import com.iot.device.service.DataService;
import com.iot.device.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements CollectService {
    private final DataService dataService;
    private final DeviceService deviceService;
    private final AlertService alertService;

    @Override
    @Async
    public void processData(String deviceSn, com.iot.common.entity.DeviceData data) {
        if (data.getCollectTime() == null) data.setCollectTime(LocalDateTime.now());
        data.setDeviceSn(deviceSn);
        data.setQuality((short) 0);
        dataService.save(data);
        deviceService.updateHeartbeat(deviceSn);
        alertService.evaluate(data);
        log.info("Data processed: {} {}={}", deviceSn, data.getDataKey(),
                data.getNumericValue() != null ? data.getNumericValue() :
                data.getIntValue() != null ? data.getIntValue() : data.getEventValue());
    }

    @Override
    @Async
    public void processHeartbeat(String deviceSn) {
        deviceService.updateHeartbeat(deviceSn);
        log.debug("Heartbeat: {}", deviceSn);
    }
}
