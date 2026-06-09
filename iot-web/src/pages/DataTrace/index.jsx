import React, { useState, useCallback, useEffect } from 'react'
import { Table, Form, Input, Select, DatePicker, Button, Space, Tag } from 'antd'
import { SearchOutlined, DownloadOutlined } from '@ant-design/icons'
import api from '../../services/api'

const { RangePicker } = DatePicker

export default function DataTrace() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 20, total: 0 })
  const [deviceMap, setDeviceMap] = useState({})
  const [form] = Form.useForm()

  useEffect(() => {
    api.get('/devices', { params: { page: 1, size: 999 } }).then(res => {
      if (res.code === 200) {
        const list = res.data.content || res.data || []
        const map = {}
        list.forEach(d => { map[d.deviceSn] = d.deviceName })
        setDeviceMap(map)
      }
    }).catch(() => {})
  }, [])

  const fetch = useCallback(async (page = 1, size = 20) => {
    const values = form.getFieldsValue()
    setLoading(true)
    try {
      const params = { page, size, dataType: values.dataType, dataKey: values.dataKey }
      if (values.deviceSn) params.deviceSn = values.deviceSn
      if (values.timeRange) {
        params.startTime = values.timeRange[0]?.format('YYYY-MM-DD HH:mm:ss')
        params.endTime = values.timeRange[1]?.format('YYYY-MM-DD HH:mm:ss')
      }
      const res = await api.get('/data', { params })
      if (res.code === 200) { setData(res.data.content); setPagination({ current: page, pageSize: size, total: res.data.totalElements }) }
    } finally { setLoading(false) }
  }, [form])

  const columns = [
    { title: '\u8bbe\u5907\u540d\u79f0', dataIndex: 'deviceSn', render: sn => deviceMap[sn] || sn },
    { title: '\u8bbe\u5907SN', dataIndex: 'deviceSn' },
    { title: '\u6570\u636e\u7c7b\u578b', dataIndex: 'dataType', render: v => <Tag>{v === 'analog' ? '\u6a21\u62df\u91cf' : v === 'digital' ? '\u6570\u5b57\u91cf' : '\u4e8b\u4ef6'}</Tag> },
    { title: '\u6570\u636e\u6307\u6807', dataIndex: 'dataKey' },
    { title: '\u6570\u503c', key: 'val', render: (_, r) => r.numericValue ?? r.intValue ?? r.eventValue ?? '-' },
    { title: '\u5355\u4f4d', dataIndex: 'unit', render: v => v || '-' },
    { title: '\u91c7\u96c6\u65f6\u95f4', dataIndex: 'collectTime', render: v => v && new Date(v).toLocaleString() },
  ]

  return (
    <>
      <Form form={form} layout="inline" style={{ marginBottom: 16 }}>
        <Form.Item name="deviceSn"><Input placeholder={'\u8bbe\u5907SN'} allowClear style={{ width: 150 }} /></Form.Item>
        <Form.Item name="dataType">
          <Select placeholder={'\u6570\u636e\u7c7b\u578b'} allowClear style={{ width: 120 }}
            options={[{ label: '\u6a21\u62df\u91cf', value: 'analog' }, { label: '\u6570\u5b57\u91cf', value: 'digital' }, { label: '\u4e8b\u4ef6', value: 'event' }]} />
        </Form.Item>
        <Form.Item name="dataKey"><Input placeholder={'\u6307\u6807\u540d'} allowClear style={{ width: 120 }} /></Form.Item>
        <Form.Item name="timeRange"><RangePicker showTime /></Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" icon={<SearchOutlined />} onClick={() => fetch()}>{'\u67e5\u8be2'}</Button>
            <Button icon={<DownloadOutlined />}>{'\u5bfc\u51fa'}</Button>
          </Space>
        </Form.Item>
      </Form>
      <Table rowKey="id" columns={columns} dataSource={data} loading={loading}
        pagination={{ ...pagination, showSizeChanger: true, showTotal: t => '\u5171 ' + t + ' \u6761' }}
        onChange={p => fetch(p.current, p.pageSize)} />
    </>
  )
}