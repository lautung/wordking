import { useState, useEffect } from 'react'
import { exploreApi } from '../api/services'
import type { ExploreTodayDto } from '../api/types'

export default function Explore() {
  const [today, setToday] = useState<ExploreTodayDto | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const load = async () => {
      try {
        const data = await exploreApi.getToday()
        setToday(data)
      } catch (err: unknown) {
        const msg = err instanceof Error ? err.message : 'Failed to load today\'s content'
        setError(msg)
      } finally {
        setIsLoading(false)
      }
    }
    load()
  }, [])

  if (isLoading) {
    return (
      <div className="max-w-3xl mx-auto py-16 px-4 text-center text-gray-400">
        Loading today's exploration...
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-3xl mx-auto py-16 px-4 text-center text-red-500">
        {error}
      </div>
    )
  }

  if (!today) {
    return (
      <div className="max-w-3xl mx-auto py-16 px-4 text-center text-gray-400">
        No content available for today.
      </div>
    )
  }

  return (
    <div className="max-w-3xl mx-auto py-8 px-4">
      <h1 className="text-2xl font-bold mb-2">Explore Today</h1>
      <p className="text-gray-500 mb-6">{today.date}</p>

      {today.imageUrl && (
        <img
          src={today.imageUrl}
          alt={today.title}
          className="w-full h-48 object-cover rounded-lg mb-6"
        />
      )}

      <div className="border rounded-lg p-6 mb-6">
        <h2 className="text-xl font-semibold mb-3">{today.title}</h2>
        <p className="text-gray-700 mb-3">{today.content}</p>
        {today.contentCn && (
          <p className="text-gray-500 text-lg">{today.contentCn}</p>
        )}
      </div>

      {today.words.length > 0 && (
        <div>
          <h3 className="text-lg font-semibold mb-3">Related Words</h3>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
            {today.words.map((word) => (
              <div key={word.id} className="border rounded-lg p-4 text-center">
                <div className="text-2xl mb-1">{word.chinese}</div>
                <div className="text-sm text-gray-500">{word.pinyin}</div>
                <div className="text-sm text-gray-400">{word.english}</div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
