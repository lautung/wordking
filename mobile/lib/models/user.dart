class User {
  final int id;
  final String email;
  final String displayName;
  final String nativeLanguage;
  final String level;
  final String? avatarUrl;
  final String? createdAt;

  User({required this.id, required this.email, required this.displayName, required this.nativeLanguage, required this.level, this.avatarUrl, this.createdAt});

  factory User.fromJson(Map<String, dynamic> json) => User(
    id: json['id'], email: json['email'], displayName: json['displayName'],
    nativeLanguage: json['nativeLanguage'], level: json['level'],
    avatarUrl: json['avatarUrl'], createdAt: json['createdAt'],
  );
}
