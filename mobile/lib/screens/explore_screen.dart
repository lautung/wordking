import 'package:flutter/material.dart';
import '../services/api_service.dart';
import '../models/idiom.dart';

class ExploreScreen extends StatefulWidget {
  const ExploreScreen({super.key});

  @override
  State<ExploreScreen> createState() => _ExploreScreenState();
}

class _ExploreScreenState extends State<ExploreScreen> {
  Map<String, dynamic>? _todayCard;
  Idiom? _idiom;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final card = await ApiService().getExploreToday();
      final idiom = await ApiService().getIdiomToday();
      setState(() { _todayCard = card; _idiom = idiom; _loading = false; });
    } catch (e) {
      setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Explore')),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _load,
              child: SingleChildScrollView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    if (_todayCard != null) Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Text("Today's Chinese", style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                            const SizedBox(height: 12),
                            Text(_todayCard!['title'] ?? '', style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600)),
                            const SizedBox(height: 8),
                            Text(_todayCard!['content'] ?? ''),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    if (_idiom != null) Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Text("Today's Idiom", style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                            const SizedBox(height: 12),
                            Text(_idiom!.chinese, style: const TextStyle(fontSize: 32, fontWeight: FontWeight.bold)),
                            Text(_idiom!.pinyin, style: const TextStyle(fontSize: 16, color: Colors.blue)),
                            const SizedBox(height: 8),
                            Text(_idiom!.meaning),
                            if (_idiom!.story != null) ...[
                              const SizedBox(height: 12),
                              Text(_idiom!.story!, style: const TextStyle(color: Colors.grey)),
                            ],
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
    );
  }
}
