package com.iot.device.controller;

import com.iot.common.dto.DeviceQuery;
import com.iot.common.entity.DeviceInfo;
import com.iot.common.utils.R;
import com.iot.device.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {
    private final DeviceService deviceService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
                     @RequestParam(required = false) String deviceSn, @RequestParam(required = false) String deviceName,
                     @RequestParam(required = false) String deviceType, @RequestParam(required = false) String protocol,
                     @RequestParam(required = false) String status, @RequestParam(required = false) Long groupId) {
        DeviceQuery q = new DeviceQuery();
        q.setPage(page); q.setSize(size); q.setDeviceSn(deviceSn); q.setDeviceName(deviceName);
        q.setDeviceType(deviceType); q.setProtocol(protocol); q.setStatus(status); q.setGroupId(groupId);
        return R.ok(deviceService.list(q));
    }

    @GetMapping("/{id}") public R<?> get(@PathVariable Long id) { return R.ok(deviceService.getById(id)); }

    @PostMapping public R<?> create(@RequestBody DeviceInfo device) { return R.ok(deviceService.create(device)); }

    @PutMapping("/{id}") public R<?> update(@PathVariable Long id, @RequestBody DeviceInfo device) {
        return R.ok(deviceService.update(id, device));
    }

    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { deviceService.delete(id); return R.ok(); }

    @PostMapping("/gateway/bind")
    public R<?> bindChild(@RequestParam String gatewaySn, @RequestParam String deviceSn) {
        deviceService.bindChild(gatewaySn, deviceSn); return R.ok();
    }

    @DeleteMapping("/gateway/unbind")
    public R<?> unbindChild(@RequestParam String gatewaySn, @RequestParam String deviceSn) {
        deviceService.unbindChild(gatewaySn, deviceSn); return R.ok();
    }

    @GetMapping("/gateway/{sn}/children")
    public R<?> children(@PathVariable String sn) { return R.ok(deviceService.getChildren(sn)); }
}
