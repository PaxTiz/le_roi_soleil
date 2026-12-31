#!/bin/sh
# Redessine la banniere du titre et l'icone du jeu, dans toutes les tailles que demande chaque plateforme.
# Sur macOS, avec ImageMagick. A relancer apres avoir touche a identite.py ou a joker.py.
set -eu
cd "$(dirname "$0")"
tmp=$(mktemp -d); trap 'rm -rf "$tmp" __pycache__' EXIT
python3 identite.py "$tmp"
dessine() { swift rendu.swift "$tmp/$1.html" "$tmp/$1.png" "$2" "$3" "$4" > /dev/null; }
dessine banniere 1200 260 1200
for n in icone petite; do dessine $n 512 512 512; done                 # 1024 pixels : le rendu est double
for n in android-fond android-devant; do dessine $n 768 768 768; done
dessine joker 1500 1240 1000
magick "$tmp/banniere.png" -trim +repage -resize 1875x -quality 90 ../shared/composeResources/files/menu/titre.webp
magick "$tmp/joker.png" -resize 1500x -quality 88 ../docs/joker.webp
# Jusqu'a 48 pixels, l'icone prend son dessin simplifie.
modele() { if [ "$1" -le 48 ]; then echo "$tmp/$2petite.png"; else echo "$tmp/$2icone.png"; fi; }
image() { magick "$1" -filter Lanczos -resize "$2x$2" -strip -define png:exclude-chunk=time "PNG32:$3"; }

# iOS et iPadOS : une seule image, pleine et sans transparence. Xcode en tire les autres, et le systeme arrondit les coins.
ios=../iosApp/src/Assets.xcassets/AppIcon.appiconset; mkdir -p "$ios"
magick "$tmp/icone.png" -background '#1d0d18' -alpha remove -alpha off -strip "PNG24:$ios/icone.png"

# Android : deux couches que le telephone decoupe a sa forme, et une silhouette pour les icones a la couleur du theme.
# L'encre y devient du vide : c'est elle qui dessine le visage.
magick "$tmp/android-devant.png" \( +clone -alpha off -colorspace Gray -level 14%,26% \) \( -clone 0 -alpha extract \) \
  -delete 0 -compose Multiply -composite "$tmp/masque.png"
magick -size 1536x1536 xc:white "$tmp/masque.png" -alpha off -compose CopyOpacity -composite "$tmp/android-silhouette.png"
res=../androidApp/res
for d in mdpi:108 hdpi:162 xhdpi:216 xxhdpi:324 xxxhdpi:432; do
  dossier="$res/mipmap-${d%:*}"; mkdir -p "$dossier"
  for n in fond devant silhouette; do
    magick "$tmp/android-$n.png" -filter Lanczos -resize "${d#*:}x" -strip -quality 92 "$dossier/icone_$n.webp"
  done
done

# Mac : le carre arrondi d'Apple (824 sur 1024), avec son ombre.
for n in icone petite; do
  magick "$tmp/$n.png" -resize 824x824 \( -size 824x824 xc:black -fill white -draw 'roundrectangle 0,0,823,823,185,185' \) -alpha off -compose CopyOpacity -composite -compose Over \
    -background none -gravity center -extent 1024x1024 "$tmp/corps.png"
  magick "$tmp/corps.png" \( +clone -background black -shadow '35x14+0+12' \) +swap -background none -layers merge +repage -gravity center -extent 1024x1024 "$tmp/mac-$n.png"
  # Windows et Linux : le meme, mais il remplit presque tout son cadre.
  magick "$tmp/corps.png" -gravity center -crop 852x852+0+0 +repage "$tmp/pc-$n.png"
done
set="$tmp/icon.iconset"; mkdir "$set"
for t in 16 32 128 256 512; do
  image "$(modele $t mac-)" $t "$set/icon_${t}x$t.png"
  image "$(modele $((t * 2)) mac-)" $((t * 2)) "$set/icon_${t}x$t@2x.png"
done
iconutil -c icns "$set" -o ../packaging/icon.icns

# Linux : une image par taille, comme les range le theme hicolor.
linux=../packaging/linux; mkdir -p "$linux"
for t in 16 22 24 32 48 64 96 128 256 512; do image "$(modele $t pc-)" $t "$linux/$t.png"; done
# Windows : les tailles de la barre des taches et de l'explorateur, a toutes les echelles d'ecran, dans un seul fichier.
liste=; for t in 16 20 24 32 40 48 64 96 128 256; do image "$(modele $t pc-)" $t "$tmp/w$t.png"; liste="$liste $tmp/w$t.png"; done
magick $liste ../packaging/icon.ico
# La fenetre du jeu, sous Windows et Linux.
mkdir -p ../desktopApp/resources; image "$tmp/pc-icone.png" 256 ../desktopApp/resources/icone.png

# Les magasins demandent leur image a part, pleine : Google Play, et la communaute Steam. L'App Store prend celle d'iOS.
magasins=../packaging/magasins; mkdir -p "$magasins"
magick "$tmp/icone.png" -resize 512x512 -background '#1d0d18' -alpha remove -alpha off -strip "PNG24:$magasins/google-play-512.png"
magick "$tmp/icone.png" -resize 184x184 -background '#1d0d18' -alpha remove -alpha off -strip -quality 95 "$magasins/steam-184.jpg"
