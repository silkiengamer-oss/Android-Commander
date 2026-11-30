#!/usr/bin/env bash
set -euo pipefail
: "${ANDROID_JAR:?Ruta a android.jar API 35}"
: "${KEYSTORE:?Ruta a tu almacén de claves}"
: "${KEY_ALIAS:?Alias}"
: "${KS_PASS:?Contraseña del almacén}"
: "${KEY_PASS:?Contraseña de la clave}"
mkdir -p build/classes build/dex
aapt2 compile --dir res -o build/resources.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets -o build/base.apk build/resources.zip
javac --release 8 -encoding UTF-8 -cp "$ANDROID_JAR" -d build/classes src/app/androidcommander/local/*.java
jar cf build/classes.jar -C build/classes .
d8 --min-api 30 --lib "$ANDROID_JAR" --output build/dex build/classes.jar
(cd build/dex; jar uf ../base.apk classes.dex)
apksigner sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" --ks-pass env:KS_PASS --key-pass env:KEY_PASS --out Android-Commander-0.9.1-beta.apk build/base.apk
apksigner verify --verbose Android-Commander-0.9.1-beta.apk
