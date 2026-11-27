import 'package:flutter/material.dart';

void main() {
  runApp(const CanaryApp());
}

class CanaryApp extends StatelessWidget {
  const CanaryApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Canary Test',
      debugShowCheckedModeBanner: false,
      home: Scaffold(
        appBar: AppBar(title: const Text('Canary Test')),
        body: const Center(
          child: Text(
            'Canary OK\nFlutter 3.50.1\nno plugins',
            textAlign: TextAlign.center,
            style: TextStyle(fontSize: 28),
          ),
        ),
      ),
    );
  }
}
