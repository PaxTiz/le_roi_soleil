# Le Roi, derive du Soleil de carton : trois variantes, et trois humeurs. Meme origine que le Valet et la Dame : le milieu du visage.
# Il porte les couleurs du dos des cartes : le cramoisi, l'or et le soleil qui regarde.
import sys; from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent))
from dessin import *
import dame
CRAM,CRAM2="#8f2f3c","#661f2b"; OR1,OR2="#e6a92f","#b97d1c"; LIN,LIN2="#fbf6ec","#d9cdb8"; PEAU,PEAU2="#f6cdb0","#dda683"
CRIN,CRIN2="#4b3d5c","#332942"; MECHE="#6d5b83"; CARTON,CARTON2="#d8a866","#b07f42"
def feston(pts,k=.32): # un contour de boucles : chaque segment se gonfle vers l'exterieur
    cx=sum(x for x,_ in pts)/len(pts); cy=sum(y for _,y in pts)/len(pts); d=f"M{pts[0][0]},{pts[0][1]}"
    for (a,b),(c,e) in zip(pts,pts[1:]+pts[:1]):
        mx,my=(a+c)/2,(b+e)/2; nx,ny=e-b,a-c
        if nx*(mx-cx)+ny*(my-cy)<0: nx,ny=-nx,-ny
        d+=f" C{a+nx*k*1.5:.0f},{b+ny*k*1.5:.0f} {c+nx*k*1.5:.0f},{e+ny*k*1.5:.0f} {c},{e}"
    return d+"Z"
def soleil(x,y,r,n=12,oeil=True): # celui du dos des cartes
    o="".join(f'<g transform="rotate({i*180/n})">'+P(f"M{-r*.22:.1f},{-r*.98:.1f} L0,{-r*(1.9 if i%2==0 else 1.55):.1f} L{r*.22:.1f},{-r*.98:.1f}Z",OR1 if i%2==0 else OR2,3)+'</g>' for i in range(2*n))
    return f'<g transform="translate({x},{y})">{o}'+C(0,0,r,OR1,4)+(E(0,0,r*.66,r*.42,"#fff",3.5)+dot(0,0,r*.2) if oeil else "")+'</g>'
def hermine(d,queues): return P(d,LIN,5.5)+clip(d,F("M70,90 Q170,150 250,320 H110 Q130,200 40,130Z",LIN2))+"".join(f'<g transform="translate({x},{y}) rotate({r}) scale(1.7)">'+F("M0,-9 Q7,4 0,12 Q-7,4 0,-9Z",INK)+'</g>' for x,y,r in queues)+P(d,"none",5.5)
def manteau():
    d="M-206,330 Q-208,196 -120,150 Q8,120 136,150 Q224,196 222,330Z"
    o=F(d,CRAM)+clip(d,"".join(soleil(x,y,7,6,False) for x,y in((-176,300),(-150,222),(188,228),(200,306)))+F("M150,140 Q196,220 176,340 H250 V140Z",CRAM2,.55))+P(d,"none",6)
    return o+hermine("M-62,96 Q-150,122 -158,176 Q-120,232 -56,250 L-34,330 H50 L72,250 Q136,232 174,176 Q166,122 78,96Z",((-118,166,20),(-88,206,24),(-96,142,10),(-52,232,14),(-30,290,0),(46,290,0),(68,232,-14),(104,206,-24),(112,142,-10),(134,166,-20)))
def jabot(): return P("M-26,112 Q-44,160 -40,206 Q-30,216 -20,206 Q-8,218 8,207 Q24,218 36,206 Q46,216 56,206 Q60,160 42,112Z",LIN,5.5)+L("M-14,140 L-20,190 M8,140 V192 M30,140 L36,190",3,LIN2)+P("M-34,100 Q8,120 50,100 L46,134 Q8,148 -30,134Z",LIN,5)
def poing(x,y,r=0,c=PEAU,sx=1): # la main de dessin de la Dame, sans la manche
    return f'<g transform="translate({x},{y}) rotate({r}) scale({sx},1)">'+P("M-34,16 Q-46,-16 -24,-28 L24,-30 Q40,-26 32,-16 Q42,-8 32,-2 Q40,8 28,12 Q30,22 16,20 L-6,22 Q-22,24 -34,16Z",c,5.5)+L("M32,-16 L10,-14 M32,-2 L10,-1 M28,12 L8,11",3.5)+'</g>'
def manche(x,y,r=0,c=CRAM): return f'<g transform="translate({x},{y}) rotate({r})">'+P("M-44,70 Q-46,20 -30,4 H30 Q46,20 44,70Z",c,6)+P("M-40,16 Q-50,2 -34,-4 Q-34,-18 -16,-14 Q0,-26 16,-14 Q34,-18 34,-4 Q50,2 40,16Z",LIN,5)+'</g>'
def gerbe(x,y,angles,s=.95): # une poignee de cartes qui part dans tous les sens, prete a etre jetee en vrac
    return f'<g transform="translate({x},{y}) scale({s})">'+"".join(f'<g transform="rotate({a}) translate({dx},-14)">{dame.dos_carte()}</g>' for a,dx in angles)+'</g>'

def perruque_lion():
    g=[(8,-176),(-34,-198),(-78,-184),(-108,-148),(-122,-104),(-130,-58),(-138,-10),(-146,38),(-148,86),(-136,130),(-98,152),(-62,138)]
    d=feston(g+[(8,120)]+[(16-x,y) for x,y in reversed(g[1:])],.3)
    o=ombre(d,CRIN,CRIN2,"M70,-230 Q120,-60 70,190 H220 V-230Z",6)
    meches=lambda s:"".join(f'<path transform="translate({8+s*(x-8)},{y}) scale({s},1)" d="M-16,8 Q-22,-14 -2,-16 Q16,-14 12,2 Q6,12 -4,4" fill="none" stroke="{c}" stroke-width="4.5" stroke-linecap="round"/>' for x,y,c in((-94,-128,MECHE),(-108,-76,INK),(-114,-24,MECHE),(-122,28,INK),(-122,80,MECHE),(-106,124,INK),(-60,-166,INK)))
    return o+meches(1)+meches(-1)
def visage_rond(pe=PEAU,om=PEAU2):
    f="M-58,-66 Q-58,-112 8,-114 Q74,-112 74,-66 Q76,-28 90,12 Q98,70 50,90 Q8,104 -34,90 Q-82,70 -74,12 Q-60,-28 -58,-66Z"
    return ombre(f,pe,om,"M96,-120 V120 H-10 Q62,80 58,4 Q46,-60 40,-120Z",6)

def couronne_carton(humeur="malin"):
    d="M-74,-136 L-88,-216 L-50,-180 L-32,-236 L2,-184 L34,-240 L56,-182 L98,-208 L88,-136 Q8,-116 -74,-136Z"
    if humeur=="furieux": d="M-74,-136 L-104,-186 L-78,-196 L-48,-170 L-40,-214 L-16,-222 L2,-176 L26,-206 L62,-204 L54,-174 L106,-172 L88,-136 Q8,-116 -74,-136Z" # il a tape dessus
    o=ombre(d,CARTON,CARTON2,"M50,-250 H116 V-120 H40Z",5.5)+L("M-70,-146 Q8,-126 84,-146",3,"#8a5f2e")
    gribouille=lambda x,y,c:L(f"M{x-10},{y+6} L{x-5},{y-8} L{x},{y+7} L{x+5},{y-7} L{x+10},{y+6}",4.5,c)+f'<ellipse cx="{x}" cy="{y}" rx="14" ry="12" fill="none" stroke="{INK}" stroke-width="2.5"/>'
    o+=gribouille(-44,-159,"#c8402f")+gribouille(8,-153,"#34508f")+gribouille(58,-159,"#4c8a3f")
    return o+(L("M-84,-188 L-64,-176 M-28,-218 L-14,-190 M58,-202 L46,-184",3.5,"#8a5f2e") if humeur=="furieux" else P("M76,-196 l18,-6 l6,16 l-18,6Z","#f4ead3",3))
def soleil_carton(humeur="malin"): # le decor derriere lui, cloue sur deux lattes ; un rayon tient avec du papier colle
    o=""
    for a in(-45,45): o+=f'<g transform="translate(8,-20) rotate({a})">'+P("M-238,-9 H238 V9 H-238Z","#8a5434",5)+"".join(dot(x,0,3.2) for x in(-226,226))+'</g>'
    for i in range(20):
        a=i*18; r,c=(246,OR1) if i%2==0 else (214,OR2); p=P(f"M-29,-160 L0,{-r} L29,-160Z",c,5.5)
        if humeur=="furieux" and i==17: o+=f'<g transform="translate(-206,-64) rotate(-142)">'+P("M-29,42 L0,-44 L29,42Z",c,5.5)+'</g>'; continue
        if humeur=="furieux" and i==2: o+=f'<g transform="translate(8,-20) rotate({a+24})">{p}</g>'; continue
        o+=f'<g transform="translate(8,-20) rotate({a})">{p}'+(P("M-20,-196 L16,-206 L20,-190 L-16,-180Z","#f4ead3",3.5) if i==3 else "")+'</g>'
    return o+C(8,-20,172,OR1,6)+f'<circle cx="8" cy="-20" r="159" fill="none" stroke="{OR2}" stroke-width="4"/>'
def plumes(): # le costume de ballet : le Roi danse le role du Soleil
    o=""
    for a,c,c2,k in((-50,"#c8402f","#8f2620",.9),(50,"#c8402f","#8f2620",.9),(-26,LIN,LIN2,1),(26,LIN,LIN2,1),(0,OR1,OR2,1.1)):
        d="M-10,0 Q-44,-52 -30,-96 Q-16,-136 18,-128 Q46,-116 34,-92 Q28,-82 18,-90 Q34,-50 12,0Z"
        o+=f'<g transform="translate({8+a*.9:.0f},-170) rotate({a}) scale({-k if a<0 else k},{k})">'+ombre(d,c,c2,"M10,-140 Q24,-60 0,10 H60 V-140Z",5.5)+L("M0,0 Q-10,-60 4,-108",3.5)+L("M-20,-46 L-6,-38 M-25,-72 L-6,-62 M-20,-98 L-2,-86 M16,-34 L-2,-26",3)+'</g>'
    return o
def masque(): # son portrait officiel, decoupe dans du carton : plus jeune, plus mince, et toujours souriant
    o=P("M-6,120 L-5,40 H5 L6,120Z",OR1,5)
    g=[(0,-82),(-34,-84),(-56,-58),(-60,-24),(-62,10),(-50,40),(-28,44)]
    tour=feston(g+[(0,50)]+[(-x,y) for x,y in reversed(g[1:])],.28)
    o+=f'<path d="{tour}" fill="{INK}" stroke="{INK}" stroke-width="25" stroke-linejoin="round"/><path d="{tour}" fill="#f4ead3" stroke="#f4ead3" stroke-width="15" stroke-linejoin="round"/>'+P(tour,CRIN,4) # le bord de la decoupe
    f="M0,-58 Q-36,-58 -36,-16 Q-34,26 0,46 Q34,26 36,-16 Q36,-58 0,-58Z"
    o+=ombre(f,"#fbdcc0","#e6b48c","M44,-60 V50 H0 Q24,20 22,-16 Q20,-44 6,-60Z",5)+"".join(f'<circle cx="{x}" cy="12" r="7" fill="#ee7f86" opacity=".75"/>' for x in(-22,23))
    o+=E(-14,-10,9,8,"#fff",3.5)+dot(-12,-9,4)+E(15,-10,9,8,"#fff",3.5)+dot(17,-9,4)+L("M-26,-25 Q-14,-34 -4,-26 M5,-26 Q15,-34 27,-25",4)+L("M0,-6 Q-5,6 2,7",3.5)
    o+=L("M0,16 Q-8,12 -17,15 M2,16 Q10,12 19,15",3)+L("M-13,25 Q1,35 16,24",4)
    return o
def traits(humeur):
    pe=PEAU; o=""
    if humeur=="malin":
        o+=E(-22,-28,16,15,"#fff",5)+E(38,-30,17,17,"#fff",5)+dot(-16,-25,6)+dot(45,-27,6.5)
        o+=P("M-41,-28 Q-36,-48 -20,-48 Q-4,-46 -3,-30 Q-22,-36 -41,-28Z",pe,4.5)+P("M18,-32 Q22,-52 40,-52 Q56,-50 58,-32 Q38,-40 18,-32Z",pe,4.5)+L("M-46,-58 Q-26,-72 -6,-62",7)+L("M18,-70 Q40,-90 64,-72",7)
        bouche=L("M4,38 Q-10,34 -24,40 Q-34,42 -38,32 M14,38 Q28,34 42,40 Q52,42 56,32",5.5)+P("M-8,50 Q0,44 8,48 Q16,44 26,49 Q22,62 9,62 Q-4,62 -8,50Z","#c45a55",4.5)+L("M26,49 Q32,46 33,40",4)
    elif humeur=="furieux":
        pe="#ef9a82"; o+=E(-22,-28,19,19,"#fff",5.5)+E(38,-28,20,20,"#fff",5.5)+dot(-15,-24,5)+dot(31,-24,5)+L("M-50,-62 L-2,-42",10)+L("M66,-64 L18,-42",10)+L("M4,-58 v10 M13,-58 v10",4)
        bouche=L("M4,37 Q-12,34 -28,26 Q-38,20 -36,10 M14,37 Q30,34 46,26 Q56,20 54,10",6)+P("M-26,68 Q-22,44 9,44 Q40,44 44,66 Q10,56 -26,68Z","#fff",5)+L("M-10,48 V60 M4,45 V58 M18,45 V58 M31,48 V61",3)
    else:
        o+=L("M-44,-24 Q-22,-50 0,-26",8)+L("M16,-28 Q40,-56 62,-30",8)+L("M-46,-58 Q-26,-76 -4,-64",7)+L("M16,-70 Q40,-90 66,-70",7)
        bouche=P("M-34,44 Q9,54 52,40 Q54,90 9,92 Q-34,90 -34,44Z","#5c1a22",5.5)+P("M-30,46 Q9,55 49,42 L45,54 Q9,66 -27,57Z","#fff",3.5)+F("M-14,82 Q9,62 34,80 Q10,96 -14,82Z","#d4574f")+L("M4,36 Q-10,30 -26,34 Q-38,34 -42,22 M14,36 Q28,30 44,34 Q56,34 60,22",5.5)
        bouche+=P("M-58,-18 q-15,13 -8,26 q15,2 8,-26Z","#8fd0ea",4)+P("M76,-20 q15,13 8,26 q-15,2 -8,-26Z","#8fd0ea",4)
    return o+P("M6,-32 Q-20,6 -14,20 Q-8,30 4,24 Q16,34 26,22 Q30,14 22,8",pe,5.5)+bouche
def roi(humeur="malin",variante="masque"):
    pe,om=("#ef9a82","#cf7059") if humeur=="furieux" else (PEAU,PEAU2)
    o=(plumes() if variante=="ballet" else soleil_carton(humeur))+perruque_lion()+manteau()+jabot()
    o+=soleil(8,226,26 if variante=="ballet" else 15,8)+visage_rond(pe,om)
    o+="".join(f'<ellipse cx="{x}" cy="{y}" rx="17" ry="11" fill="{"#d9503f" if humeur=="furieux" else "#e98a78"}" opacity=".6"/>' for x,y in((-46,22),(64,20)))+traits(humeur)
    if humeur=="malin": o+=L("M-34,72 Q8,92 50,72",4.5)+L("M-40,60 Q-46,64 -44,70",3.5)
    dy,r={"malin":(0,0),"furieux":(6,0),"hilare":(-40,-9)}[humeur]
    o+=L(f"M-72,{-134+dy} Q-84,-30 -66,42 Q-40,98 8,104 Q58,98 84,42 Q100,-30 86,{-134+dy-(10 if r else 0)}",3.4,"#7d2822")+f'<g transform="translate(0,{dy}) rotate({r} 8 -140)">{couronne_carton(humeur)}</g>'
    o+=manche(-150,262,8)+gerbe(-150,236,((-64,6),(-38,-4),(-12,4),(10,-6),(34,4),(62,-2)))+poing(-146,238,0)
    if variante=="masque": tenu=f'<g transform="translate(184,134) rotate(10) scale(.96)">{masque()}</g>'
    else: tenu=f'<g transform="translate(176,226) rotate(14)">{sceptre()}</g>'
    o+=tenu+manche(166,268,-8)+poing(176,240,0,sx=-1)
    if humeur=="furieux": o+="".join(C(x,y,r,LIN,4.5) for x,y,r in((-104,-96,11),(-124,-114,16),(120,-96,11),(140,-114,16)))
    return o
def sceptre(): # la main de justice, qui sert surtout a se gratter le dos
    o=P("M-6,60 L-5,-150 H5 L6,60Z",OR1,5)+C(0,-148,9,OR2,4)
    return o+P("M-14,-156 Q-20,-178 -12,-186 L-13,-206 Q-8,-213 -4,-206 L-3,-212 Q2,-219 6,-211 L8,-206 Q14,-210 15,-202 L16,-184 Q26,-190 25,-180 Q20,-160 12,-154Z",LIN,4.5)+L("M-4,-204 V-188 M6,-206 V-188",3)
