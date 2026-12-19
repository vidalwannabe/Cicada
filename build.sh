#!/bin/bash
set -e
install_apk=true
gradle_args=(-Pcicada.skipR8=true)
for option in "$@"; do
  case "$option" in
    --no-install) install_apk=false ;;
    --r8) gradle_args=() ;;
    *) echo "Uso: ./build.sh [--no-install] [--r8]" >&2; exit 1 ;;
  esac
done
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
# O app/build.gradle.kts lê a chave das propriedades CICADA_RELEASE_*; ORG_GRADLE_PROJECT_ as entrega ao Gradle
export ORG_GRADLE_PROJECT_CICADA_RELEASE_STORE_FILE="$(prop storeFile)"
export ORG_GRADLE_PROJECT_CICADA_RELEASE_STORE_PASSWORD="$(prop storePassword)"
export ORG_GRADLE_PROJECT_CICADA_RELEASE_KEY_ALIAS="$(prop keyAlias)"
export ORG_GRADLE_PROJECT_CICADA_RELEASE_KEY_PASSWORD="$(prop keyPassword)"

./gradlew --max-workers=2 --no-daemon "${gradle_args[@]}" :app:assembleRelease
dir=app/build/outputs/apk/release
# Use o nome produzido pelo Gradle, inclusive quando versionName é calculado.
version=$(awk -F'"' '$2 == "versionName" { print $4; exit }' "$dir/output-metadata.json")
APK="$dir/cicada_${version}.apk"
mv "$dir/Cicada-${version}-universal-release.apk" "$APK"

echo "APK gerado em $PWD/$APK"

if [[ $install_apk == false ]]; then
  exit 0
fi

ADB="$ANDROID_HOME/platform-tools/adb"
if [[ ! -x "$ADB" ]]; then
  ADB=$(command -v adb) || { echo "ADB não encontrado. Instalação ignorada."; exit 0; }
fi

devices=$("$ADB" devices)
mapfile -t phones < <(awk -v serial="${ANDROID_SERIAL:-}" '
  $2 == "device" && $1 !~ /^emulator-/ && (!length(serial) || $1 == serial) { print $1 }
' <<< "$devices")

case ${#phones[@]} in
  0) echo "Nenhum celular disponível e autorizado via ADB. Instalação ignorada." ;;
  1)
    echo "Instalando Cicada em ${phones[0]}..."
    "$ADB" -s "${phones[0]}" install -r "$APK"
    ;;
  *) echo "Mais de um celular conectado. Defina ANDROID_SERIAL para escolher onde instalar." ;;
esac
