-- IoT数据采集系统 - 表结构定义
\c iot_data_system

-- ============================================================
-- 1. 设备信息表（通用模型，支持设备/网关两种类型）
-- ============================================================
CREATE TABLE IF NOT EXISTS device_info (
    id              BIGSERIAL PRIMARY KEY,
    device_sn       VARCHAR(64)  NOT NULL UNIQUE,
    device_name     VARCHAR(128) NOT NULL,
    device_type     VARCHAR(32)  NOT NULL DEFAULT 'device',
    manufacturer    VARCHAR(128),
    model           VARCHAR(64),
    protocol        VARCHAR(32)  NOT NULL DEFAULT 'mqtt',
    protocol_config JSONB        DEFAULT '{}',
    group_id        BIGINT,
    status          VARCHAR(16)  NOT NULL DEFAULT 'offline',
    last_online_at  TIMESTAMP,
    description     TEXT,
    extend_info     JSONB        DEFAULT '{}',
    create_time     TIMESTAMP    NOT NULL DEFAULT now(),
    update_time     TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_device_sn ON device_info(device_sn);
CREATE INDEX idx_device_type ON device_info(device_type);
CREATE INDEX idx_device_status ON device_info(status);
CREATE INDEX idx_device_group ON device_info(group_id);

-- ============================================================
-- 2. 设备分组表（树形结构）
-- ============================================================
CREATE TABLE IF NOT EXISTS device_group (
    id              BIGSERIAL PRIMARY KEY,
    group_name      VARCHAR(128) NOT NULL,
    parent_id       BIGINT       DEFAULT 0,
    sort_order      INT          DEFAULT 0,
    description     TEXT,
    create_time     TIMESTAMP    NOT NULL DEFAULT now(),
    update_time     TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_group_parent ON device_group(parent_id);

-- ============================================================
-- 3. 网关-子设备关系表
-- ============================================================
CREATE TABLE IF NOT EXISTS gateway_device (
    id              BIGSERIAL PRIMARY KEY,
    gateway_sn      VARCHAR(64) NOT NULL,
    device_sn       VARCHAR(64) NOT NULL,
    bind_time       TIMESTAMP   NOT NULL DEFAULT now(),
    UNIQUE(gateway_sn, device_sn)
);
CREATE INDEX idx_gw_device_gw ON gateway_device(gateway_sn);
CREATE INDEX idx_gw_device_dev ON gateway_device(device_sn);

-- ============================================================
-- 4. 设备采集数据表（按月分区）
-- ============================================================
CREATE TABLE IF NOT EXISTS device_data (
    id              BIGSERIAL,
    device_sn       VARCHAR(64)  NOT NULL,
    data_type       VARCHAR(16)  NOT NULL,
    data_key        VARCHAR(128) NOT NULL,
    numeric_value   DOUBLE PRECISION,
    int_value       BIGINT,
    event_value     TEXT,
    unit            VARCHAR(32),
    quality         SMALLINT     DEFAULT 0,
    collect_time    TIMESTAMP    NOT NULL,
    create_time     TIMESTAMP    NOT NULL DEFAULT now(),
    PRIMARY KEY (id, collect_time)
) PARTITION BY RANGE (collect_time);

DO $$
DECLARE
    v_start DATE := date_trunc('month', now())::DATE;
    v_end   DATE := (date_trunc('month', now()) + INTERVAL '1 month')::DATE;
    v_name  TEXT := 'device_data_' || to_char(now(), 'YYYYMM');
BEGIN
    EXECUTE format('CREATE TABLE IF NOT EXISTS %I PARTITION OF device_data FOR VALUES FROM (%L) TO (%L)', v_name, v_start, v_end);
END
$$;

CREATE INDEX idx_dd_sn ON device_data(device_sn, collect_time);
CREATE INDEX idx_dd_time ON device_data(collect_time);
CREATE INDEX idx_dd_type ON device_data(data_type);

-- ============================================================
-- 5. 设备配置表
-- ============================================================
CREATE TABLE IF NOT EXISTS device_config (
    id              BIGSERIAL PRIMARY KEY,
    device_sn       VARCHAR(64) NOT NULL UNIQUE,
    collect_cycle   INT         DEFAULT 60,
    report_interval INT         DEFAULT 60,
    heartbeat_cycle INT         DEFAULT 30,
    offline_timeout INT         DEFAULT 120,
    config_json     JSONB       DEFAULT '{}',
    create_time     TIMESTAMP   NOT NULL DEFAULT now(),
    update_time     TIMESTAMP   NOT NULL DEFAULT now()
);

-- ============================================================
-- 6. 告警规则表
-- ============================================================
CREATE TABLE IF NOT EXISTS alert_rule (
    id              BIGSERIAL PRIMARY KEY,
    rule_name       VARCHAR(128) NOT NULL,
    device_sn       VARCHAR(64),
    alert_type      VARCHAR(32) NOT NULL,
    data_key        VARCHAR(128),
    operator        VARCHAR(8),
    threshold_value DOUBLE PRECISION,
    alert_level     VARCHAR(8)  NOT NULL DEFAULT 'low',
    enabled         BOOLEAN     NOT NULL DEFAULT true,
    description     TEXT,
    create_time     TIMESTAMP   NOT NULL DEFAULT now(),
    update_time     TIMESTAMP   NOT NULL DEFAULT now()
);
CREATE INDEX idx_ar_device ON alert_rule(device_sn);
CREATE INDEX idx_ar_enabled ON alert_rule(enabled);

-- ============================================================
-- 7. 告警记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS alert_record (
    id              BIGSERIAL PRIMARY KEY,
    rule_id         BIGINT       NOT NULL,
    device_sn       VARCHAR(64)  NOT NULL,
    alert_level     VARCHAR(8)   NOT NULL,
    alert_content   TEXT         NOT NULL,
    trigger_value   DOUBLE PRECISION,
    status          VARCHAR(16)  NOT NULL DEFAULT 'triggered',
    trigger_time    TIMESTAMP    NOT NULL DEFAULT now(),
    confirm_time    TIMESTAMP,
    confirm_by      VARCHAR(64),
    process_time    TIMESTAMP,
    process_by      VARCHAR(64),
    process_note    TEXT,
    close_time      TIMESTAMP,
    close_by        VARCHAR(64),
    create_time     TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_ar_device ON alert_record(device_sn, trigger_time);
CREATE INDEX idx_ar_status ON alert_record(status);
CREATE INDEX idx_ar_level ON alert_record(alert_level);

-- ============================================================
-- 8. 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS user_info (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64)  NOT NULL UNIQUE,
    password        VARCHAR(256) NOT NULL,
    nickname        VARCHAR(64),
    phone           VARCHAR(20),
    email           VARCHAR(128),
    status          SMALLINT     NOT NULL DEFAULT 1,
    create_time     TIMESTAMP    NOT NULL DEFAULT now(),
    update_time     TIMESTAMP    NOT NULL DEFAULT now()
);

-- ============================================================
-- 9. 角色表
-- ============================================================
CREATE TABLE IF NOT EXISTS role_info (
    id              BIGSERIAL PRIMARY KEY,
    role_code       VARCHAR(32)  NOT NULL UNIQUE,
    role_name       VARCHAR(64)  NOT NULL,
    description     TEXT,
    create_time     TIMESTAMP    NOT NULL DEFAULT now()
);

-- ============================================================
-- 10. 用户角色关联表
-- ============================================================
CREATE TABLE IF NOT EXISTS user_role (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL,
    role_id         BIGINT       NOT NULL,
    UNIQUE(user_id, role_id)
);

-- ============================================================
-- 11. 操作审计日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_oper_log (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64),
    oper_type       VARCHAR(32)  NOT NULL,
    oper_module     VARCHAR(64),
    oper_desc       TEXT,
    oper_param      TEXT,
    result          VARCHAR(16)  DEFAULT 'success',
    error_msg       TEXT,
    ip_address      VARCHAR(64),
    create_time     TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX idx_sol_time ON sys_oper_log(create_time);
CREATE INDEX idx_sol_user ON sys_oper_log(username);
