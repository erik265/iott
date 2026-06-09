package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sys_oper_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysOperLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 64)
    private String username;
    @Column(name = "oper_type", nullable = false, length = 32)
    private String operType;
    @Column(name = "oper_module", length = 64)
    private String operModule;
    @Column(name = "oper_desc", columnDefinition = "text")
    private String operDesc;
    @Column(name = "oper_param", columnDefinition = "text")
    private String operParam;
    @Column(length = 16)
    private String result;
    @Column(name = "error_msg", columnDefinition = "text")
    private String errorMsg;
    @Column(name = "ip_address", length = 64)
    private String ipAddress;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @PrePersist protected void onCreate() { createTime = LocalDateTime.now(); }
}
