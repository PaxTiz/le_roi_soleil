#!/bin/sh
# Régénère les références du test golden (artEditor/references/valet/) avec la chaîne Python
# actuelle : art/images.py + art/rendu.swift + ImageMagick, exactement comme art/exporter.sh.
# À relancer quand les scripts Python changent, ou quand le rendu de WebKit change (mise à jour
# de macOS) : les références suivent la chaîne Python, pas les assets commités du jeu, qui peuvent
# avoir été rendus par un WebKit plus ancien.
set -eu
cd "$(dirname "$0")/../.."          # racine du projet
ref=artEditor/references/valet
rm -rf "$ref"; mkdir -p "$ref"
tmp=$(mktemp -d); trap 'rm -rf "$tmp" art/__pycache__ art/carte/__pycache__' EXIT
(cd art && python3 images.py "$tmp")
swift art/rendu.swift "$tmp/calques.html" "$tmp/calques.png" 2760 3360 5520
magick "$tmp/calques.png" -crop 920x1120 +repage "$tmp/k%02d.png"
i=0
while read -r n; do
  k="$tmp/$(printf k%02d $i).png"
  echo "$n $(magick "$k" -trim -format "%X %Y" info:)"
  magick "$k" -trim +repage -quality 90 "$ref/$n.webp"
  i=$((i + 1))
done < "$tmp/calques.txt" > "$ref/calques.txt"
echo "$i références écrites dans $ref"
