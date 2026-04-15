import React, { useState } from 'react';
import {
  ActivityIndicator,
  Alert,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { StatusBar } from 'expo-status-bar';
import * as Clipboard from 'expo-clipboard';

// ─── Configuration ────────────────────────────────────────────────────────────
// For a physical device replace "localhost" with your computer's local IP,
// e.g. "http://192.168.1.10:8080/translator/api/translate"
// Replace this IP with your PC's local IP if it changes (run `ipconfig` to check)
const API_URL = 'http://10.126.132.206:8080/translator/api/translate';

// ── Colour tokens ─────────────────────────────────────────────────────────────
const C = {
  green:      '#16a34a',
  greenDark:  '#15803d',
  greenLight: '#dcfce7',
  greenBg:    '#f0fdf4',
  gray50:     '#f9fafb',
  gray100:    '#f3f4f6',
  gray200:    '#e5e7eb',
  gray400:    '#9ca3af',
  gray500:    '#6b7280',
  gray700:    '#374151',
  gray900:    '#111827',
  red:        '#dc2626',
  redBg:      '#fef2f2',
  redBorder:  '#fecaca',
  white:      '#ffffff',
};

// ─────────────────────────────────────────────────────────────────────────────
export default function App() {
  const [inputText,  setInputText]  = useState('');
  const [translation, setTranslation] = useState('');
  const [loading,    setLoading]    = useState(false);
  const [error,      setError]      = useState('');

  // ── Translate ───────────────────────────────────────────────────────────────
  const translate = async () => {
    const text = inputText.trim();
    if (!text) {
      setError('Please enter some text to translate.');
      return;
    }

    setLoading(true);
    setError('');
    setTranslation('');

    try {
      const response = await fetch(API_URL, {
        method:  'POST',
        headers: { 
          'Content-Type': 'application/json',
          'Authorization': 'Basic YXBpdXNlcjpzZWNyZXQxMjM='
        },
        body:    JSON.stringify({ text, sourceLanguage: 'English' }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || `Server error ${response.status}`);
      }

      setTranslation(data.translatedText);
    } catch (err) {
      const msg = err.message?.includes('Network request failed')
        ? 'Cannot reach the server.\nMake sure TomEE is running and the IP address is correct.'
        : err.message;
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  // ── Clear ───────────────────────────────────────────────────────────────────
  const clear = () => {
    setInputText('');
    setTranslation('');
    setError('');
  };

  // ── Copy result ─────────────────────────────────────────────────────────────
  const copyToClipboard = async () => {
    if (!translation) return;
    await Clipboard.setStringAsync(translation);
    Alert.alert('Copied', 'Translation copied to clipboard.');
  };

  // ─────────────────────────────────────────────────────────────────────────
  return (
    <SafeAreaView style={styles.safe}>
      <StatusBar style="light" backgroundColor={C.green} />

      {/* ── Header ── */}
      <View style={styles.header}>
        <Text style={styles.headerEmoji}>🌍</Text>
        <View>
          <Text style={styles.headerTitle}>Darija Translator</Text>
          <Text style={styles.headerSub}>English → Moroccan Arabic</Text>
        </View>
      </View>

      <KeyboardAvoidingView
        style={{ flex: 1 }}
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      >
        <ScrollView
          contentContainerStyle={styles.scroll}
          keyboardShouldPersistTaps="handled"
        >

          {/* ── Input card ── */}
          <View style={styles.card}>
            <Text style={styles.label}>Source Text</Text>
            <TextInput
              style={styles.input}
              multiline
              numberOfLines={5}
              placeholder="Type or paste text here…"
              placeholderTextColor={C.gray400}
              value={inputText}
              onChangeText={(t) => { setInputText(t); setError(''); }}
              textAlignVertical="top"
            />

            <View style={styles.btnRow}>
              <Pressable
                style={({ pressed }) => [styles.btnSecondary, pressed && styles.pressed]}
                onPress={clear}
              >
                <Text style={styles.btnSecondaryText}>Clear</Text>
              </Pressable>

              <Pressable
                style={({ pressed }) => [
                  styles.btnPrimary,
                  loading && styles.btnDisabled,
                  pressed && !loading && styles.pressed,
                ]}
                onPress={translate}
                disabled={loading}
              >
                {loading
                  ? <ActivityIndicator color={C.white} size="small" />
                  : <Text style={styles.btnPrimaryText}>Translate →</Text>
                }
              </Pressable>
            </View>
          </View>

          {/* ── Error ── */}
          {!!error && (
            <View style={styles.errorBox}>
              <Text style={styles.errorText}>⚠️  {error}</Text>
            </View>
          )}

          {/* ── Result card ── */}
          {!!translation && (
            <View style={[styles.card, styles.resultCard]}>

              <View style={styles.resultLabelRow}>
                <Text style={styles.label}>Darija Translation</Text>
                <View style={styles.badge}>
                  <Text style={styles.badgeText}>العربية المغربية</Text>
                </View>
              </View>

              <Text style={styles.resultText}>{translation}</Text>

              <Pressable
                style={({ pressed }) => [styles.copyBtn, pressed && styles.pressed]}
                onPress={copyToClipboard}
              >
                <Text style={styles.copyBtnText}>📋  Copy translation</Text>
              </Pressable>

            </View>
          )}

        </ScrollView>
      </KeyboardAvoidingView>

      {/* ── Footer ── */}
      <View style={styles.footer}>
        <Text style={styles.footerText}>Powered by Google Gemini</Text>
      </View>
    </SafeAreaView>
  );
}

// ─────────────────────────────────────────────────────────────────────────────
const styles = StyleSheet.create({
  safe: {
    flex: 1,
    backgroundColor: C.greenBg,
  },

  // Header
  header: {
    backgroundColor: C.green,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    paddingHorizontal: 16,
    paddingVertical: 14,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.15,
    shadowRadius: 4,
  },
  headerEmoji:  { fontSize: 30 },
  headerTitle:  { fontSize: 18, fontWeight: '700', color: C.white },
  headerSub:    { fontSize: 12, color: 'rgba(255,255,255,0.8)', marginTop: 1 },

  // Scroll
  scroll: {
    padding: 16,
    gap: 14,
    paddingBottom: 24,
  },

  // Card
  card: {
    backgroundColor: C.white,
    borderRadius: 12,
    padding: 16,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.08,
    shadowRadius: 4,
    gap: 10,
  },
  resultCard: {
    borderColor: C.greenLight,
    borderWidth: 1,
  },

  // Label
  label: {
    fontSize: 11,
    fontWeight: '700',
    color: C.gray500,
    textTransform: 'uppercase',
    letterSpacing: 0.6,
  },

  // Input
  input: {
    borderWidth: 1,
    borderColor: C.gray200,
    borderRadius: 8,
    padding: 12,
    fontSize: 15,
    color: C.gray900,
    lineHeight: 22,
    minHeight: 110,
  },

  // Button row
  btnRow: {
    flexDirection: 'row',
    justifyContent: 'flex-end',
    gap: 10,
    marginTop: 2,
  },
  btnPrimary: {
    backgroundColor: C.green,
    borderRadius: 8,
    paddingHorizontal: 22,
    paddingVertical: 10,
    minWidth: 110,
    alignItems: 'center',
  },
  btnPrimaryText: { color: C.white, fontWeight: '600', fontSize: 14 },
  btnSecondary: {
    backgroundColor: C.gray100,
    borderRadius: 8,
    paddingHorizontal: 16,
    paddingVertical: 10,
  },
  btnSecondaryText: { color: C.gray500, fontWeight: '500', fontSize: 14 },
  btnDisabled: { backgroundColor: C.gray400 },
  pressed:     { opacity: 0.75 },

  // Error
  errorBox: {
    backgroundColor: C.redBg,
    borderWidth: 1,
    borderColor: C.redBorder,
    borderRadius: 10,
    padding: 14,
  },
  errorText: { color: C.red, fontSize: 13, lineHeight: 19 },

  // Result
  resultLabelRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    flexWrap: 'wrap',
  },
  badge: {
    backgroundColor: C.greenLight,
    borderRadius: 20,
    paddingHorizontal: 10,
    paddingVertical: 2,
  },
  badgeText: { color: C.greenDark, fontSize: 11, fontWeight: '500' },
  resultText: {
    fontSize: 22,
    lineHeight: 36,
    color: C.gray900,
    textAlign: 'right',
    writingDirection: 'rtl',
    backgroundColor: C.greenBg,
    borderRadius: 8,
    padding: 12,
  },
  copyBtn: {
    alignSelf: 'flex-start',
    borderWidth: 1,
    borderColor: C.gray200,
    borderRadius: 6,
    paddingHorizontal: 12,
    paddingVertical: 7,
  },
  copyBtnText: { fontSize: 12, color: C.gray500 },

  // Footer
  footer: {
    borderTopWidth: 1,
    borderTopColor: C.gray200,
    paddingVertical: 10,
    alignItems: 'center',
  },
  footerText: { fontSize: 11, color: C.gray400 },
});
