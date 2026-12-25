#!/bin/bash
# Instala o app num Android virtual, liga o serviço, toca em Entrega > Portaria e confere os campos.
adb shell wm size 1080x1920; adb shell wm density 420
adb install -r apk/app-debug.apk
adb shell am start -W -n com.votox.botaoentrega/.MainActivity
sleep 5
adb shell settings put secure enabled_accessibility_services com.votox.botaoentrega/com.votox.botaoentrega.BotaoService
adb shell settings put secure accessibility_enabled 1
sleep 10
adb shell input tap 130 495
sleep 3
adb shell input tap 130 620
sleep 3
adb shell uiautomator dump /sdcard/t.xml
adb pull /sdcard/t.xml t.xml
echo "CAMPOS:"
grep -oE '<node [^>]*class="android.widget.EditText"[^>]*>' t.xml | grep -oE ' text="[^"]*"' | tee campos.txt
adb logcat -d | grep -E "AndroidRuntime|FATAL" | tail -20
[ "$(grep -c 'text="Portaria"' campos.txt)" = 2 ] && grep -qE 'text="[0-9]{7}"' campos.txt && echo "TESTE OK" || { echo "TESTE FALHOU"; exit 1; }
