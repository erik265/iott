-- IoT数据采集系统 - 初始数据
\c iot_data_system

INSERT INTO role_info (role_code, role_name, description) VALUES
('admin',    '管理员', '系统管理员，拥有全部权限'),
('operator', '操作员', '设备管理与告警处理权限'),
('viewer',   '访客',   '仅查看权限')
ON CONFLICT (role_code) DO NOTHING;

-- 初始管理员: admin / admin123 (BCrypt)
INSERT INTO user_info (username, password, nickname, status) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '系统管理员', 1)
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM user_info u, role_info r
WHERE u.username = 'admin' AND r.role_code = 'admin'
AND NOT EXISTS (SELECT 1 FROM user_role ur WHERE ur.user_id = u.id AND ur.role_id = r.id);

INSERT INTO device_group (group_name, parent_id, sort_order, description) VALUES
('默认分组', 0, 1, '系统默认根分组')
ON CONFLICT DO NOTHING;
