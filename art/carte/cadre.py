# Le theatre autour de la carte : la toile de fond, puis la rampe de bougies, les rideaux et la bourse.
from lumiere import *
SALON=len(sys.argv)>2 and sys.argv[2]=="salons"
CIEL=dict(haut="#e8794a",bas="#ffdc92",nuage="#fff6dc",vitres="#a8743f",mur="#f0d6a0",toit="#5b6a94",soleil=0,nuit=False)
def bouquet(x,y,r,c,n=14): # un feu d'artifice
    o=""
    for i in range(n):
        a=2*math.pi*i/n; k=r*(1 if i%2 else .72); o+=L(f"M{x+math.cos(a)*r*.25:.0f},{y+math.sin(a)*r*.25:.0f} L{x+math.cos(a)*k:.0f},{y+math.sin(a)*k:.0f}",3.4,c)+dot(x+math.cos(a)*(k+7),y+math.sin(a)*(k+7),3.6,c)
    return o
def fond():
    o=f'''<defs><radialGradient id="halo"><stop stop-color="#ffd98a" stop-opacity=".75"/><stop offset="1" stop-color="#ffd98a" stop-opacity="0"/></radialGradient>
<linearGradient id="toile" x1="0" y1="0" x2="0" y2="1"><stop stop-color="{"#1c2350" if SALON else CIEL["haut"]}"/><stop offset="1" stop-color="{"#6a5aa8" if SALON else CIEL["bas"]}"/></linearGradient>
<linearGradient id="pli" x1="0" y1="0" x2="1" y2="0" spreadMethod="repeat"><stop stop-color="#7d1f22"/><stop offset=".45" stop-color="#c13a30"/><stop offset="1" stop-color="#7d1f22"/></linearGradient>
<radialGradient id="salle" cx=".5" cy=".5" r=".72"><stop offset=".62" stop-color="#0d0714" stop-opacity="0"/><stop offset="1" stop-color="#0d0714" stop-opacity=".78"/></radialGradient>
</defs><rect width="1240" height="780" fill="#1d1226"/>'''
    # la toile de fond, tendue sur son cadre
    B=12.3; o+=Q([(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)],"url(#toile)",4)
    TOILE=poly([(-6.6,0,B),(6.6,0,B),(6.6,9,B),(-6.6,9,B)])
    def soleil_peint(): return "".join(G(0,0,P(f"M-9,-40 L0,{-74 if a%30==0 else -60} L9,-40Z",ORJ,3),1,a) for a in range(0,360,15))+C(0,0,44,"#f2bd4a",5)
    x,y=pt(CIEL["soleil"],4.9,B); o+=f'<clipPath id="tf"><path d="{TOILE}"/></clipPath><g clip-path="url(#tf)">'
    if SALON: # une nuit peinte, derriere les fenetres du salon
        for X,YY in((-5.2,5.4),(-3.9,4.6),(-2.6,5.6),(3.0,5.5),(4.2,4.5),(5.6,5.3)): a,b=pt(X,YY,B); o+=G(a,b,F("M0,-10 L2.5,-2.5 10,0 2.5,2.5 0,10 -2.5,2.5 -10,0 -2.5,-2.5Z","#fff1c0"),1.1)
        a,b=pt(-3.0,5.0,B); o+=C(a,b,26,"#f3e7b8",4)+dot(a-8,b-6,5,"#d8c98f")+dot(a+8,b+8,4,"#d8c98f")
        for X in range(-6,7,2): o+=Q([(X-.12,0,B-.02),(X+.12,0,B-.02),(X+.12,9,B-.02),(X-.12,9,B-.02)],ORJ,3)
        for h in(1.6,3.6,5.6,7.6): o+=Q([(-6.6,h,B-.02),(6.6,h,B-.02),(6.6,h+.12,B-.02),(-6.6,h+.12,B-.02)],ORJ,2.5)
    else:
        o+=G(x,y,rayons(0,0,18,"#fff1c0",CIEL.get("rayons",.3))+soleil_peint())
        if CIEL["nuit"]:
            for X,H,r,col in((-4.6,5.6,44,"#ff8f6b"),(-2.3,4.4,34,"#ffd98a"),(-.4,6.0,40,"#9fd3e8")): a,b=pt(X,H,B); o+=bouquet(a,b,r,col)
            for X,H in((-5.8,4.2),(-3.4,6.4),(-1.3,5.2),(.9,4.8),(5.9,5.6),(5.6,3.7),(1.3,6.6)): a,b=pt(X,H,B); o+=dot(a,b,2.6,"#fff1c0")
        for s in(-1,1): # le chateau, peint au bas de la toile
            R=lambda x0,x1,y0,y1,f,w=2.4:Q([(s*x0,y0,B-.01),(s*x1,y0,B-.01),(s*x1,y1,B-.01),(s*x0,y1,B-.01)],f,w)
            o+=R(-1,7,0,.55,"#7f9a55",2)+R(1.2,5.4,.4,1.75,CIEL["mur"])+Q([(s*1.2,1.75,B-.01),(s*5.4,1.75,B-.01),(s*5.1,2.3,B-.01),(s*1.2,2.3,B-.01)],CIEL["toit"],2.4)+"".join(R(1.5+i*.55,1.72+i*.55,.75,1.4,CIEL["vitres"],1.4) for i in range(7))
        if CIEL["soleil"]: # le corps central, visible quand le Valet n'est plus devant
            r=lambda x0,x1,y0,y1,f,w=2.4:Q([(x0,y0,B-.01),(x1,y0,B-.01),(x1,y1,B-.01),(x0,y1,B-.01)],f,w)
            o+=r(-1.35,1.35,.4,2.1,CIEL["mur"])+Q([(-1.5,2.1,B-.01),(1.5,2.1,B-.01),(1.1,2.85,B-.01),(-1.1,2.85,B-.01)],CIEL["toit"],2.4)+"".join(r(u-.13,u+.13,.8,1.65,CIEL["vitres"],1.4) for u in(-.95,-.48,.48,.95))+r(-.2,.2,.4,1.5,CIEL["vitres"],1.4)
        for xx,yy,k in((-4.6,3.9,.8),((.2 if CIEL["soleil"] else 4.5),4.6 if CIEL["soleil"] else 4.3,.9)): a,b=pt(xx,yy,B); o+=G(a,b,F("M-90,0 Q-86,-26 -52,-24 Q-40,-52 -4,-42 Q30,-62 50,-28 Q88,-28 90,0Z",CIEL["nuage"],.85),k) if not CIEL["nuit"] else ""
    o+='</g>'
    return o
def devant():
    CAM[:]=[0,0,0]; o=""   # la rampe et le cadre ne bougent pas
    # le bord de scene et sa rampe de bougies
    bas=pt(0,0,-.5)[1]; o+=f'<rect y="{bas:.0f}" width="1240" height="{780-bas:.0f}" fill="#1d1226"/>'+Q([(-9.5,-.9,-.5),(9.5,-.9,-.5),(9.5,0,-.5),(-9.5,0,-.5)],"#6b3d22",4)+boite(-9.5,9.5,-.12,.14,-.62,-.46,ORJ,"#b97d1c","#8a5a14",3)
    for i in range(-4,5):
        x=i*1.35; a,b=pt(x,.02,-.45); e=ech(0,-.45)
        o+=G(a,b,P("M-26,6 Q-28,-22 0,-26 Q28,-22 26,6Z",ORJ,4)+L("M-12,2 L-8,-18 M0,3 V-22 M12,2 L8,-18",3)+(P("M-10,-22 V-62 H10 V-22Z",BLANC,4)+P("M0,-104 Q17,-80 0,-63 Q-17,-80 0,-104Z","#ffd13f",4)+F("M0,-88 Q7,-76 0,-67 Q-7,-76 0,-88Z","#fff6dc") if i in(-2,0,2) else ""),e*(.95 if i in(-2,0,2) else .8))
    # le cadre : rideaux et lambrequin
    def rideau(s):
        c="M-20,-20 H176 Q150,160 92,300 Q58,400 66,450 Q96,640 76,800 H-20Z"
        p="".join(L(d,5,"#5d1519") for d in("M34,-20 Q32,220 10,440 Q18,640 8,800","M84,-20 Q80,200 32,420 Q44,640 34,800","M136,-20 Q116,180 54,390 Q74,620 60,800"))
        r=shaded(c,"#b3352d","#8a2424","M100,-20 Q80,200 40,430 Q56,640 44,800 H220 V-20Z",6)+clip(c,p)+P("M-20,416 Q30,450 72,414 L76,438 Q30,478 -20,444Z",ORJ,5)+G(68,450,P("M-9,0 H9 L16,54 H-16Z",ORJ,4.5)+L("M-8,16 V50 M0,16 V50 M8,16 V50",2.5)+C(0,-4,11,ORJ,4.5))
        return r if s<0 else f'<g transform="translate(1240,0) scale(-1,1)">{r}</g>'
    for i in(-2,0,2): a,b=pt(i*1.35,.02,-.45); o+=halo(a,b-50,105)
    o+=rideau(-1)+rideau(1)
    lam="M-20,-20 H1260 V24 "+" ".join(f"Q{1260-160*i-80},{74} {1260-160*(i+1)},24" for i in range(8))+"Z"
    o+=P(lam,"#b3352d",6)+clip(lam,"".join(L(f"M{1260-160*i-80+d},-20 Q{1260-160*i-80+d*.8:.0f},16 {1260-160*i-80+d*.4:.0f},54",4.5,"#5d1519") for i in range(8) for d in(-44,-16,16,44)))+L("M1260,18 "+" ".join(f"Q{1260-160*i-80},{68} {1260-160*(i+1)},18" for i in range(8)),13)+L("M1260,18 "+" ".join(f"Q{1260-160*i-80},{68} {1260-160*(i+1)},18" for i in range(8)),7,ORJ)
    # les rideaux prennent la lumiere de la rampe, et s'assombrissent vers le haut
    t="M-20,-20 H1260 V24 "+" ".join(f"Q{1260-160*i-80},{74} {1260-160*(i+1)},24" for i in range(8))+"Z"; r="M-20,-20 H176 Q150,160 92,300 Q58,400 66,450 Q96,640 76,800 H-20Z"
    o+=f'<g style="mix-blend-mode:multiply" fill="url(#rideau_l)"><path d="{t} {r}"/><path d="{r}" transform="translate(1240,0) scale(-1,1)"/></g>'
    o+=G(1172,56,P("M-46,-24 H46 V24 H-46Z",BLANC,5)+C(-20,0,13,ORJ,4)+T(14,9,24,"12"))
    return o
