# GlowFace

Cliente Android ligero de acceso unificado a Facebook y Messenger.

## Estado
Prototipo inicial (0.1.0). No es una aplicación oficial de Meta.

## Privacidad y límites
- No integra anuncios propios, analítica ni SDK de seguimiento de terceros.
- No ejecuta servicios en segundo plano ni bots propios.
- Utiliza los sitios oficiales de Facebook y Messenger dentro de WebView.
- Meta sigue controlando sus servicios, cookies, anuncios y recopilación de datos. Este cliente no puede impedirlo.
- Las funciones de llamadas, notificaciones push y algunas formas de autenticación pueden no estar disponibles en WebView.
- No se eluden controles de acceso ni mecanismos de seguridad de Meta.

## Compilar
El workflow de GitHub Actions genera un APK debug en cada push y ejecución manual.
