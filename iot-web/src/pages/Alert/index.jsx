import React, { useState, useCallback } from 'react'
import { Table, Form, Select, Space, Button, Tag, Modal, Input, message } from 'antd'
import { SearchOutlined, CheckOutlined, ToolOutlined, CloseOutlined } from '@ant-design/icons'
import api from '../../services/api'

const levelColor = { low: 'blue', medium: 'orange', high: 'red' }
const statusColor = { triggered: 'red', confirmed: 'orange', processed: 'blue', closed: 'default' }
const statusLabel = { triggered: '已触发', confirmed: '已确认', processed: '已处理', closed: '已关闭' }

export default function Alert() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20, total: 0 })
  const [detailOpen, setDetailOpen] = useState(false)
  const [selected, setSelected] = useState(null)
  const [note, setNote] = useState('')
  const [form] = Form.useForm()

  const fetch = useCallback(async (page = 1, size = 20) => {
    const values = form.getFieldsValue()
    setLoading(true)
    try {
      const params = { page, size, deviceSn: values.deviceSn, alertLevel: values.alertLevel, status: values.status }
      const res = await api.get('/alerts', { params })
      if (res.code === 200) { setData(res.data.content); setPagination({ current: page, pageSize: size, total: res.data.totalElements }) }
    } finally { setLoading(false) }
  }, [form])

  const action = async (id, type) => {
    if (type === 'process') await api.put(`/alerts/${id}/process?note=${encodeURIComponent(note)}`)
    else if (type === 'confirm') await api.put(`/alerts/${id}/confirm`)
    else if (type === 'close') await api.put(`/alerts/${id}/close`)
    message.success('操作成功')
    setDetailOpen(false); setNote(''); fetch()
  }

  const columns = [
    { title: '设备SN', dataIndex: 'deviceSn' },
    { title: '告警级别', dataIndex: 'alertLevel', render: v => <Tag color={levelColor[v]}>{v === 'low' ? '低' : v === 'medium' ? '中' : '高'}</Tag> },
    { title: '告警内容', dataIndex: 'alertContent', ellipsis: true },
    { title: '触发值', dataIndex: 'triggerValue' },
    { title: '状态', dataIndex: 'status', render: v => <Tag color={statusColor[v]}>{statusLabel[v]}</Tag> },
    { title: '触发时间', dataIndex: 'triggerTime', render: v => v && new Date(v).toLocaleString() },
    { title: '操作', key: 'action', render: (_, r) => (
        <Button type="link" onClick={() => { setSelected(r); setDetailOpen(true) }}>详情</Button>
      )},
  ]

  return (
    <>
      <Form form={form} layout="inline" style={{ marginBottom: 16 }}>
        <Form.Item name="deviceSn"><Input placeholder="设备SN" style={{ width: 150 }} /></Form.Item>
        <Form.Item name="alertLevel">
          <Select placeholder="告警级别" allowClear style={{ width: 120 }}
            options={[{ label: '低', value: 'low' }, { label: '中', value: 'medium' }, { label: '高', value: 'high' }]} />
        </Form.Item>
        <Form.Item name="status">
          <Select placeholder="状态" allowClear style={{ width: 120 }}
            options={[{ label: '已触发', value: 'triggered' }, { label: '已确认', value: 'confirmed' }, { label: '已处理', value: 'processed' }, { label: '已关闭', value: 'closed' }]} />
        </Form.Item>
        <Form.Item><Button type="primary" icon={<SearchOutlined />} onClick={() => fetch()}>查询</Button></Form.Item>
      </Form>
      <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
        pagination={{ ...pagination, showSizeChanger: true, showTotal: t => `共 ${t} 条` }}
        onChange={p => fetch(p.current, p.pageSize)} />
      <Modal title="告警详情" open={detailOpen} onCancel={() => setDetailOpen(false)} footer={null}>
        {selected && (
          <>
            <p><strong>设备：</strong>{selected.deviceSn}</p>
            <p><strong>级别：</strong><Tag color={levelColor[selected.alertLevel]}>{selected.alertLevel}</Tag></p>
            <p><strong>内容：</strong>{selected.alertContent}</p>
            <p><strong>状态：</strong><Tag color={statusColor[selected.status]}>{statusLabel[selected.status]}</Tag></p>
            <p><strong>触发时间：</strong>{selected.triggerTime && new Date(selected.triggerTime).toLocaleString()}</p>
            <Space style={{ marginTop: 16 }}>
              {selected.status === 'triggered' && <Button type="primary" icon={<CheckOutlined />} onClick={() => action(selected.id, 'confirm')}>确认</Button>}
              {(selected.status === 'triggered' || selected.status === 'confirmed') && (
                <>
                  <Input.TextArea rows={2} placeholder="处理备注" value={note} onChange={e => setNote(e.target.value)} style={{ width: 200 }} />
                  <Button icon={<ToolOutlined />} onClick={() => action(selected.id, 'process')}>处理</Button>
                </>
              )}
              <Button icon={<CloseOutlined />} onClick={() => action(selected.id, 'close')}>关闭</Button>
            </Space>
          </>
        )}
      </Modal>
    </>
  )
}


