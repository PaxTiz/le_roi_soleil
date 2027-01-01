# Archive : les 72 dessins du choix A, B, C, et les anciennes familles (portraits.py). Les 24 retenus sont dans art/.
# Trois versions de chaque carte : python3 variantes.py dossier [famille]. Une page par famille, les ages en colonnes, A B C en lignes.
import sys,importlib; from pathlib import Path
sys.path.append(str(Path(__file__).resolve().parents[3]))
from scene import *
import familles
SYMBOLE={"chevaliers":"chevalier","perruques":"perruque","comediens":"comedien","marionnettes":"marionnette"}
def fond(f): return {"chevaliers":lambda:familles.muraille()+nimbe(150,242,114),"perruques":lambda:ciel("#eeb08a","#fff3d8",150,250)+nimbe(150,242,114)+F("M0,80 H300 V112 Q150,142 0,112Z","#d98a68"),
    "comediens":lambda:ciel("#6b3348","#ffb0a0",150,250,.16)+nimbe(150,240,112)+RIDEAU,"marionnettes":lambda:ciel("#4d5f8c","#dfe6ff",150,250,.16)+nimbe(150,240,106)}[f]()
def carte_variante(f,age,v):
    titre,_,d,k,y=v
    if k is None: return proposition(SYMBOLE[f],age,d,titre,y) # une carte deja composee entierement
    return proposition(SYMBOLE[f],age,lambda:fond(f)+g(150,y,d(),k)+(LAMBREQUIN if f=="marionnettes" else ""),titre,0)
def toutes(f): return getattr(importlib.import_module(f),f.upper())
if __name__=="__main__":
    for f in sys.argv[2:] or SYMBOLE:
        Path(sys.argv[1],f"v-{f}.html").write_text(page(6*LW,3*LH,"".join(f'<g transform="translate({a*LW+16},{i*LH+16})">{carte_variante(f,a+1,v)}</g>' for a,vs in enumerate(toutes(f)) for i,v in enumerate(vs))))
