import { useState, useEffect, useCallback } from 'react'
import { practiceApi, progressApi } from '../api/services'
import type { QuestionDto } from '../api/types'

type Rating = 'wrong' | 'hard' | 'good' | 'easy'

const RATING_MAP: Record<Rating, { familiarity: number; correct: boolean }> = {
  wrong: { familiarity: 0, correct: false },
  hard: { familiarity: 1, correct: false },
  good: { familiarity: 2, correct: true },
  easy: { familiarity: 3, correct: true },
}

export default function Review() {
  const [sessionId, setSessionId] = useState<string | null>(null)
  const [questions, setQuestions] = useState<QuestionDto[]>([])
  const [currentIndex, setCurrentIndex] = useState(0)
  const [showAnswer, setShowAnswer] = useState(false)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [completed, setCompleted] = useState(false)
  const [results, setResults] = useState({ correct: 0, total: 0 })

  // Start a review session
  useEffect(() => {
    const startSession = async () => {
      try {
        const session = await practiceApi.startSession('review', 'flashcard', 20)
        setSessionId(session.id)
        const qs = await practiceApi.getQuestions(session.id)
        setQuestions(qs)
      } catch (err: unknown) {
        const msg = err instanceof Error ? err.message : 'Failed to start review session'
        setError(msg)
      } finally {
        setIsLoading(false)
      }
    }
    startSession()
  }, [])

  const currentQuestion = questions[currentIndex] || null

  const handleRate = useCallback(async (rating: Rating) => {
    if (!currentQuestion) return

    const { familiarity, correct } = RATING_MAP[rating]
    await progressApi.updateWord(currentQuestion.wordId, { familiarity, correct })

    setResults((prev) => ({
      correct: prev.correct + (correct ? 1 : 0),
      total: prev.total + 1,
    }))

    if (currentIndex + 1 < questions.length) {
      setCurrentIndex(currentIndex + 1)
      setShowAnswer(false)
    } else {
      // Complete session
      if (sessionId) {
        await practiceApi.completeSession(sessionId)
      }
      setCompleted(true)
    }
  }, [currentQuestion, currentIndex, questions.length, sessionId])

  const handleRestart = useCallback(async () => {
    setIsLoading(true)
    setCompleted(false)
    setResults({ correct: 0, total: 0 })
    setCurrentIndex(0)
    setShowAnswer(false)
    try {
      const session = await practiceApi.startSession('review', 'flashcard', 20)
      setSessionId(session.id)
      const qs = await practiceApi.getQuestions(session.id)
      setQuestions(qs)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to start review session'
      setError(msg)
    } finally {
      setIsLoading(false)
    }
  }, [])

  if (isLoading) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center text-gray-400">
        Preparing your review session...
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center text-red-500">{error}</div>
    )
  }

  if (completed) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center">
        <h1 className="text-2xl font-bold mb-4">Session Complete!</h1>
        <div className="text-5xl font-bold text-green-600 mb-2">
          {results.correct}/{results.total}
        </div>
        <p className="text-gray-500 mb-6">correct answers</p>
        <button
          onClick={handleRestart}
          className="px-6 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
        >
          Review Again
        </button>
      </div>
    )
  }

  if (!currentQuestion) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center text-gray-400">
        No words to review right now.
      </div>
    )
  }

  return (
    <div className="max-w-2xl mx-auto py-8 px-4 text-center">
      <div className="text-sm text-gray-400 mb-6">
        Card {currentIndex + 1} of {questions.length}
      </div>

      <div className="border rounded-lg p-12">
        {/* Show Chinese */}
        <div className="text-6xl mb-4">{currentQuestion.prompt.chinese}</div>

        {showAnswer ? (
          <>
            <div className="text-xl text-gray-500 mb-2">{currentQuestion.prompt.chinese ? currentQuestion.prompt.chinese : ''}</div>
            <div className="text-gray-400 mb-8">{currentQuestion.prompt.english}</div>

            {/* Show options for self-check */}
            <div className="grid grid-cols-2 gap-3 mb-6 max-w-md mx-auto">
              {currentQuestion.options.map((opt) => (
                <div
                  key={opt.id}
                  className="border rounded-md p-3 text-sm"
                >
                  <div className="text-lg">{opt.chinese}</div>
                  <div className="text-gray-400">{opt.english}</div>
                </div>
              ))}
            </div>

            <div className="flex justify-center gap-4">
              <button
                onClick={() => handleRate('wrong')}
                className="px-6 py-2 bg-red-100 text-red-600 rounded-md hover:bg-red-200"
              >
                Again
              </button>
              <button
                onClick={() => handleRate('hard')}
                className="px-6 py-2 bg-yellow-100 text-yellow-600 rounded-md hover:bg-yellow-200"
              >
                Hard
              </button>
              <button
                onClick={() => handleRate('good')}
                className="px-6 py-2 bg-green-100 text-green-600 rounded-md hover:bg-green-200"
              >
                Good
              </button>
              <button
                onClick={() => handleRate('easy')}
                className="px-6 py-2 bg-blue-100 text-blue-600 rounded-md hover:bg-blue-200"
              >
                Easy
              </button>
            </div>
          </>
        ) : (
          <button
            onClick={() => setShowAnswer(true)}
            className="mt-4 px-8 py-3 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200 text-lg"
          >
            Show Answer
          </button>
        )}
      </div>
    </div>
  )
}
