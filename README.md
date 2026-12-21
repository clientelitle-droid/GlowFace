# GlowFace + Glow Messenger

Dos aplicaciones Android independientes:
- **GlowFace**: acceso web ligero a Facebook.
- **Glow Messenger**: acceso web ligero e independiente a la bandeja de Messenger.

No son aplicaciones oficiales de Meta. Usan los sitios oficiales dentro de WebView.

## Privacidad y límites
- No incorporan anuncios propios, analítica ni SDK de seguimiento de terceros.
- No ejecutan servicios en segundo plano ni bots propios.
- Meta sigue controlando sus servicios, cookies, anuncios y recopilación de datos.
- Algunas funciones, como llamadas y notificaciones push, pueden no estar disponibles en WebView.
- No se eluden controles de acceso ni mecanismos de seguridad de Meta.

## Compilar
GitHub Actions genera dos APK separados en cada push o ejecución manual: `GlowFace-debug` y `GlowMessenger-debug`.
