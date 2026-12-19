# NIGHT AI

Online Android AI assistant.

## Android

- Animated cyan and violet home circle
- Single tap: voice recognition
- Double tap: main menu
- New chat
- Chat history
- Settings
- Online AI responses

## Server

Node.js 20 or newer is required.

Environment variables:

- OPENAI_API_KEY
- APP_TOKEN
- AI_MODEL
- PORT

APP_TOKEN must contain at least 32 characters.

Start the server:

npm start

## Android settings

Enter the deployed HTTPS server URL.

Enter the same APP_TOKEN configured on the server.

Never put the OpenAI API key inside the Android app
or commit it to GitHub.
