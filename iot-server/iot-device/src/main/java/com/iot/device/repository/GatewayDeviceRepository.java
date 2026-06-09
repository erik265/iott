package com.iot.device.repository;

import com.iot.common.entity.GatewayDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GatewayDeviceRepository extends JpaRepository<GatewayDevice, Long> {
    List<GatewayDevice> findByGatewaySn(String gatewaySn);
    Optional<GatewayDevice> findByGatewaySnAndDeviceSn(String gatewaySn, String deviceSn);
    void deleteByGatewaySnAndDeviceSn(String gatewaySn, String deviceSn);
}
