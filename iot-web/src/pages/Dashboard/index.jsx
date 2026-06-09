import React, { useState, useEffect } from 'react'
import { Row, Col, Card, Statistic, Spin } from 'antd'
import { DesktopOutlined, WifiOutlined, AlertOutlined } from '@ant-design/icons'
import ReactEChartsCore from 'echarts-for-react/lib/core'
import * as echarts from 'echarts/core'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, TitleComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import api from '../../services/api'

echarts.use([LineChart, GridComponent, TooltipComponent, TitleComponent, LegendComponent, CanvasRenderer])

export default function Dashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/dashboard/stats').then(res => { if (res.code === 200) setStats(res.data) }).finally(() => setLoading(false))
  }, [])

  const chartOption = {
    title: { text: '近24小时数据趋势', left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: Array.from({length: 24}, (_, i) => `${i}:00`) },
    yAxis: { type: 'value' },
    series: [
      { name: '模拟量', type: 'line', smooth: true, data: Array.from({length: 24}, () => Math.random() * 100) },
      { name: '数字量', type: 'line', smooth: true, data: Array.from({length: 24}, () => Math.floor(Math.random() * 2)) }
    ]
  }

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '200px auto' }} />

  return (
    <>
      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Card><Statistic title="设备总数" value={stats?.totalDevices || 0} prefix={<DesktopOutlined />} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="在线设备" value={stats?.onlineDevices || 0} suffix={`/ ${stats?.totalDevices || 0}`} prefix={<WifiOutlined />} valueStyle={{ color: '#3f8600' }} /></Card>
        </Col>
        <Col span={8}>
          <Card><Statistic title="今日告警" value={stats?.triggeredAlerts || 0} prefix={<AlertOutlined />} valueStyle={{ color: '#cf1322' }} /></Card>
        </Col>
      </Row>
      <Card><ReactEChartsCore echarts={echarts} option={chartOption} style={{ height: 400 }} /></Card>
    </>
  )
}
