import 'package:canary_test/main.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('Canary launches and shows text', (tester) async {
    await tester.pumpWidget(const CanaryApp());
    await tester.pump();
    expect(find.textContaining('Canary step3'), findsOneWidget);
  });
}
