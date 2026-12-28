# La carte : des estrades de theatre reliees par des passerelles.  python3 carte.py page.html [jardins] [0..1 : la traversee]
from cadre import *
TPS=float(sys.argv[3]) if len(sys.argv)>3 else 0
doux=lambda t:(lambda u:u*u*(3-2*u))(max(0,min(1,t)))
MARCHE=max(0,min(1,TPS/.7)); LEVER=doux((TPS-.72)/.28)   # il traverse, puis les draps se levent
CAM[:]=[.25*doux(MARCHE)-.2,.25*doux(MARCHE),1.1*doux(MARCHE)]
CIEL.update(haut="#dd6a4e",bas="#ffdc92",soleil=4.0)   # le soleil peint suit le Valet, a droite
LUEURS=[]   # les lanternes allumees
#        x     z    haut  rayon etape       etat
ILES=dict(
 A=(-2.68, 3.5, .60, 1.38,"table",    "ici"),
 B=( 3.29, 3.7, .85, 1.25,"rencontre","perdu"),
 C=(-4.64, 6.8,1.25, 1.22,"peintre",  "choix"),
 D=( -.43, 6.3, .95, 1.29,"table",    "choix"),
 E=( 4.76, 6.7,1.35, 1.20,"auberge",  "perdu"),
 F=(-3.29,10.0,1.80, 1.14,"marchand", "cache"),
 G=( 1.16, 9.2,1.60, 1.14,"rencontre","cache"),
 R=( 4.03,11.3,2.75, 1.48,"",         "chef"))
VOIES=[("0A","fait"),("0B","perdu"),("AC","choix"),("AD","choix"),("BD","perdu"),("BE","perdu"),("CF",""),("DF",""),("DG",""),("EG","perdu"),("FR",""),("GR","")]
NOMS=dict(C="LE PEINTRE",D="LA PARTIE")
def octo(x,z,r): return [(x+r*math.cos(math.pi*(2*i+1)/8),z+r*math.sin(math.pi*(2*i+1)/8)) for i in range(8)]
def poutre(p,q,ep,c): a,b=pt(*p),pt(*q); e=ech(p[1],p[2])*100*ep; d=f"M{a[0]:.1f},{a[1]:.1f} L{b[0]:.1f},{b[1]:.1f}"; return L(d,e+4)+L(d,e,c)
def estrade(n): # un plateau de gazon sur une charpente apparente
    x,z,h,r,t,etat=ILES[n]; b=octo(x,z,r); chef=n=="R"; o=ombre([(p+h*.6,0,q+h*.25) for p,q in b],.3)
    for i in(7,3,4,6,5): # les pans tournes vers la salle, du plus lointain au plus proche
        (p,q),(u,v)=b[i],b[(i+1)%8]; m=(p+u)/2-CAM[0]; nx,nz=(p+u)/2-x,(q+v)/2-z
        if nx*m+nz*((q+v)/2+RECUL-CAM[2])>0: continue
        clair={3:0,4:0,5:0,6:1,7:1}[i]; bois,creme=("#d9a866","#b07d45")[clair],("#f3dfb4","#cba873")[clair]; g=lambda k,y:(p+(u-p)*k,y,q+(v-q)*k)
        if chef: # celle du Valet est habillee de panneaux
            o+=Q([g(0,0),g(1,0),g(1,h),g(0,h)],creme,2.8)
            for y0,y1 in((.2,1.15),(1.32,2.3)): o+=Q([g(.14,y0),g(.86,y0),g(.86,y1),g(.14,y1)],("#c8402f","#96291f")[clair],2.4)
        else:
            o+=Q([g(0,0),g(1,0),g(1,h),g(0,h)],"#2a1a1c",2)+poutre(g(.06,.05),g(.94,h-.2),.085,bois)+poutre(g(.94,.05),g(.06,h-.2),.085,bois)
            o+="".join(poutre(g(k,0),g(k,h-.1),.11,bois) for k in(.03,.97))+poutre(g(0,.06),g(1,.06),.10,bois)
        o+=Q([g(-.02,h-.26),g(1.02,h-.26),g(1.02,h),g(-.02,h)],creme,2.6)+L("M%.1f,%.1f L%.1f,%.1f"%(*pt(*g(.04,h-.13)),*pt(*g(.96,h-.13))),2.2,ORJ)
    o+=Q([(p,h,q) for p,q in b],"#f3dfb4",3)+Q([(p,h+.01,q) for p,q in octo(x,z,r*.9)],"#7d6aa8" if chef else "#83ad55",2)
    return o+F(poly([(p-.05,h+.01,q+.05) for p,q in octo(x,z,r*.74)]),"#fff",.12)
def bout(n,vers): # le point de la rive qui regarde l'autre ile
    if n=="0": return (vers[0]*.42,0,1.15)
    x,z,h,r,*_=ILES[n]; d=math.hypot(vers[0]-x,vers[1]-z); return (x+(vers[0]-x)/d*r*.93,h,z+(vers[1]-z)/d*r*.93)
def centre(n): return (0,.6) if n=="0" else ILES[n][:2]
def passerelle(v,etat,part=1): # part : la longueur de tapis deja deroulee
    p,q=bout(v[0],centre(v[1])),bout(v[1],centre(v[0])); dx,dz=q[0]-p[0],q[2]-p[2]; d=math.hypot(dx,dz); nx,nz=-dz/d,dx/d
    fl=.10*d; f=lambda t,k,up=0:(p[0]+dx*t+nx*k,p[1]+(q[1]-p[1])*t+fl*math.sin(math.pi*t)+up,p[2]+dz*t+nz*k); n=max(5,int(d/.24)); l=.36
    o=F(poly([(a[0]+.25,.02,a[2]) for a in [f(t/8,-l) for t in range(9)]+[f(t/8,l) for t in range(8,-1,-1)]]),"#0d2f3a",.3)
    for i in range(n): a,b=i/n,(i+.84)/n; o+=Q([f(a,-l),f(b,-l),f(b,l),f(a,l)],"#d9a866" if i%2 else "#c9975a",2)
    if etat=="fait": o+=Q([f(part*t/12,-l*.62) for t in range(13)]+[f(part*t/12,l*.62) for t in range(12,-1,-1)],"#c8402f",0)+"".join(L("M"+" L".join("%.1f,%.1f"%pt(*f(part*t/12,s*l*.62)) for t in range(13)),2.6,ORJ) for s in(-1,1))
    for s in(1,-1): # la rambarde de corde
        o+="".join(tige([f(t,s*l),f(t,s*l,.34)],.07,BOIS) for t in(.04,.5,.96))+L("M"+" L".join("%.1f,%.1f"%pt(*f(t/12,s*l,.34-.10*math.sin(2*math.pi*t/12)**2)) for t in range(13)),4.4)+L("M"+" L".join("%.1f,%.1f"%pt(*f(t/12,s*l,.34-.10*math.sin(2*math.pi*t/12)**2)) for t in range(13)),2,"#f0d9a8")
    if etat in("fait","choix"): LUEURS.extend(f(t,s*l,.46) for t in(.04,.96) for s in(-1,1) if not(v=="0A" and t>.5 and s*nx<0))
    if etat=="choix": # une fleche doree dit ou l'on peut aller
        for t in(.22,.5,.78):
            g=lambda u,k:f(t+u/d,k,.03); o+=Q([g(.17,0),g(-.10,.2),g(-.03,0),g(-.10,-.2)],"#ffd13f",2.4)
    return (p[2]+q[2])/2,o
def drap(x,y,z): # ce qu'on ne connait pas encore reste sous un drap
    bas_=[(x+(.56+.05*math.cos(7*t))*math.cos(t),y,z+(.56+.05*math.cos(7*t))*math.sin(t)) for t in(2*math.pi*i/56 for i in range(56))]
    dome=[(x+.36*math.cos(t)*math.cos(p),y+.72+.3*math.sin(p),z+.36*math.sin(t)*math.cos(p)) for p in(0,.4,.8,1.2) for t in(2*math.pi*i/20 for i in range(20))]
    a,b=pt(x+.16,y+1.1,z),pt(x+.3,y,z-.5); d=contour(bas_+dome)
    o=tache(x,y,z,.6)+shaded(d,"#efe6d6","#b9a9bd",f"M{a[0]:.0f},{a[1]-20:.0f} L{b[0]:.0f},{b[1]+30:.0f} h200 V{a[1]-20:.0f}Z",3)
    for u in(-.36,-.12,.14,.36): p,q=pt(x+u*.8,y+.5,z-.42),pt(x+u*1.15,y+.02,z-.52); o+=L(f"M{p[0]:.0f},{p[1]:.0f} L{q[0]:.0f},{q[1]:.0f}",2.2,"#9d8ca6")
    p=pt(x,y+.72,z-.34); return o+T(p[0],p[1]+13,34,"?","#5a3f78")
def drapeau(x,y,z): p,q,r=pt(x,y+1.25,z),pt(x+.62,y+1.05,z),pt(x,y+.82,z); return tige([(x,y,z),(x,y+1.3,z)],.06,BOIS)+P(f"M{p[0]:.0f},{p[1]:.0f} L{q[0]:.0f},{q[1]:.0f} L{r[0]:.0f},{r[1]:.0f}Z","#ffd13f",3)
def dessus(n):
    x,z,h,r,t,etat=ILES[n]
    if etat=="chef": return trone(x,h,z+.1)
    dx,dz=(-.5,.12) if n=="A" else (0,.05); X,Zz=x+dx,z+dz
    o=disque(X,h,Zz,.8,(TEINTE[t],"#3a2a3a"),2.8,.08)+disque(X,h+.08,Zz,.64,("#f7e6bf",),2)+tache(X,h+.08,Zz,.45)+VOLUME[t](X,h+.08,Zz)
    if etat=="cache": return (o if LEVER>0 else "")+(f'<g opacity="{1-LEVER**3:.2f}">{drap(x,h+2.6*LEVER,z+.05)}</g>' if LEVER<1 else "")
    buis=lambda a,b:tache(x+a,h,z+b,.2)+cyl(x+a,h,z+b,.13,.2,"#6b3d22","#c98a5a","#a06a3e",.17,2.2)+boule(x+a,h+.42,z+b,.25,"#5f9142","#3a632c","#79ad55",2.4)
    fond_="".join(buis(a,b) for a,b in {"B":((.86,.55),),"C":((-.82,.6),),"E":((.8,.6),),"D":((.8,.62),),"A":((.62,.85),)}.get(n,()))
    return fond_+o+(drapeau(X-.62,h,Zz+.35) if n=="A" else "")
def chemin_joueur(t): # de l'ile A a l'ile D
    x,z,h,*_=ILES["A"]; X,Z_,H,*_=ILES["D"]; p,q=bout("A",centre("D")),bout("D",centre("A")); d=math.hypot(q[0]-p[0],q[2]-p[2])
    e=[(0,(x+.30,h,z-.45)),(.2,p),(.85,q),(1,(X-.62,H,Z_-.55))]
    for (a,m),(b,n_) in zip(e,e[1:]):
        if t<=b: u=(t-a)/(b-a); w=[k+(l-k)*u for k,l in zip(m,n_)]; w[1]+=.10*d*math.sin(math.pi*u)+.05 if a==.2 else 0; return w,(u if a==.2 else (0 if a<.2 else 1))
def trone(x,y,z):
    bx,by=pt(x,y+.22,z); e=ech(y+1.5,z); int_=[(a,b,z) for a,b in arche(x,y+.22,.8,2.7)]
    return ombre_boite(x-1,x+1,y,.25,z-.5,z+.5)+boite(x-1.02,x+1.02,y,.22,z-.55,z+.5,"#c8402f","#96291f","#6d1c18",3)+planche(arche(x,y+.22,.98,2.9),z,.34,ORJ,"#b97d1c",3.4)+Q(int_,"#7d1f22",3)+clip(poly(int_),G(bx,by,G(-3,-124,valet("malin"),.62),e))
def trace(ps,l,c,o=1): return f'<g opacity="{o}">'+L("M"+" L".join("%.1f,%.1f"%pt(a,.015,b) for a,b in ps),l,c)+"</g>"
def toile_au_sol(): # un parterre de broderie, peint sur une toile clouee au plancher
    X0,X1,Z0,Z1=-6.9,6.9,1.75,12.1; o=Q([(X0,.01,Z0),(X1,.01,Z0),(X1,.01,Z1),(X0,.01,Z1)],"#47743f",3)
    for d,l,c in((.16,5,"#e2cf9a"),(.34,2,"#e2cf9a")): o+=trace([(X0+d,Z0+d),(X1-d,Z0+d),(X1-d,Z1-d),(X0+d,Z1-d),(X0+d,Z0+d)],l,c,.8)
    def volute(x,z,s,k,t0=0): return [(x+s*k*.95*(1-t/22)*math.cos(t*.42+t0),z+k*.95*(1-t/22)*math.sin(t*.42+t0)) for t in range(20)]
    for z in(2.9,5.2,7.5,9.8):
        for s in(-1,1):
            for x,k,t0 in((5.8,.75,1.2),(4.2,.75,0),(2.9,.62,2.4),(1.35,.75,.6)): o+=trace(volute(s*x,z,s,k,t0),7,"#5f9150")+trace(volute(s*x,z,s,k,t0),2.2,"#a9c77c",.7)
    for a in range(21): o+=(lambda p:dot(p[0],p[1],2.4,ORJ))(pt(X0+.05+(X1-X0-.1)*a/20,.02,Z0+.06))
    return o
# ---- montage
o=fond(); B=12.3
o+=Q([(-9.5,0,-.5),(9.5,0,-.5),(9.5,0,B),(-9.5,0,B)],"#a86f42",4)
for i in range(-19,20): a,b=pt(i*.5,0,-.5),pt(i*.5,0,B); o+=L(f"M{a[0]:.0f},{a[1]:.0f} L{b[0]:.0f},{b[1]:.0f}",1.8,"#6f4526")
o+=toile_au_sol()+tapis(0,[(0,-.5),(0,.1),(-.35,.65),(-.92,1.15)],.24)
plan=[]
for n in ILES: x,z,h,r,*_=ILES[n]; plan.append((z-r*.95,estrade(n)+dessus(n)))
(JX,JY,JZ),PART=chemin_joueur(MARCHE)
def rang(v,e): return passerelle(v,"fait",PART) if v=="AD" and TPS>0 else passerelle(v,"choix") if v in("DF","DG") and LEVER>.6 else passerelle(v,"" if TPS>0 and e=="choix" else e)
plan+=[rang(v,e) for v,e in VOIES]
o+="".join(s for _,s in sorted(plan,key=lambda t:-t[0]))
# la lumiere du theatre dit ou l'on en est : tout le reste est dans la penombre
ch=[(ILES[n][0],ILES[n][2],ILES[n][1],k) for n,k in (("C",1-doux(MARCHE*2)),("D",1-.5*doux(MARCHE)),("F",LEVER),("G",LEVER))]
def sil(n): # l'estrade, puis son drap (ou l'objet decouvert)
    x,z,h,r=ILES[n][:4]; q=octo(x,z,r); d=[(x+.58*math.cos(t),h,z+.05+.58*math.sin(t)) for t in range(7)]+[(x+.33*math.cos(t),h+1.0,z+.05+.33*math.sin(t)) for t in range(7)]
    return [(contour([(a,y,b) for a,b in q for y in(0,h)]),AMBIANCE,1),(contour([(a,b+2.6*LEVER,c) for a,b,c in d]),AMBIANCE,1-LEVER)]
X,Zr,Hr=ILES["R"][:3]; omb=sil("F")+sil("G")+[(contour([(p,y,q) for p,q in octo(X,Zr,ILES["R"][3]) for y in(0,Hr)]),"#b9a3c4",1),(contour([(p,Hr+.1,q) for p,q in octo(X,Zr,1.3)]+[(X+a,Hr+b,Zr) for a,b in arche(0,.2,1.0,2.9)]),"#fff1d6",1)]
o+=eclairage((JX,JY,JZ),ch,omb,LUEURS,poly([(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)]),(CIEL["soleil"],4.9,B),bas=708)
o+="".join(lanterne(*p) for p in LUEURS)+"".join(halo(*pt(*p),46) for p in LUEURS)+poussiere(JX,JY,JZ)
mur=0<MARCHE<1; k=math.sin(TPS*34) if mur else 0
o+=tache(JX,JY,JZ,.42)+sprite(JX,JY+.07*abs(k),JZ,G(0,0,villageois(mur,k),1,3*k),.92)
noms=NOMS if TPS==0 else dict(F="LE MARCHAND",G="LA RENCONTRE") if LEVER==1 else {}
for n,t in noms.items(): x,z,h,r,*_=ILES[n]; a,b=pt(x,h+{"table":.75,"peintre":1.6}.get(ILES[n][4],1.75),z+.1); o+=ruban(a+dict(F=-34,G=34).get(n,0),b-24,t,13.5)
fin(o+devant())
