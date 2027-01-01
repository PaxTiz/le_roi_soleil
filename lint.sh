#!/bin/sh
# Le style Kotlin du projet, vérifié par ktlint. La version et le checksum sont épinglés, comme pour ./kotlin.
#   ./lint.sh            vérifie les fichiers Kotlin modifiés depuis origin/main
#   ./lint.sh --all      vérifie tout le dépôt
#   ./lint.sh -F …      reformate au lieu de vérifier (mêmes cibles)
# Les règles actives et désactivées sont celles de .editorconfig, à la racine.
set -eu
cd "$(dirname "$0")"

VERSION=1.8.0
SHA256=369ad2b789f95a011f807e1fcb690ccef80bd7cd014fd139e73ae82dcc0baeab
JAR="build/tools/ktlint-$VERSION.jar"
URL="https://repo1.maven.org/maven2/com/pinterest/ktlint/ktlint-cli/$VERSION/ktlint-cli-$VERSION-all.jar"

if [ ! -f "$JAR" ] || [ "$(sha256sum "$JAR" | cut -d' ' -f1)" != "$SHA256" ]; then
    echo "Téléchargement de ktlint $VERSION…"
    mkdir -p build/tools
    curl -sfL -o "$JAR.part" "$URL"
    echo "$SHA256  $JAR.part" | sha256sum -c - >/dev/null
    mv "$JAR.part" "$JAR"
fi

ALL=0
case "${1:-}" in --all) ALL=1; shift ;; esac
if [ "$ALL" = 1 ]; then
    FILES=$(git ls-files '*.kt')
else
    FILES=$( { git diff --name-only --diff-filter=ACM origin/main; git ls-files --others --exclude-standard; } | grep '\.kt$' || true)
fi
[ -n "$FILES" ] || { echo "Aucun fichier Kotlin modifié : rien à vérifier."; exit 0; }
# shellcheck disable=SC2086
exec java -jar "$JAR" "$@" $FILES
