import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../services/api_service.dart';

class AuthState {
  final User? user;
  final String? token;
  final bool isAuthenticated;
  final bool isLoading;

  AuthState({this.user, this.token, this.isAuthenticated = false, this.isLoading = true});

  AuthState copyWith({User? user, String? token, bool? isAuthenticated, bool? isLoading}) =>
      AuthState(user: user ?? this.user, token: token ?? this.token, isAuthenticated: isAuthenticated ?? this.isAuthenticated, isLoading: isLoading ?? this.isLoading);
}

class AuthNotifier extends StateNotifier<AuthState> {
  final ApiService _api = ApiService();

  AuthNotifier() : super(AuthState()) {
    _checkAuth();
  }

  Future<void> _checkAuth() async {
    final prefs = await SharedPreferences.getInstance();
    final token = prefs.getString('token');
    if (token != null) {
      try {
        final user = await _api.getMe();
        state = AuthState(user: user, token: token, isAuthenticated: true, isLoading: false);
      } catch (e) {
        await prefs.remove('token');
        state = AuthState(isLoading: false);
      }
    } else {
      state = AuthState(isLoading: false);
    }
  }

  Future<bool> login(String email, String password) async {
    try {
      final data = await _api.login(email, password);
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString('token', data['token']);
      state = AuthState(user: User.fromJson(data['user']), token: data['token'], isAuthenticated: true, isLoading: false);
      return true;
    } catch (e) {
      return false;
    }
  }

  Future<bool> register(String email, String password, String displayName, String nativeLanguage, String level) async {
    try {
      final data = await _api.register(email, password, displayName, nativeLanguage, level);
      final prefs = await SharedPreferences.getInstance();
      await prefs.setString('token', data['token']);
      state = AuthState(user: User.fromJson(data['user']), token: data['token'], isAuthenticated: true, isLoading: false);
      return true;
    } catch (e) {
      return false;
    }
  }

  Future<void> logout() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('token');
    state = AuthState(isLoading: false);
  }
}

final authProvider = StateNotifierProvider<AuthNotifier, AuthState>((ref) => AuthNotifier());
