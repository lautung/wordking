import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/word.dart';
import '../services/api_service.dart';

class WordsState {
  final List<Word> words;
  final int currentPage;
  final int totalPages;
  final bool isLoading;
  final String? level;

  WordsState({this.words = const [], this.currentPage = 0, this.totalPages = 0, this.isLoading = false, this.level});

  WordsState copyWith({List<Word>? words, int? currentPage, int? totalPages, bool? isLoading, String? level}) =>
      WordsState(words: words ?? this.words, currentPage: currentPage ?? this.currentPage, totalPages: totalPages ?? this.totalPages, isLoading: isLoading ?? this.isLoading, level: level ?? this.level);
}

class WordsNotifier extends StateNotifier<WordsState> {
  WordsNotifier() : super(WordsState());

  Future<void> loadWords({String? level, int page = 0}) async {
    state = state.copyWith(isLoading: true, level: level);
    final result = await ApiService().getWords(level: level, page: page);
    state = WordsState(words: result.content, currentPage: result.page, totalPages: result.totalPages, isLoading: false, level: level);
  }
}

final wordsProvider = StateNotifierProvider<WordsNotifier, WordsState>((ref) => WordsNotifier());
