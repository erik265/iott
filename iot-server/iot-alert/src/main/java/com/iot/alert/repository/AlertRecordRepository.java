package com.iot.alert.repository;

import com.iot.common.entity.AlertRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {
    @Query("SELECT a FROM AlertRecord a WHERE " +
           "(:#{#query.deviceSn} IS NULL OR a.deviceSn = :#{#query.deviceSn}) AND " +
           "(:#{#query.alertLevel} IS NULL OR a.alertLevel = :#{#query.alertLevel}) AND " +
           "(:#{#query.status} IS NULL OR a.status = :#{#query.status})")
    Page<AlertRecord> findWithFilter(@Param("query") com.iot.common.dto.AlertQuery query, Pageable pageable);
    long countByStatus(String status);
}
