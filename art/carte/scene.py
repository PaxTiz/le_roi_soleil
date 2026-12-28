# Une scene de theatre vue du balcon : vraie projection plongeante, volumes eclaires par la gauche, ombres portees.
from base import *
PHI=math.radians(43); HAUT,RECUL,FOC=18.78,16.98,1549; CX0,CY0=620,587   # loin et zoome : les verticales restent presque droites
co,si=math.cos(PHI),math.sin(PHI)
CAM=[0,0,0]   # de combien la camera a suivi le joueur
def prof(y,z): return -(y-CAM[1]-HAUT)*si+(z-CAM[2]+RECUL)*co
def pt(x,y,z):
    d=prof(y,z); v=(y-CAM[1]-HAUT)*co+(z-CAM[2]+RECUL)*si
    return CX0+FOC*(x-CAM[0])/d, CY0-FOC*v/d
def ech(y,z): return FOC/prof(y,z)/100   # 100 unites de dessin = 1 unite du monde
def poly(ps): return "M"+" L".join(f"{x:.1f},{y:.1f}" for x,y in (pt(*p) for p in ps))+"Z"
def Q(ps,f,w=2.6): return P(poly(ps),f,w) if w else F(poly(ps),f)
def ombre(ps,o=.26): return F(poly(ps),"#120a1c",o)
def boite(x0,x1,y,h,z0,z1,dessus,face,cote,w=2.6): # un volume : dessus clair, face moyenne, cote sombre
    o=Q([(x0,y+h,z0),(x1,y+h,z0),(x1,y+h,z1),(x0,y+h,z1)],dessus,w)
    if x0>CAM[0]+.02: o=Q([(x0,y,z0),(x0,y,z1),(x0,y+h,z1),(x0,y+h,z0)],cote,w)+o
    if x1<CAM[0]-.02: o=Q([(x1,y,z0),(x1,y,z1),(x1,y+h,z1),(x1,y+h,z0)],cote,w)+o
    return o+Q([(x0,y,z0),(x1,y,z0),(x1,y+h,z0),(x0,y+h,z0)],face,w)
def ombre_boite(x0,x1,y,h,z0,z1): d=h*.75; return ombre([(x0,y,z0),(x1,y,z0),(x1+d,y,z0+d*.35),(x1+d,y,z1+d*.35),(x0+d,y,z1+d*.35),(x0,y,z1)])
def sprite(x,y,z,o,k=1): 
    a,b=pt(x,y,z); return G(a,b,o,k*ech(y,z))
def tache(x,y,z,r=.42): # l'ombre au pied d'un personnage
    a,b=pt(x+r*.35,y,z+.03); e=ech(y,z)*100; return f'<ellipse cx="{a:.1f}" cy="{b:.1f}" rx="{r*e*1.15:.1f}" ry="{r*e*.62:.1f}" fill="#120a1c" opacity=".3"/>'
def disque(x,y,z,r,f,w=2.6,ep=0): # un disque pose au sol, avec une epaisseur
    c=[(x+r*math.cos(a*math.pi/18),y+ep,z+r*math.sin(a*math.pi/18)) for a in range(36)]
    if not ep: return Q(c,f[0],w)
    b=[(x+r*math.cos(a*math.pi/18),y,z+r*math.sin(a*math.pi/18)) for a in range(18,37)]; h=[(p[0],y+ep,p[2]) for p in reversed(b)]
    return Q(b+h,f[1],w)+Q(c,f[0],w)
def escalier(x,y,dy,zbord,larg=.62,n=5,prof_=1.0,pierre=("#f3dfb4","#cba873","#9c7a4e")):
    o=ombre([(x+larg,y,zbord-prof_),(x+larg+dy*.7,y,zbord-prof_*.7),(x+larg+dy*.7,y,zbord),(x+larg,y,zbord)])
    for i in range(n-1,-1,-1):
        z0=zbord-prof_+prof_*i/n; o+=""
    for i in range(n):
        j=n-1-i; z0=zbord-prof_+prof_*j/n; hh=dy*(j+1)/n
        o+=boite(x-larg,x+larg,y,hh,z0,z0+prof_/n,pierre[0],pierre[1],pierre[2],2)+Q([(x-larg*.62,y+hh,z0),(x+larg*.62,y+hh,z0),(x+larg*.62,y+hh,z0+prof_/n),(x-larg*.62,y+hh,z0+prof_/n)],"#c8402f",0)+Q([(x-larg*.62,y+hh-dy/n,z0),(x+larg*.62,y+hh-dy/n,z0),(x+larg*.62,y+hh,z0),(x-larg*.62,y+hh,z0)],"#96291f",0)
    return o
def tapis(y,pts,l=.38): # le chemin : un tapis rouge borde d'or
    def cote(l):
        g,d=[],[]
        for i,(x,z) in enumerate(pts):
            a=pts[max(i-1,0)]; b=pts[min(i+1,len(pts)-1)]; tx,tz=b[0]-a[0],b[1]-a[1]; n=math.hypot(tx,tz) or 1
            g.append((x-tz/n*l,y,z+tx/n*l)); d.append((x+tz/n*l,y,z-tx/n*l))
        return g+d[::-1]
    return F(poly(cote(l+.06)),"#e6a92f")+F(poly(cote(l)),"#c8402f")
def courbe(a,b,n=14): # part et arrive dans l'axe de la scene
    return [(a[0]+(b[0]-a[0])*(t*t*(3-2*t)),a[1]+(b[1]-a[1])*t) for t in(i/n for i in range(n+1))]
def balustrade(x0,x1,y,z,c=("#fbeecb","#e2c48d","#b08d5a")):
    o=ombre([(x0,y,z+.12),(x1,y,z+.12),(x1+.35,y,z+.34),(x0+.35,y,z+.34)],.2)
    n=max(2,int((x1-x0)/.3))
    for i in range(n+1):
        x=x0+.08+(x1-x0-.16)*i/n; o+=boite(x-.045,x+.045,y,.34,z,z+.08,c[0],c[1],c[2],1.6)
    return o+boite(x0,x1,y+.34,.1,z-.03,z+.13,c[0],c[1],c[2],2.2)
# ---- le joueur (base au point 0,0 ; 100 = 1 unite)
def villageois(dos=False,pas=0): # pas : -1..1, le pied leve
    g,d=12*max(0,pas),12*max(0,-pas)
    o=G(0,-g,P("M-22,-34 L-24,-6 H-4 L-2,-34Z","#8a6a48",5)+P("M-30,-8 Q-30,4 -4,2 V-10 H-24Z","#c99a5b",4.5))+G(0,-d,P("M22,-34 L24,-6 H4 L2,-34Z","#6f5338",5)+P("M30,-8 Q30,4 4,2 V-10 H24Z","#a87c44",4.5))
    # le baluchon sur l'epaule
    o+=L("M30,-62 L66,-150",10)+L("M30,-62 L66,-150",5,"#c99a5b")+shaded("M50,-146 Q36,-190 66,-196 Q104,-196 96,-160 Q88,-136 62,-140Z","#c8402f","#96291f","M74,-200 V-130 H110 V-200Z",5)+dot(64,-172,5,BLANC)+dot(80,-158,5,BLANC)+P("M60,-142 L48,-128 L66,-132 L72,-120 L76,-140Z","#c8402f",4)
    o+=shaded("M-34,-30 Q-40,-88 -22,-98 H22 Q40,-88 34,-30Z","#f0e2c4","#cdb98f","M10,-100 V-24 H44 V-100Z",5)+shaded("M-34,-30 Q-40,-88 -22,-98 L-8,-94 L-12,-28Z","#5d7a34","#44592a","M-14,-100 V-20 H0 V-100Z",5)+P("M34,-30 Q40,-88 22,-98 L8,-94 L12,-28Z","#44592a",5)+P("M-34,-40 H34 V-28 H-34Z","#6b4630",4)
    o+=P("M-30,-86 Q-54,-66 -46,-42 L-32,-46 Q-34,-60 -24,-68Z","#f0e2c4",5)+C(-40,-40,9,"#f2c6a2",4.5)+P("M28,-88 Q48,-82 44,-66 L30,-62Z","#cdb98f",5)+C(38,-66,9,"#f2c6a2",4.5)
    peau,om="#f2c6a2","#d99f78"
    if dos: # vu de dos, quand il monte
        o+=shaded("M-34,-30 Q-40,-88 -22,-98 H22 Q40,-88 34,-30Z","#5d7a34","#44592a","M10,-100 V-24 H44 V-100Z",5)+L("M0,-94 V-32",3.5,"#44592a")+P("M-34,-40 H34 V-28 H-34Z","#6b4630",4)
        o+=E(-42,-138,9,12,peau,5)+E(42,-138,9,12,om,5)+shaded("M-42,-150 Q-42,-184 0,-184 Q42,-184 42,-150 Q42,-92 2,-92 Q-40,-92 -42,-150Z",peau,om,"M20,-190 Q30,-120 0,-88 H50 V-190Z",5.5)
        o+=shaded("M-42,-170 H42 Q46,-128 32,-112 L22,-120 L12,-106 L0,-116 L-12,-106 L-22,-120 L-32,-112 Q-46,-128 -42,-170Z","#8a5434","#6b3d22","M14,-180 V-100 H50 V-180Z",5)
        o+=G(-8,6,L("M30,-62 L66,-150",10)+L("M30,-62 L66,-150",5,"#c99a5b")+shaded("M50,-146 Q36,-190 66,-196 Q104,-196 96,-160 Q88,-136 62,-140Z","#c8402f","#96291f","M74,-200 V-130 H110 V-200Z",5)+dot(64,-172,5,BLANC)+dot(80,-158,5,BLANC))
        return o+P("M-74,-160 Q-40,-184 0,-182 Q42,-184 76,-160 Q40,-146 0,-146 Q-40,-146 -74,-160Z","#e2bc62",5)+shaded("M-38,-166 Q-38,-222 0,-224 Q40,-222 40,-166 Q0,-156 -38,-166Z","#f0cf7a","#c99a45","M10,-230 Q20,-190 16,-150 H50 V-230Z",5)+P("M-38,-176 Q0,-166 40,-176 L40,-164 Q0,-154 -38,-164Z","#c8402f",4)
    o+=E(-42,-138,9,12,peau,5)+E(42,-138,9,12,om,5)+shaded("M-42,-150 Q-42,-184 0,-184 Q42,-184 42,-150 Q42,-92 2,-92 Q-40,-92 -42,-150Z",peau,om,"M20,-190 Q30,-120 0,-88 H50 V-190Z",5.5)
    o+=E(-15,-144,13,15,"#fff",4.5)+E(17,-144,14,17,"#fff",4.5)+dot(-11,-142,5)+dot(20,-143,5)+L("M-30,-166 Q-18,-172 -6,-164 M8,-168 Q20,-176 32,-166",5)+P("M2,-138 Q-10,-122 0,-118 Q10,-116 12,-124",peau,4.5)+P("M-20,-112 Q4,-104 26,-116 Q22,-96 4,-96 Q-14,-96 -20,-112Z","#5c1a22",4.5)+F("M-13,-110 Q4,-104 20,-112 L18,-106 Q4,-100 -10,-105Z","#fff")
    # le chapeau de paille
    return o+P("M-74,-160 Q-40,-184 0,-182 Q42,-184 76,-160 Q40,-172 0,-171 Q-40,-172 -74,-160Z","#e2bc62",5)+shaded("M-38,-176 Q-38,-222 0,-224 Q40,-222 40,-176 Q0,-184 -38,-176Z","#f0cf7a","#c99a45","M10,-230 Q20,-190 16,-170 H50 V-230Z",5)+P("M-39,-184 Q0,-194 41,-184 L40,-175 Q0,-184 -38,-175Z","#c8402f",4)
