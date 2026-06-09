package com.iot.device.repository;

import com.iot.common.entity.DeviceInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DeviceInfoRepository extends JpaRepository<DeviceInfo, Long> {
    Optional<DeviceInfo> findByDeviceSn(String deviceSn);
    Optional<DeviceInfo> findByDeviceName(String deviceName);
    boolean existsByDeviceSn(String deviceSn);
    List<DeviceInfo> findByGroupId(Long groupId);
    List<DeviceInfo> findByDeviceType(String deviceType);
    @Query("SELECT d FROM DeviceInfo d WHERE " +
           "(:#{#query.deviceSn} IS NULL OR d.deviceSn LIKE %:#{#query.deviceSn}%) AND " +
           "(:#{#query.deviceName} IS NULL OR d.deviceName LIKE %:#{#query.deviceName}%) AND " +
           "(:#{#query.deviceType} IS NULL OR d.deviceType = :#{#query.deviceType}) AND " +
           "(:#{#query.protocol} IS NULL OR d.protocol = :#{#query.protocol}) AND " +
           "(:#{#query.status} IS NULL OR d.status = :#{#query.status}) AND " +
           "(:#{#query.groupId} IS NULL OR d.groupId = :#{#query.groupId})")
    Page<DeviceInfo> findWithFilter(@Param("query") com.iot.common.dto.DeviceQuery query, Pageable pageable);
}