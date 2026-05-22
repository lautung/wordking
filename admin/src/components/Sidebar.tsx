import { Layout, Menu, Button } from 'antd'
import {
  DashboardOutlined,
  UserOutlined,
  BookOutlined,
  PlayCircleOutlined,
  LogoutOutlined,
} from '@ant-design/icons'
import { useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const { Sider } = Layout

const menuItems = [
  { key: '/dashboard', icon: <DashboardOutlined />, label: 'Dashboard' },
  { key: '/users', icon: <UserOutlined />, label: 'Users' },
  { key: '/words', icon: <BookOutlined />, label: 'Words' },
  { key: '/scenarios', icon: <PlayCircleOutlined />, label: 'Scenarios' },
]

export default function Sidebar() {
  const navigate = useNavigate()
  const location = useLocation()
  const { user, logout } = useAuth()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <Sider theme="dark" width={200}>
      <div
        style={{
          height: 64,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#fff',
          fontSize: 20,
          fontWeight: 'bold',
        }}
      >
        WordKing Admin
      </div>
      <Menu
        theme="dark"
        mode="inline"
        selectedKeys={[location.pathname]}
        items={menuItems}
        onClick={({ key }) => navigate(key)}
      />
      <div
        style={{
          position: 'absolute',
          bottom: 0,
          width: '100%',
          padding: '12px 16px',
          borderTop: '1px solid #303030',
        }}
      >
        {user && (
          <div style={{ color: '#fff', marginBottom: 8, fontSize: 13 }}>
            <UserOutlined /> {user.displayName}
          </div>
        )}
        <Button
          type="text"
          icon={<LogoutOutlined />}
          onClick={handleLogout}
          style={{ color: '#fff', width: '100%', textAlign: 'left' }}
        >
          Logout
        </Button>
      </div>
    </Sider>
  )
}
