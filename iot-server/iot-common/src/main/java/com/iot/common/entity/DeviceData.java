package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "device_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "device_sn", nullable = false, length = 64)
    private String deviceSn;
    @Column(name = "data_type", nullable = false, length = 16)
    private String dataType;
    @Column(name = "data_key", nullable = false, length = 128)
    private String dataKey;
    @Column(name = "numeric_value")
    private Double numericValue;
    @Column(name = "int_value")
    private Long intValue;
    @Column(name = "event_value", columnDefinition = "text")
    private String eventValue;
    @Column(length = 32)
    private String unit;
    private Short quality;
    @Column(name = "collect_time", nullable = false)
    private LocalDateTime collectTime;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @PrePersist
    protected void onCreate() { createTime = LocalDateTime.now(); }
}
