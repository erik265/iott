package com.iot.device.repository;

import com.iot.common.entity.DeviceData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface DeviceDataRepository extends JpaRepository<DeviceData, Long> {
    @Query("SELECT d FROM DeviceData d WHERE " +
           "(:#{#query.deviceSn} IS NULL OR d.deviceSn LIKE CONCAT('%', :#{#query.deviceSn}, '%')) AND " +
           "(:#{#query.dataType} IS NULL OR d.dataType = :#{#query.dataType}) AND " +
           "(:#{#query.dataKey} IS NULL OR d.dataKey = :#{#query.dataKey}) AND " +
           "(CAST(:start AS timestamp) IS NULL OR d.collectTime >= :start) AND " +
           "(CAST(:end AS timestamp) IS NULL OR d.collectTime <= :end)")
    Page<DeviceData> findWithFilter(@Param("query") com.iot.common.dto.DataQuery query,
                                     @Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end, Pageable pageable);
}