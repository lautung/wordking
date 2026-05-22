class Coach {
  final String id;
  final String name;
  final String description;
  final String? iconUrl;
  final String mode;
  final int? scenarioId;

  Coach({required this.id, required this.name, required this.description, this.iconUrl, required this.mode, this.scenarioId});

  factory Coach.fromJson(Map<String, dynamic> json) => Coach(
    id: json['id'], name: json['name'], description: json['description'],
    iconUrl: json['iconUrl'], mode: json['mode'], scenarioId: json['scenarioId'],
  );
}
