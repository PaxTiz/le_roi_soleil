# Les pieces communes aux quatre familles : visages, bustes, perruques, casques. Tout se dessine autour du milieu du visage.
from scene import *
BLANC,BLANC2="#f5f1e6","#cdc6b5"; GRIS1,GRIS2="#d3cfc8","#a39e95"; BOIS1,BOIS2_="#a9683f","#7c4a2b"; OR1,OR2="#e6a92f","#b97d1c"; NUITE="#2b2030"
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
def levres(y=44): return L(f"M-14,{y} Q0,{y+11} 16,{y-2}",5)
def blancs_sourcils(c=BLANC,y=-28): d=f"M-40,{y+4} Q-24,{y-14} -6,{y} M6,{y-2} Q24,{y-18} 42,{y}"; return L(d,13)+L(d,7,c)
def toit(o,x=0,y=0,s=1,r=0): return g(x,y,o,s,r)
# --- les Chevaliers
ROUILLE,ROUILLE2="#c08a5e","#8d5c38"
def plastron(c=ACIER,c2=ACIER2,w=84,y=66): return buste(c,c2,w,y)+L(f"M0,{y+14} V220",4,c2)+P(f"M-46,{y-4} Q0,{y+24} 46,{y-4} L40,{y-22} H-40Z",c,5)+"".join(dot(x,y+26,3.4) for x in(-w+22,w-22))
def casque(c=ACIER,c2=ACIER2,pl="#c8402f",pl2="#8f2620"): # derriere, puis la visiere relevee
    a=(plume(4,-84,pl,pl2,.9,18) if pl else "")+ombre("M0,-84 Q-76,-84 -76,-10 V42 Q-70,80 0,84 Q70,80 76,42 V-10 Q76,-84 0,-84Z",c,c2,"M90,-90 V90 H0 Q62,60 58,-10 Q56,-66 20,-88Z",5.5)
    v=P("M-82,-32 Q-72,-94 0,-96 Q72,-94 82,-32 Q0,-64 -82,-32Z",c,5.5)+"".join(L(f"M{x},{y} l{k},12",4) for x,y,k in((-42,-78,-3),(-20,-84,-1),(20,-84,1),(42,-78,3)))+C(-76,-28,7,OR1,4)+C(76,-28,7,OR2,4)
    return a,v
def dans_casque(t,**k): a,v=casque(**k); return a+t+v
def epee(l=120,c="#cdd6de",garde=OR1): return P(f"M-8,0 L-7,{-l+14} L0,{-l} L7,{-l+14} L8,0Z",c,4.5)+L(f"M0,-6 V{-l+22}",3,"#8795a6")+P("M-28,-2 H28 V10 H-28Z",garde,4.5)+P("M-6,10 H6 V36 H-6Z",BOIS2_,4.5)+C(0,40,8,garde,4.5)
def casserole(c="#9aa2b2",c2="#6f7788"): return ombre("M-56,-22 Q-56,-84 0,-86 Q56,-84 56,-22 Q0,-38 -56,-22Z",c,c2,"M20,-90 Q40,-50 30,-20 H70 V-90Z",5)+P("M54,-50 L104,-62 L107,-50 L56,-36Z",c2,4.5)+L("M-50,-34 Q0,-50 50,-34",3.5,c2)
# --- les Perruques
def habit(c,c2,w=78,y=66): return cou()+buste(c,c2,w,y)+P(f"M-20,{y-4} Q-34,{y+40} -28,{y+66} Q-18,{y+74} -9,{y+66} Q0,{y+76} 10,{y+66} Q20,{y+74} 29,{y+64} Q34,{y+40} 20,{y-4}Z",LIN,4.5)+P(f"M-34,{y-12} Q0,{y+10} 34,{y-12} L30,{y+8} Q0,{y+22} -30,{y+8}Z",LIN,4.5)
def perruque(haut=120,c=POUDRE,c2=POUDRE2,w=64,trait="#a795bb",roul=True): # la masse derriere, puis la ligne du front
    n=max(1,round((haut-70)/36)); cote=[(-w*.55,-haut+4)]+[(-w*(.98 if i%2 else 1.06),-haut+4+(haut-50)*(i+1)/(n+1)) for i in range(n)]+[(-w*1.1,-34),(-w*1.14,8),(-w*.98,44)]
    a=ombre(feston([(0,-haut)]+cote+[(0,46)]+[(-x,y) for x,y in reversed(cote)],.3),c,c2,f"M{w*.36},{-haut-40} Q{w*.9},-40 {w*.3},70 H{w*2} V{-haut-40}Z",5.5)
    a+="".join(L(f"M{-w*.55},{y} Q0,{y-16} {w*.55},{y}",4,trait) for y in range(-88,-haut+20,-30))
    d=P("M0,-72 Q-62,-70 -62,-8 Q-44,-44 0,-48 Q44,-44 62,-8 Q62,-70 0,-72Z",c,5)
    if roul: d+=miroir(lambda s:"".join(C(70,y,13,c if s>0 else c2,4.5)+L(f"M65,{y+3} q1,-8 8,-6 q5,4 0,8",3,trait) for y in(14,38)))
    return a,d
def coiffe(t,**k): a,d=perruque(**k); return a+t+d
# --- filles et garcons : de quoi changer un personnage sans toucher au gag
def frange(c,w=58): return P(f"M{-w},-6 Q{-w-8},-70 0,-72 Q{w+8},-70 {w},-6 Q{w*.7:.0f},-40 {w*.1:.0f},-46 Q{-w*.5:.0f},-34 {-w},-6Z",c,5)
def tresse(x,y,n,c,ruban,dx=3,r=12): return "".join(C(x+i*dx,y+i*r*1.45,r-i*.6,c,4.5) for i in range(n))+noeud(x+n*dx,y+n*r*1.45-2,ruban,.85)
def cils(e=21,y=-4): return L(f"M{-e-16},{y} l-9,-5 M{-e-14},{y-6} l-6,-8 M{e+16},{y-1} l9,-5 M{e+14},{y-7} l6,-8",4)
def bras(x,y,X,Y,c): d=f"M{x},{y} Q{X},{y} {X},{Y}"; return L(d,27)+L(d,17,c)
