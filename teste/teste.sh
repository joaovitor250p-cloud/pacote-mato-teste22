#!/bin/bash
# Instala o app num Android virtual e confere: lápis > Portaria preenche os três campos.
A=com.votox.botaoentrega
adb shell wm size 1080x1920; adb shell wm density 420
adb install -r apk/app-debug.apk
adb shell am start -W -n $A/.MainActivity; sleep 5
adb shell settings put secure enabled_accessibility_services $A/$A.BotaoService
adb shell settings put secure accessibility_enabled 1; sleep 10
ler() { adb shell uiautomator dump /sdcard/t.xml >/dev/null; adb pull /sdcard/t.xml t.xml >/dev/null
  grep -oE '<node [^>]*class="android.widget.EditText"[^>]*>' t.xml | grep -oE ' text="[^"]*"'; }
adb shell input tap 68 500; sleep 2
adb exec-out screencap -p > s.png; echo "FOTO1 $(base64 -w0 s.png)"
adb shell input tap 100 655; sleep 1
adb exec-out screencap -p > s.png; echo "FOTO2 $(base64 -w0 s.png)"
sleep 2; echo "CASO1"; ler | tee c1.txt
sleep 10
adb shell am start -W --activity-clear-task -n $A/.MainActivity --ez longe true; sleep 5
adb shell input tap 68 500; sleep 2; adb shell input tap 100 655; sleep 2
for i in 1 2 3 4; do adb shell input swipe 900 1500 900 400 200; done; sleep 2
echo "CASO2 (observação fora da vista)"; ler | tee c2.txt
adb logcat -d | grep -A8 "FATAL EXCEPTION"
[ "$(grep -c 'text="Portaria"' c1.txt)" = 2 ] && grep -qE 'text="[0-9]{7}"' c1.txt && grep -q 'text="Portaria"' c2.txt \
  && echo "TESTE OK" || { echo "TESTE FALHOU"; exit 1; }
