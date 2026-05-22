class LearningPlan {
  final int id;
  final int userId;
  final String level;
  final int totalWords;
  final int learnedWords;
  final int dailyWordGoal;
  final String? startDate;
  final String? targetDate;
  final int daysRemaining;
  final String status;
  final double progressPercent;

  LearningPlan({required this.id, required this.userId, required this.level, required this.totalWords, required this.learnedWords, required this.dailyWordGoal, this.startDate, this.targetDate, required this.daysRemaining, required this.status, required this.progressPercent});

  factory LearningPlan.fromJson(Map<String, dynamic> json) => LearningPlan(
    id: json['id'], userId: json['userId'], level: json['level'],
    totalWords: json['totalWords'] ?? 0, learnedWords: json['learnedWords'] ?? 0,
    dailyWordGoal: json['dailyWordGoal'] ?? 0, startDate: json['startDate'],
    targetDate: json['targetDate'], daysRemaining: json['daysRemaining'] ?? 0,
    status: json['status'] ?? 'ACTIVE', progressPercent: (json['progressPercent'] ?? 0).toDouble(),
  );
}
