#!/bin/bash
# Confere num Android virtual: preenche nome e observação, deixa o documento vazio, esconde e mostra o lápis.
A=com.votox.botaoentrega
adb shell wm size 1080x2400; adb shell wm density 420
adb install -r apk/app-debug.apk
adb shell am start -W -n $A/.MainActivity; sleep 5
adb shell settings put secure enabled_accessibility_services $A/$A.BotaoService
adb shell settings put secure accessibility_enabled 1; sleep 10
lapis() { adb shell dumpsys window windows | grep -c "Window{.*LapisEntrega}:"; }
dump() { adb shell uiautomator dump /sdcard/t.xml >/dev/null; adb pull /sdcard/t.xml t.xml >/dev/null; }
echo "LAPIS inicio $(lapis)"; L1=$(lapis)
adb shell input tap 68 470; sleep 2
adb exec-out screencap -p > s.png; echo "FOTO1 $(base64 -w0 s.png)"
adb shell input tap 100 624; sleep 2
adb exec-out screencap -p > s.png; echo "FOTO2 $(base64 -w0 s.png)"
adb shell input keyevent 111; sleep 1
dump; grep -oE '<node [^>]*class="android.widget.EditText"[^>]*>' t.xml | grep -oE ' text="[^"]*"' | tee c.txt
sleep 10
adb shell input tap 68 470; sleep 2; adb shell input tap 100 1172; sleep 2
L2=$(lapis); echo "LAPIS escondido $L2"
dump; sleep 10
B=$(grep -oE '<node [^>]*text="mostrar lápis"[^>]*>' -i t.xml | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | tr '][,' '   ')
set -- $B; adb shell input tap $((($1+$3)/2)) $((($2+$4)/2)); sleep 3
L3=$(lapis); echo "LAPIS de volta $L3"
adb logcat -d | grep -A8 "FATAL EXCEPTION"
[ "$(grep -c 'text="Portaria"' c.txt)" = 2 ] && ! grep -qE 'text="[0-9]+"' c.txt && [ "$L1" -ge 1 ] && [ "$L2" = 0 ] && [ "$L3" -ge 1 ] \
  && echo "TESTE OK" || { echo "TESTE FALHOU"; exit 1; }
