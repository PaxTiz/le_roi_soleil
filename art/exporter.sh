#!/bin/sh
# Redessine les images du jeu dans desktopApp/resources (families, collection, journey et menu). Sur macOS, avec ImageMagick.
set -eu
cd "$(dirname "$0")"
sortie=../desktopApp/resources/families
tmp=$(mktemp -d); trap 'rm -rf "$tmp" __pycache__ carte/__pycache__' EXIT
mkdir -p "$sortie"
python3 images.py "$tmp"
swift rendu.swift "$tmp/cartes.html" "$tmp/cartes.png" 1992 2260
swift rendu.swift "$tmp/valet.html" "$tmp/valet.png" 1380 560
# Rendu Retina (x2), reduit a une taille suffisante pour les grands ecrans.
magick "$tmp/cartes.png" -resize 3984x -crop 664x904 +repage -resize 464x "$tmp/c%02d.png"
i=0; for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf c%02d $i).png" -quality 90 "$sortie/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/c24.png" -quality 90 "$sortie/dos.webp"
# Les memes cartes, trois fois plus fines, pour les regarder de pres dans la collection.
swift rendu.swift "$tmp/cartes.html" "$tmp/cartes-hd.png" 1992 2260 5976
magick "$tmp/cartes-hd.png" -crop 996x1356 +repage "$tmp/h%02d.png"
collection=../desktopApp/resources/collection; mkdir -p "$collection"
i=0; for f in 0 1 2 3; do for a in 1 2 3 4 5 6; do
  magick "$tmp/$(printf h%02d $i).png" -quality 88 "$collection/$f-$a.webp"; i=$((i + 1))
done; done
magick "$tmp/h24.png" -quality 88 "$collection/dos.webp"
magick "$tmp/valet.png" -resize 2760x -crop 920x1120 +repage "$tmp/v%d.png"
i=0; for h in malin furieux hilare; do magick "$tmp/v$i.png" -quality 90 "$sortie/valet-$h.webp"; i=$((i + 1)); done
# Les personnages de la carte : une rangee de neuf cases.
(cd carte && python3 personnages.py "$tmp/carte.html")
swift rendu.swift "$tmp/carte.html" "$tmp/carte.png" 2160 270
magick "$tmp/carte.png" -resize 4320x -crop 480x540 +repage "$tmp/p%d.png"
carte=../desktopApp/resources/journey; mkdir -p "$carte"
i=0; for n in face pas-0 pas-1 pas-2 pas-3 pas-4 valet-malin valet-furieux valet-hilare; do
  magick "$tmp/p$i.png" -quality 90 "$carte/$n.webp"; i=$((i + 1))
done
# Les cartes du menu.
python3 menu.py "$tmp"
swift rendu.swift "$tmp/menu.html" "$tmp/menu.png" 1992 452
menu=../desktopApp/resources/menu; mkdir -p "$menu"
magick "$tmp/menu.png" -resize 3984x -crop 664x904 +repage "$tmp/m%d.png"
i=0; for n in aventure table classique collection reglages quitter; do magick "$tmp/m$i.png" -quality 90 "$menu/$n.webp"; i=$((i + 1)); done
