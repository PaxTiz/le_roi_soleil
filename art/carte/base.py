# Maquettes de la carte. Depuis ce dossier : python3 carte.py page.html && swift ../rendu.swift page.html image.png 1240 780
import sys, math, tempfile
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent)); sys.dont_write_bytecode=True
OUT=sys.argv[1]; sys.argv[1]=tempfile.mkdtemp()   # images.py ecrit ses propres pages en passant
from images import *
ROUGE,VERT,BLEU,VIOLET,ORJ,GRIS="#c8402f","#4c8a3f","#34508f","#6a58b8","#e6a92f","#6f6a7c"; PAPIER="#f0e2c0"; BLANC="#fff6e0"
def S(x,y,s,t,f=INK,a="middle",e=2): return f'<text x="{x}" y="{y}" font-size="{s}" text-anchor="{a}" fill="{f}" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:{e}px">{t}</text>'
def G(x,y,o,s=1,r=0): return f'<g transform="translate({x:.1f},{y:.1f}) rotate({r}) scale({s})">{o}</g>'
def W(d,w=4): return L(d,w,BLANC)
ICONE={
"table":F("M-16,-13 L2,-18 L10,12 L-8,17Z",BLANC)+f'<g stroke="{ROUGE}" stroke-width="2.5">'+F("M-1,-17 h18 v31 h-18Z",BLANC)+'</g>'+dot(8,-1,5,ORJ),
"rencontre":F("M-20,-8 Q-10,-14 0,-7 Q10,-14 20,-8 Q20,10 9,10 Q3,10 0,3 Q-3,10 -9,10 Q-20,10 -20,-8Z",BLANC)+E(-10,-1,4.5,3,VIOLET,0)+E(10,-1,4.5,3,VIOLET,0),
"auberge":F("M-18,8 Q-18,-12 0,-12 Q18,-12 18,8Z",BLANC)+F("M-21,11 h42 v5 h-42Z",BLANC)+dot(0,-16,4,BLANC),
"marchand":F("M-7,-9 Q-22,2 -15,14 Q0,20 15,14 Q22,2 7,-9Z",BLANC)+F("M-10,-17 L10,-17 L6,-10 H-6Z",BLANC)+dot(0,5,6,"#b97d1c"),
"peintre":F("M-19,-16 H19 V16 H-19Z",BLANC)+F("M-12,-10 H12 V10 H-12Z",BLEU)+dot(0,-3,4.5,BLANC)+F("M-9,10 Q0,-1 9,10Z",BLANC),
"puits":F("M-15,0 H15 V14 H-15Z",BLANC)+W("M-12,0 V-13 M12,-13 V0 M-16,-10 L0,-19 L16,-10",4),
}
TEINTE=dict(table=ROUGE,rencontre=VIOLET,auberge=VERT,marchand="#b97d1c",peintre=BLEU,puits="#2f7f8a")
def pastille(x,y,t,etat="",s=1):
    o=(C(0,0,37,"#ffd13f",3)) if etat=="ici" else ""
    o+=C(0,3,28,INK,0)+C(0,0,28,TEINTE[t],4.5)+f'<circle r="22" fill="none" stroke="{BLANC}" stroke-width="1.6" opacity=".55"/>'+G(0,0,ICONE[t],.82)
    if etat=="fait": o=f'<g opacity=".5">{o}</g>'+L("M-12,2 L-3,12 L15,-12",9)+L("M-12,2 L-3,12 L15,-12",4,BLANC)
    return G(x,y,o,s)
def medaillon(x,y,r,contenu,nom,col=ORJ,fond="#452b41"):
    clip.n+=1; i=f"m{clip.n}"
    return G(x,y,f'<clipPath id="{i}"><circle r="{r}"/></clipPath>'+C(0,0,r+9,col,5)+C(0,0,r,fond,4)+f'<g clip-path="url(#{i})">{contenu}</g><circle r="{r}" fill="none" stroke="{INK}" stroke-width="4"/>')+(ruban(x,y+r+16,nom) if nom else "")
def ruban(x,y,t,s=17):
    w=len(t)*s*.4+16
    return P(f"M{x-w},{y-15} H{x+w} L{x+w-8},{y} L{x+w},{y+15} H{x-w} L{x-w+8},{y}Z","#f4ead3",4)+S(x,y+6,s,t)
def ombreP(c): # silhouettes de ceux qu'on n'a pas encore rencontres
    if c=="dame": return F("M-60,90 Q-50,40 -18,30 V14 Q-34,0 -30,-22 Q-34,-60 0,-66 Q34,-60 30,-22 Q34,0 18,14 V30 Q50,40 60,90Z",INK)+F("M-20,-60 L-26,-84 L-10,-72 L0,-90 L10,-72 L26,-84 L20,-60Z",INK)
    return F("M-70,90 Q-60,36 -34,30 Q-52,10 -44,-26 Q-40,-66 0,-68 Q40,-66 44,-26 Q52,10 34,30 Q60,36 70,90Z",INK)+F("M-26,-60 L-32,-92 L-14,-76 L0,-98 L14,-76 L32,-92 L26,-60Z",INK)
VAL=lambda s:G(-2,8,valet("malin"),s)
def fin(o,w=1240,h=780):
    open(OUT,"w").write(page(w,h,f'<rect width="{w}" height="{h}" fill="#14363a"/>'+o))
