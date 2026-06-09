package com.iot.common.enums;

public enum DataKind {
    analog("模拟量"),
    digital("数字量"),
    event("事件");
    private final String label;
    DataKind(String label) { this.label = label; }
    public String getLabel() { return label; }
}
