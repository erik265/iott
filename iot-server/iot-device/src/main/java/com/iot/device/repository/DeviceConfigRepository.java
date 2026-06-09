package com.iot.device.repository;

import com.iot.common.entity.DeviceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeviceConfigRepository extends JpaRepository<DeviceConfig, Long> {
    Optional<DeviceConfig> findByDeviceSn(String deviceSn);
}
