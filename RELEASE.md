# Android Commander — publicación y mantenimiento

Proyecto independiente para Android 11+, Termux, ADB inalámbrico y Desktop Commander Remote. El acceso remoto exige autorización y no se inicia al arrancar.

## Estado actual
- Repositorio: https://github.com/silkiengamer-oss/Android-Commander
- Release pública: v0.8.0-beta.
- Candidata en desarrollo: 0.9.10-beta, versionCode 20. Aún no publicada ni validada en un dispositivo real; 0.9.9 superó la actualización, la parada/reanudación RDC y la reconexión ADB en REDMAGIC Android 16.
- La beta pública 0.8 y una APK local 0.9.5 tienen el mismo certificado público. Mantener la identidad de firma original (SIGNING.md).

## Puerta de calidad
- [ ] Revisar código, licencias y cambios.
- [ ] Verificar copia de recuperación cifrada de la clave original bajo control del responsable.
- [ ] Compilar desde el commit revisado, comprobar el candidato, firmar localmente y verificar certificado, paquete, versión y checksum final.
- [ ] Probar actualización sin desinstalación en un dispositivo real con Termux preparado.
- [ ] Probar permisos denegados, preparación incompleta, desconexión/reconexión ADB, inicio, parada y revocación RDC.
- [ ] Probar descarga, verificación de APK guardada y rechazo de APK antigua, alterada o firmada con otro certificado.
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
