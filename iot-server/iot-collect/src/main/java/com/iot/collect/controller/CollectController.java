package com.iot.collect.controller;

import com.iot.collect.service.CollectService;
import com.iot.common.entity.DeviceData;
import com.iot.common.utils.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/collect")
@RequiredArgsConstructor
public class CollectController {
    private final CollectService collectService;

    @PostMapping("/http")
    public R<?> httpUpload(@RequestBody Map<String, Object> payload) {
        String deviceSn = (String) payload.get("deviceSn");
        DeviceData data = new DeviceData();
        data.setDataKey((String) payload.get("dataKey"));
        data.setDataType((String) payload.getOrDefault("dataType", "analog"));
        data.setUnit((String) payload.get("unit"));
        Object val = payload.get("value");
        if (val instanceof Number n) {
            if ("digital".equals(data.getDataType())) data.setIntValue(n.longValue());
            else data.setNumericValue(n.doubleValue());
        } else if (val instanceof String s) {
            if ("event".equals(data.getDataType())) data.setEventValue(s);
            else {
                try { data.setNumericValue(Double.parseDouble(s)); } catch (NumberFormatException ignored) {}
            }
        }
        collectService.processData(deviceSn, data);
        return R.ok();
    }

    @PostMapping("/heartbeat")
    public R<?> heartbeat(@RequestParam String deviceSn) {
        collectService.processHeartbeat(deviceSn);
        return R.ok();
    }
}
