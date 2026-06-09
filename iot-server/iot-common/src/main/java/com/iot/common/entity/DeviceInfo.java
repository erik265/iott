package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "device_sn", nullable = false, unique = true, length = 64)
    private String deviceSn;
    @Column(name = "device_name", nullable = false, length = 128)
    private String deviceName;
    @Column(name = "device_type", nullable = false, length = 32)
    private String deviceType;
    @Column(length = 128)
    private String manufacturer;
    @Column(length = 64)
    private String model;
    @Column(nullable = false, length = 32)
    private String protocol;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "protocol_config", columnDefinition = "jsonb")
    private String protocolConfig;
    @Column(name = "group_id")
    private Long groupId;
    @Column(nullable = false, length = 16)
    private String status;
    @Column(name = "last_online_at")
    private LocalDateTime lastOnlineAt;
    @Column(columnDefinition = "text")
    private String description;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extend_info", columnDefinition = "jsonb")
    private String extendInfo;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
    @PrePersist
    protected void onCreate() { createTime = updateTime = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updateTime = LocalDateTime.now(); }
}