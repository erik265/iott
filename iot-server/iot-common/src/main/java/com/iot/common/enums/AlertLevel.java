package com.iot.common.enums;

public enum AlertLevel {
    low("低"),
    medium("中"),
    high("高");
    private final String label;
    AlertLevel(String label) { this.label = label; }
    public String getLabel() { return label; }
}
