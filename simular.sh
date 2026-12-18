#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
adb="$ANDROID_HOME/platform-tools/adb"
emulator="$ANDROID_HOME/emulator/emulator"
avd=Cicada_API_31
serial=emulator-5580
activity=ui.MainActivity
variant=optimized
case "${1:-}" in
  galeria) variant=debug; activity=gallery.CicadaGalleryActivity ;;
  debug) variant=debug ;;
  "") ;;
  *) echo "Uso: ./simular.sh [debug|galeria]" >&2; exit 1 ;;
esac

if ! "$emulator" -list-avds | grep -Fxq "$avd"; then
  echo "Crie o dispositivo $avd com Android 12 x86_64 no SDK." >&2
  exit 1
fi
./gradlew --max-workers=2 ":app:assemble${variant^}"
dir="app/build/outputs/apk/$variant"
filename=$(awk -F'"' '$2 == "outputFile" && $4 ~ /-x86_64-/ { print $4; exit }' "$dir/output-metadata.json")
apk="$dir/$filename"
if [[ ! -f "$apk" ]]; then
  echo "APK x86_64 não encontrado em $dir." >&2
  exit 1
fi
device() { "$adb" -s "$serial" "$@"; }

if ! "$adb" devices | awk '{print $1}' | grep -Fxq "$serial"; then
  echo "Iniciando $avd..."
  mkdir -p build
  unit=cicada-emulator.service
  systemd-run --user --collect --unit="$unit" --setenv=DISPLAY --setenv=ANDROID_HOME \
    --property="StandardOutput=append:$PWD/build/emulator.log" \
    "$emulator" -avd "$avd" -port 5580 -cores 2 -memory 2048 -gpu host -feature -Vulkan -no-boot-anim \
    -no-snapshot -camera-back none -camera-front none
fi
for ((i=0; i<150; i++)); do
  if [[ -n ${unit:-} ]] && ! systemctl --user is-active --quiet "$unit"; then
    tail -20 build/emulator.log >&2
    exit 1
  fi
  if [[ $(device shell getprop sys.boot_completed 2>/dev/null) == 1 ]]; then
    if [[ $(device emu avd name | head -1 | tr -d '\r') != "$avd" ]]; then
      echo "Outro emulador ocupa a porta 5580." >&2
      exit 1
    fi
    device shell input keyevent KEYCODE_WAKEUP
    device shell wm dismiss-keyguard
    device install -r "$apk"
    device shell am start -W -S -n "com.vidalwannabe.cicada.debug/com.vidalwannabe.cicada.$activity"
    exit 0
  fi
  sleep 2
done
echo "O emulador não iniciou em 5 minutos. Consulte build/emulator.log." >&2
exit 1
