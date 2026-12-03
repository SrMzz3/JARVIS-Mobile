# JARVIS Mobile

Aplicativo Android instalável, com interface nativa de abertura e sessão WebView segura para acessar o núcleo online do JARVIS.

- Site oficial: https://srmzz3.github.io/JARVIS-Mobile/
- APK: https://github.com/SrMzz3/JARVIS-Mobile/releases/latest/download/JARVIS-Mobile.apk

## Arquitetura atual
- Aplicativo Android nativo (Java + Android WebView).
- Interface de conversa e autenticação pelo serviço online JARVIS em HTTPS.
- Cookies de sessão no armazenamento privado do WebView.
- Tela nativa de reconexão sem internet.
- Site estático de downloads via GitHub Pages.
- GitHub Actions compila o APK e publica versões em Releases.

## Requisitos
Android 7.0 (API 24) ou superior. A primeira versão requer internet para autenticar e conversar com o núcleo online.

## Limitação importante
O APK é um aplicativo Android instalável, mas o núcleo de IA, contas e histórico continuam hospedados no serviço JARVIS. Esta versão não executa IA localmente e não oferece conversas offline. O APK publicado pelo workflow é unsigned; o Android pode exigir confirmação para instalar. Para distribuição ampla, configurar assinatura de release com keystore protegido em GitHub Secrets.

## Desenvolvimento
Requer JDK 17, Gradle 8.9 e Android SDK (compileSdk 35). Com essas ferramentas, execute: gradle assembleDebug.
