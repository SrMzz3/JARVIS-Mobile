# JARVIS Mobile

Aplicativo Android nativo (Java) que acessa o núcleo online do JARVIS, com interface própria: núcleo animado, conversa, histórico, serviços e ajustes.

- Site oficial: https://srmzz3.github.io/JARVIS-Mobile/
- APK: https://github.com/SrMzz3/JARVIS-Mobile/releases/latest/download/JARVIS-Mobile.apk

## Arquitetura atual
- Aplicativo Android nativo em Java, sem WebView.
- Interface de conversa e autenticação pelo serviço online JARVIS em HTTPS.
- Sessão guardada no armazenamento privado do app (SharedPreferences).
- Tela nativa de reconexão sem internet.
- Site estático de downloads via GitHub Pages.
- GitHub Actions compila o APK e publica versões em Releases.

## Requisitos
Android 7.0 (API 24) ou superior. A primeira versão requer internet para autenticar e conversar com o núcleo online.

## Limitação importante
O APK é um aplicativo Android instalável, mas o núcleo de IA, contas e histórico continuam hospedados no serviço JARVIS. Esta versão não executa IA localmente e não oferece conversas offline. O workflow publica uma versão em Releases somente quando os quatro secrets de assinatura Android estão configurados (ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_PASSWORD e ANDROID_KEY_ALIAS). Sem eles, o build não assinado fica disponível apenas como artefato de validação do GitHub Actions.

## Desenvolvimento
Requer JDK 17, Gradle 8.9 e Android SDK (compileSdk 35). Com essas ferramentas, execute: gradle assembleDebug.


## Estrutura do código

`app/src/main/java/com/srmzz3/jarvismobile/`

- `MainActivity.java`: ciclo de vida, navegação por abas e conexão entre as telas.
- `ui/`: identidade visual (`Palette`, `Ui`), `CoreView` (núcleo animado com estados), `BottomBar`, `Toaster`, `ConnectionBanner`, `Sheet`, `Toggle`, `TypingDots`, `Backdrop`.
- `data/`: `JarvisApi` (rede, sessão, estado de conexão) e `VoicePlayer` (resposta falada).
- `screen/`: `LoginScreen`, `ChatScreen`, `ConversationsScreen`, `ServicesScreen`, `SettingsScreen`.
