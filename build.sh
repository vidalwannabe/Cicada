#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/.local/opt/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
echo "sdk.dir=$ANDROID_HOME" > local.properties

# O app/build.gradle.kts exige o package.properties (fora do git); o tipo aparece na tela Sobre
[ -f package.properties ] || echo "releaseType=Release" > package.properties

# Sem chave, o release sai sem assinatura e o Android não instala o APK
if [ ! -f keystore.properties ]; then
  echo "Falta o keystore.properties com a chave de release" >&2
  exit 1
fi
prop() { grep -m1 "^$1=" keystore.properties | cut -d= -f2-; }
# O app/build.gradle.kts lê a chave das propriedades AKANE_RELEASE_*; ORG_GRADLE_PROJECT_ as entrega ao Gradle
export ORG_GRADLE_PROJECT_AKANE_RELEASE_STORE_FILE="$(prop storeFile)"
export ORG_GRADLE_PROJECT_AKANE_RELEASE_STORE_PASSWORD="$(prop storePassword)"
export ORG_GRADLE_PROJECT_AKANE_RELEASE_KEY_ALIAS="$(prop keyAlias)"
export ORG_GRADLE_PROJECT_AKANE_RELEASE_KEY_PASSWORD="$(prop keyPassword)"

VER=$(grep -oP 'versionName = "\K[^"]+' app/build.gradle.kts)
NAME="cicada_${VER}.apk"

./gradlew --no-daemon :app:assembleRelease
APK="app/build/outputs/apk/release/$NAME"
mv "app/build/outputs/apk/release/Cicada-${VER}-universal-release.apk" "$APK"

D=$(ls -d /run/user/1000/gvfs/sftp:host=*/storage/emulated/0 2>/dev/null | head -1)
if [ -n "$D" ]; then
  cp "$APK" "$D/Documents/$NAME.part" && mv "$D/Documents/$NAME.part" "$D/Documents/$NAME"
  echo "APK copiado para Documents/$NAME no celular"
else
  echo "Celular não montado. APK em $(pwd)/$APK"
fi
