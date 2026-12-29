#!/bin/bash
# Confere: NMA só sai com Outros + lugar sem recebedor, nunca repete; RG, Comprador e Portaria ficam para a pessoa.
A=com.votox.botaoentrega; F=0
adb shell wm size 1080x2800; adb shell wm density 420
adb install -r apk/app-debug.apk
adb shell am start -W -n $A/.MainActivity; sleep 5
adb shell settings put secure enabled_accessibility_services $A/$A.BotaoService
adb shell settings put secure accessibility_enabled 1; sleep 10
lapis() { adb shell dumpsys window windows | grep -c "Window{.*LapisEntrega}:"; }
dump() { adb shell uiautomator dump /sdcard/t.xml >/dev/null; adb pull /sdcard/t.xml t.xml >/dev/null; }
caso() { # nome recebedor documento y esperado(num|vazio)
  adb shell am start -W --activity-clear-task -n $A/.MainActivity --es rec $2 --es doc $3 $X >/dev/null; sleep 4
  [ -n "$Y" ] && { adb shell input tap 68 470; sleep 2; adb shell input tap 100 $Y; sleep 3; }
  adb shell input tap 68 470; sleep 2; adb shell input tap 100 $4; sleep 2
  [ -n "$6" ] && { adb exec-out screencap -p > s.png; echo "FOTO$6 $(base64 -w0 s.png)"; }
  adb shell dumpsys input_method | grep -q mInputShown=true && adb shell input keyevent 4; sleep 1
  dump; C=$(grep -oE '<node [^>]*class="android.widget.EditText"[^>]*>' t.xml | grep -oE ' text="[^"]*"')
  N=$(echo "$C" | grep -oE '"[0-9]{7}"'); echo "CASO $1:" $C
  if [ $5 = num ]; then [ -n "$N" ] || F=1; else [ -z "$N" ] || F=1; fi; [ "$(echo "$C" | wc -l)" = 3 ] || F=1; echo "F=$F"
  sleep 9; }
caso garagem1 Outros NMA 1035 num 1; N1=$N
caso garagem2 Outros NMA 1035 num; [ "$N1" != "$N" ] || F=1
caso rg Outros RG 1035 vazio 2
caso comprador Comprador NMA 1035 vazio
caso portaria Outros NMA 624 vazio
Y=1035; caso garagem_escada Outros NMA 761 num; caso garagem_portaria Outros NMA 624 vazio; Y=
X="--ez cru true"; caso cru_nma Outros NMA 1035 num; caso cru_rg Outros RG 1035 vazio; X=
adb shell input tap 68 470; sleep 2; adb shell input tap 100 1172; sleep 2
L=$(lapis); echo "LAPIS escondido $L"; [ "$L" = 0 ] || F=1
adb logcat -d | grep -A8 "FATAL EXCEPTION" && F=1
[ $F = 0 ] && echo "TESTE OK" || { echo "TESTE FALHOU"; exit 1; }
