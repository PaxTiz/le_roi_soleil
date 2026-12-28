# L'eclairage. On peint a part la lumiere recue (ambiance froide + sources chaudes), puis on la multiplie avec la scene.
# Dans le jeu : un calque de lumiere en BlendMode.Screen, pose sur la scene en BlendMode.Multiply.
from volumes import *
AMBIANCE="#9591cc"; CHAUD="#ffe2ad"; POURSUITE="#fff6e0"; BOUGIE="#ffb866"
def degrade(i,c,pas): return f'<radialGradient id="{i}">'+"".join(f'<stop offset="{a}" stop-color="{c}" stop-opacity="{b}"/>' for a,b in pas)+"</radialGradient>"
DOUX=((0,1),(.3,.93),(.5,.72),(.68,.42),(.84,.16),(1,0)); NET=((0,1),(.82,1),(.93,.55),(1,0)); LUEUR=((0,.85),(.12,.55),(.3,.24),(.6,.07),(1,0))
DEFS="<defs>"+degrade("l_chaud",CHAUD,DOUX)+degrade("l_net",POURSUITE,NET)+degrade("l_doux",POURSUITE,DOUX)+degrade("l_bougie",BOUGIE,DOUX)+degrade("lueur",'#ffb04a',LUEUR)+degrade("l_ciel","#fff",((0,1),(.45,.95),(1,.55)))+'''
<linearGradient id="rayon" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#fff0c8" stop-opacity=".0"/><stop offset=".25" stop-color="#fff0c8" stop-opacity=".30"/><stop offset="1" stop-color="#fff0c8" stop-opacity=".07"/></linearGradient>
<linearGradient id="rideau_l" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#8a7bb4"/><stop offset=".45" stop-color="#b79fae"/><stop offset="1" stop-color="#fff0d8"/></linearGradient>
<filter id="flou" x="-30%" y="-10%" width="160%" height="120%"><feGaussianBlur stdDeviation="7"/></filter><filter id="flou2" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="1.2"/></filter></defs>'''
def ell(x,y,rx,ry,f,o=1): return f'<ellipse cx="{x:.0f}" cy="{y:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="url(#{f})" opacity="{o:.2f}" style="mix-blend-mode:screen"/>'
def faisceau(x,y,z,r,o): # le cone d'un projecteur accroche en haut a gauche
    a,b=pt(x,y,z); e=ech(y,z)*100*r; X=a-.42*b-60
    return f'<path d="M{X-9:.0f},-20 L{X+9:.0f},-20 L{a+e:.0f},{b:.0f} Q{a:.0f},{b+e*.95:.0f} {a-e:.0f},{b:.0f}Z" fill="url(#rayon)" opacity="{o:.2f}" filter="url(#flou)" style="mix-blend-mode:screen"/>'
def eclairage(joueur,foyers,ombres,lanternes,toile,soleil,bas):
    l=f'<rect width="1240" height="780" fill="{AMBIANCE}"/>'
    a,b=pt(*soleil); l+=f'<clipPath id="lt"><path d="{toile}"/></clipPath><g clip-path="url(#lt)"><circle cx="{a:.0f}" cy="{b:.0f}" r="640" fill="url(#l_ciel)"/></g>'  # la toile du fond a sa propre lumiere
    l+="".join(f'<path d="{d}" fill="{c}" opacity="{o:.2f}" filter="url(#flou2)"/>' for d,c,o in ombres)
    l+=ell(620,bas+10,640,215,"l_bougie",.95)                                                   # la rampe eclaire par en dessous
    for x,y,z,k in foyers:
        if k>.01: a,b=pt(x,y+.3,z); e=ech(y,z)*100; l+=ell(a,b,e*2.05,e*1.85,"l_chaud",k)
    for p in lanternes: a,b=pt(p[0],p[1]-.35,p[2]); l+=ell(a,b,62,50,"l_bougie",.8)
    x,y,z=joueur; a,b=pt(x,y,z); e=ech(y,z)*100; l+=ell(a,b,e*1.02,e*.72,"l_net")+ell(a,b-e*.75,e*1.15,e*1.5,"l_doux",.9)
    o=DEFS+f'<g style="mix-blend-mode:multiply"><g style="isolation:isolate">{l}</g></g>'
    for x,y,z,k in foyers:
        if k>.01: o+=faisceau(x,y,z,.85,.42*k)
    return o+faisceau(*joueur,.8,1)
def lanterne(x,y,z):
    a,b=pt(x,y,z); return G(a,b,L("M0,14 V4",4)+P("M-7,-8 H7 L9,3 L5,8 H-5 L-9,3Z","#ffb93a",3)+F("M-3,-5 H3 L4,2 L2,5 H-2 L-4,2Z","#fff6d8")+P("M-9,-8 L0,-16 L9,-8Z","#6b3d22",2.6))
def halo(x,y,r,o=1): return ell(x,y,r,r,"lueur",o)
def poussiere(x,y,z,n=9): # quelques grains dans le faisceau
    a,b=pt(x,y,z); return "".join(f'<circle cx="{a-.42*u*300-20+34*math.sin(i*2.4)*(1-u*.6):.0f}" cy="{b-60-u*300:.0f}" r="{1.3+.7*math.sin(i*5):.1f}" fill="#fff3cf" opacity="{.75-.45*u:.2f}"/>' for i,u in((i,(i+.5)/n) for i in range(n)))
