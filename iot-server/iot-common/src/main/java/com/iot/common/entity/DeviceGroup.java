package com.iot.common.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "device_group")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "group_name", nullable = false, length = 128)
    private String groupName;
    @Column(name = "parent_id")
    private Long parentId;
    @Column(name = "sort_order")
    private Integer sortOrder;
    @Column(columnDefinition = "text")
    private String description;
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
    @PrePersist
    protected void onCreate() { createTime = updateTime = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updateTime = LocalDateTime.now(); }
}
