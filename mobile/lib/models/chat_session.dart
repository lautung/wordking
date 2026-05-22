import 'chat_message.dart';

class ChatSession {
  final int id;
  final int userId;
  final String mode;
  final int? scenarioId;
  final String? coachId;
  final String? startedAt;
  final String? endedAt;
  final List<ChatMessage> messages;

  ChatSession({required this.id, required this.userId, required this.mode, this.scenarioId, this.coachId, this.startedAt, this.endedAt, this.messages = const []});

  factory ChatSession.fromJson(Map<String, dynamic> json) => ChatSession(
    id: json['id'], userId: json['userId'], mode: json['mode'],
    scenarioId: json['scenarioId'], coachId: json['coachId'],
    startedAt: json['startedAt'], endedAt: json['endedAt'],
    messages: json['messages'] != null
        ? (json['messages'] as List).map((m) => ChatMessage.fromJson(m)).toList()
        : [],
  );
}
