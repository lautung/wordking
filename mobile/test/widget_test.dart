import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:wordking_mobile/main.dart';

void main() {
  testWidgets('App renders without error', (WidgetTester tester) async {
    await tester.pumpWidget(const ProviderScope(child: WordKingApp()));
    await tester.pump();
    expect(find.text('WordKing'), findsWidgets);
  });
}
