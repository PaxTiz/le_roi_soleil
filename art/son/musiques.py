# Les musiques du jeu, jouees par de vrais instruments (orchestre.py). Une partition s'ecrit en notes et en temps ; chaque adversaire a
# trois versions, calme, combat et enervee, sur la meme horloge : 70 temps par minute au calme, 140 (le double) pour les deux autres. On
# passe donc de l'une a l'autre sans rupture. La signature des tricheurs : une note qui glisse d'un demi-ton et revient (la, sol diese, la).
#   BANQUE=dossier python3 musiques.py sortie [nom...]
import sys, wave
from pathlib import Path
from orchestre import *
from outils import _svf
ACC=dict(Dm="D F A",C="C E G",A="A C# E",F="F A C",Gm="G Bb D",Bb="Bb D F",Am="A C E",D="D F# A",E="E G# B",G="G B D")
def lit(s): # "D5 .5, r 1, A4 .25" -> [(debut, note, duree)]
    t=0; o=[]
    for m in s.replace("|",",").split(","):
        if not m.strip(): continue
        n,d=m.split(); d=float(d)
        if n!="r": o.append((t,n,d))
        t+=d
    return o,t
def octave(n,k): return n[:-1]+str(int(n[-1])+k)
def accord(c,bas=3): # les notes de l'accord, en montant a partir de l'octave donnee
    o=[]; av=-1
    for n in ACC[c].split():
        v=DEMI[n[0]]+n.count("#")-n[1:].count("b"); bas+=v<=av; av=v; o.append(f"{n}{bas}")
    return o

# ---------------------------------------------------------------- le theme de la cour : le menu et la carte
COUR="""A4 2, B4 1 | C5 1.5, B4 .5, A4 1 | G4 2, A4 1 | G4 1, E4 1, C4 1 | D4 1.5, E4 .5, F4 1 | A4 1, G4 .5, F4 .5, E4 .5, D4 .5 | E4 2, C#4 1 | E4 2.5, r .5 |
A4 1, C5 1, F5 1 | E5 1.5, D5 .5, C5 1 | E5 1.5, D5 .5, C5 1 | G4 2.5, r .5 | A4 1, D5 1, C5 .5, B4 .5 | A4 1, G#4 .5, A4 .5, E4 1 | D4 3 | r 3 |
F5 2, E5 .5, D5 .5 | C5 2, A4 1 | E5 2, D5 .5, C5 .5 | G4 2, C5 1 | D5 2, C5 .5, Bb4 .5 | G4 1, Bb4 1, D5 1 | A4 1.5, G4 .5, F4 1 | A4 2.5, r .5 |
Bb4 1, D5 1, F5 1 | C5 1.5, Bb4 .5, A4 1 | G4 1, Bb4 1, D5 .5, C5 .5 | C#5 1.5, D5 .5, E5 1 | D5 1, A4 .5, G#4 .5, A4 1 | E4 1, G4 .5, F4 .5, E4 1 | D4 3 | r 3"""
COUR_ACC="Dm Dm C C Dm Dm A A F F C C Dm A Dm Dm F F C C Gm Gm Dm Dm Bb F Gm A Dm A Dm Dm".split()

def cour(): # la harpe accompagne, la flute tenor chante, puis le violon prend la suite avec la flute alto
    b=60/76; T=lambda x:b*(x+.13*np.sin(2*np.pi*(x-2)/12)-.13*np.sin(2*np.pi*-2/12)) # le tempo respire a chaque phrase
    s=Salle(96*b,graine=1,humain=.012)
    for m,c in enumerate(COUR_ACC):
        n=accord(c,3); doux=.42+.2*np.sin(np.pi*(m%8+1)/9)+(.1 if m>=16 else 0); s.note("harpe",T(m*3),octave(n[0],-1),3*b,doux+.12,.7,-.12,.35,.8)
        dessin=((.5,n[1]),(1,n[2]),(1.5,octave(n[0],1)),(2,n[2]),(2.5,n[1])) if m%4!=3 else ((.5,n[2]),(1,octave(n[0],1)),(2,octave(n[1],1)))
        for k,q in dessin: s.note("harpe",T(m*3+k),q,1.6*b,doux*(.8 if k%1 else .95),.6,-.2,.38,.7)
        if m%8==7: s.note("harpe",T(m*3+2.5),octave(n[0],1),1.5*b,.3,.6,-.2,.4,.7)
    notes=lit(COUR)[0]
    for i,(t,n,d) in enumerate(notes):
        f=.5+.25*np.sin(np.pi*(t%24+2)/27); fin=d*b*(.97 if d<1.5 else .93)
        if d>=1.5 and t%3==0 and i%3==0: s.note("tenor" if t<48 else "alto",T(t)-.02,notes[i-1][1] if i else n,.07,f*.7,.5,.12,.5,.05) # une petite note avant l'appui
        if t<48: s.note("tenor",T(t),n,fin,f,.95,.1,.5,.14)
        else: s.note("violon",T(t),n,fin,f*.8,.75,.2,.5,.16); s.note("alto",T(t),octave(n,1),fin,f*.6,.36,-.05,.6,.14)
    m=0
    while m<32: # les archets tiennent l'harmonie
        k=2 if m%2==0 and COUR_ACC[m]==COUR_ACC[m+1] else 1; n=accord(COUR_ACC[m],3); g=.2 if m<8 else .34 if m<16 else .46
        s.note("celli",T(m*3),octave(n[0],-1),3*k*b*.97,.4,g*1.15,.08,.5,.45); s.note("altos",T(m*3),n[2] if m%4<2 else n[1],3*k*b*.97,.35,g*.75,.28,.55,.45); m+=k
    for m in range(16,32):
        s.coup(T(m*3),"tambour_main",.5,.42,0,.4)
        if m%2: s.coup(T(m*3+2),"tambourin",.2,.16,.3,.4)
    return maitre(s.rendu(2.1,.8),-21)

# ---------------------------------------------------------------- le Valet : il marche sur la pointe des pieds
def tempo(lent): # combien de temps lents par minute
    global B,L,Q; B=60/lent; L=16*4*B; Q=B/8
tempo(70)
#   # un temps au calme, la boucle, et le pas des machines (la double croche a 140)
VALET_A="""D5 .5, A4 .5, r .5, A4 .25, G#4 .25, A4 .5, F4 .5, D4 .5, r .5 | C5 .5, G4 .5, r .5, G4 .25, F#4 .25, G4 .5, E4 .5, C4 .5, r .5 |
D4 .5, E4 .5, F4 .5, G4 .5, A4 .75, B4 .25, C5 .5, D5 .5 | C#5 1, E5 .5, C#5 .5, A4 1, r 1 | F5 .5, C5 .5, r .5, C5 .25, B4 .25, C5 .5, A4 .5, F4 .5, r .5 |
E5 .5, C5 .5, r .5, C5 .25, B4 .25, C5 .5, G4 .5, E4 .5, r .5 | D5 .5, C5 .25, B4 .25, A4 .5, G4 .5, E4 .5, G4 .25, F4 .25, E4 .5, C#4 .5 | D4 1.5, A4 .5, D5 1, r 1"""
VALET_B="""A4 1.5, Bb4 .5, C5 1, F5 1 | E5 1.5, D5 .5, C5 1, G4 1 | Bb4 1.5, C5 .5, D5 1, G5 1 | F5 1, E5 .5, D5 .5, A4 2 |
D5 1.5, C5 .5, Bb4 1, F4 1 | C5 1.5, Bb4 .5, A4 1, F4 1 | G4 .5, A4 .5, Bb4 .5, G4 .5, A4 .5, B4 .5, C#5 .5, E5 .5 | D5 2, A4 .5, G#4 .5, A4 1"""
VALET_ACC=["Dm Dm","C C","Dm Dm","A A","F F","C C","Dm A","Dm Dm","F F","C C","Gm Gm","Dm Dm","Bb Bb","F F","Gm A","Dm Dm"] # deux par mesure lente
def demis(): return [(i*2,c) for i,c in enumerate(" ".join(VALET_ACC).split())] # (temps lent, accord)
def basse(c,o=2): n=ACC[c].split()[0]; return f"{n}{o}"
def quinte(c,o=2): n=ACC[c].split(); return f"{n[2]}{o+(DEMI[n[2][0]]<DEMI[n[0][0]])}"


def valet_calme(): # le luth fait des petits pas, le basson se moque de lui
    s=Salle(L,graine=2,humain=.008)
    for t,n,d in lit(VALET_A)[0]:
        s.note("luth",t*B,n,max(d,.45)*B,.72 if t%2==0 else .55,1.,-.12,.28,.25)
        if t%8>=2 and d<=.5 and t%4<3: s.note("basson",(t+(0 if t%8<4 else .5))*B if t%8<4 else t*B,octave(n,-1),d*B*.7,.5,.62,.25,.35,.08)
    for i,(t,n,d) in enumerate(lit(VALET_B)[0]):
        s.note("alto",(32+t)*B,n,d*B*.95,.55+.15*np.sin(np.pi*(t%8)/8),.8,.12,.5,.12); s.note("luth",(32+t)*B,octave(n,-1),d*B,.4,.55,-.15,.3,.3)
        if d>=1.5: s.note("luth",(33+t)*B,n,.4*B,.3,.5,-.15,.35,.3)
    for t,c in demis():
        n=accord(c,3); s.note("celli_pizz",t*B,basse(c),.7,.6,.95,0,.25,.3); s.note("celli_pizz",(t+1)*B,quinte(c,2 if c in("C","Dm","Bb") else 1),.6,.42,.8,0,.25,.3)
        for k in(.5,1.5): # le clavecin tombe toujours a cote du temps, l'accord un peu egrene
            for i,q in enumerate(n): s.clavecin((t+k)*B+.011*i,q,.17,.45,.3,.2,.3)
        s.coup((t+1.5)*B,"bois",.3 if t%4 else .5,.5,-.35,.4)
        if t>=32: s.coup(t*B,"tambour_main",.45,.4,0,.35); s.coup((t+1)*B,"tambourin",.3,.3,.35,.4)
    return maitre(s.rendu(1.5,.75),-20)

def tete(s,m,flute=True,cordes=1.,clav=1.): # le motif deux fois plus vite : les archets et le clavecin, puis la flute qui repond
    b=B/2
    for t,n,d in lit(VALET_A)[0]:
        if not m%8*4<=t<m%8*4+4: continue
        u=(t%4)/2; a=.8 if t%1==0 else .6
        s.note("violon_sec" if d<1 else "violon",(m*4+u)*B,n,d*b*.8,a,.85*cordes,-.18,.3,.08); s.note("altos_sec" if d<1 else "altos",(m*4+u)*B,octave(n,-1),d*b*.8,a,.5*cordes,-.05,.3,.08); s.clavecin((m*4+u)*B,n,d*b*.9,a,.62*clav,.12,.25)
        if flute: s.note("soprano_court" if d<=.5 else "soprano",(m*4+2+u)*B,octave(n,1),d*b*.85,a,.55,.25,.4,.07); s.note("altos_sec",(m*4+2+u)*B,n,d*b*.7,a*.8,.42*cordes,-.12,.3,.08)
def tambours(s,m,t,g=1.):
    fin=m%8==7
    for p in(0,6,8)+((14,) if m%2 else ()): s.coup(t+p*Q,"tambour",.95 if p in(0,8) else .6,.62*g,0,.25)
    for p,f in((4,.9),(7,.25),(10,.35),(12,.9),(15,.3))+(((11,.6),(13,.7),(14,.8)) if fin else ()): s.coup(t+p*Q,"petit" if p in(7,10,15) else "caisse",f*.85,.6*g,-.12,.28)
    for p in range(0,16,2): s.coup(t+p*Q,"secoue" if p%4==0 else "tambourin",.35 if p%4 else .25,.15*g,.3,.25,1.,.16)

def valet_combat():
    tempo(63) # un peu moins vite que le mode enerve
    s=Salle(L,graine=3,humain=.005)
    for m in range(8): tete(s,m)
    for t,n,d in lit(VALET_B)[0]:
        for jeu,o,g,c in(("violon",1,.42,-.2),("altos",0,.55,.1),("trompette",0,.4,.2)): s.note(jeu,(32+t)*B,octave(n,o),d*B*.95,.7 if jeu!="trompette" else .5,g,c,.4,.12)
    for t,c in demis():
        n=accord(c,3); arp=[n[0],n[1],n[2],octave(n[0],1),n[2],n[1],n[0],n[1]]*2
        for i,q in enumerate(arp): s.clavecin(t*B+i*Q,octave(q,1) if t>=32 else q,Q*.85,.7 if i%4==0 else .5,.16 if t<32 else .25,.3,.22)
        for i in range(8): # les violoncelles galopent
            g=quinte(c,2 if c in("C","Dm","Bb") else 1) if i in(3,6) else basse(c); s.note("celli_sec",t*B+i*2*Q,g,Q*1.6,.85 if i%4==0 else .55,.44,0,.22,.08)
            if i%2==0: s.note("contrebasse",t*B+i*2*Q,octave(basse(c),-1),.4,.6,.6,0,.12,.15)
    for m in range(32): tambours(s,m,m*16*Q)
    tempo(70); return maitre(s.rendu(1.3,.75),-17.5,1.15)

def tremblement(note,d,battements,ouvert=1100,jeu="celli"): # des violoncelles dont on ouvre et ferme le son en rythme
    y=joue(jeu,note,d,.9,.05)[0] if isinstance(jeu,str) else jeu(note,d); n=y.shape[1]; t=np.arange(n)/SR; l=.5-.5*np.cos(2*np.pi*battements*np.minimum(t/d,1)); o=[]
    for c in y: b,_=_svf(np.tanh(5*c),170+ouvert*l**1.4,np.full(n,1.3)); o.append(b*(.55+.45*l))
    return .5*np.array(o)*pente(n,.012,.04)

def valet_enerve(): # le meme orchestre, sur un rythme electro : moitie moins vite aux tambours, une basse qui tremble, le clavecin qui begaie
    s=Salle(L,graine=4,humain=.003); bas=Salle(L,graine=5,humain=0)
    for m in range(16):
        c1,c2=VALET_ACC[m%8].split(); t0=m*4*B; tete(s,m,m%2==1,1.,.95)
        motif=((1,3),(2,4),(1,2),(3,4))[m%4]; o=lambda c:basse(c,2)
        bas.st(t0+1*B,tremblement(o(c1),1*B,motif[0]),.24,0,.12); bas.st(t0+2.5*B,tremblement(o(c2),1.5*B,motif[1]),.26,0,.12)
        bas.st(t0,np.repeat(sub(octave(o(c1),-1),1.8*B)[None],2,0),.1,0,0); bas.st(t0+2*B,np.repeat(sub(octave(o(c2),-1),1.8*B)[None],2,0),.1,0,0)
        if m%4 in(1,3): # le clavecin reste coince sur une note, comme un disque raye
            n=("A4","D5")[m%4==3]
            for i in range(4): s.clavecin(t0+3*B+i*Q,n,Q*.8,.6,.5,.12,.2)
            for i in range(8): s.clavecin(t0+3.5*B+i*Q/2,n if i<6 else octave(n,1),Q*.42,.45+.05*i,.45,.12-.05*i,.2)
        for k in(.5,1.5,2.5):
            for i,q in enumerate(accord(c1 if k<2 else c2,3)): s.clavecin(t0+k*B+.006*i,q,.12,.5,.24,.3,.25)
    for m in range(32):
        t=m*16*Q; fin=m%8==7
        for p in((0,10) if m%2==0 else (0,6)): s.coup(t+p*Q,"grosse",.95,.7,0,.08,1.15,.32); s.coup(t+p*Q,"cajon",.9,.3,0,.08)
        s.coup(t+8*Q,"caisse",.95,.9,0,.25); s.coup(t+8*Q,"fouet",.9,.45,.05,.3); s.coup(t+8*Q,"tambour",.6,.25,0,.2)
        for p in range(0,16,2): s.coup(t+p*Q,"tambourin" if p%4 else "secoue",.3,.15,.25*(-1)**(p//2),.15,1.,.1)
        if fin:
            for i in range(4): s.coup(t+(12+i)*Q,"caisse_tendue",.3+.15*i,.35,-.1,.2)
    kicks=[(m*16+p)*Q for m in range(32) for p in((0,10) if m%2==0 else (0,6))]; bas.creuse(kicks,.55,.12)
    return maitre(s.rendu(1.2,.7)+bas.rendu(.8,.7),-17,1.15)

def bascule(): # une mesure pour basculer : le clavecin s'emballe sur une seule note, le tambour roule
    d=16*Q; s=Salle(d,False,6,.002); t=0.
    for pas,n in((2,2),(1,4),(.5,8),(.25,16)):
        for i in range(n): s.clavecin(t,"A4" if i%2==0 or pas>.5 else "G#4",pas*Q*.8,.45+.4*t/d,.6,.1,.2); t+=pas*Q
    for i in range(28): s.coup(d*.42+i*Q/3,"caisse_tendue",.1+.65*i/28,.4,0,.25,1.,.12)
    s.coup(d-.16,"grelots",.5,.3,.2,.3); return maitre(s.rendu(1.),-18)

def ecrit(chemin,x): # 16 bits, stereo
    x=np.atleast_2d(x); d=(np.clip(x,-1,1).T*32767).astype("<i2")
    with wave.open(str(chemin),"wb") as f: f.setnchannels(x.shape[0]); f.setsampwidth(2); f.setframerate(SR); f.writeframes(d.tobytes())
MUSIQUES=dict(cour=cour,valet_calme=valet_calme,valet_combat=valet_combat,valet_enerve=valet_enerve,bascule=bascule)
if __name__=="__main__":
    import adversaires; MUSIQUES.update(adversaires.MUSIQUES)
    out=Path(sys.argv[1]); choix=sys.argv[2:] or MUSIQUES
    for n in choix: x=MUSIQUES[n](); ecrit(out/f"{n}.wav",x); print(f"{n:14} {x.shape[1]/SR:6.2f} s  crete {np.abs(x).max():.2f}  niveau {niveau(x):.1f}")
