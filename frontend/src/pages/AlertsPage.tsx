import { useEffect, useState } from 'react'
import { Button, Card, Table, Tag, message } from 'antd'
import { apiGet, apiPostJson } from '../api'
import type { AlertView } from '../types'

export default function AlertsPage() {
  const [loading, setLoading] = useState(true)
  const [data, setData] = useState<AlertView[]>([])

  const load = () => {
    setLoading(true)
    apiGet<AlertView[]>('/api/alerts')
      .then(setData)
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
  }, [])

  const handle = async (id: number) => {
    try {
      await apiPostJson(`/api/alerts/${id}/handle`, {})
      message.success('已处理')
      load()
    } catch (error) {
      message.error(error instanceof Error ? error.message : '处理失败')
    }
  }

  return (
    <Card className="section-card">
      <Table
        rowKey="id"
        loading={loading}
        dataSource={data}
        columns={[
          { title: '级别', dataIndex: 'alertLevel', width: 96, render: value => <Tag color={value === '严重' ? 'red' : 'orange'}>{value}</Tag> },
          { title: '记录ID', dataIndex: 'recordId', width: 100 },
          { title: '告警内容', dataIndex: 'message', ellipsis: true },
          { title: '状态', dataIndex: 'handled', width: 100, render: value => <Tag color={value ? 'green' : 'red'}>{value ? '已处理' : '未处理'}</Tag> },
          { title: '时间', dataIndex: 'createdAt', width: 180, render: value => new Date(value).toLocaleString('zh-CN') },
          {
            title: '操作',
            width: 120,
            render: (_: unknown, row: AlertView) => (
              <Button type="link" disabled={row.handled} onClick={() => handle(row.id)}>处理</Button>
            )
          }
        ]}
      />
    </Card>
  )
}
