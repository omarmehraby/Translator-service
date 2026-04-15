#!/usr/bin/env python3
"""
Darija Translator — Python CLI Client
Calls the local REST endpoint to translate text into Moroccan Arabic Dialect (Darija).

Usage:
    python translator.py

Requirements:
    pip install requests
"""

import sys
import requests

API_URL = "http://localhost:8080/translator/api/translate"


def translate(text: str) -> str:
    """Send text to the translation API and return the Darija result."""
    payload = {"text": text, "sourceLanguage": "English"}
    response = requests.post(API_URL, json=payload, timeout=30)
    response.raise_for_status()
    data = response.json()
    return data["translatedText"]


def main():
    print("=" * 50)
    print("  🌍  Darija Translator  —  Python Client")
    print("  English → Moroccan Arabic Dialect")
    print("=" * 50)
    print("  Type your text and press Enter to translate.")
    print("  Type 'quit' or press Ctrl+C to exit.")
    print("=" * 50)
    print()

    while True:
        try:
            text = input("Enter text: ").strip()
        except (KeyboardInterrupt, EOFError):
            print("\nGoodbye!")
            sys.exit(0)

        if not text:
            print("  ⚠  Please enter some text.\n")
            continue

        if text.lower() in {"quit", "exit", "q"}:
            print("Goodbye!")
            sys.exit(0)

        try:
            print("  Translating…", end="\r")
            result = translate(text)
            print(f"  Darija:  {result}\n")

        except requests.exceptions.ConnectionError:
            print("  ✗  Cannot connect to the server.")
            print("     Make sure TomEE is running on localhost:8080.\n")

        except requests.exceptions.Timeout:
            print("  ✗  Request timed out. The server took too long to respond.\n")

        except requests.exceptions.HTTPError as e:
            try:
                error_msg = e.response.json().get("error", str(e))
            except Exception:
                error_msg = str(e)
            print(f"  ✗  Server error: {error_msg}\n")

        except Exception as e:
            print(f"  ✗  Unexpected error: {e}\n")


if __name__ == "__main__":
    main()
