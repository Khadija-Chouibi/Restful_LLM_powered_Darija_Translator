import React, { useState } from 'react';
import { SafeAreaView, View, Text, TextInput, TouchableOpacity, StyleSheet, ScrollView } from 'react-native';

const API_URL = 'http://10.126.7.103:8080/api/translate';
const AUTH_HEADER = 'Basic c3R1ZGVudDp0cmFuc2xhdG9yMTIz';

export default function App() {
  const [text, setText] = useState('');
  const [result, setResult] = useState('');
  const [mode, setMode] = useState('');
  const [status, setStatus] = useState('');

  const translate = async () => {
    if (!text.trim()) {
      setStatus('Enter text first.');
      return;
    }

    setStatus('Translating...');

    try {
      const response = await fetch(API_URL, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: AUTH_HEADER,
        },
        body: JSON.stringify({
          text,
          sourceLanguage: 'English',
          targetLanguage: 'Moroccan Darija',
        }),
      });

      const data = await response.json();
      setResult(data.translatedText || '');
      setMode(data.mode || '');
      setStatus('');
    } catch (error) {
      setResult('');
      setMode('');
      setStatus('Could not reach the backend. Check the API URL and make sure the server is running.');
    }
  };

  return (
    <SafeAreaView style={styles.safeArea}>
      <ScrollView contentContainerStyle={styles.container}>
        <Text style={styles.title}>Darija Translator</Text>
        <TextInput
          style={styles.input}
          multiline
          placeholder="Type English text"
          value={text}
          onChangeText={setText}
        />
        <TouchableOpacity style={styles.button} onPress={translate}>
          <Text style={styles.buttonText}>Translate</Text>
        </TouchableOpacity>
        <Text style={styles.status}>{status}</Text>
        <View style={styles.card}>
          <Text style={styles.label}>Translation</Text>
          <Text style={styles.value}>{result}</Text>
          <Text style={styles.mode}>Mode: {mode}</Text>
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: '#f4efe7',
  },
  container: {
    padding: 24,
    gap: 16,
  },
  title: {
    fontSize: 28,
    fontWeight: '700',
    color: '#1f3c33',
  },
  input: {
    minHeight: 140,
    borderWidth: 1,
    borderColor: '#c8b9a6',
    borderRadius: 14,
    padding: 16,
    backgroundColor: '#fffaf3',
    textAlignVertical: 'top',
  },
  button: {
    backgroundColor: '#b95c38',
    paddingVertical: 14,
    borderRadius: 14,
    alignItems: 'center',
  },
  buttonText: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '600',
  },
  card: {
    backgroundColor: '#ffffff',
    borderRadius: 14,
    padding: 16,
  },
  label: {
    fontSize: 18,
    fontWeight: '700',
    marginBottom: 8,
  },
  value: {
    fontSize: 16,
    color: '#2c2c2c',
    marginBottom: 8,
    writingDirection: 'rtl',
    textAlign: 'right',
  },
  mode: {
    color: '#666666',
  },
  status: {
    color: '#8a3c22',
    minHeight: 20,
  },
});
