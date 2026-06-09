package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gateway_device")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GatewayDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "gateway_sn", nullable = false, length = 64)
    private String gatewaySn;
    @Column(name = "device_sn", nullable = false, length = 64)
    private String deviceSn;
    @Column(name = "bind_time", nullable = false)
    private LocalDateTime bindTime;
    @PrePersist
    protected void onCreate() { bindTime = LocalDateTime.now(); }
}
