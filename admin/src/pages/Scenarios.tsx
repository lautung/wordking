import { useEffect, useState } from 'react'
import { Table, Tag } from 'antd'
import type { ColumnsType } from 'antd/es/table'
import { getScenarios } from '../api/services'
import type { ScenarioDto, PageResponse } from '../api/types'

const columns: ColumnsType<ScenarioDto> = [
  { title: 'Title', dataIndex: 'title', key: 'title' },
  { title: 'Description', dataIndex: 'description', key: 'description' },
  {
    title: 'Difficulty',
    dataIndex: 'difficulty',
    key: 'difficulty',
    width: 140,
    render: (d: string) => {
      const color = d === 'BEGINNER' ? 'green' : d === 'INTERMEDIATE' ? 'orange' : 'red'
      return <Tag color={color}>{d}</Tag>
    },
  },
]

export default function Scenarios() {
  const [data, setData] = useState<ScenarioDto[]>([])
  const [loading, setLoading] = useState(false)
  const [page, setPage] = useState(0)
  const [pageSize] = useState(20)
  const [total, setTotal] = useState(0)

  const fetchData = async (p = page) => {
    setLoading(true)
    try {
      const res: PageResponse<ScenarioDto> = await getScenarios({ page: p, size: pageSize })
      setData(res.content)
      setTotal(res.totalElements)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData(0)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  return (
    <div>
      <h2>Scenarios</h2>
      <Table<ScenarioDto>
        columns={columns}
        dataSource={data}
        rowKey="id"
        loading={loading}
        pagination={{
          current: page + 1,
          pageSize,
          total,
          onChange: (p) => {
            setPage(p - 1)
            fetchData(p - 1)
          },
        }}
      />
    </div>
  )
}
