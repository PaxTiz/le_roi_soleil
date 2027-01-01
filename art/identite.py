# Le nom et l'icone du jeu : appele par identite.sh, qui les decline pour chaque plateforme. Ecrit ses pages dans le dossier donne.
import sys
from pathlib import Path
from dessin import *
import joker as J
from valet import valet
from dame import dame
sortie=Path(sys.argv[1])
G=lambda x,y,o,s=1,r=0:f'<g transform="translate({x},{y}) rotate({r}) scale({s})">{o}</g>'
DEFS='''<filter id="main" x="-5%" y="-5%" width="110%" height="110%"><feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="7" xChannelSelector="R" yChannelSelector="G"/></filter>
<filter id="papier" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency=".2 .28" numOctaves="4" seed="11" result="n"/><feDiffuseLighting in="n" surfaceScale="1.6" lighting-color="#fffaf0" diffuseConstant="1.2"><feDistantLight azimuth="225" elevation="56"/></feDiffuseLighting></filter>
<radialGradient id="patine" cx=".5" cy=".5" r=".75"><stop offset=".6" stop-color="#4a2c14" stop-opacity="0"/><stop offset="1" stop-color="#4a2c14" stop-opacity=".5"/></radialGradient>
<pattern id="fin" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(-45)"><rect width="7" height="2.2" fill="#1c1826"/></pattern>'''
def ecrit(nom,x,y,w,h,o): sortie.joinpath(nom+".html").write_text(f'<!doctype html><meta charset="utf-8"><body style="margin:0;background:transparent"><svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="{x} {y} {w} {h}"><defs>{DEFS}</defs>{o}</svg>')
encre=lambda o:f'<g filter="url(#main)">{o}</g>'

# --- La banniere du titre : un ruban, un grelot a chaque pointe. Le nom est dessine : Cochin n'est que sur Mac.
def banniere():
    pan=lambda k:P(f"M{k*430},-46 H{k*556} L{k*520},18 L{k*556},82 H{k*430}Z",J.ROUGE,8)+F(f"M{k*430},-42 H{k*474} V78 H{k*430}Z","#7a1f1a")+P(f"M{k*430},62 H{k*474} L{k*430},82Z",INK,5)+J.grelot(k*556,-46,20,7)+J.grelot(k*556,82,20,7)
    o=pan(-1)+pan(1)+P("M-474,-60 Q0,-82 474,-60 V62 Q0,40 -474,62Z","#f4ead3",9)+L("M-456,-45 Q0,-66 456,-45 M-456,47 Q0,26 456,47",3.5,J.OR2)
    return encre(o)+'<path id="arc" d="M-470,30 Q0,8 470,30" fill="none"/><text font-size="78" fill="#241b19" text-anchor="middle" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:.07em"><textPath href="#arc" startOffset="50.4%">THE SHADY COURT</textPath></text>'

# --- L'icone : le Joker, coiffe de la couronne volee, regarde par la fente du rideau. Dessinee sur 512, au centre du repere.
def couronne():
    d="M-92,-22 L-112,-118 L-58,-72 L-32,-138 L0,-76 L32,-138 L58,-72 L112,-118 L92,-22Z"; tour="M-96,-34 Q0,-12 96,-34 V-2 Q0,20 -96,-2Z"; w=6.4
    o=ombre(d,J.OR1,J.OR2,"M20,-150 H130 V0 H50Z",w)+P(tour,"#ffd65a",w)+F("M40,-22 Q70,-26 94,-32 V-4 Q70,4 40,8Z",J.OR1)+P(tour,"none",w)
    o+="".join(P(f"M{x},{y} l12,11 l-12,11 l-12,-11Z",c,w*.6) for x,y,c in((-60,-19,J.ROUGE),(0,-13,"#2f6f6a"),(60,-19,J.ROUGE)))
    return o+"".join(C(x,y,11,"#ffd65a",w*.75) for x,y in((-114,-122),(-32,-144),(32,-144),(114,-122)))
def coiffe(): # la pointe du bonnet, unie, depasse de la couronne : aucun autre or ne la touche
    x,y=J.BONNET; o=G(x,y-34,J.pointe(False))+G(x,y,F("M-40,-150 H40 V-70 H-40Z",J.VIO2)+J.commun("corne-d")+J.commun("corne-g"))
    return o+f'<g transform="rotate(-5 8 -70)">{G(8,-80,couronne(),.86)}</g>'
def tete():
    c=J.calques("malin"); return J.fraise()+"".join(c[n] for n in("visage","yeux","pupilles","paupieres","nez","bouche"))+coiffe()
def petite_tete(): # des traits epais, un regard, un sourire : le reste ne se verrait pas
    f="M-70,-108 Q-76,8 -46,58 Q-22,94 8,96 Q38,94 62,58 Q92,8 86,-108Z"
    o=J.fraise()+shaded(f,J.POUDRE,J.POUDRE2,"M58,-110 Q72,30 20,100 H120 V-110Z",9)+P("M-34,14 L-22,36 L-34,58 L-46,36Z",J.ROUGE,0)
    for x in(-28,46): o+=E(x,-16,27,25,"#fff",0)+dot(x+13,-12,14)+L(f"M{x-29},-22 Q{x},-38 {x+29},-22",12)
    return o+L("M-20,58 Q18,78 56,44",12)+coiffe()
def rideaux(a,m,b): # leur ouverture en haut, au milieu et en bas, a partir du centre
    pan=lambda k:f'<g transform="scale({k},1)">'+P(f"M{a-30},-420 L{a},-276 Q{m},-106 {m-20},74 Q{m-30},174 {b},284 L{b-30},420 H420 V-420Z","#a32c25",10)+"".join(L(f"M{a+d-30},-420 L{a+d},-276 Q{m+d*.45},-76 {m-20+d*.55},84 Q{m-28+d*.6},184 {b+d*.9},284 L{b+d*.9-30},420",9,"#5d1519") for d in(46,92,138,184,230))+'</g>'
    return pan(-1)+pan(1)
def fond(a=104,m=214,b=118): return '<rect x="-420" y="-420" width="840" height="840" fill="#1d0d18"/><ellipse cy="6" rx="214" ry="250" fill="#4a2c5a"/>',rideaux(a,m,b)
def grain(r): return f'<g opacity=".5" style="mix-blend-mode:multiply"><rect x="{-r}" y="{-r}" width="{2*r}" height="{2*r}" filter="url(#papier)"/><rect x="{-r}" y="{-r}" width="{2*r}" height="{2*r}" fill="url(#patine)"/></g>'
def icone(): # la grande : plein cadre, sans coins ronds
    noir,pans=fond(); return encre(noir+G(-10,82,tete(),1.22)+pans)+grain(256)
def petite(): # jusqu'a 48 pixels : plus pres, plus simple, sans grain ni hachures
    noir,pans=fond(150,236,196); return encre(noir+G(-14,64,petite_tete(),1.66)+pans).replace("url(#fin)","none")

if __name__=="__main__":
    ecrit("banniere",-600,-130,1200,260,banniere())
    ecrit("icone",-256,-256,512,512,icone()); ecrit("petite",-256,-256,512,512,petite())
    # Android decoupe lui-meme sa forme dans deux couches de 108, dont 72 au plus se voient : 768 sur ce dessin.
    noir,pans=fond(128,224,140)
    ecrit("android-fond",-384,-384,768,768,encre(noir+pans)); ecrit("android-devant",-384,-384,768,768,encre(G(-8,66,J.habit()+tete(),1.06)))
    # Le Joker dans ses trois humeurs, puis entre le Valet et la Dame, pour docs/.
    mur=lambda x,o:G(x,0,f'<rect width="500" height="620" fill="#2f6f6a"/>'+encre(rayons(250,290,16,"#fff1c0",.12)+nimbe(250,280,215)))
    ecrit("joker",0,0,1500,1240,'<rect width="1500" height="1240" fill="#2f6f6a"/>'+"".join(f'<svg x="{i*500}" width="500" height="620" viewBox="0 0 500 620">{mur(0,"")}{encre(G(242,310,J.joker(h)))}</svg>' for i,h in enumerate(("malin","furieux","hilare")))+encre(G(250,940,valet("malin"))+G(742,940,J.joker("malin"))+G(1250,940,dame("malin"))))
