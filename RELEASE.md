# Android Commander — publicación y mantenimiento

Proyecto independiente y no oficial para Android 11+. Utiliza Termux, ADB inalámbrico y Desktop Commander Remote. El acceso remoto requiere autorización del usuario y no se inicia al arrancar el teléfono.

## Estado actual
- Repositorio público: https://github.com/silkiengamer-oss/Android-Commander
- Código publicado: 0.8.0-beta, licencia MIT.
- Candidato 0.8.0-beta firmado con certificado de distribución, instalado y verificado en REDMAGIC con Android 16. Aún no publicado.
- La primera Release pública requiere completar las comprobaciones descritas a continuación.

## Puerta de calidad antes de publicar
- [ ] Revisar el código y las licencias de las dependencias.
- [x] Generar la clave de distribución y protegerla localmente. El certificado es distinto al de desarrollo: las APK de desarrollo no se actualizan directamente.
- [ ] Preparar una copia de recuperación cifrada e independiente del equipo y verificar su recuperación. No publicar contraseñas, claves ni archivos de sesión.
- [x] Compilar desde una copia limpia del repositorio y verificar la firma mediante `apksigner verify --verbose --print-certs`.
- [x] Generar el archivo SHA256SUMS.txt para la APK de distribución.
- [x] Verificar la instalación del candidato firmado en un dispositivo real con Termux preparado (REDMAGIC, Android 16).
- [ ] Ampliar la matriz de fabricantes y versiones antes de declarar compatibilidad estable. No es un bloqueo para la beta experimental.
- [ ] Probar permisos denegados, preparación incompleta, desconexión ADB, inicio, detención y revocación de RDC.
- [ ] Probar la descarga de una actualización válida y el rechazo de una APK antigua, modificada o con firma diferente.
- [ ] Habilitar un canal privado de reporte de vulnerabilidades.

## Publicación en GitHub Releases
1. Elegir un número de versión que coincida con AndroidManifest.xml; aumentar versionCode con cada actualización.
2. Compilar y firmar con la clave de distribución protegida. Verificar el certificado y el hash.
3. Crear un borrador desde https://github.com/silkiengamer-oss/Android-Commander/releases/new y seleccionar el commit de esa compilación.
4. Adjuntar la APK firmada y SHA256SUMS.txt; incluir requisitos, cambios, riesgos y limitaciones. Marcar como pre-release mientras sea beta.
5. Revisar el borrador antes de publicarlo.
6. En la app, ir a Inicio > Actualizaciones y configurar `silkiengamer-oss/Android-Commander`. La búsqueda y descarga requieren una acción del usuario; Android controla la instalación.
7. Verificar la actualización con una segunda versión firmada con el mismo certificado de distribución.

## Seguridad y privacidad
El acceso remoto proporciona acceso amplio al entorno Termux y al Android vinculado. No compartas claves de vinculación, códigos de acceso ni credenciales. Detén la sesión, desactiva la depuración inalámbrica y revoca el dispositivo cuando sea necesario. La aplicación consulta GitHub al pulsar Buscar actualización y no envía métricas a GitHub. HTTPS, la comprobación del paquete y del certificado y la comprobación de versión no sustituyen las verificaciones del instalador Android.
