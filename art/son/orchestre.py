# L'orchestre : de vrais instruments, enregistres note par note (voir banque.py). On prend la note la plus proche, on l'accorde,
# on la fait tomber juste sur le temps, et deux notes de suite ne reprennent jamais le meme enregistrement si on peut l'eviter.
import json, os, re, sys
from functools import lru_cache
from pathlib import Path
import soundfile
from outils import *
from outils import _svf
BANQUE=Path(os.environ.get("BANQUE","banque")); V="VCSL/"; O="VSCO-2-CE/"
# nom : (motif des fichiers, forces du plus doux au plus fort)
JEUX=dict(
 alto=(V+"*Alto_Recorder_SusVib_*",), alto_droit=(V+"*Alto_Recorder_Sustain_*",), alto_court=(V+"*Alto_Recorder_Staccato_*",),
 soprano=(V+"*Soprano_Recorder_Sustain_*",), soprano_court=(V+"*Soprano_Recorder_Staccato_*",), tenor=(V+"*Tenor_Recorder_SusVib_*",), tenor_court=(V+"*Tenor_Recorder_Staccato_*",),
 clavecin=(V+"*Harpsichord_Italian_Sustains*",), clavecin_fin=(V+"*Harpsichord_Italian_Releases*",), harpe=(V+"*Folk_Harp*_v2_*",V+"*Folk_Harp*_v3_*"),
 luth=(V+"*Strumstick_Finger*_vl1_*",V+"*Strumstick_Finger*_vl2_*",V+"*Strumstick_Finger*_vl3_*"), psalterion=(V+"*Pluck_BowedPsaltery*",),
 altos=(O+"*Viola_Section_susvib*_v1_*",O+"*Viola_Section_susvib*_v2_*"), altos_sec=(O+"*Viola_Section_spic*_v1_*",O+"*Viola_Section_spic*_v2_*"),
 celli=(O+"*Cello_Section_susvib*_v1_*",O+"*Cello_Section_susvib*_v3_*"), celli_sec=(O+"*Cello_Section_spic*_v1_*",O+"*Cello_Section_spic*_v2_*"), celli_pizz=(O+"*Cello_Section_pizzT*_v1_*",O+"*Cello_Section_pizzT*_v2_*"),
 contrebasse=(O+"*Contrabass_Pizz*_v1_*",), violon=(O+"*Violin_Arco_Vib*_p.wav",O+"*Violin_Arco_Vib*_f.wav"), violon_sec=(O+"*Violin_spic*_v1_*",O+"*Violin_spic*_v2_*"),
 hautbois=(O+"*Oboe_Vib*_v1_*",O+"*Oboe_Vib*_v3_*"), hautbois_court=(O+"*Oboe_Stacc*_v2_*",O+"*Oboe_Stacc*_v3_*"), violons=(O+"*Violin_Section_susVib*_v1*",O+"*Violin_Section_susVib*_v2*"),
 violons_sec=(O+"*Violin_Section_Spic*_v1_*",O+"*Violin_Section_Spic*_v2_*"), violons_pizz=(O+"*Violin_Section_Pizz*_v1_*",O+"*Violin_Section_Pizz*_v2_*"), cor=(O+"*F_Horn_sus*_v1_*",O+"*F_Horn_sus*_v2_*",O+"*F_Horn_sus*_v3_*"),
 cor_sec=(O+"*F_Horn_stac*_v2_*",O+"*F_Horn_stac*_v3_*"), tuba=(O+"*Tuba_sus*_v1_*",O+"*Tuba_sus*_v2_*",O+"*Tuba_sus*_v3_*"), orgue=(V+"*Renaissance_Organ_8'*",), orgue_plein=(V+"*Renaissance_Organ_Full*",), archet=(V+"*LongBow_BowedPsaltery*",), carillon=(V+"*Glockenspiel_glock_medium*",V+"*Glockenspiel_glock_loud*"),
 basson=(O+"*Bassoon_stac*_v2_*",), trompette=(O+"*Trumpet_susvib*_v1_*",O+"*Trumpet_susvib*_v2_*"), trompette_sec=(O+"*Trumpet_stac*_v2_*",O+"*Trumpet_stac*_v3_*"))
def midi(n): return 69+12*np.log2(hz(n)/440)
@lru_cache(None)
def lis(f): # stereo, a 44 100 Hz, sans le silence du debut
    x,sr=soundfile.read(f,always_2d=True); x=x.T if x.shape[1]>1 else np.repeat(x.T,2,0); x=x[:2]
    if sr!=SR: from math import gcd; from scipy.signal import resample_poly; g=gcd(sr,SR); x=resample_poly(x,SR//g,sr//g,axis=1)
    m=np.abs(x).max(0); d=max(0,int(np.argmax(m>.012*m.max()))-90); x=x[:,d:].copy(); x[:,:60]*=np.linspace(0,1,60); return x
def _periodicite(m,f): # a quel point le son se repete a cette hauteur
    n=len(m); F=np.fft.rfft(m,2*n); a=np.fft.irfft(np.abs(F)**2)[:n]; a/=a[0]; a/=1-np.arange(n)/n*.999; p=SR/f; i,j=int(p*.955),int(p*1.047)+2; k=i+int(np.argmax(a[i:j])); k=min(max(k,1),n-2)
    y0,y1,y2=a[k-1:k+2]; k2=k+.5*(y0-y2)/(y0-2*y1+y2-1e-12); return a[k],SR/k2
def range_(): # mesure la hauteur, l'attaque et la force de chaque note
    idx={}
    for nom,motifs in JEUX.items():
        notes=[]; votes={}
        for v,motif in enumerate(motifs):
            for f in sorted((BANQUE/"notes").glob(motif)):
                q=re.findall(r"_([A-G]#?\d)(?=[_.])",f.name)
                if not q: continue
                x=lis(str(f)); m=filtre(x.mean(0),"high",35); e=np.sqrt(np.convolve(m**2,np.ones(441)/441,"same")); pic=e[:SR].max(); at=int(np.argmax(e>.6*pic)); s=m[at:at+int(.35*SR)]
                if len(s)<4000: s=m[:int(.35*SR)]
                essais={o:_periodicite(s,440*2**((midi(q[-1])+12*o-69)/12)) for o in(-1,0,1,2) if 440*2**((midi(q[-1])+12*o-69)/12)<SR/12}; haut=max(a for a,_ in essais.values()); o=max(k for k,(a,_) in essais.items() if a>.88*haut); votes[o]=votes.get(o,0)+1; notes.append((str(f.relative_to(BANQUE)),v,midi(q[-1]),{k:b for k,(a,b) in essais.items()},{k:a for k,(a,b) in essais.items()},at/SR,float(pic)))
        if not notes: print("RIEN pour",nom); continue
        o=max(votes,key=votes.get); l=[]
        for f,v,n,fr,ac,at,pic in notes:
            r=69+12*np.log2(fr.get(o,440)/440) if o in fr else n+12*o
            if abs(r-(n+12*o))>.7 or ac.get(o,0)<.5: r=n+12*o # mesure douteuse : on croit le nom du fichier
            l.append((f,v,round(float(r),3),round(at,4),pic))
        idx[nom]=l; print(f"{nom:14} {len(l):3} notes, octave {o:+d} (votes {votes}), {min(x[2] for x in l):.1f} a {max(x[2] for x in l):.1f}, ecart moyen {np.mean([(x[2]-round(x[2]))*100 for x in l]):+.0f} centiemes, attaque {np.median([x[3] for x in l])*1000:.0f} ms")
    (BANQUE/"index.json").write_text(json.dumps(idx)); return idx
@lru_cache(None)
def index(): f=BANQUE/"index.json"; return json.loads(f.read_text()) if f.exists() else range_()
@lru_cache(None)
def choristes(jeu): # "B_oh" : les basses (ou T, les tenors, S, les sopranos) sur une voyelle ; trois forces
    o=[]
    for v,f_ in enumerate(("p","mf","f")):
        for f in sorted((BANQUE/"choeur/samples"/jeu[0]).glob(f"{jeu}_{f_}_*.wav")):
            q=re.search(r"_([A-G])(s?)(\d)$",f.stem); m=np.abs(lis(str(f))).max(0); e=np.convolve(m,np.ones(882)/882,"same"); pic=e[:2*SR].max(); o.append((str(f.relative_to(BANQUE)),v,float(midi(q[1]+"#"*len(q[2])+q[3])),int(np.argmax(e>.6*pic))/SR,float(pic*1.25)))
    assert o,jeu; return o
@njit(cache=True)
def _etire(x,r,n,debut): # relit l'enregistrement un peu plus vite ou plus lentement, sans perte (sinus cardinal)
    o=np.zeros((2,n)); c=min(1.,1/r); L=x.shape[1]
    for i in range(n):
        p=debut+i*r; k=int(p); 
        if k-12>=L: break
        for j in range(k-11,k+13):
            if 0<=j<L:
                d=p-j; w=np.cos(np.pi*d/26)**2*(c if d==0 else np.sin(np.pi*d*c)/(np.pi*d)); o[0,i]+=x[0,j]*w; o[1,i]+=x[1,j]*w
    return o
_tour={}
def joue(jeu,note,duree,force=.7,fin=.15,laisse=False): # rend (le son, son avance sur le temps)
    l=choristes(jeu) if jeu[1]=="_" else index()[jeu]; m=midi(note); nv=max(x[1] for x in l)+1; v=min(nv-1,int(force*nv*.999)); choix=sorted((x for x in l if x[1]==v),key=lambda x:abs(x[2]-m)); proches=[x for x in choix if abs(x[2]-m)<abs(choix[0][2]-m)+.6][:4]
    k=(jeu,round(m)); _tour[k]=_tour.get(k,-1)+1; f,_,hauteur,at,pic=proches[_tour[k]%len(proches)]; r=2**((m-hauteur)/12); x=lis(str(BANQUE/f)); avance=min(at/r,.09)
    n=int((duree+avance+fin)*SR) if not laisse else int(min(x.shape[1]/r,(duree+3.5)*SR)); y=_etire(x,r,n,0.)/pic*.16; k=min(n,int(fin*SR)); y[:,n-k:]*=np.cos(np.linspace(0,np.pi/2,k))**2
    if jeu=="archet": y=1.9*np.array([filtre(c,"low",2600) for c in y]) # le psalterion a archet est strident : assombri, il devient une vieille lyre du Nord
    if jeu[:2] in("B_","T_"): y=np.array([filtre(c,"low",2300,1) for c in y])*1.1 # moins d'opera, plus de banquet
    return y*(.35+.65*force),avance
def cri(jeu,note,d=.26,force=1.,chute=.16): # un cri de guerre : le choeur attaque net, et la voix retombe
    l=[x for x in choristes(jeu) if x[1]==2]; m=midi(note); f,_,h,at,pic=min(l,key=lambda x:abs(x[2]-m)); x=lis(str(BANQUE/f)); i=int(max(0,at-.045)*SR); t=temps(d); r=2**((m-h)/12)*(1-chute*(t/d)**2); pos=i+np.cumsum(r); k=np.arange(x.shape[1])
    y=np.array([np.interp(pos,k,c) for c in x])/pic*.2; souffle=filtre(bruit(len(t),int(m)),"band",[700,3800])*np.exp(-t/.022)*.05; return (y*pente(len(t),.012,d*.55)+souffle)*force
class Salle(Scene): # une scene ou l'on pose des musiciens
    def __init__(s,duree,boucle=True,graine=0,humain=.006): super().__init__(duree,boucle); s.r=np.random.default_rng(graine); s.humain=humain
    def st(s,t,y,gain=1,cote=0,salle=.3): # un son stereo, qu'on deplace un peu
        i=int(round(t*SR)); g=np.array([min(1,1-cote),min(1,1+cote)])[:,None]
        if not s.boucle:
            if i<0: y=y[:,-i:]; i=0
            y=y[:,:max(0,s.n-i)]
        k=(i+np.arange(y.shape[1]))%s.n; z=y*g*gain
        for c in range(2): np.add.at(s.sec[c],k,z[c]); np.add.at(s.env[c],k,z[c]*salle)
    def note(s,jeu,t,n,d,force=.7,gain=1,cote=0,salle=.3,fin=.15,laisse=False):
        force=float(np.clip(force*(1+s.r.normal(0,.07)),.05,1)); y,av=joue(jeu,n,d,force,fin,laisse); s.st(t-av+float(np.clip(s.r.normal(0,s.humain),-.015,.015)),y,gain,cote,salle)
    def clavecin(s,t,n,d,force=.7,gain=1,cote=0,salle=.25): # la corde, puis le petit bruit de la touche qui remonte
        s.note("clavecin",t,n,d,force,gain,cote,salle,.07); y,_=joue("clavecin_fin",n,1.2,force,.3); s.st(t+d,y,gain*.12,cote,salle)
    def coup(s,t,sons,force=.7,gain=1,cote=0,salle=.25,vite=1.,d=None): # une percussion : sons, du plus doux au plus fort
        l=perc(sons); v=min(len(l)-1,int(force*len(l)*.999)); q=l[v]; k=(sons,v); _tour[k]=_tour.get(k,-1)+1; x=lis(q[_tour[k]%len(q)]); r=vite*(1+s.r.normal(0,.006)); n=int(x.shape[1]/r) if d is None else int(min(x.shape[1]/r,d*SR)); y=_etire(x,r,n,0.); y=y/np.abs(y).max()*.5
        if d: y[:,-min(n,1500):]*=np.linspace(1,0,min(n,1500))
        s.st(t+float(np.clip(s.r.normal(0,s.humain*.6),-.01,.01)),y,gain*(.3+.7*force),cote,salle)
    def timbale(s,t,n,force=.7,gain=1,cote=0,salle=.3,d=None): # la timbale la plus proche, retendue a la bonne note
        m=midi(n); l=timbales(); nv=1 if force>.55 else 0; f,h=min(((f,h) for f,v,h in l if v==nv),key=lambda x:abs(x[1]-m)); x=lis(f); r=2**((m-h)/12); k=int(x.shape[1]/r) if d is None else int(min(x.shape[1]/r,d*SR)); y=_etire(x,r,k,0.); y=y/np.abs(y).max()*.5; y[:,-min(k,3000):]*=np.linspace(1,0,min(k,3000)); s.st(t,y,gain*(.3+.7*force),cote,salle)
HAUTEURS=(41.5,46.7,49.4,51.9,54.5) # mesurees sur le premier mode de chaque timbale ; le deuxieme sonne une quinte plus haut et trompe la machine
@lru_cache(None)
def timbales(): # (fichier, douce ou forte, hauteur)
    return [(str(sorted((BANQUE/"notes").glob(f"{O}*Timpani{k+1}_Hit_{m}_rr1*"))[0]),v,h) for v,m in enumerate(("v1","v3")) for k,h in enumerate(HAUTEURS)]
PERC=dict(tambour=("HDrumL_Hit_v2","HDrumL_Hit_v3"),tambour_main=("HDrumL_Hand","HDrumL_HitMuted_v2"),petit=("HDrumS_HitMuted_v2","HDrumS_Hit_v2","HDrumS_Hit_v3"),darbuka=("Darbuka_2_hit_vl1","Darbuka_2_hit_vl2"),darbuka_clair=("Darbuka_4_hit_vl1","Darbuka_4_hit_vl2"),
 caisse=("low_sn_Main_vl1","low_sn_Main_vl2","low_sn_Main_vl3"),caisse_tendue=("hi_sn_Main_vl1","hi_sn_Main_vl2","hi_sn_Main_vl3","hi_sn_Main_vl4"),tambourin=("Tamb1_Hit_v1","Tamb1_Hit_v2"),secoue=("Tamb2_Shake",),grelots=("Sleighbells_Hit",),claves=("Claves1_Hit_v1","Claves1_Hit_v2"),
 bois=("wood_click_pp","wood_click_mp","wood_click_f_"),grosse=("BDrumNew_hit_v3","BDrumNew_hit_v5","BDrumNew_hit_v7"),fouet=("slapstick_quiet","slapstick_rr"),cajon=("Cajon_hit1_mp","Cajon_hit1_f_"),cymbales=("Fing_Cymb",),flexatone=("flexatone_slap",),cuilleres=("spoons_fun",),peau=("bassdrum_hit_mf","bassdrum_hit_f.","bassdrum_hit_ff."),enclume=("Anvil_Hit1_v2","Anvil_Hit1_v3"),gong=("gong_mf","gong_f."),vague=("susCymb1_cresc_2s",),longue_vague=("susCymb1_cresc_4s",),clochettes=("windchimes_fastAsc1",),peau_roule=("bassdrum_cresc_short",))
@lru_cache(None)
def perc(nom): return [sorted(str(f) for f in (BANQUE/"notes").glob(f"*/*{m}*")) for m in PERC[nom]]
if __name__=="__main__": range_(); [print(n,[len(x) for x in perc(n)]) for n in PERC]
