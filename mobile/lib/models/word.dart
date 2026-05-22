class Word {
  final int id;
  final String chinese;
  final String? traditional;
  final String pinyin;
  final String english;
  final String level;
  final String? category;
  final String? audioUrl;
  final String? exampleCn;
  final String? exampleEn;
  final List<String>? tags;
  final String? difficulty;

  Word({required this.id, required this.chinese, this.traditional, required this.pinyin, required this.english, required this.level, this.category, this.audioUrl, this.exampleCn, this.exampleEn, this.tags, this.difficulty});

  factory Word.fromJson(Map<String, dynamic> json) => Word(
    id: json['id'], chinese: json['chinese'], traditional: json['traditional'],
    pinyin: json['pinyin'], english: json['english'], level: json['level'],
    category: json['category'], audioUrl: json['audioUrl'],
    exampleCn: json['exampleCn'], exampleEn: json['exampleEn'],
    tags: json['tags'] != null ? List<String>.from(json['tags']) : null,
    difficulty: json['difficulty'],
  );
}
