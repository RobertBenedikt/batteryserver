#!/bin/bash
set -eu
B=${BT:-../android-15}
A=${ANDROID_JAR:-../android-35/android.jar}
mkdir -p out
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -I "$A" --manifest AndroidManifest.xml --java out -o out/base.apk out/res.zip
java com.sun.tools.javac.Main -source 8 -target 8 -classpath "$A" -d out Device.java History.java Updates.java Boot.java Watch.java Main.java Check.java Rules.java out/cz/baterie/straz/R.java
"$B/d8" --min-api 26 --lib "$A" --output out out/cz/baterie/straz/*.class
zip -jq out/base.apk out/classes.dex
"$B/zipalign" -f 4 out/base.apk out/aligned.apk
if [ ! -e ../local.p12 ]; then
 umask 077
 openssl rand -hex 24 > ../pass
 keytool -genkeypair -keystore ../local.p12 -storepass:file ../pass -alias local -keyalg RSA -validity 10000 -dname CN=Strazce
fi
"$B/apksigner" sign --ks ../local.p12 --ks-pass file:../pass --out out/BatterySaver.apk out/aligned.apk
"$B/apksigner" verify --verbose out/BatterySaver.apk
python3 - <<'PY'
import json, hashlib, xml.etree.ElementTree as ET
attrs = ET.parse('AndroidManifest.xml').getroot().attrib
info = {key:attrs['{http://schemas.android.com/apk/res/android}'+key] for key in ('versionCode','versionName')}
info['versionCode'] = int(info['versionCode'])
info['sha256'] = hashlib.sha256(open('out/BatterySaver.apk','rb').read()).hexdigest()
with open('out/update.json','w') as f:
    print(json.dumps(info,indent=2),file=f)
PY
