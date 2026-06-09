-- IoT数据采集系统 - 数据库创建脚本
-- 在 PostgreSQL 15 上执行

-- 创建用户（如果不存在）
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'iot') THEN
        CREATE ROLE iot WITH LOGIN PASSWORD 'iot@123456';
    END IF;
END
$$;

-- 创建数据库
SELECT 'CREATE DATABASE iot_data_system OWNER iot ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'iot_data_system')\gexec

\c iot_data_system

-- 启用 uuid 扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
