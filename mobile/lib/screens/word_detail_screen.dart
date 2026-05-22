import 'package:flutter/material.dart';
import '../models/word.dart';
import '../services/api_service.dart';

class WordDetailScreen extends StatelessWidget {
  final int wordId;
  const WordDetailScreen({super.key, required this.wordId});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Word Detail')),
      body: FutureBuilder<Word>(
        future: ApiService().getWord(wordId),
        builder: (context, snapshot) {
          if (!snapshot.hasData) return const Center(child: CircularProgressIndicator());
          final w = snapshot.data!;
          return SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.center,
              children: [
                Text(w.chinese, style: const TextStyle(fontSize: 64, fontWeight: FontWeight.bold)),
                if (w.traditional != null) Text(w.traditional!, style: const TextStyle(fontSize: 20, color: Colors.grey)),
                const SizedBox(height: 8),
                Text(w.pinyin, style: const TextStyle(fontSize: 24, color: Colors.blue)),
                const SizedBox(height: 16),
                Text(w.english, style: const TextStyle(fontSize: 20)),
                const SizedBox(height: 24),
                if (w.exampleCn != null) Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text('Example', style: TextStyle(fontWeight: FontWeight.bold)),
                        const SizedBox(height: 8),
                        Text(w.exampleCn!, style: const TextStyle(fontSize: 18)),
                        if (w.exampleEn != null) Text(w.exampleEn!, style: const TextStyle(color: Colors.grey)),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 16),
                Chip(label: Text(w.level)),
                if (w.category != null) Chip(label: Text(w.category!)),
              ],
            ),
          );
        },
      ),
    );
  }
}
