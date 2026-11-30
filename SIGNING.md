# Firma de distribución / Distribution signing

La clave utilizada para las pruebas de desarrollo no debe considerarse una clave de producción. Antes de la primera descarga pública, el responsable debe generar una clave de distribución independiente y mantenerla bajo su control, preferiblemente en un equipo de confianza que no sea el teléfono de pruebas.

## Custodia de la clave

- Utilizar Android Studio o las herramientas oficiales del JDK para generar el almacén de claves de distribución, con una contraseña robusta y única elegida por el responsable.
- No transmitir la contraseña ni la clave privada mediante chats, terminales remotos, issues, commits o artefactos CI.
- Conservar una copia de seguridad cifrada y comprobar que puede recuperarse de forma segura.
- Guardar el certificado público y su huella SHA-256 para verificar futuras publicaciones.
- Mantener la misma identidad de firma durante las actualizaciones, salvo una migración de claves planificada y probada. Una APK firmada con un certificado distinto no actualizará normalmente la beta de desarrollo ya instalada. No desinstalar la beta ni borrar datos sin comprobar y autorizar previamente la migración.

## Compilación y firma separadas

GitHub Actions valida el código y prepara un artefacto explícitamente marcado UNSIGNED, con su checksum y el identificador del commit. No se entrega ninguna clave de firma a GitHub.

El responsable puede recuperar el artefacto de una ejecución satisfactoria, comprobar la procedencia y el checksum, y firmarlo localmente con las herramientas Android oficiales. Verificar el resultado mediante apksigner y generar un checksum nuevo de la APK ya firmada. El checksum del artefacto sin firmar no sirve para verificar la APK final.

No instalar, distribuir ni presentar el artefacto UNSIGNED como una Release. La publicación requiere además las pruebas de aceptación de TESTING.md y las comprobaciones de RELEASE.md.

Referencias oficiales:
- https://developer.android.com/studio/publish/app-signing
- https://developer.android.com/studio/publish/preparing/
- https://developer.android.com/tools/apksigner

## English

Keep development and distribution signing identities separate. Generate and protect the distribution keystore on a trusted system, keep an encrypted backup, and do not send private keys or passphrases to CI or chat. Verify the unsigned artifact's source commit and checksum, sign locally, verify the APK signature, and compute the final signed APK checksum. A different signing certificate generally prevents in-place upgrades from the current development beta. Test migration before removing any existing installation.
