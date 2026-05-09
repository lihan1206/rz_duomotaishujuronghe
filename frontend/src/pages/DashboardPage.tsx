import { useEffect, useMemo, useRef, useState } from 'react'
import { Card, Col, Row, Statistic, Table, Tag, Typography, Spin } from 'antd'
import * as echarts from 'echarts'
import { apiGet } from '../api'
import type { DashboardSummary } from '../types'

export default function DashboardPage() {
  const [data, setData] = useState<DashboardSummary | null>(null)
  const [loading, setLoading] = useState(true)
  const chartRef = useRef<HTMLDivElement | null>(null)

  useEffect(() => {
    apiGet<DashboardSummary>('/api/dashboard/summary')
      .then(setData)
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!data || !chartRef.current) return
    const chart = echarts.init(chartRef.current)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 36, right: 18, top: 24, bottom: 28 },
      xAxis: { type: 'category', data: data.trend.map(item => item.date) },
      yAxis: { type: 'value' },
      series: [{
        type: 'line',
        smooth: true,
        data: data.trend.map(item => item.value),
        areaStyle: {}
      }]
    })
    const resize = () => chart.resize()
    window.addEventListener('resize', resize)
    return () => {
      window.removeEventListener('resize', resize)
      chart.dispose()
    }
  }, [data])

  const riskItems = useMemo(() => Object.entries(data?.riskCount || {}), [data])

  if (loading) {
    return <div className="page-loading"><Spin size="large" /></div>
  }

  return (
    <div className="page-stack">
      <Row gutter={[16, 16]}>
        <Col xs={24} md={8}><Card><Statistic title="总记录数" value={data?.totalRecords || 0} /></Card></Col>
        <Col xs={24} md={8}><Card><Statistic title="今日新增" value={data?.todayRecords || 0} /></Card></Col>
        <Col xs={24} md={8}><Card><Statistic title="未处理告警" value={data?.unhandledAlerts || 0} valueStyle={{ color: '#cf1322' }} /></Card></Col>
      </Row>

      <Card title="近七日记录趋势" className="section-card">
        <div ref={chartRef} style={{ height: 320 }} />
      </Card>

      <Row gutter={[16, 16]}>
        <Col xs={24} lg={12}>
          <Card title="风险分布" className="section-card">
            <Row gutter={12}>
              {riskItems.map(([key, value]) => (
                <Col span={8} key={key}>
                  <Card size="small">
                    <Typography.Text type="secondary">{key}</Typography.Text>
                    <div className="big-number">{value as number}</div>
                  </Card>
                </Col>
              ))}
            </Row>
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="最近告警" className="section-card">
            <Table
              rowKey="id"
              pagination={false}
              size="small"
              dataSource={data?.latestAlerts || []}
              columns={[
                { title: '级别', dataIndex: 'alertLevel', width: 96, render: value => <Tag color={value === '严重' ? 'red' : 'orange'}>{value}</Tag> },
                { title: '内容', dataIndex: 'message', ellipsis: true },
                { title: '状态', dataIndex: 'handled', width: 88, render: value => <Tag color={value ? 'green' : 'red'}>{value ? '已处理' : '未处理'}</Tag> }
              ]}
            />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
