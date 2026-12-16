# Android Commander — publicación y mantenimiento

Proyecto independiente para Android 11+, Termux, ADB inalámbrico y Desktop Commander Remote. El acceso remoto exige autorización y no se inicia al arrancar.

## Estado actual
- Repositorio: https://github.com/silkiengamer-oss/Android-Commander
- [Pre-release pública experimental: v0.9.10-beta](https://github.com/silkiengamer-oss/Android-Commander/releases/tag/v0.9.10-beta), versionCode 20. Origen exacto: `ef9c5f605cf9e2bd491ca0e354970653d97a95c1`.
- La publicación fue aprobada por el responsable y creada desde la APK firmada localmente, tras comprobar el borrador y descargar de nuevo sus activos. El SHA-256 público, descargado e instalado coincide: `8ee54dc8d31f497f4535edba99cae9285906e1464be59dc9e6adb32866800f7e`.
- Actualización real de 0.9.9 a 0.9.10 desde GitHub en REDMAGIC Android 16 confirmada: instalación previa y permisos conservados, ADB/RDC operativos y botón de estado duplicado corregido. La comprobación manual del recibo antes de instalar queda pendiente en el dispositivo.
- Mantener la identidad de firma original (SIGNING.md). No declarar compatibilidad estable ni universal con estas pruebas limitadas.

## Puerta de calidad
- [ ] Revisar código, licencias y cambios.
- [ ] Verificar copia de recuperación cifrada de la clave original bajo control del responsable.
- [x] Compilar desde el commit revisado, comprobar el candidato, firmar localmente y verificar certificado, paquete, versión y checksum final (0.9.10-beta).
- [x] Probar actualización sin desinstalación en un dispositivo real con Termux preparado (REDMAGIC Android 16, 0.9.9 → 0.9.10).
- [ ] Probar permisos denegados, preparación incompleta, desconexión/reconexión ADB, inicio, parada y revocación RDC.
- [ ] Completar pruebas de descarga: la descarga real, digest final e instalación se verificaron; la comprobación manual del recibo antes de instalar y los fallos de red quedan pendientes en dispositivo real. Rechazo de APK antigua, misma versión y truncada comprobado previamente en el móvil; firma incorrecta y manipulación verificadas en emulador.
- [ ] Ampliar matriz de fabricantes y versiones antes de declarar compatibilidad estable.
- [ ] Habilitar canal privado de reporte de vulnerabilidades.

## Publicación
1. Elegir versión exacta de AndroidManifest.xml y aumentar versionCode. Revisar la PR, validar y fusionar en main únicamente tras las comprobaciones necesarias.
2. Descargar el candidato UNSIGNED de la ejecución de validación correspondiente al commit revisado. Confirmar commit, checksum y procedencia.
3. Seguir SIGNING.md en un equipo de confianza. Utilizar solo la APK verificada de signed/ y su nuevo SHA256SUMS.txt.
4. Completar las pruebas de aceptación. No publicar artefactos sin firmar.
5. Ejecutar manualmente el workflow de borrador, indicando versión y SHA completo revisado y ya incorporado a main, o crear el borrador manualmente. El workflow no publica ni adjunta archivos sin firmar.
6. Adjuntar la APK firmada, SHA256SUMS.txt y notas con requisitos, cambios y limitaciones. Revisar y publicar explícitamente como pre-release si es beta.
7. Probar actualización desde una versión anterior con el mismo certificado. Ajustes consulta el repositorio oficial por defecto; la descarga y el instalador Android exigen aprobación.

## Seguridad y privacidad
El acceso remoto proporciona acceso amplio a Termux y al Android vinculado. No compartas códigos, credenciales ni claves de vinculación. Detén la sesión, desactiva depuración inalámbrica y revoca el dispositivo cuando sea necesario. La app consulta GitHub periódicamente en primer plano si las actualizaciones automáticas están habilitadas; también permite consulta manual. No envía métricas a GitHub.
