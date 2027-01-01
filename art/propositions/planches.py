# Compose les propositions : python3 planches.py dossier. Puis rendu.swift photographie les pages (humeurs, cour).
import sys; from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent)); sys.path.insert(0,str(Path(__file__).resolve().parent))
from images import page,rayons
from valet import valet
from dame import dame
from joker import joker
from roi import roi
sortie=Path(sys.argv[1])
ONDE='<filter id="onde" filterUnits="userSpaceOnUse" x="-300" y="-340" width="620" height="720"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="7" xChannelSelector="R" yChannelSelector="G"/></filter>'
def case(i,w,h,o,x,y,s=1): return f'<svg x="{i*w}" width="{w}" height="{h}" overflow="visible"><g transform="translate({x},{y}) scale({s})" filter="url(#onde)">{o}</g></svg>'
COUR=(valet("malin"),dame("malin"),roi("malin","soleil"),joker("malin"))
sortie.joinpath("cour.html").write_text(page(4*500,660,ONDE+'<rect width="2000" height="660" fill="#2f6f6a"/>'+"".join(case(i,500,660,o,(236,240,240,262)[i],350) for i,o in enumerate(COUR))))
HUMEURS=("malin","furieux","hilare")
sortie.joinpath("humeurs.html").write_text(page(6*560,660,ONDE+"".join(f'<svg x="{i*560}" width="560" height="660"><rect width="560" height="660" fill="#2f6f6a"/>{rayons(280,330,16,"#fff1c0",.14)}{case(0,560,660,roi(h,v),272,328)}</svg>' for i,(v,h) in enumerate((v,h) for v in("soleil","ballet") for h in HUMEURS))))
