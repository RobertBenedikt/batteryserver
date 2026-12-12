# Sestavení a vydání / Build and release

Linux · JDK 21 · Android SDK 35 · Build Tools 35.0.0 · Python 3 · OpenSSL · zip

```bash
export BT="$ANDROID_HOME/build-tools/35.0.0"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
javac -d tests Test.java Rules.java
java -ea -cp tests cz.baterie.straz.Test
bash build.sh
```

**CZ** Pracujte v samostatné složce. Skript vytvoří podpisový klíč a heslo v nadřazené složce jako local.p12 a pass, pokud klíč chybí. Chraňte oba soubory a nikdy je nepublikujte. Vlastní sestavení s jiným klíčem nenahradí oficiální instalaci.

Pro další vydání zvyšte versionCode a versionName v AndroidManifest.xml, otestujte a sestavte s původním klíčem. Změňte také version v odkazech na APK v obou README. Zkopírujte oba výstupy níže a publikujte je ve stejném commitu na main spolu se zdroji. Kontrola v telefonu může proběhnout až za několik hodin.

**EN** Use an isolated directory. The script generates local.p12 and pass in the parent directory if the key is missing. Protect both files and never publish them. Independently signed builds cannot replace official installations.

For a release increment versionCode and versionName in AndroidManifest.xml, test and build with the original key. Update the APK link version in both READMEs. Copy both outputs below. Publish them together with the sources in one commit on main. Devices may take several hours to check.

```bash
cp out/BatterySaver.apk out/update.json .
sha256sum BatterySaver.apk
"$BT/apksigner" verify --print-certs BatterySaver.apk
```

Certificate SHA-256 · `302d4ea0a3b1bc02f6a60731a4fd23f21ad9b080e876aa5b76e8a609d3771ba7`
