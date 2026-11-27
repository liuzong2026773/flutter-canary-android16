import 'package:flutter/material.dart';
import 'package:tflite_flutter/tflite_flutter.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  String status;
  try {
    final interpreter = await Interpreter.fromAsset(
      'assets/pose_landmarks_lite.tflite',
    );
    status = 'TFLite OK: interpreter created';
    interpreter.close();
  } catch (e) {
    status = 'TFLite failed: $e';
  }
  runApp(CanaryApp(status: status));
}

class CanaryApp extends StatelessWidget {
  const CanaryApp({super.key, required this.status});

  final String status;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Canary Test')),
        body: Center(
          child: Text(
            'Canary step4\nTFLite + pose model\n$status',
            textAlign: TextAlign.center,
            style: const TextStyle(fontSize: 28),
          ),
        ),
      ),
    );
  }
}
