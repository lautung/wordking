class Idiom {
  final int id;
  final String chinese;
  final String pinyin;
  final String meaning;
  final String? meaningCn;
  final String? exampleCn;
  final String? exampleEn;
  final String? story;
  final String? difficulty;
  final String? category;

  Idiom({required this.id, required this.chinese, required this.pinyin, required this.meaning, this.meaningCn, this.exampleCn, this.exampleEn, this.story, this.difficulty, this.category});

  factory Idiom.fromJson(Map<String, dynamic> json) => Idiom(
    id: json['id'], chinese: json['chinese'], pinyin: json['pinyin'],
    meaning: json['meaning'], meaningCn: json['meaningCn'],
    exampleCn: json['exampleCn'], exampleEn: json['exampleEn'],
    story: json['story'], difficulty: json['difficulty'], category: json['category'],
  );
}
