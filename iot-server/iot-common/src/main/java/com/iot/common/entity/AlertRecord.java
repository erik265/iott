package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "rule_id", nullable = false)
    private Long ruleId;
    @Column(name = "device_sn", nullable = false, length = 64)
    private String deviceSn;
    @Column(name = "alert_level", nullable = false, length = 8)
    private String alertLevel;
    @Column(name = "alert_content", nullable = false, columnDefinition = "text")
    private String alertContent;
    @Column(name = "trigger_value")
    private Double triggerValue;
    @Column(nullable = false, length = 16)
    private String status;
    @Column(name = "trigger_time", nullable = false)
    private LocalDateTime triggerTime;
    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;
    @Column(name = "confirm_by", length = 64)
    private String confirmBy;
    @Column(name = "process_time")
    private LocalDateTime processTime;
    @Column(name = "process_by", length = 64)
    private String processBy;
    @Column(name = "process_note", columnDefinition = "text")
    private String processNote;
    @Column(name = "close_time")
    private LocalDateTime closeTime;
    @Column(name = "close_by", length = 64)
    private String closeBy;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @PrePersist protected void onCreate() { createTime = LocalDateTime.now(); }
}
