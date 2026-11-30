# Android Commander — distribución beta

Proyecto no oficial para Android 11+ que utiliza Termux, ADB inalámbrico y Desktop Commander Remote. No pertenece a Termux ni a Desktop Commander. El usuario autoriza el acceso remoto a su propio dispositivo. No hay inicio automático al encender el teléfono.

## Antes de publicar
- Elegir propietario y nombre de repositorio GitHub, y decidir la licencia del código propio. Revisar las licencias de las dependencias antes de distribuir.
- Proteger la clave de firma privada y su contraseña, conservar una copia de seguridad cifrada. No incluirlas en GitHub ni en los ZIP.
- Probar instalación limpia, revocación, arranque y parada, reconexión, permisos en diferentes fabricantes y descarga de una actualización firmada.
- Verificar la APK con apksigner verify --verbose --print-certs.
- Publicar SHA256SUMS junto a la APK para comprobar integridad.

## Publicación
1. Crear un repositorio GitHub y subir únicamente los archivos del ZIP de código fuente (sin credenciales, almacén de claves, SDK, cachés ni datos de usuario).
2. Crear una Release beta con etiqueta v0.8.0-beta.
3. Adjuntar Android-Commander-0.8-beta.apk y SHA256SUMS.txt.
4. En Android Commander > Inicio > Actualizaciones, introducir propietario/repositorio.
5. Buscar actualización, confirmar la descarga y abrir la APK verificada de Descargas/Android Commander.
6. Android solicita autorización de instalación. No se instala silenciosamente.
7. En versiones posteriores aumentar versionCode, mantener el package y firmar con la misma clave.

## Seguridad y privacidad
El control remoto proporciona acceso amplio al entorno Termux y al Android vinculado. No compartas claves de vinculación, códigos de acceso ni credenciales. Detén la sesión, desactiva la depuración inalámbrica y revoca el dispositivo cuando sea necesario. La aplicación consulta GitHub únicamente al pulsar Buscar actualización. No envía métricas a GitHub. El canal de actualizaciones exige HTTPS y valida la firma y versión antes de guardar una APK; no sustituye las comprobaciones del instalador Android.

## Estado
Beta para pruebas privadas. No existe todavía un repositorio público oficial. No se ha verificado la descarga extremo a extremo de una actualización propia publicada.
