import React, { useState, useCallback } from 'react'
import { Tabs, Table, Button, Space, Modal, Form, Input, Tag, message, Switch } from 'antd'
import { PlusOutlined } from '@ant-design/icons'
import api from '../../services/api'

function UserTab() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20, total: 0 })
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()

  const fetch = useCallback(async (page = 1, size = 20) => {
    setLoading(true)
    try {
      const res = await api.get('/users', { params: { page, size } })
      if (res.code === 200) { setData(res.data.content); setPagination({ current: page, pageSize: size, total: res.data.totalElements }) }
    } finally { setLoading(false) }
  }, [])

  const columns = [
    { title: '用户名', dataIndex: 'username' },
    { title: '昵称', dataIndex: 'nickname' },
    { title: '手机', dataIndex: 'phone', render: v => v || '-' },
    { title: '邮箱', dataIndex: 'email', render: v => v || '-' },
    { title: '状态', dataIndex: 'status', render: v => <Tag color={v === 1 ? 'green' : 'red'}>{v === 1 ? '启用' : '禁用'}</Tag> },
    { title: '操作', key: 'action', render: (_, r) => (
        <Space>
          <Button type="link" onClick={() => api.put(`/users/${r.id}/reset-pwd`).then(() => message.success('已重置为123456'))}>重置密码</Button>
          <Button type="link" danger={r.status === 1} onClick={() => api.put(`/users/${r.id}/toggle-status`).then(fetch)}>
            {r.status === 1 ? '禁用' : '启用'}</Button>
        </Space>
      )},
  ]

  const createUser = async () => {
    const values = await form.validateFields()
    await api.post('/users', values)
    setModalOpen(false); form.resetFields(); fetch()
  }

  return (
    <>
      <Button type="primary" icon={<PlusOutlined />} onClick={() => setModalOpen(true)} style={{ marginBottom: 16 }}>新增用户</Button>
      <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
        pagination={{ ...pagination, showSizeChanger: true, showTotal: t => `共 ${t} 条` }}
        onChange={p => fetch(p.current, p.pageSize)} />
      <Modal title="新增用户" open={modalOpen} onOk={createUser} onCancel={() => setModalOpen(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="username" label="用户名" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="nickname" label="昵称"><Input /></Form.Item>
          <Form.Item name="phone" label="手机"><Input /></Form.Item>
          <Form.Item name="email" label="邮箱"><Input /></Form.Item>
        </Form>
      </Modal>
    </>
  )
}

function LogTab() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20, total: 0 })

  const fetch = useCallback(async (page = 1, size = 20) => {
    setLoading(true)
    try {
      const res = await api.get('/logs', { params: { page, size } })
      if (res.code === 200) { setData(res.data.content); setPagination({ current: page, pageSize: size, total: res.data.totalElements }) }
    } finally { setLoading(false) }
  }, [])

  const columns = [
    { title: '用户', dataIndex: 'username' },
    { title: '操作类型', dataIndex: 'operType' },
    { title: '描述', dataIndex: 'operDesc' },
    { title: '结果', dataIndex: 'result' },
    { title: '时间', dataIndex: 'createTime', render: v => v && new Date(v).toLocaleString() },
  ]

  return (
    <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
      pagination={{ ...pagination, showSizeChanger: true, showTotal: t => `共 ${t} 条` }}
      onChange={p => fetch(p.current, p.pageSize)} />
  )
}

export default function System() {
  const items = [
    { key: 'users', label: '用户管理', children: <UserTab /> },
    { key: 'logs', label: '操作日志', children: <LogTab /> },
  ]
  return <Tabs items={items} />
}
