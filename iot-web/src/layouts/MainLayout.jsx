import React, { useState } from 'react'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { Layout, Menu, Button, theme } from 'antd'
import { DashboardOutlined, DesktopOutlined, SearchOutlined, AlertOutlined, SettingOutlined, LogoutOutlined } from '@ant-design/icons'

const { Header, Sider, Content } = Layout

export default function MainLayout() {
  const [collapsed, setCollapsed] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const { token: { colorBgContainer } } = theme.useToken()

  const menuItems = [
    { key: '/dashboard', icon: <DashboardOutlined />, label: '仪表盘' },
    { key: '/devices', icon: <DesktopOutlined />, label: '设备管理' },
    { key: '/data', icon: <SearchOutlined />, label: '数据溯源' },
    { key: '/alerts', icon: <AlertOutlined />, label: '告警中心' },
    { key: '/system', icon: <SettingOutlined />, label: '系统管理' },
  ]

  const logout = () => { localStorage.clear(); navigate('/login') }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={setCollapsed}>
        <div style={{ height: 48, margin: 16, color: '#fff', fontSize: collapsed ? 12 : 18, fontWeight: 'bold', textAlign: 'center', lineHeight: '48px', whiteSpace: 'nowrap', overflow: 'hidden' }}>
          {collapsed ? 'IoT' : '物联网数据采集'}
        </div>
        <Menu theme="dark" selectedKeys={[location.pathname]} mode="inline" items={menuItems} onClick={({ key }) => navigate(key)} />
      </Sider>
      <Layout>
        <Header style={{ padding: '0 24px', background: colorBgContainer, display: 'flex', justifyContent: 'flex-end', alignItems: 'center' }}>
          <span style={{ marginRight: 16 }}>{localStorage.getItem('nickname') || 'admin'}</span>
          <Button type="text" icon={<LogoutOutlined />} onClick={logout}>退出</Button>
        </Header>
        <Content style={{ margin: 16 }}><Outlet /></Content>
      </Layout>
    </Layout>
  )
}
