# Les objets du decor, tous construits dans la meme perspective que la scene (y : hauteur, z : profondeur).
from scene import *
import scene
def cercle(x,y,z,r,n=36): return [(x+r*math.cos(2*math.pi*i/n),y,z+r*math.sin(2*math.pi*i/n)) for i in range(n)]
def contour(ps): # le contour d'un volume rond : l'enveloppe de ses points a l'ecran
    p=sorted(set((round(a,2),round(b,2)) for a,b in (pt(*q) for q in ps)))
    def moitie(p):
        h=[]
        for c in p:
            while len(h)>1 and (h[-1][0]-h[-2][0])*(c[1]-h[-2][1])-(h[-1][1]-h[-2][1])*(c[0]-h[-2][0])<=0: h.pop()
            h.append(c)
        return h[:-1]
    return "M"+" L".join(f"{a:.1f},{b:.1f}" for a,b in moitie(p)+moitie(p[::-1]))+"Z"
def cyl(x,y,z,r,h,dessus,face,fonce,r2=None,w=2.6): # r2 : le rayon du haut
    r2=r if r2 is None else r2; a,b=pt(x+r*.3,y-.3,z-r),pt(x+r2*.3,y+h,z-r2)
    ombre_=f"M{b[0]:.1f},{b[1]-60:.1f} L{b[0]:.1f},{b[1]:.1f} L{a[0]:.1f},{a[1]:.1f} H{a[0]+400:.0f} V{b[1]-60:.1f}Z"
    return shaded(contour(cercle(x,y,z,r)+cercle(x,y+h,z,r2)),face,fonce,ombre_,w)+(Q(cercle(x,y+h,z,r2),dessus,w) if r2>.02 else "")
def boule(x,y,z,r,c,fonce,clair=None,w=2.8):
    a,b=pt(x,y,z); R=r*ech(y,z)*100; d=f"M{a-R:.1f},{b:.1f} a{R:.1f},{R:.1f} 0 0 1 {2*R:.1f},0 a{R:.1f},{R:.1f} 0 0 1 {-2*R:.1f},0Z"
    lune=f"M{a+R*.62:.1f},{b-R*1.1:.1f} Q{a+R*.75:.1f},{b+R*.55:.1f} {a-R*.95:.1f},{b+R*.62:.1f} V{b+R*1.2:.1f} H{a+R*1.2:.1f} V{b-R*1.1:.1f}Z"
    return shaded(d,c,fonce,lune,w)+(clip(d,f'<ellipse cx="{a-R*.3:.1f}" cy="{b-R*.45:.1f}" rx="{R*.42:.1f}" ry="{R*.3:.1f}" fill="{clair}"/>') if clair else "")
def tige(ps,ep,c): # une barre ronde, d'un point a l'autre
    d="M"+" L".join("%.1f,%.1f"%pt(*p) for p in ps); e=ech(*ps[0][1:])*100*ep
    return L(d,e+4.6)+L(d,e,c)
def face(x0,x1,y0,y1,z,c,w=2.2): return Q([(x0,y0,z),(x1,y0,z),(x1,y1,z),(x0,y1,z)],c,w)
def arche(x,y,l,h,n=12): return [(x-l,y)]+[(x+l,y)]+[(x+l*math.cos(math.pi*i/n),y+h-l+l*math.sin(math.pi*i/n)) for i in range(n+1)]
def planche(ps,z,ep,c,tranche,w=2.8): # une forme decoupee et epaisse : (x,y) en liste
    o=""; m=len(ps); bords=[]
    for i in range(m):
        (a,b),(d,e)=ps[i],ps[(i+1)%m]
        if abs(a-d)+abs(b-e)>1e-6: o+=Q([(a,b,z),(d,e,z),(d,e,z+ep),(a,b,z+ep)],tranche,0).replace("/>",f' stroke="{tranche}" stroke-width="1"/>') 
    return P(contour([(a,b,z) for a,b in ps]+[(a,b,z+ep) for a,b in ps]),tranche,w)+Q([(a,b,z) for a,b in ps],c,w)
def flamme(x,y,z,k=.5): return sprite(x,y,z,P("M0,-46 Q17,-22 0,-3 Q-17,-22 0,-46Z","#ffd13f",5),k)
def lueur(x,y,z,r=60): a,b=pt(x,y,z); return f'<circle cx="{a:.0f}" cy="{b:.0f}" r="{r}" fill="url(#halo)" opacity=".7"/>'
# ---- etapes
BOIS,BOIS2="#8a5434","#6b3d22"
def gueridon(x,y,z,tapis_,bord):
    o="".join(tige([(x+a,y,z+b),(x+a*.8,y+.5,z+b*.8)],.07,BOIS) for a,b in((-.3,.3),(.3,.3),(-.34,-.26),(.34,-.26)))
    return o+cyl(x,y+.48,z,.56,.1,bord,BOIS,BOIS2)+Q(cercle(x,y+.58,z,.48),tapis_,1.8)
def carte_posee(x,y,z,a,c,point=None):
    ca,sa=math.cos(a),math.sin(a); r=lambda u,v:(x+u*ca-v*sa,y,z+u*sa+v*ca)
    o=Q([r(-.11,-.16),r(.11,-.16),r(.11,.16),r(-.11,.16)],c,2)
    return o+(F(poly([r(.05*math.cos(t),.05*math.sin(t)) for t in(i*math.pi/6 for i in range(12))]),point) if point else "")
def v_table(x,y,z): return gueridon(x,y,z,"#2f7d5b","#c99a5b")+carte_posee(x-.17,y+.59,z+.03,.25,"#8f2f3c",ORJ)+carte_posee(x+.17,y+.59,z-.04,-.2,BLANC,ROUGE)
def v_souper(x,y,z):
    d=[(x+.32*math.cos(t)*math.cos(p),y+.6+.32*math.sin(p),z+.32*math.sin(t)*math.cos(p)) for p in(i*math.pi/16 for i in range(9)) for t in(j*math.pi/16 for j in range(32))]
    a,b=pt(x+.08,y+.6,z); return gueridon(x,y,z,BLANC,"#e2c48d")+Q(cercle(x,y+.59,z,.42),"#cfd6da",2)+shaded(contour(d),"#eef1f5","#aeb6c4",f"M{a:.0f},{b-70:.0f} Q{a+14:.0f},{b-10:.0f} {a-6:.0f},{b+40:.0f} H{a+80:.0f} V{b-70:.0f}Z",2.6)+boule(x,y+.96,z,.06,ORJ,"#b97d1c",w=2.2)
def v_peintre(x,y,z):
    o=tige([(x,y,z+.5),(x,y+1.35,z+.12)],.06,BOIS)+planche([(x-.42,y+.42),(x+.42,y+.42),(x+.42,y+1.42),(x-.42,y+1.42)],z,.09,ORJ,"#b97d1c")+face(x-.32,x+.32,y+.52,y+1.32,z,"#8fbcd0",2)
    a=[(x+.25*math.cos(t),y+.52+.3*math.sin(t),z) for t in(i*math.pi/12 for i in range(13))]; h=[(x+.14*math.cos(t),y+1.0+.17*math.sin(t),z) for t in(i*math.pi/10 for i in range(20))]
    o+=Q(a,ROUGE,1.8)+Q(h,"#f2c6a2",1.8)
    return o+"".join(tige([(x+s*.36,y,z-.22),(x+s*.2,y+.42,z-.03)],.06,BOIS) for s in(-1,1))+boite(x-.44,x+.44,y+.36,.07,z-.09,z+.03,"#c99a5b",BOIS,BOIS2,2)
def rayures(x0,x1,n,f): return "".join(f(x0+(x1-x0)*i/n,x0+(x1-x0)*(i+1)/n,i) for i in range(n))
def v_marchand(x,y,z):
    c=lambda i:ORJ if i%2 else BLANC
    o="".join(tige([(x+s*.54,y,z+.42),(x+s*.54,y+1.42,z+.42)],.06,BOIS) for s in(-1,1))+boite(x-.58,x+.58,y,.5,z-.3,z+.3,"#c99a5b",BOIS,BOIS2)
    o+="".join(boule(x+a,y+.58,z+b,.1,*k,w=2) for a,b,k in((-.36,.1,("#c8402f","#96291f")),(-.12,.12,(ORJ,"#b97d1c")),(.12,.1,("#6fa04b","#4c7a37")),(.36,.12,("#c8402f","#96291f")),(-.24,-.12,("#6fa04b","#4c7a37")),(0,-.12,("#c8402f","#96291f")),(.24,-.12,(ORJ,"#b97d1c"))))
    o+=rayures(x-.66,x+.66,6,lambda a,b,i:Q([(a,y+1.28,z+.1),(b,y+1.28,z+.1),(b,y+1.5,z+.62),(a,y+1.5,z+.62)],c(i),2.2)+Q([(a,y+1.28,z+.1),(b,y+1.28,z+.1),(b,y+1.14,z+.1),((a+b)/2,y+1.08,z+.1),(a,y+1.14,z+.1)],c(i),2.2))
    return o+"".join(tige([(x+s*.6,y,z+.08),(x+s*.6,y+1.2,z+.08)],.05,BOIS) for s in(-1,1))
def v_rencontre(x,y,z):
    o=boite(x-.52,x+.52,y,1.5,z-.22,z+.3,VIOLET,VIOLET,"#4b3d8c")+face(x-.4,x+.4,y+.68,y+1.3,z-.22,"#1c1826")+face(x-.46,x+.46,y+.12,y+.5,z-.22,"#5a4aa0",1.8)
    a,b=pt(x,y+.97,z-.22); o+=G(a,b,ICONE["rencontre"],1.15*ech(y+.97,z))
    c=lambda i:ROUGE if i%2 else ORJ
    return o+rayures(x-.58,x+.58,6,lambda a,b,i:Q([(a,y+1.5,z-.3),(b,y+1.5,z-.3),(b,y+1.5,z+.34),(a,y+1.5,z+.34)],c(i),2)+Q([(a,y+1.5,z-.3),(b,y+1.5,z-.3),(b,y+1.38,z-.3),((a+b)/2,y+1.3,z-.3),(a,y+1.38,z-.3)],c(i),2))
def v_puits(x,y,z):
    o=cyl(x,y,z,.5,.42,"#c3c8d3","#a9aebb","#7d8294")+Q(cercle(x,y+.42,z,.36),"#23506a",2.2)
    o+="".join(tige([(x+s*.44,y+.4,z),(x+s*.44,y+1.25,z)],.07,BOIS) for s in(-1,1))+tige([(x-.44,y+1.0,z),(x+.44,y+1.0,z)],.05,"#c99a5b")
    return o+Q([(x-.6,y+1.2,z+.34),(x+.6,y+1.2,z+.34),(x+.6,y+1.5,z+.04),(x-.6,y+1.5,z+.04)],"#d98f56",2.6)+Q([(x-.6,y+1.2,z-.26),(x+.6,y+1.2,z-.26),(x+.6,y+1.5,z+.04),(x-.6,y+1.5,z+.04)],"#b06a3b",2.6)
VOLUME=dict(table=v_table,auberge=v_souper,peintre=v_peintre,marchand=v_marchand,rencontre=v_rencontre,puits=v_puits)
# ---- decor
def cone_en_pot(x,y,z): return tache(x,y,z,.36)+cyl(x,y,z,.2,.26,"#6b3d22","#c98a5a","#a06a3e",.25,2.4)+cyl(x,y+.26,z,.36,1.35,"","#5f9142","#3a632c",.001)
def chandelier(x,y,z):
    o=lueur(x,y+1.5,z)+tache(x,y,z,.26)+cyl(x,y,z,.24,.07,ORJ,"#b97d1c","#8a5a14",w=2.2)+tige([(x,y,z),(x,y+1.05,z)],.07,ORJ)+tige([(x-.34,y+1.15,z),(x-.2,y+1.0,z),(x+.2,y+1.0,z),(x+.34,y+1.15,z)],.05,ORJ)
    return o+"".join(cyl(x+u,y+1.1,z,.055,.3,BLANC,BLANC,"#e2c48d",w=2)+flamme(x+u,y+1.42,z) for u in(-.34,0,.34))
def oranger(x,z,c,fonce,clair): # un arbre rond dans sa caisse de bois, comme a l'orangerie
    r=.84; o=ombre(cercle(x+1.25,0,z+.55,r*.95),.2)+ombre_boite(x-.46,x+.46,0,.8,z-.46,z+.46)
    o+=boite(x-.46,x+.46,0,.8,z-.46,z+.46,"#5a3620","#fbeecb","#c9a56a")+face(x-.34,x+.34,.12,.66,z-.46,"#eed9ae",1.8)
    o+="".join(boule(x+a*.46,.88,z+b*.46,.08,ORJ,"#b97d1c",w=2) for b in(1,-1) for a in(-1,1))
    o+=tige([(x,.75,z),(x,1.7,z)],.16,BOIS)+boule(x,2.3,z,r,c,fonce,clair,3.2); a,b=pt(x,2.3,z); R=r*ech(2.3,z)*100
    return o+"".join(L(f"M{a+u*R:.1f},{b+v*R:.1f} q{R*.09:.1f},{R*.11:.1f} {R*.18:.1f},0 q{R*.09:.1f},{R*.11:.1f} {R*.18:.1f},0",2.8,fonce) for u,v in((-.62,-.05),(-.1,-.5),(-.3,.28),(.12,-.1)))
def pilier(x,z): # un vrai pilier carre, avec son miroir
    c=("#fbeecb","#eed9ae","#b6925c"); o=ombre_boite(x-.5,x+.5,0,2.4,z-.5,z+.5)
    o+=boite(x-.56,x+.56,0,.3,z-.56,z+.56,*c)+boite(x-.44,x+.44,.3,2.5,z-.44,z+.44,*c)
    o+=Q([(a,b,z-.44) for a,b in arche(x,.6,.32,1.95)],ORJ,2.4)+Q([(a,b,z-.44) for a,b in arche(x,.7,.23,1.76)],"#8fa8dc",2)
    for a,b in(((-.12,1.3),(.1,1.75)),((-.12,1.05),(.14,1.55))): p,q=pt(x+a[0],a[1],z-.44),pt(x+b[0],b[1],z-.44); o+=L(f"M{p[0]:.1f},{p[1]:.1f} L{q[0]:.1f},{q[1]:.1f}",2.6,"#dfe8fb")
    return o+boite(x-.56,x+.56,2.8,.28,z-.56,z+.56,*c)+boule(x,3.3,z,.26,ORJ,"#b97d1c","#ffd98a",2.6)
def jet(x,y,z):
    o=cyl(x,y,z,.1,.5,"#fbeecb","#e2c48d","#b08d5a",w=2)+cyl(x,y+.5,z,.12,.1,"#4fa3ab","#fbeecb","#c9a56a",.34,2.2)
    arcs=["M"+" L".join("%.1f,%.1f"%pt(x+.56*t*math.cos(a),y+.62+1.5*t-2.1*t*t,z+.56*t*math.sin(a)) for t in(i/10 for i in range(11))) for a in(2.4,.75,3.9,5.5)]
    return o+"".join(L(d,6)+L(d,3,"#e8f7f7") for d in arcs)
