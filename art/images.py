# Compose les images du jeu : appele par exporter.sh. Ecrit cartes.html et valet.html dans le dossier donne.
import sys
from pathlib import Path
from dessin import *
from portraits import SYM, pirate, dino, fantome, robot
from valet import valet
FONT=Path(__file__).resolve().parent.parent/"desktopApp/resources/fonts/Lexend.ttf"
FAMILLES=("pirate","dino","fantome","robot")   # meme ordre que Family dans le moteur
COULEUR={"pirate":"#c8402f","dino":"#4c8a3f","fantome":"#6a58b8","robot":"#cf7f1f"}
FOND={"pirate":("#e8b765",OR),"dino":("#b9cf7c","#fff3c0"),"fantome":("#35386b","#a9b0ff"),"robot":("#54475f","#d9b8f0")}
AGES=("BÉBÉ","ENFANT","ADO","PARENT","GRAND-PARENT","ANCÊTRE")
# portraits deja dessines : dessin, titre, et de combien le remonter sous le bandeau
FAITS={("pirate",1):(pirate,"LE NAUFRAGE",-26),("dino",3):(dino,"LE SELFIE",-22),("fantome",5):(fantome,"LE REPOS",-18),("robot",6):(robot,"LA SÉCURITÉ",-6)}
LW,LH=332,452
DEFS=f'''<style>@font-face{{font-family:Lx;src:url("file://{FONT}");font-weight:100 900}}text{{font-family:Lx}}</style>
<filter id="main" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="7" xChannelSelector="R" yChannelSelector="G"/></filter>
<filter id="papier" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".35 .5" numOctaves="4" seed="11" result="n"/><feDiffuseLighting in="n" surfaceScale="1.5" lighting-color="#fffaf0" diffuseConstant="1.2"><feDistantLight azimuth="225" elevation="56"/></feDiffuseLighting></filter>
<radialGradient id="patine" cx=".5" cy=".5" r=".75"><stop offset=".62" stop-color="#4a2c14" stop-opacity="0"/><stop offset="1" stop-color="#4a2c14" stop-opacity=".45"/></radialGradient>
<pattern id="fin" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(-45)"><rect width="7" height="2.2" fill="{INK}"/></pattern>
<clipPath id="cadre"><rect width="300" height="420" rx="9"/></clipPath><clipPath id="bord"><rect x="-15" y="-15" width="330" height="450" rx="21"/></clipPath>'''
def blason(f): # en attendant le portrait
    fond,rayon=FOND[f]; c=COULEUR[f]
    s=SYM[f](c).replace("#fff","#fff6e0"); noir=s.replace("#fff6e0",INK).replace(f'"{c}"',f'"{INK}"')
    contour="".join(f'<g transform="translate({x},{y})">{noir}</g>' for x,y in((-2.2,0),(2.2,0),(0,-2.2),(0,2.2),(-1.6,-1.6),(1.6,1.6),(-1.6,1.6),(1.6,-1.6)))
    return f'<rect y="70" width="300" height="360" fill="{fond}"/>'+rayons(150,234,16,rayon,.22)+C(150,234,96,c,5.5)+f'<g opacity=".9">{nimbe(150,234,120)}</g><g transform="translate(150,236) scale(3)">{contour}{s}</g>'
def support(bord,o): # le carton, son cadre et sa matiere de vieux papier
    return f'''<rect x="-13" y="-13" width="326" height="446" rx="20" fill="{bord}" stroke="{INK}" stroke-width="5"/>{o}<rect width="300" height="420" rx="9" fill="none" stroke="{INK}" stroke-width="5"/>
<g clip-path="url(#bord)" opacity=".6" style="mix-blend-mode:multiply"><rect x="-13" y="-13" width="326" height="446" filter="url(#papier)"/><rect x="-13" y="-13" width="326" height="446" fill="url(#patine)"/></g>'''
def carte(f,age):
    sombre=f in("fantome","robot"); bord="#2a2440" if sombre else "#f4ead3"; c=COULEUR[f]
    if (f,age) in FAITS:
        dessin,titre,dy=FAITS[f,age]; art=f'<rect y="370" width="300" height="60" fill="{INK}"/><g transform="translate(0,{dy})">{dessin()}</g>'
    else: titre=AGES[age-1]; art=blason(f)
    corps,espace=(20,1) if len(titre)>11 else (25,4)
    return support(bord,f'''<g clip-path="url(#cadre)"><g filter="url(#main)">{art}</g><path d="M-5,-5 H305 V92 H-5Z" fill="{c}" stroke="{INK}" stroke-width="5"/><path d="M-5,376 H305 V430 H-5Z" fill="{bord}" stroke="{INK}" stroke-width="5"/></g>
<text x="20" y="77" font-size="84" font-weight="800" fill="#fff">{age}</text><g transform="translate(247,47) scale(1.42)">{SYM[f](c)}</g>
<text x="{150+espace/2}" y="408" font-size="{corps}" text-anchor="middle" fill="{"#ead9b3" if sombre else "#241b19"}" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:{espace}px">{titre}</text>''')
def dos():
    return support("#f4ead3",'<g clip-path="url(#cadre)"><rect width="300" height="420" fill="#8f2f3c"/>'+rayons(150,210,20,OR,.22)+'<g filter="url(#main)">'+P("M150,52 L256,210 L150,368 L44,210Z","#c8402f",5)+P("M150,104 L220,210 L150,316 L80,210Z","#e6a92f",5)+E(150,210,38,24,"#fff",5)+dot(150,210,11)+'</g></g>')
def page(w,h,o): return f'<!doctype html><meta charset="utf-8"><body style="margin:0;background:transparent"><svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}"><defs>{DEFS}</defs>{o}</svg>'
sortie=Path(sys.argv[1])
tuiles=[carte(f,a) for f in FAMILLES for a in range(1,7)]+[dos()]
sortie.joinpath("cartes.html").write_text(page(6*LW,5*LH,"".join(f'<g transform="translate({i%6*LW+16},{i//6*LH+16})">{t}</g>' for i,t in enumerate(tuiles))))
sortie.joinpath("valet.html").write_text(page(3*460,560,"".join(f'<svg x="{i*460}" width="460" height="560"><g transform="translate(236,254)" filter="url(#main)">{valet(h)}</g></svg>' for i,h in enumerate(("malin","furieux","hilare")))))
