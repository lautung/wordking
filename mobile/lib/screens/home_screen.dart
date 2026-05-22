import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/auth_provider.dart';
import '../services/api_service.dart';
import '../models/daily_goal.dart';

class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final auth = ref.watch(authProvider);
    return Scaffold(
      appBar: AppBar(title: const Text('WordKing'), actions: [
        IconButton(icon: const Icon(Icons.person), onPressed: () => context.go('/profile')),
      ]),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Hi, ${auth.user?.displayName ?? "Learner"}!', style: Theme.of(context).textTheme.headlineSmall),
            const SizedBox(height: 16),
            FutureBuilder<DailyGoal>(
              future: ApiService().getDailyGoal(),
              builder: (context, snapshot) {
                if (!snapshot.hasData) return const CircularProgressIndicator();
                final goal = snapshot.data!;
                return Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Daily Goal: ${goal.todayLearned + goal.todayReviewed}/${goal.dailyWordGoal}'),
                        const SizedBox(height: 8),
                        LinearProgressIndicator(value: goal.progressPercent / 100),
                      ],
                    ),
                  ),
                );
              },
            ),
            const SizedBox(height: 24),
            GridView.count(
              crossAxisCount: 2,
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              mainAxisSpacing: 12,
              crossAxisSpacing: 12,
              children: [
                _FeatureTile(icon: Icons.menu_book, label: 'Word Learning', color: Colors.blue, onTap: () => context.go('/catalog')),
                _FeatureTile(icon: Icons.refresh, label: 'Smart Review', color: Colors.green, onTap: () => context.go('/review')),
                _FeatureTile(icon: Icons.chat, label: 'AI Tutor', color: Colors.purple, onTap: () => context.go('/chat')),
                _FeatureTile(icon: Icons.explore, label: 'Explore', color: Colors.orange, onTap: () => context.go('/explore')),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _FeatureTile extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  const _FeatureTile({required this.icon, required this.label, required this.color, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(12),
      child: Container(
        decoration: BoxDecoration(color: color.withValues(alpha: 0.1), borderRadius: BorderRadius.circular(12)),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 40, color: color),
            const SizedBox(height: 8),
            Text(label, style: TextStyle(fontWeight: FontWeight.w600, color: color)),
          ],
        ),
      ),
    );
  }
}
