class Dashboard {
  final int seen;
  final int learned;
  final int mastered;
  final int streak;
  final int todayLearned;
  final int todayReviewed;
  final int todayGoal;

  Dashboard({required this.seen, required this.learned, required this.mastered, required this.streak, required this.todayLearned, required this.todayReviewed, required this.todayGoal});

  factory Dashboard.fromJson(Map<String, dynamic> json) => Dashboard(
    seen: json['seen'] ?? 0, learned: json['learned'] ?? 0, mastered: json['mastered'] ?? 0,
    streak: json['streak'] ?? 0, todayLearned: json['todayLearned'] ?? 0,
    todayReviewed: json['todayReviewed'] ?? 0, todayGoal: json['todayGoal'] ?? 0,
  );
}
