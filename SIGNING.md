# Firma de distribución / Distribution signing

La beta pública 0.8 y una APK local 0.9.5 compatible comparten el certificado de distribución SHA-256 público:

`7aa5716d4755649585909d728c491c4dc448cb55d39fea33877f018670711b67`

Conservar esa identidad permite actualizar sin desinstalar. No generar otra clave para sustituirla sin una migración planificada. Esta huella no es una contraseña ni contiene la clave privada.

## Custodia de la clave

- Mantener la clave original bajo el control del responsable y conservar una copia de recuperación cifrada.
- No transmitir contraseñas ni claves privadas en chats, terminales remotos, issues, commits, CI o artefactos.
- No desinstalar la beta ni borrar datos para resolver un conflicto de firma.

## Candidato y firma local (Windows)

1. Obtener el artefacto `Android-Commander-UNSIGNED-candidate` de la ejecución de validación del commit revisado. Contiene la APK sin firmar, CANDIDATE.json, SHA256SUMS.txt, SOURCE-COMMIT.txt y las herramientas locales.
2. Descomprimir y revisar el commit y checksum contra la ejecución de GitHub. El recibo detecta alteraciones accidentales pero no sustituye la comprobación independiente de procedencia.
3. Ejecutar `Firmar.cmd` localmente, seleccionar el almacén original y, si hace falta, indicar su alias. Las herramientas oficiales Android Build Tools 35.0.0 y Java deben estar instaladas.
4. apksigner solicitará las contraseñas directamente en la ventana local. No enviarlas ni introducirlas en un terminal remoto.
5. Se comprobarán versión, paquete, alineación y firma. Solo si coincide el certificado original se creará `signed/` con la APK, SHA256SUMS.txt, RELEASE-RECEIPT.json, el commit y la huella pública. Una firma distinta se rechazará. No se sobrescriben resultados anteriores.
6. Comprobar la actualización en un dispositivo real y completar TESTING.md y RELEASE.md antes de publicar.

Para comprobar el candidato sin firmarlo: `powershell.exe -NoProfile -File .\sign-release.ps1 -VerifyOnly`. Si la política local impide ejecutar scripts, usar una alternativa autorizada por el responsable; no deshabilitar la política.

La APK UNSIGNED no se instala ni se adjunta a una Release pública. El checksum sin firmar no es el de la APK final. El helper no publica ni instala.

Referencias: https://developer.android.com/tools/apksigner · https://developer.android.com/studio/publish/app-signing

## English

The public 0.8 and compatible local 0.9.5 APK share the pinned public signing certificate above. Keep the original distribution identity and encrypted recovery backup. Verify the candidate's provenance and checksum, sign on a trusted local machine with the official tools, verify the pinned certificate and final APK hash, and test the upgrade before publishing. The helper does not store passwords or publish anything. Never send private keys or passphrases to chat, remote terminals, or CI.
