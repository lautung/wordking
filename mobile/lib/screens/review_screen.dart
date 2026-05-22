import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/word.dart';
import '../services/api_service.dart';

class ReviewScreen extends ConsumerStatefulWidget {
  const ReviewScreen({super.key});

  @override
  ConsumerState<ReviewScreen> createState() => _ReviewScreenState();
}

class _ReviewScreenState extends ConsumerState<ReviewScreen> {
  List<Word> _words = [];
  int _currentIndex = 0;
  bool _revealed = false;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadDue();
  }

  Future<void> _loadDue() async {
    final words = await ApiService().getDueWords(count: 20);
    setState(() { _words = words; _loading = false; });
  }

  void _rate(int familiarity) {
    if (_currentIndex < _words.length) {
      ApiService().updateWordProgress(_words[_currentIndex].id, familiarity, familiarity >= 3);
      setState(() {
        _revealed = false;
        _currentIndex++;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) return const Scaffold(body: Center(child: CircularProgressIndicator()));
    if (_words.isEmpty) return Scaffold(appBar: AppBar(title: const Text('Review')), body: const Center(child: Text('No words due for review!')));
    if (_currentIndex >= _words.length) return Scaffold(
      appBar: AppBar(title: const Text('Review')),
      body: Center(child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
        const Text('Review Complete!', style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold)),
        const SizedBox(height: 16),
        FilledButton(onPressed: () { setState(() { _currentIndex = 0; _revealed = false; }); _loadDue(); }, child: const Text('Review More')),
      ])),
    );

    final w = _words[_currentIndex];
    return Scaffold(
      appBar: AppBar(title: Text('Review (${_currentIndex + 1}/${_words.length})')),
      body: Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Text(w.chinese, style: const TextStyle(fontSize: 64, fontWeight: FontWeight.bold)),
              const SizedBox(height: 16),
              if (_revealed) ...[
                Text(w.pinyin, style: const TextStyle(fontSize: 24, color: Colors.blue)),
                const SizedBox(height: 8),
                Text(w.english, style: const TextStyle(fontSize: 20, color: Colors.grey)),
                const SizedBox(height: 32),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                  children: [
                    _RateButton(label: 'Wrong', color: Colors.red, onTap: () => _rate(0)),
                    _RateButton(label: 'Hard', color: Colors.orange, onTap: () => _rate(1)),
                    _RateButton(label: 'Good', color: Colors.green, onTap: () => _rate(3)),
                    _RateButton(label: 'Easy', color: Colors.blue, onTap: () => _rate(5)),
                  ],
                ),
              ] else ...[
                FilledButton(onPressed: () => setState(() => _revealed = true), child: const Text('Show Answer')),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class _RateButton extends StatelessWidget {
  final String label;
  final Color color;
  final VoidCallback onTap;
  const _RateButton({required this.label, required this.color, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(8),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        decoration: BoxDecoration(color: color.withValues(alpha: 0.1), borderRadius: BorderRadius.circular(8)),
        child: Text(label, style: TextStyle(color: color, fontWeight: FontWeight.w600)),
      ),
    );
  }
}
