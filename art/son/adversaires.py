# Les themes de la Dame, du Roi et du Joker (celui du Valet est dans musiques.py). Le Roi et le Joker attendent leurs
# personnages : leur boucle reste a choisir.
from orchestre import *
from orchestre import _etire
from musiques import ACC, lit, octave, accord, basse, quinte, allures
ACC.update(Em="E G B",B="B D# F#",Cm="C Eb G",Eb="Eb G Bb")
def chante(s,jeu,notes,t0,q,o=0,force=.65,gain=.7,cote=0,salle=.4,lie=.95,court=None,seuil=.5,mesure=4,T=None): # une melodie : appuyee sur les temps forts, plus douce ailleurs
    T=T or (lambda x:x*q)
    for t,n,d in notes:
        a=force*(1.12 if t%mesure==0 else 1 if t%1==0 else .86); sec=court and d<=seuil
        s.note(court if sec else jeu,t0+T(t),octave(n,o),d*q*(.8 if sec else lie),a,gain,cote,salle,.08 if sec else .14)

# ---------------------------------------------------------------- la Dame : un menuet qui minaude
DAME="""D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | E5 1, D#5 .5, E5 .5, A5 1 | F#5 2, r 1 | D5 1, C#5 .5, D5 .5, B5 1 | A5 .5, G5 .5, F#5 .5, E5 .5, G5 1 | C5 .5, E5 .5, D5 1, F#4 1 | G4 2, r 1 |
D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | C6 1, B5 .5, A5 .5, G5 1 | F#5 2, D#5 1 | E5 1, G5 1, B5 1 | A5 .5, G5 .5, E5 1, C#5 1 | D5 1, F#5 .5, E5 .5, D5 .5, C5 .5 | B4 2, r 1 |
G5 1, F#5 .5, G5 .5, E5 1 | F#5 1, E5 .5, F#5 .5, D#5 1 | E5 1, D#5 .5, E5 .5, B4 1 | C5 2, E5 1 | A5 1, G#5 .5, A5 .5, E5 1 | G5 1, F#5 .5, G5 .5, E5 1 | F#5 .5, G5 .5, A5 .5, F#5 .5, D#5 1 | E5 2, D5 1 |
D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | E5 1, D#5 .5, E5 .5, A5 1 | F#5 1, A5 1, C6 1 | B5 1, G5 .5, A5 .5, B5 1 | C6 .5, B5 .5, A5 .5, G5 .5, E5 1 | D5 .5, E5 .5, F#5 1, A5 1 | G5 2, r 1"""
DAME_ACC="G G Am D G C D G G Em Am B Em A D G Em B Em Am Am Em B Em G G Am D G C D G".split()
def dame_calme(vitesse=1.):
    q=60/112/vitesse; T=lambda x:q*(x+.1*(np.sin(2*np.pi*(x-2)/12)-np.sin(-np.pi/3))); s=Salle(96*q,graine=11,humain=.009); M=lit(DAME)[0]
    A=[x for x in M if x[0]<24]; A2=[x for x in M if 24<=x[0]<48]; Bb=[x for x in M if 48<=x[0]<72]; C=[x for x in M if x[0]>=72]
    chante(s,"hautbois",A,0,q,0,.55,.8,.05,.45,.93,"hautbois_court",.5,3,T); chante(s,"hautbois",A2,0,q,0,.6,.75,.05,.45,.93,"hautbois_court",.5,3,T)
    chante(s,"violon",Bb,0,q,0,.55,.56,-.1,.5,.97,None,0,3,T); chante(s,"hautbois",C,0,q,0,.65,.7,.08,.45,.93,"hautbois_court",.5,3,T); chante(s,"violons",C,0,q,0,.45,.42,-.2,.5,.95,"violons_pizz",.5,3,T)
    for m,c in enumerate(DAME_ACC):
        n=accord(c,3); s.note("celli_pizz",T(m*3),basse(c,2),.8,.6,.75,0,.3,.3)
        for k in(1,2): # les archets pinces repondent, du bout des doigts
            for i,x in enumerate(n[1:]+[octave(n[0],1)]): s.note("violons_pizz",T(m*3+k)+.006*i,x,.4,.4 if k==1 else .3,.34,-.2+.15*i,.35,.2)
        if 16<=m<24: s.note("altos",T(m*3),n[1],3*q*.95,.35,.42,.2,.5,.3); s.note("celli",T(m*3),basse(c,2),3*q*.95,.35,.45,.05,.5,.3)
        for i,x in enumerate((n[0],n[1],n[2],octave(n[0],1),n[2],n[1])): s.clavecin(T(m*3+i*.5),octave(x,1) if m>=24 else x,q*.45,.35,.16,.35,.35)
        if m in(3,27): s.note("carillon",T(m*3+2),"A5",.6,.4,.3,.3,.6,.5); s.note("carillon",T(m*3+2.5),"D6",.6,.4,.3,.3,.6,.5)
    return maitre(s.rendu(1.7,.75),-20)

# ---------------------------------------------------------------- le Roi : une ouverture a la francaise, pointee et pompeuse
ROI="""G4 1.5, A4 .5, Bb4 1.5, C5 .5 | D5 2.5, Eb5 .5, D5 1 | C5 1.5, D5 .5, Eb5 1.5, C5 .5 | D5 3, r 1 | G5 1.5, F5 .5, Eb5 1.5, D5 .5 | C5 1.5, D5 .5, Eb5 1, F5 1 | D5 1.5, C5 .5, Bb4 1, Eb5 1 | D5 1.5, C#5 .5, D5 2 |
F5 1.5, D5 .5, Bb4 1, F5 1 | G5 1.5, F5 .5, Eb5 1, C5 1 | D5 1.5, Eb5 .5, F5 1, Bb5 1 | A5 3, r 1 | Bb5 1.5, A5 .5, G5 1.5, F5 .5 | Eb5 1.5, D5 .5, C5 1.5, Bb4 .5 | A4 1, D5 1, F#5 1, A5 1 | G5 3, r 1"""
ROI_ACC="Gm Gm Gm D Cm Cm D D Gm Eb Cm F Bb Eb D D Bb Bb Eb F Bb Gm F F Gm Gm Eb Cm D D Gm Gm".split() # deux par mesure
def roi_calme(): # le lever du Roi : un clavecin seul et le pas lourd d'un basson, puis sa chapelle chante sa gloire. Ni trompette ni tambour
    q=60/69; T=lambda x:q*(x+.09*np.sin(2*np.pi*(x-2)/16)+.09*np.sin(np.pi/4)); s=Salle(64*q,graine=21,humain=.011); M=lit(ROI)[0]; A=[x for x in M if x[0]<32]; Bb=[x for x in M if x[0]>=32]
    for i,(t,n,d) in enumerate(A):
        if d>=1.5: # un tremblement sur chaque note tenue, comme au clavecin de la cour
            haut={"G":"A","A":"Bb","B":"C","C":"D","D":"Eb","E":"F","F":"G"}[n[0]]; h=haut+str(int(n[-1])+(1 if n[0]=="B" else 0))
            for k in range(4): s.clavecin(T(t)+k*.075,h if k%2==0 else n,.07,.5,.55,-.05,.35)
            s.clavecin(T(t)+.3,n,d*q-.32,.6,.85,-.05,.35)
        else: s.clavecin(T(t),n,d*q*.95,.6,.85,-.05,.35)
    chante(s,"S_oo",Bb,0,q,0,.45,1.15,.05,.6,.99,None,0,4,T); chante(s,"violon",Bb,0,q,0,.45,.24,-.2,.5,.97,None,0,4,T)
    for i,c in enumerate(ROI_ACC):
        t=i*2; n=accord(c,3); chapelle=i>=16
        s.note("basson",T(t),basse(c,2),q*.45,.6,.8,.15,.35,.1); s.note("basson",T(t+1),quinte(c,2),q*.4,.45,.62,.15,.35,.1); s.note("celli_pizz",T(t),basse(c,2),.8,.5,.55,0,.3,.3)
        if not chapelle:
            for k,x in((.5,n[1]),(1,n[2]),(1.5,n[1])): s.clavecin(T(t+k),x,q*.45,.35,.34,.1,.3)
        else:
            s.note("orgue",T(t),basse(c,2),2*q*.97,.5,.36,0,.5,.25); s.note("T_oo",T(t),n[2],2*q*.97,.35,.45,.2,.6,.2); s.note("T_oo",T(t),n[1],2*q*.97,.35,.4,-.2,.6,.2)
            for x in n: s.note("orgue",T(t),x,2*q*.95,.5,.15,.1,.5,.25)
    for i,n in enumerate(("D6","C6","Bb5","A5","G5")): s.note("soprano_court",T(62+i*.25),n,.12,.5,.45,.3,.5,.05) # une flute impertinente, pendant qu'il salue
    return maitre(s.rendu(2.5,.85),-20.5)

# ---------------------------------------------------------------- le Joker : le masque tombe. Des peaux, des voix d'hommes, et son grelot
@lru_cache(None)
def _didge(m): # le didgeridoo : un souffle grave, proche d'un chant de gorge ; sa hauteur est mesuree
    x=lis([str(f) for f in sorted((BANQUE/"notes").glob(f"VCSL/*{m}*"))][0]); y=x.mean(0); k=y[int(.3*SR):int(1.8*SR)] if len(y)>2*SR else y; S=np.abs(np.fft.rfft(k*np.hanning(len(k)),2**18)); fr=np.fft.rfftfreq(2**18,1/SR); S[(fr<45)|(fr>110)]=0; return x,float(fr[np.argmax(S)])
def souffle(note,d,m="Didgeridoo1_Sus2"):
    x,f=_didge(m); r=hz(note)/f; k=int(min(x.shape[1]/r,(d+.3)*SR)); y=_etire(x,r,k,0.); y=y/np.abs(y).max()*.3; return y*pente(k,.05,.3)
def peaux(s,t,force,g=1.): # trois grosses peaux frappees presque ensemble, par des hommes et non par une machine
    s.coup(t,"peau",force,.75*g,0,.3,.9); s.coup(t+.011,"tambour",force,.55*g,-.25,.35,.78); s.coup(t+.019,"tambour",force*.9,.5*g,.25,.35,.86)
# Son air : large, grave, fait pour des voix d'hommes. Il finit sur la grimace des tricheurs (la, sol diese, la)
JOKER="""D4 3, C4 1 | D4 2, F4 2 | A4 3, G4 1 | E4 2, C4 2 | D4 3, E4 1 | F4 2, G4 1, F4 1 | G4 2, Bb4 2 | A4 2, G#4 1, A4 1"""
JOKER_ACC="Dm Bb F C Dm Bb Gm A".split() # un par mesure
def grave(c): return basse(c,2) if DEMI[c[0]]<=5 else octave(basse(c,2),-1) if c[0]!="A" and c[0]!="G" else basse(c,1)
def joker_calme(): # presque rien : un coeur qui bat, un grelot, un vieil archet au loin ; puis des hommes qui murmurent
    q=60/72; s=Salle(64*q,graine=31,humain=.012); M=lit(JOKER)[0]
    for m in range(16):
        t=m*4*q; c=JOKER_ACC[m%8]
        if m%2==0: s.note("celli",t,"D2",8*q*.98,.4,.34,0,.45,.5); s.st(t,souffle("D2",7.4*q),.6,0,.4)
        peaux(s,t,.4,.95); s.coup(t+.75*q,"peau",.3,.55,0,.4,.9)
        if m>=8: peaux(s,t+2*q,.35,.65); s.coup(t+2.75*q,"peau",.25,.35,0,.4,.9); s.note("B_oo",t,basse(c,3) if DEMI[c[0]]<9 else basse(c,2),4*q*.98,.3,.42,-.15,.65,.25)
        s.coup(t+3*q,"grelots",.4 if m%4!=3 else .8,.5,.3 if m%2 else -.3,.55)
    chante(s,"archet",M,0,q,0,.5,.62,-.08,.6,.97); chante(s,"B_oo",M,32*q,q,-1,.45,.95,.08,.65,1.); chante(s,"T_oo",M,32*q,q,-1,.35,.5,-.1,.65,1.); chante(s,"archet",[x for x in M if x[0]>=16],32*q,q,0,.45,.35,.2,.6,.97)
    for m in(3,7,11,15):
        for i,n in enumerate(("A5","G#5","A5","D6")): s.note("carillon",(m*4+1.5+i*.5)*q,n,.8,.35,.4,.35,.65,.6)
    return maitre(s.rendu(3.,.9),-20.5)

MUSIQUES=dict(roi_calme=roi_calme,joker_calme=joker_calme,**allures("dame",dame_calme,-20.2))
