# Les bruitages du jeu : de vraies cartes, du bois, des pieces, un orchestre et des voix enregistrees (voir banque.py).
#   BANQUE=dossier python3 bruitages.py [sortie]      sans sortie : dans les ressources du jeu
# Chaque son sort en mono, 44 100 Hz, 16 bits : <nom>-<variante>.wav
import sys
from orchestre import *
from orchestre import _etire
from musiques import ecrit
B_=BANQUE/"bruits"
@lru_cache(None)
def trouve(m): l=sorted(str(f) for f in B_.rglob(m+".*")); assert l,m; return l[0]
def brut(m,d=None,r=1.,g=1.): # un enregistrement, au besoin raccourci, plus grave ou plus aigu
    x=lis(trouve(m)); y=_etire(x,r,int(x.shape[1]/r),0.).mean(0)
    if d and len(y)>d*SR: y=y[:int(d*SR)]; k=int(len(y)*.45); y[-k:]*=np.cos(np.linspace(0,np.pi/2,k))**2
    return norme(y)*g
def scene(d,*sons,salle=.12,taille=.8): # (instant, son ou fonction qui pose sur la scene)
    s=Salle(d,False,3,.0)
    for t,x in sons:
        if callable(x): x(s,t)
        else: s.st(t,np.repeat(x[None],2,0),1,0,salle)
    return s.rendu(taille).mean(0)
N=lambda jeu,n,d,f=.7,g=1.,fin=.15,laisse=False,salle=.35:(lambda s,t:s.note(jeu,t,n,d,f,g*4,0,salle,fin,laisse))
P_=lambda nom,f=.7,g=1.,salle=.25,vite=1.,d=None:(lambda s,t:s.coup(t,nom,f,g*1.6,0,salle,vite,d))
def fanfare(k):
    b=.15; l=[]
    for t,n,d in((0,"D5",1),(1,"D5",.5),(1.5,"D5",.5),(2,"A5",2),(4,"F#5",1),(5,"A5",1),(6,"D6",4.5)): l.append((t*b+.05,N("trompette" if d>1 else "trompette_sec",octave_(n,-1),d*b*.95,.8,.8,.2)))
    for t,n,d in((0,"F#3",2),(2,"D4",2),(4,"D4",1),(5,"E4",1),(6,"F#4",4.5),(6,"A3",4.5),(6,"D3",4.5)): l.append((t*b+.05,N("trompette",n,d*b*.95,.5,.5,.2)))
    for t in(0,2,4,5,6): l.append((t*b+.05,P_("tambour",.9,.8)))
    for i in range(12): l.append(((6+i/3)*b+.05,P_("caisse_tendue",.2+.05*i,.35)))
    return scene(2.4,*l,(10*b+.05,P_("tambour",.95,.9)),(6*b+.05,P_("cymbales",.8,.35)),salle=.3,taille=1.4)
def octave_(n,k): return n[:-1]+str(int(n[-1])+k)
DESCENTE=["D6","C6","A5","G5","F5","D5","C5","A4","G4","F4","D4"]
def fond(k): # la fondation monte, de l'as au roi : la carte, et une note de harpe qui grimpe avec elle
    g=["D4","E4","F4","A4","C5","D5","E5","F5","A5","C6","D6","E6","F6"]; return scene(1.3,(0,brut(f"card-place-{1+k%4}",.3,1,.6)),(.03,N("harpe",g[k],.9,.75,.9,.4)),(.1,N("harpe",octave_(g[k],1) if k<8 else g[k],.8,.45,.45,.4)),salle=.1,taille=1.2)
# --- les voix : de vraies syllabes, decoupees dans des phrases enregistrees, melangees et mises a la bonne hauteur
VOIX=dict(valet=("Male",["congratulations","mission_completed","objective_achieved","final_round","new_highscore","you_win","hurry_up","ready"],205,1.0),
          dame=("Female",["congratulations","mission_completed","objective_achieved","final_round","new_highscore","you_win","hurry_up","ready"],400,1.0))
@lru_cache(None)
def syllabes(qui): # (son, hauteur mesuree), les plus nettes d'abord
    genre,mots,_,_=VOIX[qui]; o=[]
    for m in mots:
        l=[f for f in sorted(B_.rglob(m+".ogg")) if "40-lines" in str(f) and f"/{genre}" in str(f)]
        if not l: continue
        x=lis(str(l[0])).mean(0); v=filtre(x,"band",[90,1200]); e=np.sqrt(np.convolve(v**2,np.hanning(1800)/900,"same")); e/=e.max()
        pics=[j for j in range(900,len(e)-900) if e[j]>.25 and j==max(0,j-2600)+int(np.argmax(e[max(0,j-2600):j+2600]))]
        for j in pics:
            s=v[max(0,j-1500):j+1500]
            if len(s)<3000: continue
            n=len(s); F=np.fft.rfft(s*np.hanning(n),2*n); a=np.fft.irfft(np.abs(F)**2)[:n]; a/=a[0]; lo,hi=(int(SR/178),int(SR/100)) if genre=="Male" else (int(SR/285),int(SR/160)); k=lo+int(np.argmax(a[lo:hi])); o.append((float(a[k]),SR/k,x[max(0,j-3600):j+4600]))
    o.sort(key=lambda t:-t[0]); return o
def syllabe(qui,k,seule=True):
    l=syllabes(qui); l=l[:max(8,len(l)*2//3)]; _,f0,x=l[(k*5+1)%len(l)]; but=VOIX[qui][2]*2**((0,3,-2,5,1,-3,4,2)[k%8]/12); r=float(np.clip(but/f0,1.15,2.1)); y=_etire(np.repeat(x[None],2,0),r,int(len(x)/r),0.)[0]
    n=int(.105*SR); c=len(y)*36//82; y=y[max(0,c-int(.035*SR)):][:n]; y=filtre(y,"high",140); return norme(y*pente(len(y),.008,.045))
def phrase(qui,n,pas): return scene(n*pas+.4,*[(i*pas+(.1 if i>=n//2+1 else 0),syllabe(qui,k)) for i,k in enumerate((0,1,4,2,3,6,1,5,7,0)[:n])],salle=.06)
# nom : (variante k, nombre de variantes, volume vise)
SONS=dict(
 clic=(lambda k:scene(.16,(0,brut(f"impact_wood_light_00{k}",.12,1.25))),3,.26),
 pioche=(lambda k:scene(.4,(0,brut(f"card-slide-{(1,2,3,5,7)[k]}",.34,1.1))),5,.36),
 pose=(lambda k:scene(.38,(0,brut(f"card-place-{k+1}",.3))),4,.46),
 retourne=(lambda k:scene(.95,(0,brut(f"card-fan-{k+1}",.75,1.15)),(.5,brut(f"card-place-{k+2}",.3,1,.6))),2,.42),
 distribue=(lambda k:scene(1.,*[(i*.11,brut(f"card-slide-{1+(i+k*3)%8}",.2,1.15,.8)) for i in range(6)],(.66,brut(f"card-place-{1+k}",.3,1,.8))),2,.44),
 refus=(lambda k:scene(.6,(0,N("basson","A2",.1,.7,1,.08)),(.13,N("basson","G#2",.14,.8,1.1,.1)),(0,brut("impact_wood_medium_001",.15,.9,.25))),1,.4),
 annule=(lambda k:scene(.45,(0,brut(f"card-shove-{k+1}",.4,1.15))),3,.34),
 indice=(lambda k:scene(1.5,(0,N("psalterion","A5",.5,.6,.8,.5)),(.1,N("psalterion","D6",.9,.7,1,.6)),(.1,P_("cymbales",.5,.1)),salle=.3,taille=1.2),1,.34),
 pas=(lambda k:scene(.3,(0,brut(f"footstep_wood_00{k}",.24))),5,.3),
 souffle=(lambda k:scene(.75,(0,brut(f"cloth{k+1}",.6,.95))),2,.32),
 chute=(lambda k:scene(1.3,*[(i*.055,N("harpe",n,.25,.75-.02*i,1,.25)) for i,n in enumerate(DESCENTE)],salle=.3,taille=1.),1,.42),
 choc=(lambda k:scene(1.1,(0,brut("impact_wood_heavy_002",None,.72,.9)),(0,P_("tambour",.95,.9)),(.17,brut("impact_wood_heavy_004",None,.85,.3)),salle=.25,taille=1.1),1,.72),
 trois_coups=(lambda k:scene(2.2,*[(t,brut(f"impact_wood_heavy_00{i}",None,.62,1)) for i,t in enumerate((0,.42,.84))],*[(t,P_("tambour",f,.55,.4)) for t,f in((0,.8),(.42,.8),(.84,.95))],salle=.45,taille=1.7),1,.72),
 machiniste=(lambda k:scene(1.,(0,sifflet(0,.16)),(.24,sifflet(0,.36)),salle=.3,taille=1.2),1,.26),
 treuil=(lambda k:scene(.8,(0,cran(k,.72)),(.1,brut(f"creak{k+1}",.6,.8,.25)),salle=.2),2,.36),
 piece=(lambda k:scene(.9,(0,brut(("handleCoins","handleCoins2")[k],.8))),2,.36),
 victoire=(fanfare,1,.62), fondation=(fond,13,.42),
 valet=(lambda k:syllabe("valet",k),8,.34), dame=(lambda k:syllabe("dame",k),8,.3),
 valet_parle=(lambda k:phrase("valet",9,.115),1,.4), dame_parle=(lambda k:phrase("dame",8,.13),1,.36))
PAGE=("valet_parle","dame_parle","piece") # pour la page d'ecoute seulement
def _un(m): return lis([str(f) for f in sorted((BANQUE/"notes").glob(m))][0]).mean(0)
def sifflet(a,d): x=_un("VCSL/*BallWhistle_Long*"); i=int((.12+a)*SR); y=x[i:i+int(d*SR)].copy(); return norme(y*pente(len(y),.012,.05))
def cran(k,d): x=_un(f"VCSL/*Ratchet{k+1}_Crank*"); y=x[:int(d*SR)].copy(); return norme(y*pente(len(y),.004,.08))
if __name__=="__main__":
    ici=Path(__file__).resolve().parents[2]/"shared/composeResources/files/sons"; out=Path(sys.argv[1]) if len(sys.argv)>1 else ici; out.mkdir(parents=True,exist_ok=True); total=0
    for n,(f,nb,vise) in SONS.items():
        if len(sys.argv)<2 and n in PAGE: continue
        for k in range(nb):
            y=f(k); a=np.abs(y); fin=len(a)-int(np.argmax(a[::-1]>.004*a.max())); y=y[:fin].copy(); r=min(900,len(y)//4); y[-r:]*=np.linspace(1,0,r); y=norme(y)*vise; ecrit(out/f"{n}-{k}.wav",y[None]); total+=len(y)*2
        print(f"{n:12} {nb:2} variante(s)  {len(y)/SR:.2f} s")
    print(round(total/1e6,2),"Mo")
