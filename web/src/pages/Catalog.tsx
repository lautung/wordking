import { useState, useCallback } from 'react'
import { wordsApi, searchApi } from '../api/services'
import type { WordDto, SearchResultDto } from '../api/types'

const LEVELS = ['HSK1', 'HSK2', 'HSK3', 'HSK4', 'HSK5', 'HSK6']

export default function Catalog() {
  const [selectedLevel, setSelectedLevel] = useState<string | null>(null)
  const [words, setWords] = useState<WordDto[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  // Search state
  const [searchQuery, setSearchQuery] = useState('')
  const [searchResults, setSearchResults] = useState<SearchResultDto[]>([])
  const [isSearching, setIsSearching] = useState(false)

  const loadLevel = useCallback(async (level: string, pageNum = 0) => {
    setSelectedLevel(level)
    setSearchQuery('')
    setSearchResults([])
    setIsLoading(true)
    setError('')
    try {
      const res = await wordsApi.list({ level, page: pageNum, size: 20 })
      setWords(res.content)
      setPage(res.page)
      setTotalPages(res.totalPages)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to load words'
      setError(msg)
    } finally {
      setIsLoading(false)
    }
  }, [])

  const handleSearch = useCallback(async (q: string) => {
    setSearchQuery(q)
    setSelectedLevel(null)
    if (q.trim().length < 2) {
      setSearchResults([])
      return
    }
    setIsSearching(true)
    try {
      const res = await searchApi.search(q)
      setSearchResults(res.content)
    } catch {
      setSearchResults([])
    } finally {
      setIsSearching(false)
    }
  }, [])

  return (
    <div className="max-w-4xl mx-auto py-8 px-4">
      <h1 className="text-2xl font-bold mb-6">Word Catalog</h1>

      {/* Search */}
      <div className="mb-6">
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => handleSearch(e.target.value)}
          placeholder="Search words by Chinese, pinyin, or English..."
          className="w-full px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      {/* Search results */}
      {searchQuery && (
        <div className="mb-6">
          {isSearching ? (
            <p className="text-gray-400">Searching...</p>
          ) : searchResults.length > 0 ? (
            <div className="space-y-2">
              {searchResults.map((r) => (
                <div key={r.id} className="border rounded-lg p-4 flex items-center gap-4">
                  <div className="text-2xl">{r.chinese}</div>
                  <div>
                    <div className="text-sm text-gray-500">{r.pinyin}</div>
                    <div className="text-sm text-gray-400">{r.english}</div>
                  </div>
                  <span className="ml-auto text-xs text-gray-400">{r.level}</span>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-gray-400">No results found.</p>
          )}
        </div>
      )}

      {/* Level grid */}
      {!searchQuery && (
        <>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-4 mb-8">
            {LEVELS.map((level) => (
              <button
                key={level}
                onClick={() => loadLevel(level)}
                className={`p-4 border rounded-lg text-center transition-colors ${
                  selectedLevel === level
                    ? 'border-blue-500 bg-blue-50'
                    : 'hover:border-blue-400'
                }`}
              >
                <span className="text-lg font-semibold">{level}</span>
              </button>
            ))}
          </div>

          {/* Word list */}
          {isLoading ? (
            <div className="text-center text-gray-400 py-8">Loading words...</div>
          ) : error ? (
            <div className="text-center text-red-500 py-8">{error}</div>
          ) : words.length > 0 ? (
            <div>
              <h2 className="text-lg font-semibold mb-3">
                {selectedLevel} Words
              </h2>
              <div className="space-y-2">
                {words.map((word) => (
                  <div key={word.id} className="border rounded-lg p-4 flex items-center gap-4">
                    <div className="text-2xl w-20 text-center">{word.chinese}</div>
                    <div className="flex-1">
                      <div className="text-sm text-gray-500">{word.pinyin}</div>
                      <div className="text-sm text-gray-700">{word.english}</div>
                      {word.exampleCn && (
                        <div className="text-xs text-gray-400 mt-1">{word.exampleCn}</div>
                      )}
                    </div>
                    {word.category && (
                      <span className="text-xs bg-gray-100 text-gray-500 px-2 py-1 rounded">
                        {word.category}
                      </span>
                    )}
                  </div>
                ))}
              </div>

              {/* Pagination */}
              {totalPages > 1 && (
                <div className="flex justify-center gap-2 mt-6">
                  {page > 0 && (
                    <button
                      onClick={() => loadLevel(selectedLevel!, page - 1)}
                      className="px-4 py-2 border rounded-md text-sm hover:bg-gray-50"
                    >
                      Previous
                    </button>
                  )}
                  <span className="px-4 py-2 text-sm text-gray-500">
                    Page {page + 1} of {totalPages}
                  </span>
                  {page + 1 < totalPages && (
                    <button
                      onClick={() => loadLevel(selectedLevel!, page + 1)}
                      className="px-4 py-2 border rounded-md text-sm hover:bg-gray-50"
                    >
                      Next
                    </button>
                  )}
                </div>
              )}
            </div>
          ) : (
            <div className="text-gray-500 text-center">
              Select a level to browse words.
            </div>
          )}
        </>
      )}
    </div>
  )
}
