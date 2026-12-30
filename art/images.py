# Compose les images du jeu : appele par exporter.sh. Ecrit cartes.html et calques.html dans le dossier donne.
import sys
from pathlib import Path
from dessin import *
from portraits import *
from valet import valet, calques, commun, COMMUNS
import dame
FONT=Path(__file__).resolve().parent.parent/"shared/composeResources/files/fonts/Lexend.ttf"
FAMILLES=("pirate","dino","fantome","robot")   # meme ordre que Family dans le moteur
COULEUR={"pirate":"#c8402f","dino":"#4c8a3f","fantome":"#6a58b8","robot":"#cf7f1f"}
FOND={"pirate":("#e8b765",OR),"dino":("#b9cf7c","#fff3c0"),"fantome":("#35386b","#a9b0ff"),"robot":("#54475f","#d9b8f0")}
AGES=("BÉBÉ","ENFANT","ADO","PARENT","GRAND-PARENT","ANCÊTRE")
# portraits deja dessines : dessin, titre (le meme que dans CollectionWords.kt), et de combien le remonter sous le bandeau
FAITS={("pirate",1):(pirate,"LE NAUFRAGE",-26),("pirate",2):(pirate_enfant,"LA PLANCHE",-20),("pirate",3):(pirate_ado,"LE TATOUAGE",-20),("pirate",4):(pirate_parent,"LE BUTIN",-20),("pirate",5):(pirate_grand,"LA LONGUE-VUE",-20),("pirate",6):(pirate_ancetre,"LES TERMITES",-14),
       ("dino",1):(dino_bebe,"LE NID",-20),("dino",2):(dino_enfant,"CACHE-CACHE",-20),("dino",3):(dino,"LE SELFIE",-22),("dino",4):(dino_parent,"LE BARBECUE",-20),("dino",5):(dino_grand,"LE TRICOT",-20),("dino",6):(dino_ancetre,"LE MUSÉE",-20),("fantome",1):(fantome_bebe,"LA VEILLEUSE",-20),("fantome",2):(fantome_enfant,"LE RACCOURCI",-20),("fantome",3):(fantome_ado,"LA SÉANCE",-20),("fantome",4):(fantome_parent,"LA LESSIVE",-20),("fantome",5):(fantome,"LE REPOS",-18),("fantome",6):(fantome_ancetre,"LA PÉTANQUE",-20),("robot",1):(robot_bebe,"LE BAIN",-20),("robot",2):(robot_enfant,"LE CERF-VOLANT",-20),("robot",3):(robot_ado,"LA MISE À JOUR",-20),("robot",4):(robot_parent,"LES COURSES",-20),("robot",5):(robot_grand,"LA MÉTÉO",-20),("robot",6):(robot,"LA SÉCURITÉ",-6)}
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
def angles(haut,bas,o,m=0): # un motif repete aux quatre coins
    return "".join(f'<g transform="translate({x},{y}) scale({a},{b})">{o}</g>' for x,y,a,b in((m,haut+m,1,1),(300-m,haut+m,-1,1),(m,bas-m,1,-1),(300-m,bas-m,-1,-1)))
def boiserie(c): # un filet a coins rentrants, comme un panneau de Versailles
    coin=f'<path d="M0,46 Q0,27 13,26 Q27,24 26,13 Q27,0 46,0"/><circle cx="12" cy="12" r="3.2" fill="{c}" stroke="none"/>'
    return f'<g fill="none" stroke="{c}" stroke-width="2.6" opacity=".9">{angles(0,420,coin,9)}<path d="M55,9 H245 M55,411 H245 M9,55 V365 M291,55 V365"/></g>'
def parquet(c,o): # le parquet de Versailles, en filigrane
    lignes="".join(f'<path d="M{x},{y} m50,0 l50,50 l-50,50 l-50,-50Z M{x+25},{y+25} l50,50 M{x+75},{y+25} l-50,50 M{x},{y} h100 v100 h-100Z"/>' for x in(0,100,200) for y in range(-40,420,100))
    return f'<g fill="none" stroke="{c}" stroke-width="3" opacity="{o}">{lignes}</g>'
def support(bord,o): # le carton, son cadre et sa matiere de vieux papier
    return f'''<rect x="-13" y="-13" width="326" height="446" rx="20" fill="{bord}" stroke="{INK}" stroke-width="5"/>{o}<rect width="300" height="420" rx="9" fill="none" stroke="{INK}" stroke-width="5"/>
<g clip-path="url(#bord)" opacity=".6" style="mix-blend-mode:multiply"><rect x="-13" y="-13" width="326" height="446" filter="url(#papier)"/><rect x="-13" y="-13" width="326" height="446" fill="url(#patine)"/></g>'''
def carte(f,age):
    sombre=f in("fantome","robot"); bord="#2a2440" if sombre else "#f4ead3"; c=COULEUR[f]
    if (f,age) in FAITS:
        dessin,titre,dy=FAITS[f,age]; art=f'<rect y="370" width="300" height="60" fill="{INK}"/><g transform="translate(0,{dy})">{dessin()}</g>'
    else: titre=AGES[age-1]; art=blason(f)
    corps,espace=(20,1) if len(titre)>11 else (25,4)
    return support(bord,f'''<g clip-path="url(#cadre)"><g filter="url(#main)">{art}</g>{angles(92,376,P("M-6,-6 H27 Q26,24 -6,27Z",bord,5))}<path d="M-5,-5 H305 V92 H-5Z" fill="{c}" stroke="{INK}" stroke-width="5"/><path d="M-5,376 H305 V430 H-5Z" fill="{bord}" stroke="{INK}" stroke-width="5"/></g>
<text x="20" y="77" font-size="84" font-weight="800" fill="#fff">{age}</text><g transform="translate(247,47) scale(1.42)">{SYM[f](c)}</g>
<text x="{150+espace/2}" y="408" font-size="{corps}" text-anchor="middle" fill="{"#ead9b3" if sombre else "#241b19"}" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:{espace}px">{titre}</text>''')
def soleil(x,y): # l'oeil du Roi-Soleil : il surveille, et il triche peut-etre
    o=""
    for i in range(24):
        l,b=((112,14) if i%2==0 else (94,12)); d=f"M{-b},-58 Q{-b*.4},{-l*.75} 0,{-l} Q{b*.4},{-l*.75} {b},-58Z"
        o+=f'<g transform="rotate({i*15})">'+P(d,"#e6a92f" if i%2==0 else "#b97d1c",4)+'</g>'
    return f'<g transform="translate({x},{y})">{o}'+C(0,0,62,"#e6a92f",5)+f'<circle r="51" fill="none" stroke="{INK}" stroke-width="2.5"/>'+E(0,0,39,25,"#fff",5)+dot(0,0,12)+'</g>'
def dos():
    return support("#f4ead3",'<g clip-path="url(#cadre)"><rect width="300" height="420" fill="#8f2f3c"/>'+parquet(OR,.2)+boiserie(OR)+'<g filter="url(#main)">'+soleil(150,210)+'</g></g>')
def page(w,h,o): return f'<!doctype html><meta charset="utf-8"><body style="margin:0;background:transparent"><svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}"><defs>{DEFS}</defs>{o}</svg>'
sortie=Path(sys.argv[1])
tuiles=[carte(f,a) for f in FAMILLES for a in range(1,7)]+[dos()]
sortie.joinpath("cartes.html").write_text(page(6*LW,5*LH,"".join(f'<g transform="translate({i%6*LW+16},{i//6*LH+16})">{t}</g>' for i,t in enumerate(tuiles))))
# La marionnette du Valet : un calque par case, tous cadres pareil, pour qu'ils se superposent au pixel pres.
# La meme ondulation que filter#main, mais sur une zone fixe : les petits calques ne sont pas rognes.
CALQUE='<filter id="calque" filterUnits="userSpaceOnUse" x="-260" y="-230" width="520" height="580"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="7" xChannelSelector="R" yChannelSelector="G"/></filter>'
liste=[(n,commun(n)) for n in COMMUNS]+[(f"{h}-{n}",c) for h in ("malin","furieux","hilare") for n,c in calques(h).items() if n not in COMMUNS]
sortie.joinpath("calques.txt").write_text("\n".join(n for n,_ in liste)+"\n")
rangs=-(-len(liste)//6)
sortie.joinpath("calques.html").write_text(page(6*460,rangs*560,CALQUE+"".join(f'<svg x="{i%6*460}" y="{i//6*560}" width="460" height="560"><g transform="translate(234,217) scale(1.12)" filter="url(#calque)">{c}</g></svg>' for i,(n,c) in enumerate(liste))))
# La Dame, pareil. Sa Fontange monte plus haut que la perruque du Valet : son visage est plus bas dans le cadre.
CALQUE_DAME='<filter id="calque-dame" filterUnits="userSpaceOnUse" x="-260" y="-260" width="520" height="620"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="7" xChannelSelector="R" yChannelSelector="G"/></filter>'
liste=[(n,dame.commun(n)) for n in dame.COMMUNS]+[(f"{h}-{n}",c) for h in ("malin","furieux","hilare") for n,c in dame.calques(h).items() if n not in dame.COMMUNS]
sortie.joinpath("calques-dame.txt").write_text("\n".join(n for n,_ in liste)+"\n")
rangs=-(-len(liste)//6)
sortie.joinpath("calques-dame.html").write_text(page(6*460,rangs*560,CALQUE_DAME+"".join(f'<svg x="{i%6*460}" y="{i//6*560}" width="460" height="560"><g transform="translate(234,262) scale(1.06)" filter="url(#calque-dame)">{c}</g></svg>' for i,(n,c) in enumerate(liste))))
