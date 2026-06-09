package com.iot.device.service;

import com.iot.common.entity.*;
import org.springframework.data.domain.Page;
import java.util.List;

public interface DeviceService {
    Page<DeviceInfo> list(com.iot.common.dto.DeviceQuery query);
    DeviceInfo getById(Long id);
    DeviceInfo getBySn(String sn);
    DeviceInfo create(DeviceInfo device);
    DeviceInfo update(Long id, DeviceInfo device);
    void delete(Long id);
    List<DeviceInfo> getChildren(String gatewaySn);
    void bindChild(String gatewaySn, String deviceSn);
    void unbindChild(String gatewaySn, String deviceSn);
    void updateHeartbeat(String deviceSn);
    void checkOffline();
}
