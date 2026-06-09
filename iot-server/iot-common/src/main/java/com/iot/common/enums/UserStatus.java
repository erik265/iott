package com.iot.common.enums;

public enum UserStatus {
    enabled(1, "启用"),
    disabled(0, "禁用");
    private final int code;
    private final String label;
    UserStatus(int code, String label) { this.code = code; this.label = label; }
    public int getCode() { return code; }
    public String getLabel() { return label; }
}
