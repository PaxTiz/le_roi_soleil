# Range les musiques dans le jeu : python3 paquet.py <dossier des wav> [noms]. Chaque morceau devient un fichier QOA
# (https://qoaformat.org) : cinq fois plus leger qu'un wav, et il boucle a l'echantillon pres, ce que ni l'AAC ni le MP3 ne
# garantissent. Le jeu le lit dans shared/src/music/Tape.kt.
import struct, sys, wave
from pathlib import Path
import numpy as np
from numba import njit
JEU=Path(__file__).resolve().parents[2]/"shared/composeResources/files/musiques"
NOMS=["cour"]+[f"{q}_boucle_{v}" for q in("valet","dame") for v in("calme","presse","combat")]
ECHELLE=[round((s+1)**2.75) for s in range(16)]
INVERSE=np.array([-(-65536//e) for e in ECHELLE],np.int64)
ECART=np.array([[int(e*k+.5)*s for k in(.75,2.5,4.5,7) for s in(1,-1)] for e in ECHELLE],np.int64)
RANG=np.array([7,7,7,5,5,3,3,1,0,0,2,2,4,4,6,6,6],np.int64)
TRAME=5120 # echantillons par trame : 256 tranches de 20

@njit(cache=True)
def _tranche(x,h,p,premier,INVERSE,ECART,RANG): # essaie les seize echelles, garde la plus fidele
    mieux=1<<62; code=0; echelle=0; gh=h.copy(); gp=p.copy()
    for essai in range(16):
        s=(essai+premier)%16; a=h.copy(); w=p.copy(); cout=0; c=s
        for k in range(20):
            v=x[k] if k<len(x) else 0
            prevu=(a[0]*w[0]+a[1]*w[1]+a[2]*w[2]+a[3]*w[3])>>13; r=v-prevu
            n=(r*INVERSE[s]+32768)>>16; n+=int(r>0)-int(r<0)-int(n>0)+int(n<0)
            q=RANG[max(-8,min(8,n))+8]; d=ECART[s,q]; y=max(-32768,min(32767,prevu+d)); e=v-y
            lourd=max(0,((w[0]*w[0]+w[1]*w[1]+w[2]*w[2]+w[3]*w[3])>>18)-0x8ff)
            cout+=e*e+lourd*lourd
            if cout>=mieux: break
            g=d>>4
            for i in range(4): w[i]+=-g if a[i]<0 else g
            a[0]=a[1];a[1]=a[2];a[2]=a[3];a[3]=y; c=(c<<3)|q
        else:
            mieux=cout; code=c; echelle=s; gh=a; gp=w
    return code,echelle,gh,gp

def qoa(x,taux): # x : (echantillons, voies), 16 bits
    n,voies=x.shape; x=x.astype(np.int64); o=[b"qoaf",struct.pack(">I",n)]
    etat=[(np.zeros(4,np.int64),np.array([0,0,-(1<<13),1<<14],np.int64)) for _ in range(voies)]; avant=[0]*voies
    for t in range(0,n,TRAME):
        m=min(TRAME,n-t); tranches=-(-m//20)
        o.append(struct.pack(">BBHHH",voies,taux>>16,taux&0xffff,m,8+voies*(16+8*tranches)))
        for h,p in etat: o.append(struct.pack(">4h4h",*h,*p))
        for k in range(tranches):
            for v in range(voies):
                code,avant[v],h,p=_tranche(x[t+k*20:min(t+k*20+20,t+m),v],*etat[v],avant[v],INVERSE,ECART,RANG); etat[v]=(h,p); o.append(struct.pack(">Q",code&(2**64-1)))
    return b"".join(o)

if __name__=="__main__":
    JEU.mkdir(parents=True,exist_ok=True)
    for nom in sys.argv[2:] or NOMS:
        f=Path(sys.argv[1])/f"{nom}.wav"
        with wave.open(str(f)) as w: assert w.getsampwidth()==2 and w.getnchannels()==2,f; x=np.frombuffer(w.readframes(w.getnframes()),"<i2").reshape(-1,2); b=qoa(x,w.getframerate())
        (JEU/f"{nom}.qoa").write_bytes(b); print(f"{nom:14} {len(x):8} echantillons  {len(b)/1e6:.2f} Mo")
