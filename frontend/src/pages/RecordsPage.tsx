import { useEffect, useMemo, useState } from 'react'
import { Button, Card, Col, Drawer, Form, Input, InputNumber, message, Row, Select, Space, Table, Tag, Upload } from 'antd'
import type { UploadProps } from 'antd'
import { Plus, Search, Trash2 } from 'lucide-react'
import { apiDelete, apiGet, apiPostForm } from '../api'
import { DeleteConfirm } from '../components/DeleteConfirm'
import type { PageResult, RecordView } from '../types'

type RecordQuery = {
  page: number
  size: number
  dataType?: string
  riskLevel?: string
  keyword?: string
}

type RecordForm = {
  dataType: string
  sourceName: string
  textContent?: string
  sensorTemperature?: number
  sensorHumidity?: number
  sensorLight?: number
  file?: UploadProps['fileList']
}

export default function RecordsPage() {
  const [query, setQuery] = useState<RecordQuery>({ page: 1, size: 10 })
  const [loading, setLoading] = useState(true)
  const [data, setData] = useState<PageResult<RecordView> | null>(null)
  const [drawerOpen, setDrawerOpen] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState<RecordView | null>(null)
  const [deleteLoading, setDeleteLoading] = useState(false)
  const [form] = Form.useForm<RecordForm>()

  const load = () => {
    setLoading(true)
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
      if (value !== undefined && value !== '') params.set(key, String(value))
    })
    apiGet<PageResult<RecordView>>(`/api/data-records?${params.toString()}`)
      .then(setData)
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
  }, [query.page, query.size, query.dataType, query.riskLevel, query.keyword])

  const columns = useMemo(() => [
    { title: '来源', dataIndex: 'sourceName', width: 180 },
    { title: '类型', dataIndex: 'dataType', width: 100 },
    { title: '风险', dataIndex: 'riskLevel', width: 100, render: (value: string) => <Tag color={value === '高风险' ? 'red' : value === '中风险' ? 'orange' : 'green'}>{value}</Tag> },
    { title: '融合结果', dataIndex: 'fusionSummary', ellipsis: true },
    { title: '创建时间', dataIndex: 'createdAt', width: 180, render: (value: string) => new Date(value).toLocaleString('zh-CN') },
    {
      title: '操作',
      width: 140,
      render: (_: unknown, row: RecordView) => (
        <Button danger type="text" icon={<Trash2 size={16} />} onClick={() => setDeleteTarget(row)}>
          删除
        </Button>
      )
    }
  ], [])

  const onCreate = async () => {
    try {
      const values = await form.validateFields()
      const fd = new FormData()
      fd.set('dataType', values.dataType)
      fd.set('sourceName', values.sourceName)
      if (values.textContent) fd.set('textContent', values.textContent)
      if (values.sensorTemperature !== undefined) fd.set('sensorTemperature', String(values.sensorTemperature))
      if (values.sensorHumidity !== undefined) fd.set('sensorHumidity', String(values.sensorHumidity))
      if (values.sensorLight !== undefined) fd.set('sensorLight', String(values.sensorLight))
      const file = values.file?.[0]?.originFileObj
      if (file) fd.set('file', file)
      await apiPostForm('/api/data-records', fd)
      message.success('新增成功')
      setDrawerOpen(false)
      form.resetFields()
      load()
    } catch (error) {
      if (error instanceof Error && error.message) {
        message.error(error.message)
      }
    }
  }

  const confirmDelete = async () => {
    if (!deleteTarget) return
    setDeleteLoading(true)
    try {
      await apiDelete(`/api/data-records/${deleteTarget.id}`)
      message.success('删除成功')
      setDeleteTarget(null)
      load()
    } catch (error) {
      message.error(error instanceof Error ? error.message : '删除失败')
    } finally {
      setDeleteLoading(false)
    }
  }

  return (
    <div className="page-stack">
      <Card className="section-card">
        <Row gutter={12}>
          <Col xs={24} md={6}><Input allowClear placeholder="按关键词搜索" prefix={<Search size={16} />} value={query.keyword} onChange={e => setQuery(prev => ({ ...prev, keyword: e.target.value, page: 1 }))} /></Col>
          <Col xs={24} md={4}>
            <Select
              placeholder="数据类型"
              allowClear
              style={{ width: '100%' }}
              value={query.dataType}
              onChange={value => setQuery(prev => ({ ...prev, dataType: value, page: 1 }))}
              options={[
                { value: 'sensor', label: '传感器' },
                { value: 'text', label: '文本' },
                { value: 'image', label: '图像' },
                { value: 'mixed', label: '融合数据' }
              ]}
            />
          </Col>
          <Col xs={24} md={4}>
            <Select
              placeholder="风险等级"
              allowClear
              style={{ width: '100%' }}
              value={query.riskLevel}
              onChange={value => setQuery(prev => ({ ...prev, riskLevel: value, page: 1 }))}
              options={[
                { value: '低风险', label: '低风险' },
                { value: '中风险', label: '中风险' },
                { value: '高风险', label: '高风险' }
              ]}
            />
          </Col>
          <Col xs={24} md={10}>
            <Space style={{ float: 'right' }}>
              <Button onClick={() => setQuery({ page: 1, size: 10 })}>重置</Button>
              <Button type="primary" icon={<Plus size={16} />} onClick={() => setDrawerOpen(true)}>新增记录</Button>
            </Space>
          </Col>
        </Row>
      </Card>

      <Card className="section-card">
        <Table
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={data?.list || []}
          pagination={{
            current: query.page,
            pageSize: query.size,
            total: data?.total || 0,
            onChange: (page, size) => setQuery(prev => ({ ...prev, page, size }))
          }}
        />
      </Card>

      <Drawer
        title="新增数据记录"
        open={drawerOpen}
        width={560}
        onClose={() => setDrawerOpen(false)}
        destroyOnClose
        extra={<Button type="primary" onClick={onCreate}>保存</Button>}
      >
        <Form layout="vertical" form={form} initialValues={{ dataType: 'sensor' }}>
          <Form.Item name="dataType" label="数据类型" rules={[{ required: true, message: '请选择数据类型' }]}>
            <Select options={[
              { value: 'sensor', label: '传感器' },
              { value: 'text', label: '文本' },
              { value: 'image', label: '图像' },
              { value: 'mixed', label: '融合数据' }
            ]} />
          </Form.Item>
          <Form.Item name="sourceName" label="来源名称" rules={[{ required: true, message: '请输入来源名称' }]}>
            <Input placeholder="例如：机房温湿度传感器" />
          </Form.Item>
          <Form.Item name="textContent" label="文本内容">
            <Input.TextArea rows={4} placeholder="用于文本融合或事件说明" />
          </Form.Item>
          <Row gutter={12}>
            <Col span={8}>
              <Form.Item name="sensorTemperature" label="温度">
                <InputNumber style={{ width: '100%' }} placeholder="℃" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sensorHumidity" label="湿度">
                <InputNumber style={{ width: '100%' }} placeholder="%" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sensorLight" label="光照">
                <InputNumber style={{ width: '100%' }} placeholder="lx" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="file" label="附件上传" valuePropName="fileList" getValueFromEvent={e => Array.isArray(e) ? e : e?.fileList}>
            <Upload beforeUpload={() => false} maxCount={1}>
              <Button>选择文件</Button>
            </Upload>
          </Form.Item>
        </Form>
      </Drawer>

      <DeleteConfirm
        open={Boolean(deleteTarget)}
        title="确认删除这条记录吗"
        description={`删除后记录“${deleteTarget?.sourceName || ''}”将从列表中移除，相关告警也会保留在审计日志中。`}
        loading={deleteLoading}
        onCancel={() => setDeleteTarget(null)}
        onConfirm={confirmDelete}
      />
    </div>
  )
}
