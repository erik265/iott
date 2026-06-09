package com.iot.common.enums;

public enum AlertStatus {
    triggered("已触发"),
    confirmed("已确认"),
    processed("已处理"),
    closed("已关闭");
    private final String label;
    AlertStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
