import { useEffect, useState } from 'react'
import { Card, Col, Row, Statistic, Spin } from 'antd'
import { BookOutlined, PlayCircleOutlined } from '@ant-design/icons'
import { getWords, getScenarios } from '../api/services'

export default function Dashboard() {
  const [wordsCount, setWordsCount] = useState<number | null>(null)
  const [scenariosCount, setScenariosCount] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      getWords({ page: 0, size: 1 }),
      getScenarios({ page: 0, size: 1 }),
    ])
      .then(([words, scenarios]) => {
        setWordsCount(words.totalElements)
        setScenariosCount(scenarios.totalElements)
      })
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />

  return (
    <div>
      <h2>Dashboard</h2>
      <Row gutter={16}>
        <Col span={6}>
          <Card>
            <Statistic title="Total Words" value={wordsCount ?? 0} prefix={<BookOutlined />} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="Scenarios" value={scenariosCount ?? 0} prefix={<PlayCircleOutlined />} />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
