package com.iot.system.repository;

import com.iot.common.entity.RoleInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleInfo, Long> {
    Optional<RoleInfo> findByRoleCode(String roleCode);
}
