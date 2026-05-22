import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/dashboard.dart';
import '../services/api_service.dart';

final dashboardProvider = FutureProvider<Dashboard>((ref) async {
  return ApiService().getDashboard();
});
