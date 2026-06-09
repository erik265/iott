package com.iot.device.controller;

import com.iot.common.utils.R;
import com.iot.device.repository.DeviceInfoRepository;
import com.iot.device.repository.DeviceDataRepository;
import com.iot.alert.repository.AlertRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DeviceInfoRepository deviceRepo;
    private final DeviceDataRepository dataRepo;
    private final AlertRecordRepository alertRepo;

    @GetMapping("/stats")
    public R<?> stats() {
        long total = deviceRepo.count();
        long online = deviceRepo.findAll().stream().filter(d -> "online".equals(d.getStatus())).count();
        long triggeredAlerts = alertRepo.countByStatus("triggered");
        return R.ok(Map.of("totalDevices", total, "onlineDevices", online, "triggeredAlerts", triggeredAlerts));
    }
}
