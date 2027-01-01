# Les outils du son : filtres, salle de theatre, melange et mise au niveau. Il faut numpy, scipy, numba et soundfile.
import numpy as np
from numba import njit
from scipy.signal import lfilter, butter, sosfilt, fftconvolve
SR=44100
DEMI=dict(C=0,D=2,E=4,F=5,G=7,A=9,B=11)
def hz(n): # "Bb4", "C#5" -> hertz
    if not isinstance(n,str): return float(n)
    k=DEMI[n[0]]+n.count("#")-n[1:].count("b"); return 440*2**((k-9)/12+int(n[-1])-4)
def temps(d): return np.arange(max(1,int(d*SR)))/SR
def bruit(n,graine=0): return np.random.default_rng(graine).standard_normal(int(n))
def filtre(x,genre,f,ordre=2): return sosfilt(butter(ordre,np.clip(np.array(f)/(SR/2),1e-4,.98),genre,output="sos"),x)
def pente(n,att,rel): # attaque et relache adoucies
    e=np.ones(n); a=min(n,int(att*SR)); r=min(n,int(rel*SR))
    if a: e[:a]*=.5-.5*np.cos(np.pi*np.arange(a)/a)
    if r: e[-r:]*=.5+.5*np.cos(np.pi*np.arange(r)/r)
    return e
def norme(x): return x/(np.abs(x).max()+1e-9)

# --- pour le mode enerve : un filtre qui bouge, et une basse ronde
@njit(cache=True)
def _svf(x,fc,q): # un filtre passe-bas qui bouge a chaque instant
    lo=0.;ba=0.;y=np.empty(len(x)); b=np.empty(len(x))
    for i in range(len(x)):
        g=np.tan(np.pi*min(fc[i],18000.)/44100.); k=1/q[i]; a=1/(1+g*(g+k)); h=(x[i]-(g+k)*ba-lo)*a; bp=g*h+ba; ba=g*h+bp; l=g*bp+lo; lo=g*bp+l; y[i]=l; b[i]=bp
    return y,b
def sub(f,d): t=temps(d); return .75*np.tanh(1.25*np.sin(2*np.pi*hz(f)*t))*pente(len(t),.006,.02)

# --- la salle : une reverberation de theatre, et le melange, en boucle parfaite
def salle(d=1.5,graine=5):
    t=temps(d*1.3); o=[]
    for c in range(2):
        n=bruit(len(t),graine+c); g=filtre(n,"low",900)*np.exp(-6.9*t/(d*1.1))*1.5+filtre(n,"band",[900,4200])*np.exp(-6.9*t/d)+filtre(n,"high",4200)*np.exp(-6.9*t/(d*.45))*.6
        g*=np.clip(t/.018,0,1); g=filtre(g,"high",170); m=filtre(g,"band",[250,2500]); o.append(g/np.sqrt((m**2).sum()*SR/2/2250))
    return np.array(o)
class Scene: # la fin de la boucle resonne deja sur son debut
    def __init__(s,duree,boucle=True): s.n=int(round(duree*SR)); s.boucle=boucle; s.sec=np.zeros((2,s.n)); s.env=np.zeros((2,s.n)); s.coups=[]
    def pose(s,t,x,gain=1,cote=0,salle=.25,creuse=False): # cote : -1 a gauche, 1 a droite
        i=int(round(t*SR)); a=(cote+1)*np.pi/4
        if not s.boucle and i+len(x)>s.n: x=x[:max(0,s.n-i)]
        k=(i+np.arange(len(x)))%s.n; st=np.array([np.cos(a),np.sin(a)])[:,None]*x*gain*1.2
        for c in range(2): np.add.at(s.sec[c],k,st[c]); np.add.at(s.env[c],k,st[c]*salle)
    def creuse(s,coups,fond=.35,d=.2): # tout s'efface un instant derriere la grosse caisse
        g=np.ones(s.n)
        for t in coups: i=int(t*SR); m=int(d*SR); k=(i+np.arange(m))%s.n; g[k]=np.minimum(g[k],fond+(1-fond)*(np.arange(m)/m)**1.5)
        h=np.hanning(265); h/=h.sum(); g=np.convolve(np.concatenate([g[-132:],g,g[:132]]),h,"valid") # sans claquement
        s.sec*=g; s.env*=g
    def rendu(s,d=1.5,mouille=1):
        ir=salle(d); o=s.sec.copy()
        for c in range(2):
            y=fftconvolve(s.env[c],ir[c])
            if s.boucle: r=np.zeros(s.n); np.add.at(r,np.arange(len(y))%s.n,y); o[c]+=mouille*r
            else: o[c]+=mouille*y[:s.n]
        return o
def niveau(x): # le volume tel qu'on l'entend, a peu pres : on ignore les graves extremes et les silences
    y=filtre(x.mean(0),"high",120)+.6*filtre(x.mean(0),"high",2000); b=y[:len(y)//4410*4410].reshape(-1,4410); e=np.sqrt((b**2).mean(1)); return 20*np.log10(np.sqrt((e[e>e.max()*.05]**2).mean()))
def maitre(x,cible=-18,chaud=1.,large=1.): # la stereo resserree, au bon volume, puis les cretes arrondies
    m,c=(x[0]+x[1])/2,(x[0]-x[1])/2*large; x=np.array([m+c,m-c])
    k=min(SR,x.shape[1]); x=np.array([filtre(np.concatenate([c[-k:],c]),"high",28)[k:] for c in x]); x*=10**((cible-niveau(x))/20); x=np.tanh(x*chaud)/chaud if chaud>1 else x
    c=np.abs(x).max(); return np.where(np.abs(x)>.7,np.sign(x)*(.7+.27*np.tanh((np.abs(x)-.7)/.27)),x) if c>.7 else x
