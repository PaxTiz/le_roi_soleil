#!/bin/sh
# Régénère les références des tests golden (artEditor/references/) avec la chaîne Python
# actuelle : art/images.py + art/menu.py + carte/personnages.py + art/rendu.swift + ImageMagick,
# exactement comme art/exporter.sh. À relancer quand les scripts Python changent, ou quand le
# rendu de WebKit change (mise à jour de macOS) : les références suivent la chaîne Python, pas
# les assets commités du jeu, qui peuvent avoir été rendus par un WebKit plus ancien.
#
# art/ est copié dans un dossier temporaire avec un shared/ minimal : menu.py lit le
# journey/face.webp via un chemin relatif à art/, et exporter.sh le régénère avant le menu.
# Seuls les sous-dossiers de références sont supprimés, jamais ce script.
set -eu
cd "$(dirname "$0")/../.."          # racine du projet (le worktree)
ref=artEditor/references
rm -rf "$ref/valet" "$ref/dame" "$ref/families" "$ref/collection" "$ref/journey" "$ref/menu"
tmp=$(mktemp -d); trap 'rm -rf "$tmp" art/__pycache__ art/carte/__pycache__' EXIT
cp -R art "$tmp/art"
mkdir -p "$tmp/shared/composeResources/files/fonts" "$tmp/shared/composeResources/files/journey"
cp shared/composeResources/files/fonts/Lexend.ttf "$tmp/shared/composeResources/files/fonts/"

# Les pages HTML de images.py (cartes, calques du Valet, calques de la Dame).
(cd "$tmp/art" && python3 images.py "$tmp")

# --- Le Valet : calques rognés au plus juste, et leur place dans le cadre de 920 x 1120.
mkdir -p "$ref/valet"
swift art/rendu.swift "$tmp/calques.html" "$tmp/calques.png" 2760 3360 5520
magick "$tmp/calques.png" -crop 920x1120 +repage "$tmp/k%02d.png"
i=0
while read -r n; do
  k="$tmp/$(printf k%02d $i).png"
  echo "$n $(magick "$k" -trim -format "%X %Y" info:)"
  magick "$k" -trim +repage -quality 90 "$ref/valet/$n.webp"
  i=$((i + 1))
done < "$tmp/calques.txt" > "$ref/valet/calques.txt"
echo "$i références valet"

# --- La Dame, pareil (sa Fontange monte plus haut).
mkdir -p "$ref/dame"
rangs=$(( ($(wc -l < "$tmp/calques-dame.txt") + 5) / 6 ))
swift art/rendu.swift "$tmp/calques-dame.html" "$tmp/calques-dame.png" 2760 $((rangs * 560)) 5520
magick "$tmp/calques-dame.png" -crop 920x1120 +repage "$tmp/d%02d.png"
i=0
while read -r n; do
  k="$tmp/$(printf d%02d $i).png"
  echo "$n $(magick "$k" -trim -format "%X %Y" info:)"
  magick "$k" -trim +repage -quality 90 "$ref/dame/$n.webp"
  i=$((i + 1))
done < "$tmp/calques-dame.txt" > "$ref/dame/calques.txt"
echo "$i références dame"

# --- Les cartes des familles : page rendue à 2x, cases de 664x904 réduites à 464 de large.
mkdir -p "$ref/families"
swift art/rendu.swift "$tmp/cartes.html" "$tmp/cartes.png" 1992 2260
magick "$tmp/cartes.png" -resize 3984x -crop 664x904 +repage -resize 464x "$tmp/c%02d.png"
i=0
for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf c%02d $i).png" -quality 90 "$ref/families/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/c24.png" -quality 90 "$ref/families/dos.webp"
echo "25 références families"

# --- La collection : les mêmes cartes à 3x, sans réduction.
mkdir -p "$ref/collection"
swift art/rendu.swift "$tmp/cartes.html" "$tmp/cartes-hd.png" 1992 2260 5976
magick "$tmp/cartes-hd.png" -crop 996x1356 +repage "$tmp/h%02d.png"
i=0
for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf h%02d $i).png" -quality 88 "$ref/collection/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/h24.png" -quality 88 "$ref/collection/dos.webp"
echo "25 références collection"

# --- Le journey : une rangée de six cases de 240x270, rendues à 2x.
mkdir -p "$ref/journey"
(cd "$tmp/art/carte" && python3 personnages.py "$tmp/carte.html")
swift art/rendu.swift "$tmp/carte.html" "$tmp/carte.png" 1440 270
magick "$tmp/carte.png" -resize 2880x -crop 480x540 +repage "$tmp/p%d.png"
i=0
for n in face pas-0 pas-1 pas-2 pas-3 pas-4; do
  magick "$tmp/p$i.png" -quality 90 "$ref/journey/$n.webp"
  i=$((i + 1))
done
# menu.py lit le face.webp frais, comme dans exporter.sh.
cp "$ref/journey/face.webp" "$tmp/shared/composeResources/files/journey/face.webp"
echo "6 références journey"

# --- Le menu : six arcane de 332x452, rendus à 2x, cases de 664x904.
mkdir -p "$ref/menu"
(cd "$tmp/art" && python3 menu.py "$tmp")
swift art/rendu.swift "$tmp/menu.html" "$tmp/menu.png" 1992 452
magick "$tmp/menu.png" -resize 3984x -crop 664x904 +repage "$tmp/m%d.png"
i=0
for n in aventure table classique collection reglages quitter; do
  magick "$tmp/m$i.png" -quality 90 "$ref/menu/$n.webp"; i=$((i + 1))
done
echo "6 références menu"
