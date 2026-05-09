import { Button, Modal, Space, Typography } from 'antd'
import { AlertTriangle } from 'lucide-react'

export function DeleteConfirm({
  open,
  title,
  description,
  loading,
  onCancel,
  onConfirm
}: {
  open: boolean
  title: string
  description: string
  loading?: boolean
  onCancel: () => void
  onConfirm: () => void
}) {
  return (
    <Modal
      open={open}
      footer={null}
      centered
      closable={false}
      width={420}
      onCancel={onCancel}
      destroyOnHidden
    >
      <Space direction="vertical" size={16} style={{ width: '100%' }}>
        <Space align="start">
          <div className="danger-badge">
            <AlertTriangle size={18} />
          </div>
          <div>
            <Typography.Title level={4} style={{ marginBottom: 8 }}>{title}</Typography.Title>
            <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>{description}</Typography.Paragraph>
          </div>
        </Space>
        <Space style={{ justifyContent: 'flex-end', width: '100%' }}>
          <Button onClick={onCancel}>先不删</Button>
          <Button danger loading={loading} onClick={onConfirm}>确认删除</Button>
        </Space>
      </Space>
    </Modal>
  )
}
