import { useState, useEffect } from 'react'
import { usersApi, progressApi } from '../api/services'
import type { UserDto, DashboardDto } from '../api/types'

export default function Profile() {
  const [user, setUser] = useState<UserDto | null>(null)
  const [dashboard, setDashboard] = useState<DashboardDto | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const load = async () => {
      try {
        const [profile, dash] = await Promise.all([
          usersApi.getProfile(),
          progressApi.getDashboard(),
        ])
        setUser(profile)
        setDashboard(dash)
      } catch (err: unknown) {
        const msg = err instanceof Error ? err.message : 'Failed to load profile'
        setError(msg)
      } finally {
        setIsLoading(false)
      }
    }
    load()
  }, [])

  if (isLoading) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center text-gray-400">
        Loading profile...
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-2xl mx-auto py-16 px-4 text-center text-red-500">{error}</div>
    )
  }

  if (!user) return null

  const initial = user.displayName?.charAt(0).toUpperCase() || user.email.charAt(0).toUpperCase()

  return (
    <div className="max-w-2xl mx-auto py-8 px-4">
      <h1 className="text-2xl font-bold mb-6">Profile</h1>
      <div className="border rounded-lg p-6 space-y-6">
        {/* User info */}
        <div className="flex items-center gap-4">
          <div className="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center text-2xl font-bold text-blue-600">
            {initial}
          </div>
          <div>
            <div className="text-lg font-semibold">{user.displayName}</div>
            <div className="text-gray-500">{user.email}</div>
            {user.level && (
              <span className="inline-block mt-1 text-xs bg-blue-50 text-blue-600 px-2 py-0.5 rounded">
                {user.level}
              </span>
            )}
          </div>
        </div>

        <hr />

        {/* Dashboard stats */}
        {dashboard && (
          <>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-center">
              <div>
                <div className="text-2xl font-bold">{dashboard.learned}</div>
                <div className="text-sm text-gray-500">Words Learned</div>
              </div>
              <div>
                <div className="text-2xl font-bold">{dashboard.mastered}</div>
                <div className="text-sm text-gray-500">Mastered</div>
              </div>
              <div>
                <div className="text-2xl font-bold">{dashboard.streak}</div>
                <div className="text-sm text-gray-500">Day Streak</div>
              </div>
              <div>
                <div className="text-2xl font-bold">{dashboard.seen}</div>
                <div className="text-sm text-gray-500">Words Seen</div>
              </div>
            </div>

            <hr />

            {/* Daily goal */}
            <div>
              <div className="flex justify-between items-center mb-2">
                <span className="text-sm font-medium">Daily Goal</span>
                <span className="text-sm text-gray-500">
                  {dashboard.todayLearned + dashboard.todayReviewed} / {dashboard.todayGoal}
                </span>
              </div>
              <div className="w-full bg-gray-200 rounded-full h-2">
                <div
                  className="bg-blue-600 h-2 rounded-full transition-all"
                  style={{
                    width: `${dashboard.todayGoal > 0 ? Math.min(100, ((dashboard.todayLearned + dashboard.todayReviewed) / dashboard.todayGoal) * 100) : 0}%`,
                  }}
                />
              </div>
              <div className="flex justify-between text-xs text-gray-400 mt-1">
                <span>Learned: {dashboard.todayLearned}</span>
                <span>Reviewed: {dashboard.todayReviewed}</span>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  )
}
