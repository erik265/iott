package com.iot.system.repository;

import com.iot.common.entity.SysOperLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SysOperLogRepository extends JpaRepository<SysOperLog, Long> {
    Page<SysOperLog> findByUsernameContaining(String username, Pageable pageable);
}
