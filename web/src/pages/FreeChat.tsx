import { useState, useEffect, useRef, useCallback } from 'react'
import { chatApi } from '../api/services'
import type { CoachDto, ChatSessionDto, ChatMessageDto } from '../api/types'

export default function FreeChat() {
  const [coaches, setCoaches] = useState<CoachDto[]>([])
  const [selectedCoach, setSelectedCoach] = useState<CoachDto | null>(null)
  const [session, setSession] = useState<ChatSessionDto | null>(null)
  const [messages, setMessages] = useState<ChatMessageDto[]>([])
  const [input, setInput] = useState('')
  const [isLoading, setIsLoading] = useState(true)
  const [isSending, setIsSending] = useState(false)
  const [error, setError] = useState('')
  const messagesEndRef = useRef<HTMLDivElement>(null)

  // Load coaches on mount
  useEffect(() => {
    const load = async () => {
      try {
        const data = await chatApi.getCoaches()
        setCoaches(data)
      } catch (err: unknown) {
        const msg = err instanceof Error ? err.message : 'Failed to load coaches'
        setError(msg)
      } finally {
        setIsLoading(false)
      }
    }
    load()
  }, [])

  // Auto-scroll
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const selectCoach = useCallback(async (coach: CoachDto) => {
    setSelectedCoach(coach)
    setIsLoading(true)
    setError('')
    try {
      const newSession = await chatApi.createSession({
        mode: coach.mode,
        coachId: coach.id,
        scenarioId: coach.scenarioId ?? undefined,
      })
      setSession(newSession)
      setMessages(newSession.messages || [])
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to create session'
      setError(msg)
    } finally {
      setIsLoading(false)
    }
  }, [])

  const sendMessage = useCallback(async () => {
    if (!input.trim() || !session || isSending) return

    const content = input.trim()
    setInput('')
    setIsSending(true)

    // Optimistically add user message
    const tempMsg: ChatMessageDto = {
      id: Date.now(),
      role: 'user',
      content,
      createdAt: new Date().toISOString(),
    }
    setMessages((prev) => [...prev, tempMsg])

    try {
      const res = await chatApi.sendMessage(session.id, content)
      // Replace temp message with real ones
      setMessages((prev) => {
        const filtered = prev.filter((m) => m.id !== tempMsg.id)
        return [...filtered, res.userMessage, res.assistantMessage]
      })
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to send message'
      setError(msg)
      // Remove optimistic message on error
      setMessages((prev) => prev.filter((m) => m.id !== tempMsg.id))
    } finally {
      setIsSending(false)
    }
  }, [input, session, isSending])

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      sendMessage()
    }
  }

  const handleBack = async () => {
    if (session) {
      try {
        await chatApi.endSession(session.id)
      } catch {
        // ignore
      }
    }
    setSession(null)
    setSelectedCoach(null)
    setMessages([])
  }

  if (isLoading) {
    return (
      <div className="max-w-3xl mx-auto py-16 px-4 text-center text-gray-400">
        Loading...
      </div>
    )
  }

  // Coach selection screen
  if (!selectedCoach) {
    return (
      <div className="max-w-3xl mx-auto py-8 px-4">
        <h1 className="text-2xl font-bold mb-4">AI Chat Practice</h1>
        {error && <p className="text-red-500 mb-4">{error}</p>}
        <p className="text-gray-500 mb-6">Choose a coach to start practicing:</p>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {coaches.map((coach) => (
            <button
              key={coach.id}
              onClick={() => selectCoach(coach)}
              className="text-left border rounded-lg p-4 hover:border-blue-400 transition-colors"
            >
              <div className="font-semibold mb-1">{coach.name}</div>
              <div className="text-sm text-gray-500">{coach.description}</div>
              <div className="text-xs text-gray-400 mt-2">{coach.mode}</div>
            </button>
          ))}
        </div>
      </div>
    )
  }

  // Chat screen
  return (
    <div className="max-w-3xl mx-auto py-8 px-4 flex flex-col" style={{ height: 'calc(100vh - 80px)' }}>
      <div className="flex items-center gap-3 mb-4">
        <button
          onClick={handleBack}
          className="text-sm text-gray-500 hover:text-gray-700"
        >
          Back
        </button>
        <h1 className="text-2xl font-bold">{selectedCoach.name}</h1>
      </div>

      {error && <p className="text-red-500 text-sm mb-2">{error}</p>}

      <div className="flex-1 border rounded-lg p-4 mb-4 overflow-y-auto bg-gray-50">
        {messages.length === 0 ? (
          <div className="text-center text-gray-400 mt-20">
            Say hello to start the conversation!
          </div>
        ) : (
          <div className="space-y-4">
            {messages.map((msg) => (
              <div
                key={msg.id}
                className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`max-w-[75%] rounded-lg px-4 py-2 ${
                    msg.role === 'user'
                      ? 'bg-blue-600 text-white'
                      : 'bg-white border text-gray-800'
                  }`}
                >
                  <div>{msg.content}</div>
                  <div className={`text-xs mt-1 ${msg.role === 'user' ? 'text-blue-200' : 'text-gray-400'}`}>
                    {new Date(msg.createdAt).toLocaleTimeString()}
                  </div>
                </div>
              </div>
            ))}
            <div ref={messagesEndRef} />
          </div>
        )}
      </div>

      <div className="flex gap-2">
        <input
          className="flex-1 px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          placeholder="Type in Chinese or English..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={handleKeyDown}
          disabled={isSending}
        />
        <button
          onClick={sendMessage}
          disabled={isSending || !input.trim()}
          className="px-6 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
        >
          {isSending ? '...' : 'Send'}
        </button>
      </div>
    </div>
  )
}
