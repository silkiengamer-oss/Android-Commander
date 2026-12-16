# Android Commander

Aplicación Android independiente y no oficial para acceder remotamente, con autorización, a tu propio teléfono mediante Termux, ADB inalámbrico y Desktop Commander Remote.

**Estado:** [pre-release experimental 0.9.10-beta](https://github.com/silkiengamer-oss/Android-Commander/releases/tag/v0.9.10-beta). Android 11 o superior. La descarga real desde GitHub y la actualización de 0.9.9 a 0.9.10 sin desinstalar se comprobaron en un REDMAGIC con Android 16; faltan pruebas de instalación limpia y otros fabricantes.

[English](README.md) · [Seguridad](SECURITY.md) · [Compilación y publicación](RELEASE.md)

## Características
Preparación guiada de Termux, instalación automática de dependencias, reconexión ADB, reparación independiente de ADB, ayuda para accesos rápidos, inicio y parada de sesión, panel de diagnóstico, comprobaciones de conexión, español e inglés, avisos de estado y descarga de actualizaciones verificadas y comprobación posterior de la APK guardada.

## Instalación
1. Descarga la APK firmada desde Releases (la última pre-release experimental es 0.9.10-beta). Si ya tienes una instalación firmada compatible, busca actualizaciones desde Ajustes.
2. Instala Termux oficial: https://f-droid.org/packages/com.termux/
3. En Android Commander, abre Preparar. Copia y pega el único comando de integración y concede RUN_COMMAND.
4. Configura Termux con batería sin restricciones, ejecución en segundo plano y notificaciones. Revisa los ajustes propios de tu fabricante.
5. Activa Opciones de desarrollador y Depuración inalámbrica. Vincula ADB con el código generado por Android. No compartas el código.
6. Pulsa Iniciar Android Commander y autoriza tu cuenta RDC cuando se solicite.

Al terminar, detén la sesión y desactiva la depuración inalámbrica. Puedes revocar el dispositivo en https://mcp.desktopcommander.app/

## Limitaciones
No requiere root, pero sí Termux. No evita las autorizaciones de Android. El indicador RDC verifica un proceso local, no la conexión al servidor. El acceso rápido alternativo abre los ajustes. No mide FPS nativos. Las actualizaciones consultan por defecto el repositorio oficial de GitHub. Se comprobaron la detección, descarga, coincidencia del SHA-256 e instalación sin desinstalar en un REDMAGIC Android 16. Siguen pendientes las pruebas físicas de comprobación posterior del recibo antes de instalar, descargas interrumpidas o alteradas y otros dispositivos.

## Dependencias
Node.js, ADB y Desktop Commander 0.3.4 se descargan desde sus propios canales y conservan sus licencias. No se incluyen sus binarios en la APK.
