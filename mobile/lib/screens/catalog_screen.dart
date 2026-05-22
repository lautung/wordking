import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/words_provider.dart';

class CatalogScreen extends ConsumerStatefulWidget {
  const CatalogScreen({super.key});

  @override
  ConsumerState<CatalogScreen> createState() => _CatalogScreenState();
}

class _CatalogScreenState extends ConsumerState<CatalogScreen> {
  String _level = 'HSK1';

  @override
  void initState() {
    super.initState();
    Future.microtask(() => ref.read(wordsProvider.notifier).loadWords(level: _level));
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(wordsProvider);
    return Scaffold(
      appBar: AppBar(title: const Text('Word Catalog')),
      body: Column(
        children: [
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.all(8),
            child: Row(
              children: ['HSK1', 'HSK2', 'HSK3', 'HSK4', 'HSK5', 'HSK6'].map((l) => Padding(
                padding: const EdgeInsets.symmetric(horizontal: 4),
                child: ChoiceChip(
                  label: Text(l),
                  selected: _level == l,
                  onSelected: (_) { setState(() => _level = l); ref.read(wordsProvider.notifier).loadWords(level: l); },
                ),
              )).toList(),
            ),
          ),
          Expanded(
            child: state.isLoading
                ? const Center(child: CircularProgressIndicator())
                : ListView.builder(
                    itemCount: state.words.length,
                    itemBuilder: (context, i) {
                      final w = state.words[i];
                      return ListTile(
                        title: Text(w.chinese, style: const TextStyle(fontSize: 20)),
                        subtitle: Text('${w.pinyin} — ${w.english}'),
                        trailing: const Icon(Icons.chevron_right),
                        onTap: () => context.go('/catalog/${w.id}'),
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }
}
