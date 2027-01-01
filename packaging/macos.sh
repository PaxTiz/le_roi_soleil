#!/bin/sh
# Fabrique "release/The Shady Court.app", autonome (Java inclus).
# Le Kotlin Toolchain ne produit que des jars : jpackage, fourni avec le JDK, fait le reste.
set -eu
cd "$(dirname "$0")/.."

JDK="${JAVA_HOME:-$(/usr/libexec/java_home -v 21+)}"
input=$(mktemp -d)
trap 'rm -rf "$input"' EXIT

# `kotlin package -f executable-jar` ne convient pas : il range tous les jars au même endroit, or
# AndroidX et JetBrains publient chacun un `runtime-desktop-<version>.jar`, et l'un écrase l'autre.
# On demande donc à Java le classpath exact (`--dry-run` : sans lancer le jeu).
./kotlin run -m desktopApp --no-compose-hot-reload \
  --jvm-args="-XshowSettings:properties --dry-run" > "$input/settings.txt" 2>&1
awk '/java\.class\.path = /{on=1; sub(/.*= /,"")} on&&/ = /{exit} on{gsub(/^[ \t]+|[ \t]+$/,""); print}' \
  "$input/settings.txt" | tr ':' '\n' | grep '\.jar$' > "$input/classpath.txt" || true
[ -s "$input/classpath.txt" ] || { cat "$input/settings.txt" >&2; echo "Classpath introuvable" >&2; exit 1; }

mkdir "$input/lib"
n=0
main=
while IFS= read -r jar; do
  case "$jar" in
    */skiko-awt-runtime-all-*) continue ;; # moteurs de tous les systèmes : celui du Mac suffit
  esac
  n=$((n + 1))
  name="$(printf %03d $n)-$(basename "$jar")"
  cp "$jar" "$input/lib/$name"
  case "$jar" in */desktopApp-jvm.jar) main="$name" ;; esac
done < "$input/classpath.txt"
[ -n "$main" ] || { echo "Jar de l'application introuvable" >&2; exit 1; }

rm -rf "release/The Shady Court.app"
"$JDK/bin/jpackage" --type app-image --name "The Shady Court" --app-version 1.0.0 \
  --input "$input/lib" --main-jar "$main" --main-class solitaire.app.MainKt --dest release \
  --icon packaging/icon.icns --mac-package-identifier local.solitaire \
  --add-modules java.desktop,java.logging,java.management,jdk.unsupported \
  --java-options "--enable-native-access=ALL-UNNAMED"
echo "Prêt : release/The Shady Court.app ($n jars)"
