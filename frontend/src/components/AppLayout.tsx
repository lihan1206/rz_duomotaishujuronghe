import { Layout, Menu, Button, Space, Typography, Avatar, theme } from 'antd'
import { BarChart3, ClipboardList, FileWarning, LogOut, ShieldCheck, UserCog, LayoutDashboard } from 'lucide-react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../state/auth'

const { Header, Sider, Content } = Layout

const items = [
  { key: '/dashboard', icon: <LayoutDashboard size={16} />, label: <Link to="/dashboard">总览看板</Link> },
  { key: '/records', icon: <ClipboardList size={16} />, label: <Link to="/records">数据记录</Link> },
  { key: '/alerts', icon: <FileWarning size={16} />, label: <Link to="/alerts">告警中心</Link> },
  { key: '/users', icon: <UserCog size={16} />, label: <Link to="/users">用户管理</Link> },
  { key: '/audits', icon: <ShieldCheck size={16} />, label: <Link to="/audits">审计日志</Link> }
]

export default function AppLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { token: tokenTheme } = theme.useToken()

  return (
    <Layout className="app-shell">
      <Sider width={238} className="app-sider">
        <div className="brand-block">
          <div className="brand-mark">多模态</div>
          <div className="brand-copy">
            <Typography.Title level={4} className="brand-title">多模态数据融合智能监测系统</Typography.Title>
            <Typography.Text className="brand-subtitle">真实数据 · 统一融合 · 风险预警</Typography.Text>
          </div>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={items}
          style={{ background: 'transparent' }}
        />
      </Sider>
      <Layout>
        <Header className="app-header">
          <Space>
            <Avatar style={{ background: '#1677ff' }}>{user?.avatarText || '多'}</Avatar>
            <div>
              <Typography.Text strong>{user?.nickname || '未登录'}</Typography.Text>
              <div className="muted-text">{user?.role || '角色未识别'}</div>
            </div>
          </Space>
          <Space>
            <Button icon={<BarChart3 size={16} />} onClick={() => navigate('/dashboard')}>看板</Button>
            <Button danger icon={<LogOut size={16} />} onClick={logout}>退出登录</Button>
          </Space>
        </Header>
        <Content className="app-content" style={{ background: tokenTheme.colorBgLayout }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}
