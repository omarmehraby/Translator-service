# 🌍 Darija Translator Microservice Suite

An end-to-end, multi-client application that translates English text into Moroccan Arabic (Darija) leveraging the Google Gemini AI model. The project consists of a secure centralized Java RESTful backend and four distinct clients.

## 🏗️ Architecture
- **Central Backend (`translator-service`)**: A Jakarta EE REST API deployed on Apache TomEE. It acts as the single bridge to the Google Gemini API. Secured with HTTP Basic Authentication (`apiuser:secret123`).
- **React Native App (`react-native-client`)**: A modern cross-platform mobile client built with Expo.
- **Chrome Extension (`chrome-extension`)**: A Manifest V3 extension featuring a side-panel UI for translating text on web pages natively.
- **Python CLI (`python-client`)**: A sleek terminal interface for quick translations.
- **PHP Web App (`php-client`)**: A clean browser interface built with PHP.

## 🚀 Quick Start Guide

### 1. The Java Backend (Required)
The Java backend must be actively running for any of the clients to work.
```powershell
cd translator-service
$env:GEMINI_API_KEY="your_google_gemini_key_here"
cd target\apache-tomee\bin
.\catalina.bat run
```
*The server will bind to `http://localhost:8080/translator/api`.*

### 2. React Native Client
```powershell
cd react-native-client
npm install
npm start
```

### 3. Chrome Extension
1. Open Chrome and navigate to `chrome://extensions/`.
2. Enable **Developer mode** (top right).
3. Click **Load unpacked** and select the `chrome-extension` folder.
4. Highlight text on any page, right-click, and select "Translate to Darija".

### 4. Python CLI
```powershell
cd python-client
pip install requests
python translator.py
```

### 5. PHP Web Interface
```powershell
cd php-client
php -S localhost:9090 translator.php
```
*Open `http://localhost:9090` in your browser.*

## 🔒 Security
The backend API endpoints are locked down via Jakarta Security (HTTP Basic Auth). 
- **Username:** `apiuser`
- **Password:** `secret123`
All frontend clients automatically inject these headers for authentication.
