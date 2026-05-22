import { Card, Descriptions, Spin } from 'antd'
import { useAuth } from '../context/AuthContext'

export default function Users() {
  const { user, loading } = useAuth()

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />

  return (
    <div>
      <h2>Users</h2>
      {user && (
        <Card title="Current User" style={{ maxWidth: 600 }}>
          <Descriptions column={1}>
            <Descriptions.Item label="ID">{user.id}</Descriptions.Item>
            <Descriptions.Item label="Email">{user.email}</Descriptions.Item>
            <Descriptions.Item label="Display Name">{user.displayName}</Descriptions.Item>
            <Descriptions.Item label="Native Language">{user.nativeLanguage}</Descriptions.Item>
            <Descriptions.Item label="Level">{user.level}</Descriptions.Item>
            <Descriptions.Item label="Created">{user.createdAt}</Descriptions.Item>
          </Descriptions>
        </Card>
      )}
    </div>
  )
}
