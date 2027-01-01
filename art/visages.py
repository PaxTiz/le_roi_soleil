# Ce que partagent les personnages des cartes : visages, bustes, coiffures. Tout se dessine autour du milieu du visage.
from dessin import *
def ciel(f,r,x=150,y=240,o=.2): return f'<rect y="80" width="300" height="340" fill="{f}"/>'+rayons(x,y,16,r,o)
PEAU,PEAU2="#f2bf98","#d99a72"
LIN,LIN2="#fbf6ec","#d9cdb8"
def joues(*a,c="#e8806a",o=.6): return "".join(f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.65}" fill="{c}" opacity="{o}"/>' for x,y,r in a)
def oeil(x,y,a,b,px,py,p=8): return E(x,y,a,b,"#fff",5)+dot(px,py,p)+dot(px+p*.35,py-p*.35,p*.32,"#fff")
ACIER,ACIER2="#cdd6de","#8795a6"
def feston(pts,k=.32): # un contour de boucles : chaque segment se gonfle vers l'exterieur
    cx=sum(x for x,_ in pts)/len(pts); cy=sum(y for _,y in pts)/len(pts); d=f"M{pts[0][0]},{pts[0][1]}"
    for (a,b),(c,e) in zip(pts,pts[1:]+pts[:1]):
        mx,my=(a+c)/2,(b+e)/2; nx,ny=e-b,a-c
        if nx*(mx-cx)+ny*(my-cy)<0: nx,ny=-nx,-ny
        d+=f" C{a+nx*k*1.5:.0f},{b+ny*k*1.5:.0f} {c+nx*k*1.5:.0f},{e+ny*k*1.5:.0f} {c},{e}"
    return d+"Z"
TETE,TETE2="#f4cfa9","#d8a478"
def g(x,y,o,s=1,r=0): return f'<g transform="translate({x},{y}) rotate({r}) scale({s})">{o}</g>'
def miroir(f): return f(1)+f'<g transform="scale(-1,1)">{f(-1)}</g>'
def couronne(s=1,r=0): return g(0,0,P("M-54,8 L-62,-46 L-34,-22 L-22,-60 L0,-26 L22,-60 L34,-22 L62,-46 L54,8 Q0,24 -54,8Z","#e6a92f",6/s**.5)+"".join(C(x,y,7,"#c8402f",5) for x,y in((-62,-50),(-22,-64),(22,-64),(62,-50)))+L("M-52,-4 Q0,10 52,-4",5,"#b97d1c"),s,r)
def noeud(x,y,c,s=1): return g(x,y,P("M0,0 L-20,-12 V12Z",c,4)+P("M0,0 L20,-12 V12Z",c,4)+C(0,0,5,c,3.5),s)
def oeuf(w,h,c=TETE,c2=TETE2,bas=.86): # un visage lisse, sans angle
    d=f"M0,{-h} C{w*.72:.0f},{-h} {w},{-h*.5:.0f} {w},{-h*.02:.0f} C{w},{h*.55:.0f} {w*.6*bas:.0f},{h} 0,{h} C{-w*.6*bas:.0f},{h} {-w},{h*.55:.0f} {-w},{-h*.02:.0f} C{-w},{-h*.5:.0f} {-w*.72:.0f},{-h} 0,{-h}Z"
    return ombre(d,c,c2,f"M{w*1.3},{-h*1.1} V{h*1.1} H0 Q{w*.74},{h*.66} {w*.68},{-h*.05} Q{w*.64},{-h*.7} {w*.26},{-h}Z")
def regard(e,y,r,px,py,c,mi=.35,p=6.5): # des yeux ronds, et des paupieres plus ou moins lourdes
    o=""
    for s in(-1,1):
        x=s*e; o+=E(x,y,r,r*1.08,"#fff",4.5)+dot(x+px,y+py,p)+dot(x+px+p*.35,y+py-p*.35,p*.32,"#fff")
        if mi: o+=clip(f"M{x-r-1},{y-r*1.3} H{x+r+1} V{y-r*1.08+r*2.16*mi:.1f} Q{x},{y-r*1.08+r*2.16*mi-6:.1f} {x-r-1},{y-r*1.08+r*2.16*mi:.1f}Z",E(x,y,r,r*1.08,c,4.5))+L(f"M{x-r*.96:.1f},{y-r*1.08+r*2.16*mi:.1f} Q{x},{y-r*1.08+r*2.16*mi-6:.1f} {x+r*.96:.1f},{y-r*1.08+r*2.16*mi:.1f}",4.5)
    return o
def sourcils(e,y,l,d=0,c=INK,w=6): return L(f"M{-e-l},{y+4} Q{-e},{y-10} {-e+l},{y+d}",w,c)+L(f"M{e-l},{y-2+d} Q{e},{y-15} {e+l},{y}",w,c)
def sourire(y,l=22,c=INK): return L(f"M{-l},{y} Q2,{y+16} {l},{y-4}",5.5,c)+L(f"M{l-5},{y-8} Q{l+4},{y-5} {l+4},{y+3}",4.5,c)
ORANGE,ORANGE2="#d98a2b","#a9641a"
V,V2="#4c8a3f","#34632b"
def cou(c=PEAU2): return P("M-20,40 H20 V84 H-20Z",c,5)
def buste(c,c2,w=78,y=70): return ombre(f"M{-w},220 Q{-w-4},{y+28} {-w*.5},{y} H{w*.5} Q{w+4},{y+28} {w},220Z",c,c2,f"M{w*.46},{y-10} H{w*1.4} V220 H{w*.24} Q{w*.66},{y+50} {w*.46},{y-10}Z")
def plume(x,y,c,c2,s=1,r=0): return g(x,y,P("M0,0 Q-22,-40 -4,-66 Q14,-90 40,-78 Q30,-66 38,-58 Q24,-54 30,-44 Q16,-38 18,-28 Q8,-20 8,0Z",c,5)+L("M2,-6 Q-4,-44 22,-68",3.5,c2),s,r)
BLANC,BLANC2="#f5f1e6","#cdc6b5"
GRIS1,GRIS2="#d3cfc8","#a39e95"
BOIS1,BOIS2="#a9683f","#7c4a2b"
OR1,OR2="#e6a92f","#b97d1c"
NUITE="#2b2030"
def bouche(b,y=34,l=23):
    if b=="rire": return P(f"M{-l},{y} Q0,{y+10} {l+2},{y-3} Q{l-1},{y+19} 0,{y+20} Q{-l+3},{y+19} {-l},{y}Z","#5c1a22",4.5)+P(f"M{-l+4},{y+3} Q0,{y+11} {l-2},{y} L{l-4},{y+8} Q0,{y+17} {-l+7},{y+10}Z","#fff",2.5)
    if b=="dent": return P(f"M{-l},{y} Q0,{y+10} {l+1},{y-2} Q{l-2},{y+18} 0,{y+19} Q{-l+3},{y+18} {-l},{y}Z","#5c1a22",4.5)+P(f"M-5,{y+6} v8 h10 v-9Z","#fff",3)
    if b=="trou": return bouche("rire",y,l)+F(f"M2,{y+8} h8 v6 h-8Z","#5c1a22")
    if b=="moue": return L(f"M{-l*.7},{y+8} Q2,{y+1} {l*.7},{y+9}",5.5)
    if b=="o": return E(2,y+6,8,8,"#5c1a22",4.5)
    return sourire(y+2,l*.85)
def nez(n,c=PEAU):
    if n=="gros": return P("M0,-2 Q-20,18 -10,27 Q-2,33 8,26 Q16,32 20,22 Q20,15 14,12",c,5)
    return L({"petit":"M-4,12 Q0,18 5,12","moyen":"M0,8 Q-9,22 3,24"}[n],4.5)
def tete(w=56,h=64,c=PEAU,c2=PEAU2,o=True,r=16,px=6,py=0,mi=.1,p=7,sc=INK,sw=5.5,d=0,n="moyen",b="sourire",j=.5,e=21):
    s=miroir(lambda q:E(w+1,6,8,12,c if q>0 else c2,4.5)) if o else ""
    s+=oeuf(w,h,c,c2)+joues((-w*.62,22,11),(w*.62,22,11),c="#e2705f",o=j)+regard(e,-2,r,px,py,c,mi,p)+(sourcils(e,-28,11,d,sc,sw) if sc else "")
    return s+nez(n,c)+bouche(b,h*.52)
def besicles(e=21,r=20): return "".join(f'<circle cx="{s*e}" cy="0" r="{r}" fill="none" stroke="{INK}" stroke-width="9.5"/><circle cx="{s*e}" cy="0" r="{r}" fill="none" stroke="{OR1}" stroke-width="4.5"/>' for s in(-1,1))
def boutons(): return "".join(dot(x,y,3.2,"#d9694f") for x,y in((-40,20),(-33,28),(41,18)))
def rides(c=PEAU2): return L("M-44,14 q6,4 12,1 M32,14 q6,4 12,0 M-12,-46 H10",3,c)
def barbe(l=92,c=BLANC,c2=BLANC2,w=50): # elle part des joues, la moustache passe dessus
    f=feston([(0,30),(-w*.7,24),(-w,34),(-w*1.02,l*.62),(-w*.7,l*.88),(-w*.3,l),(w*.3,l),(w*.7,l*.88),(w*1.02,l*.62),(w,34),(w*.7,24)],.24)
    return ombre(f,c,c2,f"M{w*.4},16 Q{w*.7},{l*.7} 0,{l+20} H{w*1.6} V16Z",5)+L(f"M{-w*.4},{l*.6} Q{-w*.44},{l*.74} {-w*.28},{l*.84} M{w*.4},{l*.6} Q{w*.44},{l*.74} {w*.28},{l*.84}",3.5,c2)
def moustache(c=BLANC,y=0,l=44): return P(f"M0,{30+y} Q{-l*.45},{17+y} {-l*.84},{33+y} Q{-l*1.05},{38+y} {-l*1.06},{27+y} Q{-l*.66},{10+y} 0,{22+y} Q{l*.66},{10+y} {l*1.06},{27+y} Q{l*1.05},{38+y} {l*.84},{33+y} Q{l*.45},{17+y} 0,{30+y}Z",c,4.5)
def blancs_sourcils(c=BLANC,y=-28): d=f"M-40,{y+4} Q-24,{y-14} -6,{y} M6,{y-2} Q24,{y-18} 42,{y}"; return L(d,13)+L(d,7,c)
def tresse(x,y,n,c,ruban,dx=3,r=12): return "".join(C(x+i*dx,y+i*r*1.45,r-i*.6,c,4.5) for i in range(n))+noeud(x+n*dx,y+n*r*1.45-2,ruban,.85)
def cils(e=21,y=-4): return L(f"M{-e-16},{y} l-9,-5 M{-e-14},{y-6} l-6,-8 M{e+16},{y-1} l9,-5 M{e+14},{y-7} l6,-8",4)
def bras(x,y,X,Y,c): d=f"M{x},{y} Q{X},{y} {X},{Y}"; return L(d,27)+L(d,17,c)
