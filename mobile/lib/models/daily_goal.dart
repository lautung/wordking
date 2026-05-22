class DailyGoal {
  final int dailyWordGoal;
  final int todayLearned;
  final int todayReviewed;
  final int todayNewWords;
  final bool completed;
  final double progressPercent;

  DailyGoal({required this.dailyWordGoal, required this.todayLearned, required this.todayReviewed, required this.todayNewWords, required this.completed, required this.progressPercent});

  factory DailyGoal.fromJson(Map<String, dynamic> json) => DailyGoal(
    dailyWordGoal: json['dailyWordGoal'] ?? 0, todayLearned: json['todayLearned'] ?? 0,
    todayReviewed: json['todayReviewed'] ?? 0, todayNewWords: json['todayNewWords'] ?? 0,
    completed: json['completed'] ?? false, progressPercent: (json['progressPercent'] ?? 0).toDouble(),
  );
}
