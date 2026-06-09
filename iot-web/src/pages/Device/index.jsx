import React, { useState, useEffect, useCallback } from 'react'
import { Table, Button, Space, Modal, Form, Input, Select, Tag, message, Row, Col } from 'antd'
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons'
import api from '../../services/api'

const statusColor = { online: 'green', offline: 'red' }

export default function Device() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20, total: 0 })
  const [form] = Form.useForm()
  const [searchForm] = Form.useForm()

  const fetch = useCallback(async (page = 1, size = 20) => {
    setLoading(true)
    try {
      const params = { page, size }
      const res = await api.get('/devices', { params })
      if (res.code === 200) {
        setData(res.data.content)
        setPagination({ current: page, pageSize: size, total: res.data.totalElements })
      }
    } finally { setLoading(false) }
  }, [])

  useEffect(() => { fetch() }, [fetch])

  const columns = [
    { title: '设备SN', dataIndex: 'deviceSn', key: 'deviceSn' },
    { title: '设备名称', dataIndex: 'deviceName', key: 'deviceName' },
    { title: '类型', dataIndex: 'deviceType', key: 'deviceType', render: v => v === 'gateway' ? <Tag color="blue">网关</Tag> : <Tag>设备</Tag> },
    { title: '协议', dataIndex: 'protocol', key: 'protocol', render: v => <Tag>{v?.toUpperCase()}</Tag> },
    { title: '状态', dataIndex: 'status', key: 'status', render: v => <Tag color={statusColor[v]}>{v === 'online' ? '在线' : '离线'}</Tag> },
    { title: '制造商', dataIndex: 'manufacturer', key: 'manufacturer' },
    { title: '操作', key: 'action', render: (_, r) => (
        <Space>
          <Button type="link" onClick={() => { setEditing(r); form.setFieldsValue(r); setModalOpen(true) }}>编辑</Button>
          <Button type="link" danger onClick={() => { api.delete(`/devices/${r.id}`).then(() => fetch()) }}>删除</Button>
        </Space>
      )},
  ]

  const onSubmit = async () => {
    const values = await form.validateFields()
    if (editing) { await api.put(`/devices/${editing.id}`, values) }
    else { await api.post('/devices', values) }
    setModalOpen(false); form.resetFields(); setEditing(null); fetch()
  }

  return (
    <>
      <Space style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => { setEditing(null); form.resetFields(); setModalOpen(true) }}>新增设备</Button>
        <Button icon={<ReloadOutlined />} onClick={() => fetch()}>刷新</Button>
      </Space>
      <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
        pagination={{ ...pagination, showSizeChanger: true, showTotal: t => `共 ${t} 条` }}
        onChange={p => fetch(p.current, p.pageSize)} />
      <Modal title={editing ? '编辑设备' : '新增设备'} open={modalOpen} onOk={onSubmit} onCancel={() => setModalOpen(false)} width={600}>
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}><Form.Item name="deviceSn" label="设备SN" rules={[{ required: true }]}><Input disabled={!!editing} /></Form.Item></Col>
            <Col span={12}><Form.Item name="deviceName" label="设备名称" rules={[{ required: true }]}><Input /></Form.Item></Col>
            <Col span={12}><Form.Item name="deviceType" label="设备类型" rules={[{ required: true }]}>
              <Select options={[{ label: '设备', value: 'device' }, { label: '网关', value: 'gateway' }]} /></Form.Item></Col>
            <Col span={12}><Form.Item name="protocol" label="协议" rules={[{ required: true }]}>
              <Select options={[{ label: 'MQTT', value: 'mqtt' }, { label: 'Modbus', value: 'modbus' }, { label: 'HTTP', value: 'http' }]} /></Form.Item></Col>
            <Col span={12}><Form.Item name="manufacturer" label="制造商"><Input /></Form.Item></Col>
            <Col span={12}><Form.Item name="model" label="型号"><Input /></Form.Item></Col>
            <Col span={24}><Form.Item name="description" label="描述"><Input.TextArea rows={2} /></Form.Item></Col>
          </Row>
        </Form>
      </Modal>
    </>
  )
}
