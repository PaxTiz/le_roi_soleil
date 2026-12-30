#!/bin/sh
# Redessine les images du jeu dans shared/composeResources/files (families, collection, valet, dame, journey et menu). Sur macOS, avec ImageMagick.
set -eu
cd "$(dirname "$0")"
sortie=../shared/composeResources/files/families
tmp=$(mktemp -d); trap 'rm -rf "$tmp" __pycache__ carte/__pycache__' EXIT
mkdir -p "$sortie"
python3 images.py "$tmp"
swift rendu.swift "$tmp/cartes.html" "$tmp/cartes.png" 1992 2260
# Rendu Retina (x2), reduit a une taille suffisante pour les grands ecrans.
magick "$tmp/cartes.png" -resize 3984x -crop 664x904 +repage -resize 464x "$tmp/c%02d.png"
i=0; for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf c%02d $i).png" -quality 90 "$sortie/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/c24.png" -quality 90 "$sortie/dos.webp"
# Les memes cartes, trois fois plus fines, pour les regarder de pres dans la collection.
swift rendu.swift "$tmp/cartes.html" "$tmp/cartes-hd.png" 1992 2260 5976
magick "$tmp/cartes-hd.png" -crop 996x1356 +repage "$tmp/h%02d.png"
collection=../shared/composeResources/files/collection; mkdir -p "$collection"
i=0; for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf h%02d $i).png" -quality 88 "$collection/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/h24.png" -quality 88 "$collection/dos.webp"
# La marionnette du Valet : chaque calque rogne au plus juste, et sa place dans le cadre de 920 x 1120.
swift rendu.swift "$tmp/calques.html" "$tmp/calques.png" 2760 3360 5520
magick "$tmp/calques.png" -crop 920x1120 +repage "$tmp/k%02d.png"
valet=../shared/composeResources/files/valet; mkdir -p "$valet"; : > "$valet/calques.txt"
i=0; while read -r n; do
  k="$tmp/$(printf k%02d $i).png"
  echo "$n $(magick "$k" -trim -format "%X %Y" info:)" >> "$valet/calques.txt"
  magick "$k" -trim +repage -quality 90 "$valet/$n.webp"; i=$((i + 1))
done < "$tmp/calques.txt"
# La marionnette de la Dame, pareil.
rangs=$(( ($(wc -l < "$tmp/calques-dame.txt") + 5) / 6 ))
swift rendu.swift "$tmp/calques-dame.html" "$tmp/calques-dame.png" 2760 $((rangs * 560)) 5520
magick "$tmp/calques-dame.png" -crop 920x1120 +repage "$tmp/d%02d.png"
lady=../shared/composeResources/files/dame; mkdir -p "$lady"; : > "$lady/calques.txt"
i=0; while read -r n; do
  k="$tmp/$(printf d%02d $i).png"
  echo "$n $(magick "$k" -trim -format "%X %Y" info:)" >> "$lady/calques.txt"
  magick "$k" -trim +repage -quality 90 "$lady/$n.webp"; i=$((i + 1))
done < "$tmp/calques-dame.txt"
# Les personnages de la carte : une rangee de six cases.
(cd carte && python3 personnages.py "$tmp/carte.html")
swift rendu.swift "$tmp/carte.html" "$tmp/carte.png" 1440 270
magick "$tmp/carte.png" -resize 2880x -crop 480x540 +repage "$tmp/p%d.png"
carte=../shared/composeResources/files/journey; mkdir -p "$carte"
i=0; for n in face pas-0 pas-1 pas-2 pas-3 pas-4; do
  magick "$tmp/p$i.png" -quality 90 "$carte/$n.webp"; i=$((i + 1))
done
# Les cartes du menu.
python3 menu.py "$tmp"
swift rendu.swift "$tmp/menu.html" "$tmp/menu.png" 1992 452
menu=../shared/composeResources/files/menu; mkdir -p "$menu"
magick "$tmp/menu.png" -resize 3984x -crop 664x904 +repage "$tmp/m%d.png"
i=0; for n in aventure table classique collection reglages quitter; do magick "$tmp/m$i.png" -quality 90 "$menu/$n.webp"; i=$((i + 1)); done
