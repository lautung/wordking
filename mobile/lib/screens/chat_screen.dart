import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/coach.dart';
import '../models/chat_session.dart';
import '../services/api_service.dart';

class ChatScreen extends ConsumerStatefulWidget {
  const ChatScreen({super.key});

  @override
  ConsumerState<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends ConsumerState<ChatScreen> {
  final _messageController = TextEditingController();
  final _scrollController = ScrollController();
  final List<Map<String, String>> _messages = [];
  List<Coach> _coaches = [];
  Coach? _selectedCoach;
  ChatSession? _session;
  bool _loading = true;
  bool _sending = false;

  @override
  void initState() {
    super.initState();
    _loadCoaches();
  }

  Future<void> _loadCoaches() async {
    final coaches = await ApiService().getCoaches();
    setState(() { _coaches = coaches; _loading = false; });
  }

  Future<void> _selectCoach(Coach coach) async {
    setState(() => _loading = true);
    final session = await ApiService().createChatSession(coach.mode, coachId: coach.id, scenarioId: coach.scenarioId);
    final welcome = session.messages.isNotEmpty ? session.messages.first.content : 'Hello! Let\'s practice Chinese.';
    setState(() {
      _selectedCoach = coach;
      _session = session;
      _messages.clear();
      _messages.add({'role': 'assistant', 'content': welcome});
      _loading = false;
    });
  }

  Future<void> _send() async {
    final text = _messageController.text.trim();
    if (text.isEmpty || _session == null) return;
    _messageController.clear();
    setState(() {
      _messages.add({'role': 'user', 'content': text});
      _sending = true;
    });
    _scrollToBottom();

    try {
      final response = await ApiService().sendChatMessage(_session!.id, text);
      final assistantMsg = response['assistantMessage'];
      setState(() {
        _messages.add({'role': 'assistant', 'content': assistantMsg['content']});
        _sending = false;
      });
    } catch (e) {
      setState(() {
        _messages.add({'role': 'assistant', 'content': 'Sorry, something went wrong.'});
        _sending = false;
      });
    }
    _scrollToBottom();
  }

  void _scrollToBottom() {
    Future.delayed(const Duration(milliseconds: 100), () {
      if (_scrollController.hasClients) {
        _scrollController.animateTo(_scrollController.position.maxScrollExtent, duration: const Duration(milliseconds: 300), curve: Curves.easeOut);
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Scaffold(body: Center(child: CircularProgressIndicator()));

    if (_selectedCoach == null) {
      return Scaffold(
        appBar: AppBar(title: const Text('AI Tutor')),
        body: ListView.builder(
          itemCount: _coaches.length,
          itemBuilder: (context, i) {
            final c = _coaches[i];
            return ListTile(
              leading: CircleAvatar(child: Text(c.name[0])),
              title: Text(c.name),
              subtitle: Text(c.description),
              onTap: () => _selectCoach(c),
            );
          },
        ),
      );
    }

    return Scaffold(
      appBar: AppBar(title: Text(_selectedCoach!.name)),
      body: Column(
        children: [
          Expanded(
            child: ListView.builder(
              controller: _scrollController,
              padding: const EdgeInsets.all(16),
              itemCount: _messages.length,
              itemBuilder: (context, i) {
                final m = _messages[i];
                final isUser = m['role'] == 'user';
                return Align(
                  alignment: isUser ? Alignment.centerRight : Alignment.centerLeft,
                  child: Container(
                    margin: const EdgeInsets.only(bottom: 8),
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: isUser ? Colors.blue.shade100 : Colors.grey.shade200,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.75),
                    child: Text(m['content']!),
                  ),
                );
              },
            ),
          ),
          if (_sending) const Padding(padding: EdgeInsets.all(8), child: CircularProgressIndicator()),
          Padding(
            padding: const EdgeInsets.all(8),
            child: Row(
              children: [
                Expanded(child: TextField(controller: _messageController, decoration: const InputDecoration(hintText: 'Type in Chinese or English...', border: OutlineInputBorder()), onSubmitted: (_) => _send())),
                const SizedBox(width: 8),
                IconButton.filled(onPressed: _sending ? null : _send, icon: const Icon(Icons.send)),
              ],
            ),
          ),
        ],
      ),
    );
  }

  @override
  void dispose() { _messageController.dispose(); _scrollController.dispose(); super.dispose(); }
}
