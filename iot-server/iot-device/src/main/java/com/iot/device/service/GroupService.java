package com.iot.device.service;

import com.iot.common.entity.DeviceGroup;
import java.util.List;

public interface GroupService {
    List<DeviceGroup> tree();
    DeviceGroup create(DeviceGroup group);
    DeviceGroup update(Long id, DeviceGroup group);
    void delete(Long id);
}
