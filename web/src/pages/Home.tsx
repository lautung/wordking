export default function Home() {
  return (
    <div className="max-w-4xl mx-auto py-16 px-4 text-center">
      <h1 className="text-4xl font-bold mb-4">Learn Chinese with WordKing</h1>
      <p className="text-lg text-gray-600 mb-8">
        Master Mandarin through AI-powered conversations, spaced repetition, and real-world scenarios.
      </p>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-12">
        <div className="p-6 border rounded-lg">
          <h3 className="text-lg font-semibold mb-2">AI Practice</h3>
          <p className="text-gray-500">Chat freely with AI to practice Chinese in natural conversations.</p>
        </div>
        <div className="p-6 border rounded-lg">
          <h3 className="text-lg font-semibold mb-2">Smart Review</h3>
          <p className="text-gray-500">Spaced repetition system helps you remember vocabulary efficiently.</p>
        </div>
        <div className="p-6 border rounded-lg">
          <h3 className="text-lg font-semibold mb-2">Real Scenarios</h3>
          <p className="text-gray-500">Practice Chinese in real-world situations like ordering food or traveling.</p>
        </div>
      </div>
    </div>
  )
}
