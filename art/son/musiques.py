# Les musiques du jeu, jouees par de vrais instruments (orchestre.py). Une partition s'ecrit en notes et en temps. Chaque lieu a la
# sienne, en boucle, et chaque adversaire aussi. La signature des tricheurs : une note qui glisse d'un demi-ton et revient (la, sol
# diese, la). Les essais abandonnes, un morceau par humeur, sont dans l'historique de Git (f649c69).
#   BANQUE=dossier python3 musiques.py sortie [nom...]
import sys, wave
from pathlib import Path
from orchestre import *
from orchestre import _tour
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
    global B,L; B=60/lent; L=16*4*B
tempo(70)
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

# Dans le jeu, un adversaire n'a qu'une musique : la premiere moitie de son theme, en boucle. Elle est jouee a trois allures, et une
# bataille passe de l'une a l'autre. Ce sont les memes notes, rejouees plus vite : accelerer un son le rend plus aigu.
# Jamais plus ferme : pince plus fort, le luth claque et le son sature.
ALLURES=(("calme",1.,0.),("presse",1.03,.5),("combat",1.06,1.)) # nom, vitesse, decibels
def allures(nom,f,cible): # f : la partition, selon la vitesse
    def g(vitesse,plus):
        def h():
            Salle.extrait=(0,.5); _tour.clear() # toujours les memes enregistrements
            try: x=f(vitesse)
            finally: Salle.extrait=(0,1)
            return x*10**((cible+plus-niveau(x))/20)
        return h
    return {f"{nom}_boucle_{a}":g(*r) for a,*r in ALLURES}
def valet_boucle(vitesse):
    tempo(70*vitesse)
    try: return valet_calme()
    finally: tempo(70)

def ecrit(chemin,x): # 16 bits, stereo
    x=np.atleast_2d(x); d=(np.clip(x,-1,1).T*32767).astype("<i2")
    with wave.open(str(chemin),"wb") as f: f.setnchannels(x.shape[0]); f.setsampwidth(2); f.setframerate(SR); f.writeframes(d.tobytes())
MUSIQUES=dict(cour=cour,**allures("valet",valet_boucle,-21.3))
if __name__=="__main__":
    import adversaires; MUSIQUES.update(adversaires.MUSIQUES)
    out=Path(sys.argv[1]); choix=sys.argv[2:] or MUSIQUES
    for n in choix: _tour.clear(); x=MUSIQUES[n](); ecrit(out/f"{n}.wav",x); print(f"{n:14} {x.shape[1]/SR:6.2f} s  crete {np.abs(x).max():.2f}  niveau {niveau(x):.1f}")
