package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "role_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleInfo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "role_code", nullable = false, unique = true, length = 32)
    private String roleCode;
    @Column(name = "role_name", nullable = false, length = 64)
    private String roleName;
    @Column(columnDefinition = "text")
    private String description;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @PrePersist protected void onCreate() { createTime = LocalDateTime.now(); }
}
