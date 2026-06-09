package com.iot.common.enums;

public enum DeviceType {
    device("设备"),
    gateway("网关");
    private final String label;
    DeviceType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
