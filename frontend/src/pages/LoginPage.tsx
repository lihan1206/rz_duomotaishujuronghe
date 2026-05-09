import { Button, Card, Form, Input, Typography, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { apiPostJson } from '../api'
import { useAuth } from '../state/auth'
import type { LoginResponse } from '../types'

type LoginForm = {
  username: string
  password: string
}

export default function LoginPage() {
  const [form] = Form.useForm<LoginForm>()
  const navigate = useNavigate()
  const { login } = useAuth()

  const submit = async (values: LoginForm) => {
    try {
      const data = await apiPostJson<LoginResponse>('/api/auth/login', values)
      login(data.token, data)
      message.success('欢迎回来')
      navigate('/dashboard', { replace: true })
    } catch (error) {
      message.error(error instanceof Error ? error.message : '登录失败')
    }
  }

  return (
    <div className="login-screen">
      <div className="login-copy">
        <Typography.Title level={2} style={{ color: '#fff', marginBottom: 12 }}>多模态数据融合智能监测系统</Typography.Title>
        <Typography.Paragraph style={{ color: 'rgba(255,255,255,0.78)', maxWidth: 440 }}>
          统一接入传感器、文本和文件记录，自动完成基础融合、风险判定和告警归档。
        </Typography.Paragraph>
      </div>
      <Card className="login-card" bordered={false}>
        <Typography.Title level={4} style={{ marginTop: 0 }}>登录系统</Typography.Title>
        <Typography.Text type="secondary">请使用已初始化的账号进入平台</Typography.Text>
        <Form form={form} layout="vertical" style={{ marginTop: 20 }} onFinish={submit}>
          <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input size="large" placeholder="请输入用户名" />
          </Form.Item>
          <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password size="large" placeholder="请输入密码" />
          </Form.Item>
          <Button type="primary" size="large" htmlType="submit" block>
            进入平台
          </Button>
        </Form>
      </Card>
    </div>
  )
}
