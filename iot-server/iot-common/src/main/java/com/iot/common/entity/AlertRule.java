package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_rule")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "rule_name", nullable = false, length = 128)
    private String ruleName;
    @Column(name = "device_sn", length = 64)
    private String deviceSn;
    @Column(name = "alert_type", nullable = false, length = 32)
    private String alertType;
    @Column(name = "data_key", length = 128)
    private String dataKey;
    @Column(length = 8)
    private String operator;
    @Column(name = "threshold_value")
    private Double thresholdValue;
    @Column(name = "alert_level", nullable = false, length = 8)
    private String alertLevel;
    private Boolean enabled;
    @Column(columnDefinition = "text")
    private String description;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
    @PrePersist protected void onCreate() { createTime = updateTime = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updateTime = LocalDateTime.now(); }
}
