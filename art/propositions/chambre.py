# Trois propositions pour la carte de la chambre du Roi (acte III), chacune en deux etats :
#   A : la chambre du Soleil (lit a baldaquin, ciel peint au couchant)
#   B : le cabinet du Mikado (grande table au tas de cartes, lampe a huile, tapis de dos de cartes)
#   C : l'antichambre aux sentinelles (24 cartes debout, cheminee, feu d'artifice peint)
#   ...-clair : en entree d'acte ; ...-nuit : pres du trone, la penombre a gagne.
# python3 chambre.py x.html   puis  swift ../rendu.swift chambre-a-clair.html chambre-a-clair.png 1240 780
import sys, math
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent / "carte"))
from cadre import *
sys.path.insert(0, str(ICI.parent))
sys.path.insert(0, str(ICI))
import roi as roiart

B = 12.3
VERSION, NUIT, LEVER = "A", 0.0, 0.0
LUEURS = []

#        x     z    haut  rayon etape       etat
ILES = dict(
 A=(-2.68, 3.5, .60, 1.38, "table",     "ici"),
 B=( 3.29, 3.7, .85, 1.25, "rencontre", "perdu"),
 C=(-4.64, 6.8, 1.25, 1.22, "peintre",   "choix"),
 D=( -.43, 6.3, .95, 1.29, "table",     "choix"),
 E=( 4.76, 6.7, 1.35, 1.20, "auberge",   "perdu"),
 F=(-3.29, 10.0, 1.80, 1.14, "marchand",  "cache"),
 G=( 1.16, 9.2, 1.60, 1.14, "rencontre", "cache"),
 R=( 4.03, 11.3, 2.75, 1.48, "",          "chef"))
VOIES = [("0A","fait"),("0B","fait"),("AC","fait"),("AD","fait"),("BD","choix"),("BE","choix"),
         ("CF",""),("DF",""),("DG",""),("EG",""),("FR",""),("GR","")]

def octo(x,z,r): return [(x+r*math.cos(math.pi*(2*i+1)/8), z+r*math.sin(math.pi*(2*i+1)/8)) for i in range(8)]
def poutre(p,q,ep,c): a,b=pt(*p),pt(*q); e=ech(p[1],p[2])*100*ep; d=f"M{a[0]:.1f},{a[1]:.1f} L{b[0]:.1f},{b[1]:.1f}"; return L(d,e+4)+L(d,e,c)

def estrade(n): # estrade de pierre sombre, comme une estrade de chambre
    x,z,h,r,t,etat = ILES[n]; b = octo(x,z,r)
    o = ombre([(p+h*.6,0,q+h*.25) for p,q in b], .3)
    for i in (7,3,4,6,5):
        (p,q),(u,v) = b[i],b[(i+1)%8]; m=(p+u)/2-CAM[0]; nx,nz=(p+u)/2-x,(q+v)/2-z
        if nx*m+nz*((q+v)/2+RECUL-CAM[2])>0: continue
        g = lambda k,y:(p+(u-p)*k, y, q+(v-q)*k)
        o += Q([g(0,0),g(1,0),g(1,h),g(0,h)], "#4a4258" if i in(6,7) else "#372f44", 2.6)
        o += poutre(g(.06,.06), g(.94,h-.12), .06, "#5d5470")
    o += Q([(p,h,q) for p,q in b], "#5d5470", 3) + Q([(p,h+.01,q) for p,q in octo(x,z,r*.9)], "#2e2838", 2)
    return o + F(poly([(p-.05,h+.01,q+.05) for p,q in octo(x,z,r*.74)]), "#fff", .10)

def bout(n,vers):
    if n=="0": return (vers[0]*.42, 0, 1.15)
    x,z,h,r,*_ = ILES[n]; d=math.hypot(vers[0]-x,vers[1]-z); return (x+(vers[0]-x)/d*r*.93, h, z+(vers[1]-z)/d*r*.93)
def centre(n): return (0,.6) if n=="0" else ILES[n][:2]

def passerelle(v,etat):
    p,q = bout(v[0],centre(v[1])), bout(v[1],centre(v[0])); dx,dz=q[0]-p[0],q[2]-p[2]; d=math.hypot(dx,dz); nx,nz=-dz/d,dx/d
    fl=.10*d; f=lambda t,k,up=0:(p[0]+dx*t+nx*k, p[1]+(q[1]-p[1])*t+fl*math.sin(math.pi*t)+up, p[2]+dz*t+nz*k); n=max(5,int(d/.24)); l=.36
    o = F(poly([(a[0]+.25,.02,a[2]) for a in [f(t/8,-l) for t in range(9)]+[f(t/8,l) for t in range(8,-1,-1)]]), "#0a0714", .3)
    for i in range(n): a,b=i/n,(i+.84)/n; o += Q([f(a,-l),f(b,-l),f(b,l),f(a,l)], "#6b4a2c" if i%2 else "#7d5a38", 2)
    if etat=="fait": o += Q([f(t/12,-l*.62) for t in range(13)]+[f(t/12,l*.62) for t in range(12,-1,-1)], "#c8402f", 0) + "".join(L("M"+" L".join("%.1f,%.1f"%pt(*f(t/12,s*l*.62)) for t in range(13)), 2.6, ORJ) for s in(-1,1))
    for s in (1,-1):
        o += "".join(tige([f(t,s*l),f(t,s*l,.34)],.07,"#4a3018") for t in(.04,.5,.96)) + L("M"+" L".join("%.1f,%.1f"%pt(*f(t/12,s*l,.34-.10*math.sin(2*math.pi*t/12)**2)) for t in range(13)), 4.4) + L("M"+" L".join("%.1f,%.1f"%pt(*f(t/12,s*l,.34-.10*math.sin(2*math.pi*t/12)**2)) for t in range(13)), 2, "#f0d9a8")
    if etat in ("fait","choix"): LUEURS.extend(f(t,s*l,.46) for t in(.04,.96) for s in(-1,1))
    if etat=="choix":
        for t in (.22,.5,.78):
            g=lambda u,k:f(t+u/d,k,.03); o += Q([g(.17,0),g(-.10,.2),g(-.03,0),g(-.10,-.2)], "#ffd13f", 2.4)
    return (p[2]+q[2])/2, o

def drap(x,y,z): # le lointain cache sous un drap
    bas_ = [(x+(.56+.05*math.cos(7*t))*math.cos(t), y, z+(.56+.05*math.cos(7*t))*math.sin(t)) for t in(2*math.pi*i/56 for i in range(56))]
    dome = [(x+.36*math.cos(t)*math.cos(p), y+.72+.3*math.sin(p), z+.36*math.sin(t)*math.cos(p)) for p in(0,.4,.8,1.2) for t in(2*math.pi*i/20 for i in range(20))]
    a,b = pt(x+.16,y+1.1,z), pt(x+.3,y,z-.5); d = contour(bas_+dome)
    o = tache(x,y,z,.6) + shaded(d, "#8d84a8", "#5f5578", f"M{a[0]:.0f},{a[1]-20:.0f} L{b[0]:.0f},{b[1]+30:.0f} h200 V{a[1]-20:.0f}Z", 3)
    for u in (-.36,-.12,.14,.36): p,q = pt(x+u*.8,y+.5,z-.42), pt(x+u*1.15,y+.02,z-.52); o += L(f"M{p[0]:.0f},{p[1]:.0f} L{q[0]:.0f},{q[1]:.0f}", 2.2, "#4a4160")
    p = pt(x,y+.72,z-.34); return o + T(p[0],p[1]+13, 34, "?", "#2e2742")
def drapeau(x,y,z): p,q,r = pt(x,y+1.25,z), pt(x+.62,y+1.05,z), pt(x,y+.82,z); return tige([(x,y,z),(x,y+1.3,z)],.06,"#4a3018") + P(f"M{p[0]:.0f},{p[1]:.0f} L{q[0]:.0f},{q[1]:.0f} L{r[0]:.0f},{r[1]:.0f}Z", "#ffd13f", 3)

def perso(x,y,z,svg,haut=2.6):
    a,b = pt(x,y,z); s = haut*ech(y,z)*100/580
    return G(a, b, G(-8*s, -330*s, svg, s)) # le bas du dessin (8,330) tombe au sol

def trone_A(): # le lit a baldaquin, le Roi y siege, la tete depasse du dais
    x,z,h,r = ILES["R"][:4]; y=h
    o = ombre_boite(x-1.4,x+1.4,y,.3,z-1,z+1)
    o += boite(x-1.3,x+1.3,y,.4,z-.9,z+.9, "#5a2c33", "#8f2f3c", "#661f2b", 3)
    for dx,dz in ((-1.2,-.8),(1.2,-.8),(-1.2,.8),(1.2,.8)): o += tige([(x+dx,y+.4,z+dz),(x+dx,y+2.5,z+dz)], .09, BOIS)
    o += boite(x-1.5,x+1.5,y+2.5,.18,z-1.05,z+1.05, "#a83a44", "#7d1f22", "#5d1519", 3)
    for s in (-1,1): o += Q([(x+s*1.32,y+.45,z-.9),(x+s*1.32,y+.45,z+.9),(x+s*1.32,y+2.45,z+.9),(x+s*1.32,y+2.45,z-.9)], "#7d1f22", 2.5)
    o += Q([(x-1.32,y+.45,z+.92),(x+1.32,y+.45,z+.92),(x+1.32,y+2.45,z+.92),(x-1.32,y+2.45,z+.92)], "#7d1f22", 2.5)
    o += perso(x, y+.4, z-.15, roiart.roi("malin","soleil"), 2.5)
    return o
def trone_B(): # la grande table du Mikado, sa lampe, le Roi derriere
    x,z,h,r = ILES["R"][:4]; y=h
    o = ombre_boite(x-1.5,x+1.5,y,.25,z-1.1,z+1.1)
    o += disque(x, y, z, 1.25, ("#6b4a2c","#4a3018"), 3, .22)
    tas = [(.3,.2,.4),(-.4,.1,2.1),(.1,-.5,1.2),(-.2,-.3,4.4),(.5,.4,5.3),(-.5,-.5,3.0),(.35,-.1,.8),(-.05,.35,2.8),(.15,.15,5.8),(-.35,.45,1.6)]
    for dx,dz,a in tas: o += carte_posee(x+dx, y+.24, z+dz, a, "#8f2f3c", ORJ)
    for dx,dz,a in ((.2,-.2,1.0),(-.45,.3,2.6)): o += carte_posee(x+dx, y+.24, z+dz, a, BLANC, ROUGE)
    o += boite(x-.8,y,z+.85,.55,.9,.5,"#5a2c33","#8f2f3c","#661f2b",3) + perso(x, y+.1, z+1.0, roiart.roi("malin","soleil"), 2.3)
    o += tige([(x+.95,y+.24,z-.95),(x+.95,y+1.15,z-.95)], .05, BOIS) + cyl(x+.95,y+1.15,z-.95,.17,.09,"#e6a92f","#b97d1c","#8a5f14",None,2.4) + flamme(x+.95,y+1.32,z-.95,.7)
    return o
def trone_C(): # le dais, comme aux jardins
    x,z,h,r = ILES["R"][:4]; y=h
    o = ombre_boite(x-1,x+1,y,.25,z-.5,z+.5)
    o += boite(x-1.02,x+1.02,y,.22,z-.55,z+.5, "#c8402f","#96291f","#6d1c18",3)
    o += planche(arche(x,y+.22,.98,2.9), z, .34, ORJ, "#b97d1c", 3.4) + Q([(a,b,z) for a,b in arche(x,y+.22,.8,2.7)], "#7d1f22", 3)
    o += perso(x, y+.2, z+.1, roiart.roi("malin","soleil"), 2.5)
    return o
TRONE = dict(A=trone_A, B=trone_B, C=trone_C)

def dessus(n):
    x,z,h,r,t,etat = ILES[n]
    if etat=="chef": return TRONE[VERSION]()
    dx,dz = (-.5,.12) if n=="A" else (0,.05); X,Zz = x+dx, z+dz
    o = disque(X,h,Zz,.8,(TEINTE[t],"#3a2a3a"),2.8,.08) + disque(X,h+.08,Zz,.64,("#f7e6bf",),2) + tache(X,h+.08,Zz,.45) + VOLUME[t](X,h+.08,Zz)
    if etat=="cache": return (o if LEVER>0 else "") + (f'<g opacity="{1-LEVER**3:.2f}">{drap(x,h+2.6*LEVER,z+.05)}</g>' if LEVER<1 else "")
    return o + (drapeau(X-.62,h,Zz+.35) if n=="A" else "")

def soleil_petit(r): # rayons() de dessin.py fait des rayons de 600 px : ici, un soleil compact
    o = ""
    for i in range(12):
        a = 2*math.pi*i/12; ca, sa = math.cos(a), math.sin(a); l = r*(1.75 if i%2==0 else 1.45)
        p1 = (ca*r*.92 - sa*r*.26, sa*r*.92 + ca*r*.26); p2 = (ca*r*.92 + sa*r*.26, sa*r*.92 - ca*r*.26)
        o += F(f"M{p1[0]:.1f},{p1[1]:.1f} L{ca*l:.1f},{sa*l:.1f} L{p2[0]:.1f},{p2[1]:.1f}Z", "#e6a92f" if i%2 else "#f2bd4a")
    return o + C(0, 0, r, "#f2bd4a", 2.5)

def toile(v): # le decor peint sur le mur du fond ; seule la partie basse (y monde 0..5) est visible a l'ecran
    T = poly([(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)])
    RECT = [(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)]
    o = f'<clipPath id="tf"><path d="{T}"/></clipPath><g clip-path="url(#tf)">'
    if v=="A": # ciel au couchant, soleil bas a droite, etoiles en haut
        yh, yb = pt(0,5.2,B)[1], pt(0,0,B)[1]
        o += f'<defs><linearGradient id="cielA" gradientUnits="userSpaceOnUse" x1="0" y1="{yh:.0f}" x2="0" y2="{yb:.0f}"><stop stop-color="#2b3a6e"/><stop offset=".55" stop-color="#a05a6e"/><stop offset="1" stop-color="#e8945c"/></linearGradient></defs>'
        o += Q(RECT, "url(#cielA)", 0)
        for i in range(12): a,b = pt(-6+12*((i*7)%13)/13, 3.4+(i%4)*.4, B); o += dot(a,b,2,"#fff1c0")
        a,b = pt(3.6,1.6,B); o += G(a,b, soleil_petit(18))
        o += F(poly([(-6.6,0,B),(-3,1.0,B),(0,.6,B),(3,1.2,B),(6.6,.7,B),(6.6,0,B)]), "#232a55")
    elif v=="B": # le portrait du Roi en Soleil, dans un medaillon
        o += Q(RECT, "#3a1018", 0)
        a,b = pt(0,2.4,B); e = ech(2.4,B)*100; s = 3.3*e/580
        o += G(a,b, f'<clipPath id="med"><circle r="{1.9*e:.0f}"/></clipPath>'
                 + C(0,0,int(2.05*e),ORJ,5) + C(0,0,int(1.9*e),"#2a0c14",4)
                 + f'<g clip-path="url(#med)">' + C(0,0,int(1.9*e),"#4a1520",0)
                 + G(0, int(1.72*e), G(-8*s, -330*s, roiart.roi("malin","soleil"), s))
                 + "</g>" + f'<circle r="{1.9*e:.0f}" fill="none" stroke="{INK}" stroke-width="4"/>')
    else: # la nuit de fete : feu d'artifice et Versailles peint en bas
        o += Q(RECT, "#141a3a", 0)
        for X,H in ((-5.8,3.4),(-3.4,4.4),(-1.3,3.6),(.9,4.0),(5.9,4.2),(5.6,3.0),(1.3,4.6),(4.4,3.8)): a,b=pt(X,H,B); o += dot(a,b,2.4,"#fff1c0")
        a,b = pt(0,3.2,B); o += bouquet(a,b,58,"#ffd98a")+bouquet(a+36,b+22,34,"#ff9a7a")
        o += F(poly([(-6.6,0,B),(-5.2,.9,B),(-4.4,.5,B),(-3.4,1.2,B),(-2.2,.6,B),(-1.2,1.3,B),(0,.7,B),(1.4,1.4,B),(2.4,.6,B),(3.6,1.1,B),(4.6,.5,B),(6.6,.9,B),(6.6,0,B)]), "#0d1030")
    return o + "</g>"

def fond_chambre(v):
    mur = {"A":"#33243a","B":"#2a141d","C":"#2b2740"}[v]
    o = '<rect width="1240" height="780" fill="#0d0a16"/>'
    o += Q([(-9.5,0,-.5),(-9.5,0,B),(-9.5,9,B),(-9.5,9,-.5)], mur, 3)
    o += Q([( 9.5,0,-.5),( 9.5,0,B),( 9.5,9,B),( 9.5,9,-.5)], mur, 3)
    o += face(-9.5, 9.5, 0, 9, B, mur)
    for X in range(-9,10,2):
        a,b = pt(X,0,B), pt(X,9,B); o += L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}", 2, "#00000040")
    o += toile(v)
    o += L(poly([(-6.6,0,B),(-6.6,9,B),(6.6,9,B),(6.6,0,B)]), 4, ORJ) # le cadre de la toile, en trait
    if v=="B": # des cartes clouees en affiche sur les murs
        for X in (-8.2,-7.0,7.0,8.2):
            for H in (2.2,4.6,7.0):
                a,b = pt(X,H,B); o += G(a,b, F("M-14,-20 H14 V20 H-14Z","#8f2f3c",2)+L("M-14,-20 H14 V20 H-14Z",2.5,ORJ)+G(0,0,soleil_petit(6),.9), 1.1)
    return o

def grande_carte(x,z,a):
    ca,sa = math.cos(a),math.sin(a); r=lambda u,v:(x+u*ca-v*sa, .02, z+u*sa+v*ca)
    o = Q([r(-.52,-.74),r(.52,-.74),r(.52,.74),r(-.52,.74)], "#2a1420", 1.5)
    o += Q([r(-.48,-.7),r(.48,-.7),r(.48,.7),r(-.48,.7)], "#8f2f3c", 2)
    o += L(poly([r(-.4,-.62),r(.4,-.62),r(.4,.62),r(-.4,.62)]), 2.5, ORJ)
    a,b = pt(x,.02,z); o += G(a,b, soleil_petit(10), .95)
    return o

SOL_A = 4 # le sol de la chambre du Soleil, valide : la toile clouee au motif du dos des cartes (chambre royale de Versailles)
def sol(v):
    if v=="A": base_c, lig = "#7a5a38", "#5d4126"
    elif v=="B": base_c, lig = "#7d1f22", "#5d1519"
    else: base_c, lig = "#4a4456", "#372f44"
    o = Q([(-9.5,0,-.5),(9.5,0,-.5),(9.5,0,B),(-9.5,0,B)], base_c, 4)
    for i in range(-19,20): a,b = pt(i*.5,0,-.5), pt(i*.5,0,B); o += L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}", 1.8, lig)
    if v=="A" and SOL_A==1: # grand soleil de marqueterie rayonnant au centre du parquet
        cx, cz, R = 0.0, 6.0, 5.6
        for i in range(24):
            a0, a1 = 2*math.pi*i/24, 2*math.pi*(i+1)/24
            o += F(poly([(cx,.02,cz), (cx+R*math.cos(a0),.02,cz+R*math.sin(a0)), (cx+R*math.cos(a1),.02,cz+R*math.sin(a1))]), "#d9b36a" if i%2 else "#a87c3e")
        o += L(poly(cercle(cx,.03,cz,R)), 3.5, ORJ) + L(poly(cercle(cx,.03,cz,R*.62)), 2.5, ORJ)
        o += disque(cx,.03,cz,1.7,("#e8cd8e","#b98d4f"),2.5) + G(*pt(cx,.04,cz), soleil_petit(10), ech(.04,cz)*100*.12)
    if v=="A" and SOL_A==2: # tout le sol est un tapis tisse du dos des cartes
        o = Q([(-9.5,0,-.5),(9.5,0,-.5),(9.5,0,B),(-9.5,0,B)], "#7d1f22", 4)
        o += L(poly([(-9.1,.02,.1),(9.1,.02,.1),(9.1,.02,11.9),(-9.1,.02,11.9),(-9.1,.02,.1)]), 5, ORJ)
        o += L(poly([(-8.7,.02,.5),(8.7,.02,.5),(8.7,.02,11.5),(-8.7,.02,11.5),(-8.7,.02,.5)]), 2, "#e6c98a")
        j = 0; z = 1.6
        while z < 11.6:
            for x in (-6.4,-3.2,0,3.2,6.4):
                xx = x + (1.6 if j%2 else 0)
                if abs(xx) < 9.0: o += G(*pt(xx,.03,z), soleil_petit(10), ech(.03,z)*100*.06)
            j += 1; z += 2.0
    if v=="A" and SOL_A==3: # parquet a losanges, avec des cartes incrustées en marqueterie
        for d in range(-24,25,2):
            a,b = pt(d*.5,.02,-.5), pt(d*.5-13,.02,12.3); o += L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}", 1.6, "#8a6a42")
            a,b = pt(d*.5,.02,-.5), pt(d*.5+13,.02,12.3); o += L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}", 1.6, "#8a6a42")
        for x,z,a in ((-4.2,3.0,.5),(3.8,4.4,2.3),(-5.4,7.4,1.1),(5.0,8.2,.2),(-1.2,9.6,2.8),(2.2,2.2,1.7)): o += grande_carte(x,z,a)
    if v=="A" and SOL_A==4: # la chambre royale de Versailles : une toile clouee au motif du dos des cartes
        X0,X1,Z0,Z1 = -6.6, 6.6, 1.6, 12.1
        o += Q([(X0,0,Z0),(X1,0,Z0),(X1,0,Z1),(X0,0,Z1)], "#8f2f3c", 3)
        T = poly([(X0,.02,Z0),(X1,.02,Z0),(X1,.02,Z1),(X0,.02,Z1)])
        fil = ""
        for c in range(-14, 15): # parquet de Versailles en filigrane dore
            fil += L(poly([(X0+c*.8,.03,Z0),(X0+c*.8+(Z1-Z0),.03,Z1)]), 1.6, OR)
            fil += L(poly([(X0+c*.8,.03,Z0),(X0+c*.8-(Z1-Z0),.03,Z1)]), 1.6, OR)
        o += f'<g opacity=".20">{clip(T, fil)}</g>'
        for d,w in ((.30,4),(.52,2)): # double filet dore en retrait
            o += L(poly([(X0+d,.03,Z0+d),(X1-d,.03,Z0+d),(X1-d,.03,Z1-d),(X0+d,.03,Z1-d),(X0+d,.03,Z0+d)]), w, ORJ)
        for x in (X0+.85, X1-.85): # coins rentrants de boiserie, comme au dos des cartes
            for z,dz in ((Z0+.85, 1), (Z1-.85, -1)):
                sx = 1 if x > 0 else -1
                o += L(poly([(x,.03,z),(x+sx*.95,.03,z)]), 2.5, OR) + L(poly([(x,.03,z),(x,.03,z+dz*.95)]), 2.5, OR)
                a,b = pt(x+sx*.38,.03,z+dz*.38); o += f'<circle cx="{a:.0f}" cy="{b:.0f}" r="4.5" fill="none" stroke="{OR}" stroke-width="2"/>'
        cx, cz, R = 0.0, 6.6, 3.2 # un seul grand soleil de marqueterie au centre
        for i in range(16):
            a0, a1 = 2*math.pi*i/16, 2*math.pi*(i+1)/16
            o += F(poly([(cx,.03,cz),(cx+R*math.cos(a0),.03,cz+R*math.sin(a0)),(cx+R*math.cos(a1),.03,cz+R*math.sin(a1))]), "#b97d1c" if i%2 else "#e6a92f")
        o += L(poly(cercle(cx,.04,cz,R)), 3, ORJ) + disque(cx,.04,cz,1.15,("#f2bd4a","#b97d1c"),2.5)
        o += G(*pt(cx,.05,cz), soleil_petit(10), ech(.05,cz)*100*.09)
    if v=="B":
        o += L(poly([(-9.3,.02,1.9),(9.3,.02,1.9),(9.3,.02,12.1),(-9.3,.02,12.1),(-9.3,.02,1.9)]), 4, ORJ)
        for x,z,a in ((-4.5,3.2,.4),(-2.8,5.6,1.2),(2.6,4.0,2.2),(5.2,7.0,.9),(-5.6,7.8,1.8),(3.4,9.0,2.6),(-.8,8.4,.3),(5.9,3.2,1.4),(-6.2,10.6,2.0)): o += grande_carte(x,z,a)
    if v=="C":
        for k in range(2,12): a,b = pt(-9.5,0,k), pt(9.5,0,k); o += L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}", 2.2, lig)
    return o

def sentinelles(): # les 24 cartes debout, gardes du seuil
    o = ""
    i = 0
    z = 2.2
    while z < 11.6:
        for x in (-7.8, 7.8):
            face_ = (i % 7 == 3)
            o += Q([(x-.36,0,z-.04),(x+.36,0,z-.04),(x+.36,1.75,z-.04),(x-.36,1.75,z-.04)], "#241a20", 1.5)
            o += Q([(x-.36,0,z),(x+.36,0,z),(x+.36,1.75,z),(x-.36,1.75,z)], BLANC if face_ else "#8f2f3c", 2)
            a,b = pt(x, .95, z)
            o += G(a,b, soleil_petit(11) if face_ else soleil_petit(9), .8)
            i += 1
        z += .8
    return o

def cheminee(): # la cheminee de l'antichambre
    x,z = -5.6, 10.8
    o = ombre_boite(x-.9,x+.9,0,2.6,z-.7,z+.7)
    o += boite(x-.9,x+.9,0,2.6,z-.7,z+.7, "#5d5470","#4a4258","#372f44", 3)
    o += Q([(x-.55,.5,z-.72),(x+.55,.5,z-.72),(x+.55,1.5,z-.72),(x-.55,1.5,z-.72)], "#140f1e", 2)
    o += flamme(x,1.55,z-.6,.9)
    return o

def foyer(v): # la source chaude de l'acte
    if v=="A": return (4.03, 4.6, 11.3, .95)      # le lit, sous le dais
    if v=="B": return (4.98, 4.3, 10.35, 1.0)     # la lampe a huile sur la table
    return (-5.6, 1.7, 10.2, 1.0)               # la cheminee
def soleil_toile(v): return {"A":(3.6,3.4,B), "B":(0,4.4,B), "C":(0,6.0,B)}[v]

def sil(n):
    x,z,h,r = ILES[n][:4]; q = octo(x,z,r)
    d = [(x+.58*math.cos(t), h, z+.05+.58*math.sin(t)) for t in range(7)] + [(x+.33*math.cos(t), h+1.0, z+.05+.33*math.sin(t)) for t in range(7)]
    return [(contour([(a,y,b) for a,b in q for y in (0,h)]), AMBIANCE, 1), (contour([(a,b+2.6*LEVER,c) for a,b,c in d]), AMBIANCE, 1-LEVER)]

SANS_LUMIERE = False
def monte(v, nuit, lever):
    global VERSION, NUIT, LEVER, LUEURS
    VERSION, NUIT, LEVER, LUEURS = v, nuit, lever, []
    CAM[:] = [0,0,0]
    o = fond_chambre(v) + sol(v) + tapis(0, [(0,-.5),(0,.1),(-.35,.65),(-.92,1.15)], .24)
    if v=="C": o += sentinelles() + cheminee()
    plan = []
    for n in ILES: x,z,h,r,*_ = ILES[n]; plan.append((z-r*.95, estrade(n)+dessus(n)))
    plan += [passerelle(v_,e) for v_,e in VOIES]
    o += "".join(s for _,s in sorted(plan, key=lambda t:-t[0]))
    J = (-.43, 6.3+.95, .95) if nuit<.5 else (1.16, 9.2, 1.60); J = (J[0], J[2], J[1])
    foyers = [foyer(v)] + [(ILES[n][0],ILES[n][2],ILES[n][1],.9) for n in ("C","D")]
    ombres = sil("F")+sil("G")+sil("R")
    TOILE = poly([(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)])
    if not SANS_LUMIERE:
        o += eclairage(J, foyers, ombres, LUEURS, TOILE, soleil_toile(v), bas=708)
        if NUIT>0: o += f'<rect width="1240" height="780" fill="#060410" opacity="{NUIT*.55:.2f}" style="mix-blend-mode:multiply"/>'
        o += "".join(lanterne(*p) for p in LUEURS) + "".join(halo(*pt(*p),46) for p in LUEURS) + poussiere(*J)
        fx,fy,fz = foyer(v)[:3]; o += halo(*pt(fx,fy,fz), 120, .9)
    o += tache(J[0],J[1],J[2],.42) + sprite(J[0],J[1],J[2], G(0,0,villageois(False,0),1), .92)
    noms = dict(C="LE PEINTRE", D="LA PARTIE") if nuit<.5 else dict(R="LE TRÔNE")
    for n,t in noms.items():
        x,z,h,r,*_ = ILES[n]; a,b = pt(x, h+1.9, z+.1); o += ruban(a, b-24, t, 13.5)
    return o + devant()

from images import page
if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[2] == "sols":
        for k in (4,):
            globals()["SOL_A"] = k
            for etat, nuit, lever in (("clair", .10, 0.0), ("nuit", .80, 1.0)):
                open(ICI/f"chambre-a-sol{k}-{etat}.html", "w").write(page(1240, 780, f'<rect width="1240" height="780" fill="#0d0a16"/>'+monte("A", nuit, lever)))
                print(f"chambre-a-sol{k}-{etat}")
    elif len(sys.argv) > 2 and sys.argv[2] == "debug":
        SANS_LUMIERE = True
        globals()["SANS_LUMIERE"] = True
        for v in "ABC":
            open(ICI/f"debug-{v.lower()}.html", "w").write(page(1240, 780, f'<rect width="1240" height="780" fill="#0d0a16"/>'+monte(v, .0, 1.0)))
            print(f"debug-{v.lower()}")
    else:
        for v in "ABC":
            for etat, nuit, lever in (("clair", .10, 0.0), ("nuit", .80, 1.0)):
                name = f"chambre-{v.lower()}-{etat}"
                open(ICI/f"{name}.html", "w").write(page(1240, 780, f'<rect width="1240" height="780" fill="#0d0a16"/>'+monte(v, nuit, lever)))
                print(name)
