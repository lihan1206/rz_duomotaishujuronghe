import { useEffect, useState } from 'react'
import { Card, Table, Tag } from 'antd'
import { apiGet } from '../api'
import type { UserView } from '../types'

export default function UsersPage() {
  const [loading, setLoading] = useState(true)
  const [data, setData] = useState<UserView[]>([])

  useEffect(() => {
    apiGet<UserView[]>('/api/users')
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
          { title: '用户名', dataIndex: 'username' },
          { title: '昵称', dataIndex: 'nickname' },
          { title: '角色', dataIndex: 'role', render: value => <Tag color={value === 'ADMIN' ? 'blue' : 'green'}>{value}</Tag> },
          { title: '状态', dataIndex: 'enabled', render: value => <Tag color={value ? 'green' : 'red'}>{value ? '启用' : '停用'}</Tag> }
        ]}
      />
    </Card>
  )
}
