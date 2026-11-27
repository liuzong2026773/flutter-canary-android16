import 'package:canary_test/main.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('Canary launches and shows text', (WidgetTester tester) async {
    await tester.pumpWidget(const CanaryApp(status: 'test'));
    expect(find.textContaining('Canary step4'), findsOneWidget);
  });
}
