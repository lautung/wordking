import { useEffect, useState } from 'react'
import { Button, Form, Input, Modal, Select, Table, Tag, message } from 'antd'
import type { ColumnsType } from 'antd/es/table'
import { PlusOutlined } from '@ant-design/icons'
import { getWords, createWord } from '../api/services'
import type { WordDto, PageResponse } from '../api/types'

const LEVELS = ['HSK1', 'HSK2', 'HSK3', 'HSK4', 'HSK5', 'HSK6']

const levelColor: Record<string, string> = {
  HSK1: 'green',
  HSK2: 'cyan',
  HSK3: 'blue',
  HSK4: 'orange',
  HSK5: 'red',
  HSK6: 'purple',
}

const columns: ColumnsType<WordDto> = [
  { title: 'Chinese', dataIndex: 'chinese', key: 'chinese', width: 120 },
  { title: 'Pinyin', dataIndex: 'pinyin', key: 'pinyin', width: 140 },
  { title: 'English', dataIndex: 'english', key: 'english' },
  {
    title: 'Level',
    dataIndex: 'level',
    key: 'level',
    width: 100,
    render: (level: string) => <Tag color={levelColor[level] ?? 'default'}>{level}</Tag>,
    sorter: (a, b) => LEVELS.indexOf(a.level) - LEVELS.indexOf(b.level),
  },
  { title: 'Category', dataIndex: 'category', key: 'category', width: 140 },
]

export default function Words() {
  const [data, setData] = useState<WordDto[]>([])
  const [loading, setLoading] = useState(false)
  const [page, setPage] = useState(0)
  const [pageSize] = useState(20)
  const [total, setTotal] = useState(0)
  const [levelFilter, setLevelFilter] = useState<string | undefined>()
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()
  const [submitting, setSubmitting] = useState(false)

  const fetchData = async (p = page, lvl = levelFilter) => {
    setLoading(true)
    try {
      const res: PageResponse<WordDto> = await getWords({
        page: p,
        size: pageSize,
        level: lvl,
      })
      setData(res.content)
      setTotal(res.totalElements)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData(0, levelFilter)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [levelFilter])

  const handleCreate = async () => {
    const values = await form.validateFields()
    setSubmitting(true)
    try {
      await createWord(values)
      message.success('Word created')
      setModalOpen(false)
      form.resetFields()
      fetchData(0)
    } catch {
      message.error('Failed to create word')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>Words</h2>
        <div style={{ display: 'flex', gap: 8 }}>
          <Select
            placeholder="Filter by level"
            allowClear
            style={{ width: 140 }}
            options={LEVELS.map((l) => ({ label: l, value: l }))}
            onChange={(val) => {
              setLevelFilter(val)
              setPage(0)
            }}
          />
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setModalOpen(true)}>
            Add Word
          </Button>
        </div>
      </div>

      <Table<WordDto>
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

      <Modal
        title="Add Word"
        open={modalOpen}
        onOk={handleCreate}
        onCancel={() => setModalOpen(false)}
        confirmLoading={submitting}
        destroyOnHidden
      >
        <Form form={form} layout="vertical">
          <Form.Item name="chinese" label="Chinese" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="pinyin" label="Pinyin" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="english" label="English" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="level" label="Level" rules={[{ required: true }]}>
            <Select options={LEVELS.map((l) => ({ label: l, value: l }))} />
          </Form.Item>
          <Form.Item name="category" label="Category">
            <Input />
          </Form.Item>
          <Form.Item name="exampleCn" label="Example (Chinese)">
            <Input />
          </Form.Item>
          <Form.Item name="exampleEn" label="Example (English)">
            <Input />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
