class ChatMessage {
  final int id;
  final String role;
  final String content;
  final String? createdAt;

  ChatMessage({required this.id, required this.role, required this.content, this.createdAt});

  factory ChatMessage.fromJson(Map<String, dynamic> json) => ChatMessage(
    id: json['id'], role: json['role'], content: json['content'], createdAt: json['createdAt'],
  );
}
