package com.iot.device.controller;

import com.iot.common.dto.DataQuery;
import com.iot.common.utils.R;
import com.iot.device.service.DataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/data")
@RequiredArgsConstructor
public class DataController {
    private final DataService dataService;

    @GetMapping
    public R<?> query(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
                      @RequestParam(required = false) String deviceSn, @RequestParam(required = false) String deviceName,
                      @RequestParam(required = false) String dataType,
                      @RequestParam(required = false) String dataKey,
                      @RequestParam(required = false) String startTime, @RequestParam(required = false) String endTime) {
        DataQuery q = new DataQuery();
        q.setPage(page); q.setSize(size); q.setDeviceSn(deviceSn); q.setDeviceName(deviceName);
        q.setDataType(dataType); q.setDataKey(dataKey); q.setStartTime(startTime); q.setEndTime(endTime);
        return R.ok(dataService.query(q));
    }
}