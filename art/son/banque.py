# Telecharge les enregistrements dont sont faits les sons du jeu : python3 banque.py dossier
# Tout est dans le domaine public (CC0), sauf le choeur : la VCSL et la VSCO 2 CE de Versilian Studios (les instruments), et les sons de Kenney
# (cartes, bois, pieces, voix), pris dans deux copies de GitHub. Environ 1,8 Go, a garder hors du depot.
import json, re, subprocess, sys, urllib.parse, urllib.request, zipfile
from pathlib import Path
CHOIX={
 ("sgossner/VCSL","master","notes/VCSL"):r"(Baroque (Alto|Soprano) Recorder/|Baroque Tenor Recorder/(SusVib|Staccato)|Harpsichord, Italian/|Folk Harp/|Strumstick/Finger|Plucked/Pluck|Frame Drum/|Darbuka/|Tambourine [12]/|Rope Tension|Sleigh Bells/|Claves/|Woodblock/|Slapstick/|Ratchet/|Ball Whistle/|Finger Cymbals/|Cajon/|Bass Drum 1/|Flexatone/|Hand Bells, Nepalese/|Renaissance Organ/(8'|Full)|Didgeridoo/|LongBow/|Anvil/|Gong 1/|Glockenspiel/|Mark Trees/|Suspended Cymbal 1/susCymb1_cresc|Bass Drum 2/).*\.wav$",
 ("sgossner/VSCO-2-CE","master","notes/VSCO-2-CE"):r"(Viola Section/(susvib|spic)|Cello Section/(susvib|spic|pizzT)|Solo Contrabass/Pizz|Solo Violin/(Arco|spic)|Bassoon/stac|Trumpet/(susvib|stac)|F Horn/(sus|stac)|Tuba/sus|Oboe/(Vib|Stacc)|Violin Section/(susVib|Pizz|Spic)|Percussion/Timpani/|Misc 2/spoons|Misc 1/(brick|chain)).*\.wav$",
 ("zuujis-cc0/opengameart-kenney-sound-effect","main","bruits"):r"^(50-rpg|54-casino|51-ui|interface|voiceover).*\.(ogg|txt|wav)$",
 ("Boyquotes/kenney-impact-sounds-for-godot","main","bruits"):r"wood.*\.ogg$"}
if __name__=="__main__":
    dossier=Path(sys.argv[1]); dossier.mkdir(exist_ok=True); lignes=[]
    for (depot,branche,ou),motif in CHOIX.items():
        arbre=json.load(urllib.request.urlopen(f"https://api.github.com/repos/{depot}/git/trees/{branche}?recursive=1"))["tree"]
        for f in arbre:
            p=f["path"]
            if f["type"]!="blob" or not re.search(motif,p): continue
            but=dossier/ou/(re.sub(r"[ ,/]+","_",p) if ou.startswith("notes") else re.sub(r"[ ,()]+","_",p))
            if not but.exists(): lignes.append(f'url = "https://raw.githubusercontent.com/{depot}/{branche}/{urllib.parse.quote(p)}"\noutput = "{but}"')
    for voix in "BTS": # le choeur : 20 vrais chanteurs. Licence CC BY 4.0 : il faut les citer (voir docs/FEUILLE-DE-ROUTE.md)
        if not (dossier/f"choeur/samples/{voix}").exists():
            z=dossier/f"{voix}.zip"; subprocess.run(["curl","-sfL","--create-dirs","-o",str(z),f"https://github.com/thepok/epic-choir/releases/download/v1.0/epic-choir-v1.0-{voix}.zip"],check=True); zipfile.ZipFile(z).extractall(dossier/"choeur"); z.unlink()
    print(len(lignes),"fichiers a prendre")
    if lignes: subprocess.run(["curl","-sfL","--create-dirs","--parallel","--parallel-max","8","--retry","4","-K","-"],input="\n".join(lignes),text=True,check=True)
