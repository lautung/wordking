import 'package:dio/dio.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../models/word.dart';
import '../models/dashboard.dart';
import '../models/coach.dart';
import '../models/chat_session.dart';
import '../models/idiom.dart';
import '../models/daily_goal.dart';
import '../models/learning_plan.dart';
import '../models/page_response.dart';

class ApiService {
  static final ApiService _instance = ApiService._internal();
  factory ApiService() => _instance;

  late Dio _dio;
  static const String baseUrl = 'http://10.0.2.2:8080/api';

  ApiService._internal() {
    _dio = Dio(BaseOptions(baseUrl: baseUrl, connectTimeout: const Duration(seconds: 10), receiveTimeout: const Duration(seconds: 10)));
    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: (options, handler) async {
        final prefs = await SharedPreferences.getInstance();
        final token = prefs.getString('token');
        if (token != null) {
          options.headers['Authorization'] = 'Bearer $token';
        }
        handler.next(options);
      },
      onError: (error, handler) async {
        if (error.response?.statusCode == 401) {
          final prefs = await SharedPreferences.getInstance();
          await prefs.remove('token');
        }
        handler.next(error);
      },
    ));
  }

  // Auth
  Future<Map<String, dynamic>> login(String email, String password) async {
    final response = await _dio.post('/auth/login', data: {'email': email, 'password': password});
    return response.data;
  }

  Future<Map<String, dynamic>> register(String email, String password, String displayName, String nativeLanguage, String level) async {
    final response = await _dio.post('/auth/register', data: {
      'email': email, 'password': password, 'displayName': displayName,
      'nativeLanguage': nativeLanguage, 'level': level,
    });
    return response.data;
  }

  // User
  Future<User> getMe() async {
    final response = await _dio.get('/users/me');
    return User.fromJson(response.data);
  }

  // Words
  Future<PageResponse<Word>> getWords({String? level, int page = 0, int size = 20}) async {
    final params = <String, dynamic>{'page': page, 'size': size};
    if (level != null) params['level'] = level;
    final response = await _dio.get('/words', queryParameters: params);
    return PageResponse.fromJson(response.data, (d) => Word.fromJson(d));
  }

  Future<Word> getWord(int id) async {
    final response = await _dio.get('/words/$id');
    return Word.fromJson(response.data);
  }

  // Dashboard
  Future<Dashboard> getDashboard() async {
    final response = await _dio.get('/progress/dashboard');
    return Dashboard.fromJson(response.data);
  }

  // Practice
  Future<List<Word>> getDueWords({int count = 35}) async {
    final response = await _dio.get('/practice/due', queryParameters: {'count': count});
    return (response.data as List).map((d) => Word.fromJson(d)).toList();
  }

  // Chat
  Future<List<Coach>> getCoaches() async {
    final response = await _dio.get('/chat/coaches');
    return (response.data as List).map((d) => Coach.fromJson(d)).toList();
  }

  Future<ChatSession> createChatSession(String mode, {int? scenarioId, String? coachId}) async {
    final data = <String, dynamic>{'mode': mode};
    if (scenarioId != null) data['scenarioId'] = scenarioId;
    if (coachId != null) data['coachId'] = coachId;
    final response = await _dio.post('/chat/sessions', data: data);
    return ChatSession.fromJson(response.data);
  }

  Future<Map<String, dynamic>> sendChatMessage(int sessionId, String content) async {
    final response = await _dio.post('/chat/sessions/$sessionId/messages', data: {'content': content});
    return response.data;
  }

  // Explore
  Future<Map<String, dynamic>> getExploreToday() async {
    final response = await _dio.get('/explore/today');
    return response.data;
  }

  // Idioms
  Future<Idiom> getIdiomToday() async {
    final response = await _dio.get('/idioms/today');
    return Idiom.fromJson(response.data);
  }

  // Goals
  Future<DailyGoal> getDailyGoal() async {
    final response = await _dio.get('/goals/daily');
    return DailyGoal.fromJson(response.data);
  }

  // Plans
  Future<LearningPlan> getCurrentPlan() async {
    final response = await _dio.get('/plans/current');
    return LearningPlan.fromJson(response.data);
  }

  // Search
  Future<PageResponse<Word>> search(String q, {int page = 0, int size = 20}) async {
    final response = await _dio.get('/search', queryParameters: {'q': q, 'type': 'words', 'page': page, 'size': size});
    return PageResponse.fromJson(response.data, (d) => Word.fromJson(d));
  }

  // Progress
  Future<void> updateWordProgress(int wordId, int familiarity, bool correct) async {
    await _dio.put('/progress/words/$wordId', data: {'familiarity': familiarity, 'correct': correct});
  }
}
