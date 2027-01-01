# Les themes de la Dame, du Roi et du Joker (celui du Valet est dans musiques.py). Chacun a trois versions : calme, combat, enervee.
from orchestre import *
from orchestre import _etire
from musiques import ACC, lit, octave, accord, basse, quinte, tremblement
ACC.update(Em="E G B",B="B D# F#",Cm="C Eb G",Eb="Eb G Bb")
def chante(s,jeu,notes,t0,q,o=0,force=.65,gain=.7,cote=0,salle=.4,lie=.95,court=None,seuil=.5,mesure=4,T=None): # une melodie : appuyee sur les temps forts, plus douce ailleurs
    T=T or (lambda x:x*q)
    for t,n,d in notes:
        a=force*(1.12 if t%mesure==0 else 1 if t%1==0 else .86); sec=court and d<=seuil
        s.note(court if sec else jeu,t0+T(t),octave(n,o),d*q*(.8 if sec else lie),a,gain,cote,salle,.08 if sec else .14)
def basses(s,t,c,q,longs,force=.6,g=1.): # une grosse caisse et une basse tres grave, sous les violoncelles qui tremblent
    r=octave(basse(c,2),-1) if DEMI[c[0]]>4 else basse(c,2)
    s.st(t,np.repeat(sub(octave(r,-1) if hz(r)>80 else r,longs)[None],2,0),.1*g,0,0)

# ---------------------------------------------------------------- la Dame : un menuet qui minaude, et qui devient une valse furieuse
DAME="""D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | E5 1, D#5 .5, E5 .5, A5 1 | F#5 2, r 1 | D5 1, C#5 .5, D5 .5, B5 1 | A5 .5, G5 .5, F#5 .5, E5 .5, G5 1 | C5 .5, E5 .5, D5 1, F#4 1 | G4 2, r 1 |
D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | C6 1, B5 .5, A5 .5, G5 1 | F#5 2, D#5 1 | E5 1, G5 1, B5 1 | A5 .5, G5 .5, E5 1, C#5 1 | D5 1, F#5 .5, E5 .5, D5 .5, C5 .5 | B4 2, r 1 |
G5 1, F#5 .5, G5 .5, E5 1 | F#5 1, E5 .5, F#5 .5, D#5 1 | E5 1, D#5 .5, E5 .5, B4 1 | C5 2, E5 1 | A5 1, G#5 .5, A5 .5, E5 1 | G5 1, F#5 .5, G5 .5, E5 1 | F#5 .5, G5 .5, A5 .5, F#5 .5, D#5 1 | E5 2, D5 1 |
D5 1, C#5 .5, D5 .5, G5 1 | B5 1.5, A5 .5, G5 1 | E5 1, D#5 .5, E5 .5, A5 1 | F#5 1, A5 1, C6 1 | B5 1, G5 .5, A5 .5, B5 1 | C6 .5, B5 .5, A5 .5, G5 .5, E5 1 | D5 .5, E5 .5, F#5 1, A5 1 | G5 2, r 1"""
DAME_ACC="G G Am D G C D G G Em Am B Em A D G Em B Em Am Am Em B Em G G Am D G C D G".split()
def rire(s,t,g=.5): # son petit rire de gorge, a la flute
    for i,n in enumerate(("D6","B5","D6","B5","G5")): s.note("soprano_court",t+i*.105,n,.07,.75-.07*i,g,.25,.5,.05)
def dame_calme():
    q=60/112; T=lambda x:q*(x+.1*(np.sin(2*np.pi*(x-2)/12)-np.sin(-np.pi/3))); s=Salle(96*q,graine=11,humain=.009); M=lit(DAME)[0]
    A=[x for x in M if x[0]<24]; A2=[x for x in M if 24<=x[0]<48]; Bb=[x for x in M if 48<=x[0]<72]; C=[x for x in M if x[0]>=72]
    chante(s,"hautbois",A,0,q,0,.55,.8,.05,.45,.93,"hautbois_court",.5,3,T); chante(s,"hautbois",A2,0,q,0,.6,.75,.05,.45,.93,"hautbois_court",.5,3,T); chante(s,"soprano",A2,0,q,0,.45,.4,.3,.55,.9,"soprano_court",.5,3,T)
    chante(s,"violon",Bb,0,q,0,.55,.56,-.1,.5,.97,None,0,3,T); chante(s,"hautbois",C,0,q,0,.65,.7,.08,.45,.93,"hautbois_court",.5,3,T); chante(s,"violons",C,0,q,0,.45,.42,-.2,.5,.95,"violons_pizz",.5,3,T)
    for m,c in enumerate(DAME_ACC):
        n=accord(c,3); s.note("celli_pizz",T(m*3),basse(c,2),.8,.6,.75,0,.3,.3)
        for k in(1,2): # les archets pinces repondent, du bout des doigts
            for i,x in enumerate(n[1:]+[octave(n[0],1)]): s.note("violons_pizz",T(m*3+k)+.006*i,x,.4,.4 if k==1 else .3,.34,-.2+.15*i,.35,.2)
        if 16<=m<24: s.note("altos",T(m*3),n[1],3*q*.95,.35,.42,.2,.5,.3); s.note("celli",T(m*3),basse(c,2),3*q*.95,.35,.45,.05,.5,.3)
        for i,x in enumerate((n[0],n[1],n[2],octave(n[0],1),n[2],n[1])): s.clavecin(T(m*3+i*.5),octave(x,1) if m>=24 else x,q*.45,.35,.16,.35,.35)
        if m in(3,27): s.note("carillon",T(m*3+2),"A5",.6,.4,.3,.3,.6,.5); s.note("carillon",T(m*3+2.5),"D6",.6,.4,.3,.3,.6,.5)
    rire(s,T(7*3+1.6),.42); rire(s,T(31*3+1.6),.5); return maitre(s.rendu(1.7,.75),-20)
def dame_combat():
    q=60/186; s=Salle(192*q,graine=12,humain=.005); M=lit(DAME)[0]
    for p in(0,1):
        t0=p*96*q; chante(s,"violons",M,t0,q,0,.8,.8,-.15,.3,.92,"violons_sec",1,3); chante(s,"altos",M,t0,q,-1,.75,.5,.05,.3,.9,"altos_sec",1,3); chante(s,"hautbois",M,t0,q,0,.7,.4,.2,.35,.9,"hautbois_court",1,3)
        if p: chante(s,"soprano",M,t0,q,1 if False else 0,.75,.35,.35,.4,.9,"soprano_court",1,3); chante(s,"trompette",[x for x in M if 48<=x[0]<72 or x[0]>=84],t0,q,0,.55,.45,.15,.4,.9,"trompette_sec",.5,3)
        for m,c in enumerate(DAME_ACC):
            t=t0+m*3*q; n=accord(c,3); s.note("celli_sec",t,basse(c,2),q*.7,.9,.75,0,.22,.1); s.note("contrebasse",t,octave(basse(c,2),-1) if hz(basse(c,2))>82 else basse(c,2),.5,.6,.8,0,.15,.15)
            for k in(1,2):
                for i,x in enumerate(n): s.note("altos_sec",t+k*q,x,q*.5,.55 if k==1 else .7,.3,.1*i-.1,.25,.06)
            s.note("celli_sec",t+2.5*q,quinte(c,2),q*.4,.6,.45,0,.22,.06)
            for i,x in enumerate((n[0],n[2],octave(n[0],1),octave(n[1],1),octave(n[0],1),n[2])): s.clavecin(t+i*q/2,octave(x,1) if p else x,q*.42,.6,.22,.3,.22)
            s.coup(t,"tambour",.9 if m%2==0 else .6,.6,0,.25); s.coup(t+2*q,"petit",.5,.35,-.15,.25); s.coup(t+q,"caisse",.4,.3,-.1,.25); s.coup(t+2*q,"caisse",.65 if m%4!=3 else .9,.42,-.1,.25)
            for i in range(6): s.coup(t+i*q/2,"tambourin" if i%2 else "secoue",.35,.2,.3,.25,1.,.14)
            if m%4==0: s.timbale(t,basse(c,2),.9,.6,.1,.3)
            if m%8==7:
                for i in range(6): s.coup(t+(1.5+i/4)*q,"caisse_tendue",.3+.09*i,.35,-.1,.25); s.timbale(t+2*q,"D2",.7,.4,.1,.3)
            if p and m%16==15: s.coup(t+3*q-2.,"vague",.6,.25,0,.3)
        rire(s,t0+(7*3+1.2)*q,.6); rire(s,t0+(15*3+1.2)*q,.6)
    return maitre(s.rendu(1.4,.7),-17.5,1.15)
def dame_enerve(): # deux mesures de valse font une mesure electro : la basse tremble par trois
    q=60/210; s=Salle(192*q,graine=13,humain=.003); bas=Salle(192*q,graine=14,humain=0); M=lit(DAME)[0]; kicks=[]
    for p in(0,1):
        t0=p*96*q; chante(s,"violon",M,t0,q,0,.8,.72,-.15,.28,.9,"violon_sec",1,3); chante(s,"altos",M,t0,q,-1,.7,.42,.05,.28,.9,"altos_sec",1,3)
        for t,n,d in M: s.clavecin(t0+t*q,n,d*q*.85,.75 if t%3==0 else .6,.55,.12,.22)
        if p: chante(s,"hautbois",M,t0,q,0,.7,.4,.25,.35,.9,"hautbois_court",1,3)
        for k in range(16): # deux mesures a la fois
            t=t0+k*6*q; c1,c2=DAME_ACC[2*k:2*k+2]; b1,b2=(basse(c,2) for c in(c1,c2)); v=((2,3),(1,6),(2,3),(3,6))[k%4]
            bas.st(t+q,tremblement(b1,2*q,v[0]),.27,0,.12); bas.st(t+3*q,tremblement(b2,3*q,v[1],1300),.27,0,.12); basses(bas,t,c1,q,2.9*q); basses(bas,t+3*q,c2,q,2.9*q)
            for x in((0,5) if k%2==0 else (0,2)): s.coup(t+x*q,"grosse",.95,.7,0,.08,1.15,.32); s.coup(t+x*q,"cajon",.9,.3,0,.08); kicks.append(t+x*q)
            s.coup(t+3*q,"caisse",.95,.9,0,.25); s.coup(t+3*q,"fouet",.9,.45,.05,.3)
            for i in range(6): s.coup(t+i*q,"tambourin" if i%3 else "secoue",.35,.18,.25*(-1)**i,.15,1.,.1)
            for i,x in enumerate(accord(c1,3)): s.clavecin(t+2*q+.006*i,x,.12,.5,.22,.3,.25)
            if k%4==3: # le clavecin s'etrangle, par trois puis par six
                for i in range(12): s.clavecin(t+(3+i/4)*q,"D5" if i<9 else "D6",q*.2,.4+.03*i,.42,.12-.02*i,.2)
        rire(s,t0+(7*3+1)*q,.6); rire(s,t0+(23*3+1)*q,.6); rire(s,t0+(31*3+1)*q,.6)
    bas.creuse(kicks,.55,.12); return maitre(s.rendu(1.2,.7)+bas.rendu(.8,.7),-17,1.15)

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
# Au combat, son air pompeux se met a galoper par trois. Ici on compte en croches, douze par mesure ; un accord par temps
GALOP="""G4 2, A4 1, Bb4 2, C5 1, D5 3, D5 1, Eb5 1, D5 1 | C5 2, D5 1, Eb5 2, C5 1, D5 3, r 3 | G5 2, F5 1, Eb5 2, D5 1, C5 2, D5 1, Eb5 1, D5 1, C5 1 | D5 2, C#5 1, D5 3, A4 1, Bb4 1, C5 1, D5 1, E5 1, F#5 1 |
G5 2, A5 1, Bb5 2, A5 1, G5 3, G5 1, F5 1, Eb5 1 | F5 2, G5 1, A5 2, F5 1, Bb5 3, r 3 | Eb5 1, D5 1, C5 1, F5 1, Eb5 1, D5 1, G5 1, F5 1, Eb5 1, A5 1, G5 1, F#5 1 | G5 2, D5 1, Bb4 2, D5 1, G4 3, r 3"""
GALOP_ACC="Gm Gm Gm Gm Cm Cm D D Eb Eb Cm Cm D D D D Gm Gm Cm Cm F F Bb Bb Cm Bb Eb D Gm D Gm Gm".split()
def roi_combat(): # une poursuite : les altos partent seuls, les violons repondent, puis les trompettes ; un trou ; et la charge
    e=60/140/3; mes=12*e; s=Salle(32*mes,graine=22,humain=.005); G=lit(GALOP)[0]; S1=[x for x in G if x[0]<48]; S2=[x for x in G if x[0]>=48]
    def air(jeu,sec,notes,m,o,f,g,c): chante(s,jeu,notes,m*mes,e,o,f,g,c,.3,.85,sec,2,6)
    def accomp(m0,m1,plein):
        for m in range(m0,m1):
            for b in range(4):
                c=GALOP_ACC[(m%8)*4+b]; t=m*mes+b*3*e; n=accord(c,3); s.note("celli_sec",t,basse(c,2),e*1.5,.9,.7,0,.22,.08); s.note("celli_sec",t+2*e,basse(c,2),e*.8,.6,.55,0,.22,.06) # le galop : long, court
                if plein:
                    s.note("contrebasse",t,octave(basse(c,2),-1) if hz(basse(c,2))>82 else basse(c,2),.4,.6,.7,0,.15,.12)
                    for k in(1,2):
                        for x in n[1:]: s.note("altos_sec",t+k*e,x,e*.7,.5,.24,.1,.25,.05)
                    for k,x in enumerate((n[0],n[1],n[2])): s.clavecin(t+k*e,octave(x,1),e*.8,.55,.22,.3,.22)
    def tambours(m0,m1,f=1.):
        for m in range(m0,m1):
            t=m*mes
            for b in range(4):
                s.coup(t+b*3*e,"tambour",(.9 if b%2==0 else .6)*f,.55*f,0,.25); s.coup(t+(b*3+2)*e,"petit",.5*f,.34*f,-.15,.25); s.coup(t+(b*3)*e,"caisse",(.85 if b%2 else .35)*f,.6*f,-.1,.28); s.coup(t+(b*3+2)*e,"caisse",.35*f,.35*f,-.1,.28)
            r=basse(GALOP_ACC[(m%8)*4],2); s.timbale(t,r,.9*f,.7*f,.05,.3)
            if m%4==3:
                for k in range(6): s.coup(t+(9+k/2)*e,"caisse_tendue",(.35+.1*k)*f,.36,-.1,.25); s.timbale(t+(9+k/2)*e,"D2",.6*f,.35*f,.1,.3)
    air("altos","altos_sec",S1,0,0,.8,.85,.1); accomp(0,4,False)
    for m in range(4): s.coup(m*mes,"tambour",.8,.5,0,.3); s.coup(m*mes+6*e,"tambour",.5,.35,0,.3)
    air("violons","violons_sec",S2,4,0,.8,.85,-.2); air("altos","altos_sec",S2,4,-1,.75,.55,.1); accomp(4,8,True); tambours(4,8,.75)
    air("violons","violons_sec",G,8,0,.85,.8,-.2); air("altos","altos_sec",G,8,-1,.8,.55,.1); accomp(8,16,True); tambours(8,16)
    for m in range(8,16): # les trompettes ne jouent que des appels : elles percent
        for k,n in((0,0),(2,0),(3,2),(5,2),(6,3)):
            c=accord(GALOP_ACC[(m%8)*4],4); x=c[n] if n<3 else octave(c[0],1)
            if m%2==0: s.note("trompette_sec" if k<6 else "trompette",m*mes+k*e,x,(e*.8 if k<6 else 5*e),.85,.62 if k<6 else .5,.15,.35,.08)
    for m in range(16,20): # le trou : les timbales seules, et le Roi qui s'approche
        t=m*mes; s.timbale(t,"G2",.9,.85,0,.45); s.timbale(t+2*e,"G2",.5,.5,0,.45); s.timbale(t+3*e,"D2",.8,.7,0,.45); s.note("basson",t+6*e,("G2","A2","Bb2","C3")[m-16],e*2,.9,.75,.15,.4,.1); s.note("basson",t+9*e,("G2","A2","Bb2","C#3")[m-16],e*2,.9,.75,.15,.4,.1)
        s.note("celli",t,"G2" if m<19 else "D2",mes*.98,.35+.12*(m-16),.4,0,.4,.1); s.note("violons",t,("D5","Eb5","F#5","A5")[m-16],mes*.98,.3+.15*(m-16),.34,-.2,.45,.1)
        if m==19:
            for k in range(12): s.coup(t+k*e,"caisse_tendue",.15+.065*k,.4,-.1,.25)
            s.coup(t+mes-2.05,"vague",.7,.32,0,.3)
    for m in range(4): # il remonte d'un cran a chaque mesure
        for k,(a,b,c) in enumerate(((0,1,2),(1,2,3),(2,3,4),(3,4,5))):
            g=[("G4","A4","Bb4","C5","D5","Eb5"),("A4","Bb4","C5","D5","Eb5","F5"),("Bb4","C5","D5","Eb5","F5","G5"),("C5","D5","Eb5","F#5","G5","A5")][m]
            for h,x in enumerate((g[c],g[b],g[a])): s.note("violons_sec",(20+m)*mes+(3*k+h)*e,x,e*.8,.75+.03*m,.7,-.2,.3,.06); s.note("altos_sec",(20+m)*mes+(3*k+h)*e,octave(x,-1),e*.8,.7,.5,.1,.3,.06)
        for b in range(4):
            for k in(0,2): s.note("celli_sec",(20+m)*mes+(3*b+k)*e,("G2","A2","Bb2","D2")[m],e,.85,.65,0,.22,.07)
    tambours(20,24,.85)
    air("violons","violons_sec",G,24,0,.9,.72,-.25); air("hautbois","hautbois_court",G,24,0,.8,.4,.25); air("trompette","trompette_sec",G,24,0,.85,.58,.12); air("altos","altos_sec",G,24,-1,.8,.5,.05); air("cor","cor_sec",G,24,-1,.7,.35,.2); accomp(24,32,True); tambours(24,32,1.05); s.coup(24*mes,"cymbales",.9,.2,0,.3)
    return maitre(s.rendu(1.6,.72),-17.5,1.15)
def roi_enerve(): # le grand orgue devient fou : une toccata de chapelle sur un rythme electro, coupee net par sa chorale
    q=60/140; d=q/4; s=Salle(128*q,graine=23,humain=.003); bas=Salle(128*q,graine=24,humain=0); kicks=[]; SUITE=("Gm","Eb","Cm","D"); M=lit(ROI)[0]
    def toccata(m,g=.5,o=1):
        n=accord(SUITE[m%4],3); a,b,c,h=n[0],n[1],n[2],octave(n[0],1); f=(h,c,b,c,h,c,octave(b,1),c,h,c,b,a,b,c,h,octave(b,1)) if m%2==0 else (octave(c,1),octave(b,1),h,octave(b,1),h,c,h,c,b,c,b,a,b,c,h,octave(b,1))
        for k,x in enumerate(f): s.note("orgue_plein",m*4*q+k*d,octave(x,o),d*.8,.8,g*(1.15 if k%4==0 else .9),.05,.3,.05)
    def beat(m,wob):
        t=m*4*q; c=SUITE[m%4]; v=((1,3),(2,4),(1,2),(3,4))[m%4]
        for x in((0,2.5) if m%2==0 else (0,1.5)): s.coup(t+x*q,"grosse",.95,.7,0,.08,1.15,.32); s.coup(t+x*q,"cajon",.9,.3,0,.08); kicks.append(t+x*q)
        s.coup(t+2*q,"caisse",.95,1.,0,.25); s.coup(t+2*q,"fouet",.9,.45,.05,.3)
        for i in range(8): s.coup(t+i*q/2,"tambourin" if i%2 else "secoue",.3,.16,.25*(-1)**i,.15,1.,.1)
        basses(bas,t,c,q,3.8*q)
        if wob: bas.st(t+q,tremblement(basse(c,2),q,v[0]),.3,0,.12); bas.st(t+2.5*q,tremblement(basse(c,2),1.5*q,v[1],1300),.31,0,.12)
    def coups_orgue(m,g=.36):
        c=accord(SUITE[m%4],3)
        for x,l in((0,.5),(.75,.3),(1.5,.5),(3,.3),(3.5,.3)):
            for n in c+[octave(c[0],1)]: s.note("orgue_plein",m*4*q+x*q,octave(n,1),l*q,.85,g*.62,.05,.3,.05)
    def appel(m): # la trompette begaie sa fanfare
        for x,n,l in((2,"D5",.25),(2.25,"D5",.25),(2.5,"D5",.25),(2.75,"G5",.5),(3.25,"F#5",.125),(3.375,"F#5",.125),(3.5,"F#5",.125),(3.625,"F#5",.125),(3.75,"G5",.25)): s.note("trompette_sec",m*4*q+x*q,n,l*q*.8,.8,.5,.15,.3,.04)
    def chapelle(m0,mesures): # tout s'arrete, et la chorale chante sa gloire, imperturbable
        for t,n,l in M:
            if t>=mesures*4: break
            s.note("S_ah",(m0*4+t)*q,n,l*q*.97,.8,1.05,0,.65,.12); s.note("T_ah",(m0*4+t)*q,octave(n,-1),l*q*.97,.8,.8,.1,.65,.12)
        for m in range(mesures): c=ROI_ACC[2*m]; s.note("orgue",(m0+m)*4*q,basse(c,2),4*q*.97,.5,.4,0,.5,.2); s.note("B_ah",(m0+m)*4*q,basse(c,3) if DEMI[c[0]]<9 else basse(c,2),4*q*.97,.7,.5,-.1,.6,.2)
    for m in(0,1): toccata(m,.5)
    s.coup(8*q-2.05,"vague",.7,.3,0,.3)
    for m in range(2,10): beat(m,True); (toccata(m,.36) if m%4 in(2,3) else coups_orgue(m)); (appel(m) if m%4==1 else None)
    chapelle(10,2)
    for i in range(6): s.coup((47+i/6)*q,"caisse_tendue",.3+.1*i,.4,-.1,.25)
    for m in range(12,24): beat(m,m%4!=3); toccata(m,.36); (appel(m) if m%4==3 else None)
    chante(s,"violons",[(t,n,l) for t,n,l in lit("D5 4, Eb5 4, G5 4, F#5 4, G5 4, Bb5 4, C6 4, A5 4, Bb5 2, D6 2, G5 2, Bb5 2, Eb5 2, C5 2, D5 4")[0]],12*4*q,q,0,.7,.42,-.25,.4,.97)
    chapelle(24,4)
    for i in range(12): s.coup((110+i/6)*q,"caisse_tendue",.15+.065*i,.4,-.1,.25)
    for m in range(28,32): beat(m,True); coups_orgue(m,.32); toccata(m,.22,1); (appel(m) if m%2 else None)
    for k in range(28,32): s.note("S_ah",k*4*q,("D5","Eb5","G5","F#5")[k-28],3.7*q,.8,.45,0,.5,.15)
    bas.creuse(kicks,.55,.12); return maitre(s.rendu(1.6,.72)+bas.rendu(.8,.7),-17,1.15)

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
BOITE=(("A5","G#5","A5","D6","F6","E6","D6","A5"),("Bb5","A5","Bb5","D6","F6",None,"D6",None),("C6","B5","C6","F6","A6","G6","F6","C6"),("E6","D6","C6","E6","G6",None,"C#6",None)) # sa boite a musique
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
def clameur(s,t,n=("D3","A3","D4"),v="oh",g=1.,d=.3): # vingt hommes qui crient d'un coup
    for i,x in enumerate(n): s.st(t+.007*i,cri(("B_","B_","T_")[i%3]+v,x,d),1.35*g*(.9,.75,.8)[i%3],(-.25,.25,0)[i%3],.5)
def joker_combat(): # peu de choses, mais enormes : des peaux, un archet tetu, des hommes. Un silence. Puis tout le monde
    q=60/92; d=q/4; mes=4*q; s=Salle(24*mes,graine=32,humain=.006); M=lit(JOKER)[0]
    def riff(m,c,f=.85,g=.75,haut=False):
        r=basse(c,2); k5=quinte(c,2)
        for p,n in((0,r),(3,r),(6,k5),(8,r),(11,r),(12,octave(r,1)),(14,k5)):
            a=1. if p in(0,6,12) else .7; s.note("celli_sec",m*mes+p*d,n,d*1.7,f*a,g*.85,-.05,.3,.08); s.note("altos_sec",m*mes+p*d,octave(n,1),d*1.7,f*a,g*.5,.12,.3,.08)
            if p in(0,6,12): s.note("contrebasse",m*mes+p*d,octave(n,-1) if hz(n)>82 else n,.5,.6,g*.8,0,.2,.15)
            if haut: s.note("violons_sec",m*mes+p*d,octave(n,2),d*1.5,f*a,.34,-.25,.3,.07)
    def marche(m,plein=False):
        t=m*mes; peaux(s,t,1.,1.35); peaux(s,t+6*d,.7,.8); peaux(s,t+8*d,.95,1.15); s.coup(t+3*d,"tambour",.45,.45,.2,.35,.9); s.coup(t+14*d,"tambour",.5,.5,-.2,.35,.9)
        if m%2: peaux(s,t+11*d,.6,.7); s.coup(t+15*d,"tambour",.6,.5,.2,.35,.9)
        if plein:
            peaux(s,t+4*d,.75,.7); peaux(s,t+12*d,.85,.9); s.coup(t+4*d,"caisse",.9,.6,0,.4,.72); s.coup(t+12*d,"caisse",.95,.7,0,.4,.72); s.coup(t+12*d,"enclume",.7,.16,.3,.5)
            for p in(1,2,5,7,9,10,13): s.coup(t+p*d,"petit",.45,.26,.3*(-1)**p,.3,.85)
    for m in range(4): # les peaux, l'archet, les cris
        marche(m); riff(m,"Dm",.85,.8); s.coup(m*mes,"grelots",.6,.3,.35,.4)
        if m%2: clameur(s,m*mes+12*d,g=.85)
        if m==3: clameur(s,m*mes+14*d,("F3","C4","F4"),g=.9)
    for m in range(4,12): # les basses entonnent
        c=JOKER_ACC[m-4]; marche(m); riff(m,c,.8,.62); s.note("tuba",m*mes,grave(c) if hz(grave(c))>40 else basse(c,2),mes*.95,.5,.34,0,.35,.2); s.note("B_ah",m*mes,basse(c,3) if DEMI[c[0]]<9 else basse(c,2),mes*.97,.6,.4,-.2,.55,.15)
        s.coup(m*mes,"grelots",.5,.24,.35,.4)
    chante(s,"B_oh",M,4*mes,q,-1,.95,1.35,.08,.5,1.); chante(s,"T_oh",M,4*mes,q,-1,.8,.6,-.12,.5,1.)
    # le silence : il n'y a plus que lui. Son grelot, et sa boite a musique
    s.coup(12*mes,"gong",.7,.3,0,.5,.9,5.); peaux(s,12*mes,1.,1.3)
    for i,(p,n) in enumerate(((6,"A5"),(8,"G#5"),(10,"A5"),(14,"D6"),(22,"A5"),(24,"G#5"),(26,"A5"))): s.note("carillon",12*mes+p*d,n,.9,.5,.6,.2,.6,.7)
    s.coup(12*mes+15*d,"grelots",.9,.55,-.3,.6); s.coup(13*mes+4*d,"grelots",.9,.55,.3,.6)
    s.coup(14*mes-2.05,"vague",.95,.45,0,.4)
    for i in range(6): peaux(s,13*mes+(10+i)*d,.3+.12*i,.5+.1*i)
    for m in range(14,22): # tout le monde
        c=JOKER_ACC[m-14]; marche(m,True); riff(m,c,.9,.7,True); s.note("tuba",m*mes,grave(c) if hz(grave(c))>40 else basse(c,2),mes*.95,.7,.42,0,.35,.2); n=accord(c,3)
        for v,x,g in(("B_ah",basse(c,3) if DEMI[c[0]]<9 else basse(c,2),.5),("T_ah",n[1],.34),("T_ah",n[2],.34)): s.note(v,m*mes,x,mes*.97,.8,g,-.15,.55,.15)
        s.note("violons",m*mes,("A5","Bb5","C6","G5","A5","Bb5","D6","C#6")[m-14],mes*.97,.75,.46,-.25,.45,.15); s.coup(m*mes,"grelots",.7,.3,.35,.4)
        if m in(17,21): clameur(s,m*mes+14*d,("A2","E3","A3") if m==21 else ("C3","G3","C4"),g=.7)
    chante(s,"B_ah",M,14*mes,q,-1,1.,1.25,.08,.5,1.); chante(s,"T_ah",M,14*mes,q,0,.95,.85,-.1,.5,1.); chante(s,"cor",M,14*mes,q,-1,.85,.55,.15,.45,.97)
    for m in(22,23): # et les cris, de plus en plus serres
        t=m*mes; riff(m,"Dm",.95,.8); peaux(s,t,1.,1.3); peaux(s,t+8*d,1.,1.2)
        for p in((4,12) if m==22 else (2,6,10,12,14)): clameur(s,t+p*d,("D3","A3","D4") if p!=14 else ("F3","C4","F4"),"eh" if p in(2,10) else "oh",.9,.24); peaux(s,t+p*d,.9,.9)
    return maitre(s.rendu(2.3,.8),-17.5,1.2)
def joker_enerve(): # sa boite a musique se detraque, et les hommes du Nord dansent dessus
    q=60/140; d=q/4; s=Salle(128*q,graine=33,humain=.003); bas=Salle(128*q,graine=34,humain=0); M=lit(JOKER)[0]; kicks=[]; did=lambda note,l: souffle(note,l)[:,:int((l+.05)*SR)]*1.2
    def boite(m,g=.6,o=0,begaie=False):
        for k,n in enumerate(BOITE[m%4]):
            if not n: continue
            if begaie and k>=4: # la mecanique se coince
                for h in range(2): s.note("carillon",(m*4+k*.5+h*.25)*q,octave(BOITE[m%4][4],o),.3,.6,g*.5,.15*(-1)**h,.35,.2)
            else: s.note("carillon",(m*4+k*.5)*q,octave(n,o),.5,.6 if k%2==0 else .45,g*.62,.15,.35,.35)
            if k%2==0: s.note("violons_pizz",(m*4+k*.5)*q,octave(n,-1),.3,.6,g*.55,-.2,.3,.15)
    def beat(m,c,wob=True):
        t=m*4*q; v=((1,3),(2,4),(1,2),(3,6))[m%4]
        for x in((0,2.5) if m%2==0 else (0,1.5)): s.coup(t+x*q,"grosse",.95,.65,0,.08,1.15,.32); peaux(s,t+x*q,.95,.55); kicks.append(t+x*q)
        s.coup(t+2*q,"caisse",.95,1.,0,.28); s.coup(t+2*q,"fouet",.9,.4,.05,.3); peaux(s,t+2*q,.8,.4)
        for i in range(8): s.coup(t+i*q/2,"grelots" if i%4==2 else "tambourin",.35,.18,.25*(-1)**i,.2,1.,.14)
        basses(bas,t,c,q,3.8*q)
        if wob: bas.st(t+q,tremblement(basse(c,2),q,v[0],1500,did),.42,0,.12); bas.st(t+2.5*q,tremblement(basse(c,2),1.5*q,v[1],1700,did),.44,0,.12); bas.st(t+2.5*q,tremblement(basse(c,2),1.5*q,v[1],1200),.2,0,.12)
    def hommes(m0,mesures,g=1.,v="ah"): # son air, chante droit dans la danse
        N=[x for x in M if x[0]<mesures*4]; chante(s,"B_"+v,N,m0*4*q,q,-1,.95,1.*g,.08,.5,1.); chante(s,"T_"+v,N,m0*4*q,q,0,.85,.7*g,-.1,.5,1.)
    def hey(m,quand=(1.,3.),g=.8): [clameur(s,(m*4+x)*q,v="eh",g=g,d=.2) for x in quand]
    for m in(0,1): boite(m,.85); s.coup(m*4*q,"grelots",.9,.5,.3,.5) # apres le fracas, une petite boite a musique toute seule
    hey(1,(3.,3.5))
    for m in range(2,10): c=JOKER_ACC[(m-2)%4]; beat(m,c); (boite(m-2,.6,0,m%4==1) if m%2==0 or m%4==1 else hey(m,(.5,1.,3.5),.7))
    for m in(10,11): boite(m-10,.8,0,m==11); peaux(s,m*4*q,.6,.9); s.coup((m*4+3)*q,"grelots",.9,.5,-.3,.5)
    hey(11,(3.,3.5))
    hommes(12,8); hommes(20,4)
    for m in range(12,24):
        c=JOKER_ACC[(m-12)%8]; beat(m,c,m%2==1)
        for p in(0,3,6,8,11,14): s.note("celli_sec",m*4*q+p*d,basse(c,2) if p!=6 else quinte(c,2),d*1.6,.85,.42,0,.22,.07)
        if m%4==3: hey(m,(3.,3.5),.6)
    for m in range(24,28): # le vide : un coeur, la boite, un murmure
        boite(m-24,.55,0,m==27); peaux(s,m*4*q,.7,1.); s.coup((m*4+.75)*q,"peau",.5,.6,0,.4,.9); s.note("B_oo",m*4*q,("D3","Bb2","C3","A2")[m-24],3.9*q,.45,.8,0,.6,.2)
    s.coup(112*q-2.05,"vague",.9,.35,0,.35)
    for m in range(28,32): c=JOKER_ACC[m-28]; beat(m,c); boite(m-28,.5); hey(m,(1.,3.) if m<31 else (1.,2.5,3.,3.5),.75)
    bas.creuse(kicks,.55,.12); return maitre(s.rendu(1.9,.74)+bas.rendu(.8,.7),-17,1.15)

# ---------------------------------------------------------------- la mesure ou tout bascule, une par adversaire
def _bascule(graine,pose_): d=60/140*4; s=Salle(d,False,graine,.002); pose_(s,d); return maitre(s.rendu(1.),-18)
def _emballe(s,d,f): # de plus en plus vite : (instant, avancement, rang)
    t=0.; k=0
    for pas,n in((2,2),(1,4),(.5,8),(.25,16)):
        for i in range(n): f(t,t/d,k,pas*d/16); t+=pas*d/16; k+=1
def dame_bascule(): # sa note la plus haute, qu'elle ne lache plus
    def f(s,d):
        _emballe(s,d,lambda t,u,k,p:(s.note("violon_sec",t,"D5" if k%2==0 else "C#5",p*.7,.45+.5*u,.6,-.1,.25,.04),s.clavecin(t,"D6" if u>.5 else "D5",p*.8,.4+.4*u,.4,.15,.2)))
        for i in range(28): s.coup(d*.42+i*d/48,"caisse_tendue",.1+.6*i/28,.35,0,.25,1.,.12)
    return _bascule(15,f)
def roi_bascule(): # les timbales roulent, la trompette s'etouffe
    def f(s,d):
        _emballe(s,d,lambda t,u,k,p:s.note("trompette_sec",t,"D5" if k%2==0 or p>.12 else "C#5",p*.7,.4+.45*u,.5,.1,.3,.04))
        for i in range(32): s.timbale(d*.25+i*d*.75/32,"D2",.2+.75*i/32,.35,0,.25,.35)
    return _bascule(25,f)
def joker_bascule(): # le grelot, puis les peaux qui roulent
    def f(s,d):
        _emballe(s,d,lambda t,u,k,p:s.coup(t,"grelots",.4+.5*u,.4,.3-.6*u,.3,1+.15*u,.2))
        for i in range(20): s.coup(d*.35+i*d*.65/20,"peau",.25+.7*i/20,.45,0,.25,.9+.01*i)
        s.st(0,souffle("D2",d*.9),.5,0,.2)
    return _bascule(35,f)
MUSIQUES={f.__name__:f for f in(dame_calme,dame_combat,dame_enerve,dame_bascule,roi_calme,roi_combat,roi_enerve,roi_bascule,joker_calme,joker_combat,joker_enerve,joker_bascule)}
