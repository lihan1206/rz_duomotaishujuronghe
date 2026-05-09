import { useEffect, useState } from 'react'
import { Card, Table } from 'antd'
import { apiGet } from '../api'
import type { AuditView } from '../types'

export default function AuditsPage() {
  const [loading, setLoading] = useState(true)
  const [data, setData] = useState<AuditView[]>([])

  useEffect(() => {
    apiGet<AuditView[]>('/api/audits')
      .then(setData)
      .finally(() => setLoading(false))
  }, [])

  return (
    <Card className="section-card">
      <Table
        rowKey="id"
        loading={loading}
        dataSource={data}
        columns={[
          { title: '操作者', dataIndex: 'username', width: 120 },
          { title: '动作', dataIndex: 'actionType', width: 120 },
          { title: '目标类型', dataIndex: 'targetType', width: 120 },
          { title: '目标ID', dataIndex: 'targetId', width: 120 },
          { title: '详情', dataIndex: 'detail', ellipsis: true },
          { title: '时间', dataIndex: 'createdAt', width: 180, render: value => new Date(value).toLocaleString('zh-CN') }
        ]}
      />
    </Card>
  )
}
