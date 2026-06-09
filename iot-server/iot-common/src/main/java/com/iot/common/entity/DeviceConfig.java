package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "device_sn", nullable = false, unique = true, length = 64)
    private String deviceSn;
    @Column(name = "collect_cycle")
    private Integer collectCycle;
    @Column(name = "report_interval")
    private Integer reportInterval;
    @Column(name = "heartbeat_cycle")
    private Integer heartbeatCycle;
    @Column(name = "offline_timeout")
    private Integer offlineTimeout;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config_json", columnDefinition = "jsonb")
    private String configJson;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
    @PrePersist
    protected void onCreate() { createTime = updateTime = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updateTime = LocalDateTime.now(); }
}