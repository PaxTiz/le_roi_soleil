# Trois propositions pour le Roi, a choisir. Meme origine que le Valet et la Dame : le milieu du visage.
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

# ---------------------------------------------------------------- 1. le Soleil de carton
def perruque_lion():
    g=[(8,-176),(-34,-198),(-78,-184),(-108,-148),(-122,-104),(-130,-58),(-138,-10),(-146,38),(-148,86),(-136,130),(-98,152),(-62,138)]
    d=feston(g+[(8,120)]+[(16-x,y) for x,y in reversed(g[1:])],.3)
    o=ombre(d,CRIN,CRIN2,"M70,-230 Q120,-60 70,190 H220 V-230Z",6)
    meches=lambda s:"".join(f'<path transform="translate({8+s*(x-8)},{y}) scale({s},1)" d="M-16,8 Q-22,-14 -2,-16 Q16,-14 12,2 Q6,12 -4,4" fill="none" stroke="{c}" stroke-width="4.5" stroke-linecap="round"/>' for x,y,c in((-94,-128,MECHE),(-108,-76,INK),(-114,-24,MECHE),(-122,28,INK),(-122,80,MECHE),(-106,124,INK),(-60,-166,INK)))
    return o+meches(1)+meches(-1)
def visage_rond(pe=PEAU,om=PEAU2):
    f="M-58,-66 Q-58,-112 8,-114 Q74,-112 74,-66 Q76,-28 90,12 Q98,70 50,90 Q8,104 -34,90 Q-82,70 -74,12 Q-60,-28 -58,-66Z"
    return ombre(f,pe,om,"M96,-120 V120 H-10 Q62,80 58,4 Q46,-60 40,-120Z",6)
def couronne_carton():
    d="M-74,-136 L-88,-216 L-50,-180 L-32,-236 L2,-184 L34,-240 L56,-182 L98,-208 L88,-136 Q8,-116 -74,-136Z"
    o=ombre(d,CARTON,CARTON2,"M50,-250 H110 V-120 H40Z",5.5)+L("M-70,-146 Q8,-126 84,-146",3,"#8a5f2e")
    # les pierreries sont dessinees au crayon ; une agrafe et un bout de ficelle tiennent le tout
    gribouille=lambda x,y,c:L(f"M{x-10},{y+6} L{x-5},{y-8} L{x},{y+7} L{x+5},{y-7} L{x+10},{y+6}",4.5,c)+f'<ellipse cx="{x}" cy="{y}" rx="14" ry="12" fill="none" stroke="{INK}" stroke-width="2.5"/>'
    return o+gribouille(-46,-162,"#c8402f")+gribouille(8,-156,"#34508f")+gribouille(58,-162,"#4c8a3f")+L("M-90,-212 L-76,-202",4,"#8a5f2e")+P("M76,-196 l18,-6 l6,16 l-18,6Z","#f4ead3",3)
def soleil_carton(): # le grand soleil du decor, cloue sur deux lattes
    o=L("M-150,-130 L166,70 M166,-130 L-150,70",17)+L("M-150,-130 L166,70 M166,-130 L-150,70",9,"#8a5434")
    for i in range(20):
        r=232 if i%2==0 else 200
        o+=f'<g transform="translate(8,-36) rotate({i*18})">'+P(f"M-25,-130 L{-3 if i%2 else 0},{-r} L25,-130Z",OR1 if i%2==0 else OR2,5)+'</g>'
    return o+C(8,-36,152,OR1,5.5)+f'<circle cx="8" cy="-36" r="140" fill="none" stroke="{OR2}" stroke-width="4"/>'
def sceptre(): # la main de justice, qui sert surtout a se gratter le dos
    o=P("M-6,60 L-5,-150 H5 L6,60Z",OR1,5)+C(0,-148,9,OR2,4)
    return o+P("M-14,-156 Q-20,-178 -12,-186 L-13,-206 Q-8,-213 -4,-206 L-3,-212 Q2,-219 6,-211 L8,-206 Q14,-210 15,-202 L16,-184 Q26,-190 25,-180 Q20,-160 12,-154Z",LIN,4.5)+L("M-4,-204 V-188 M6,-206 V-188",3)
def roi_carton():
    o=soleil_carton()+perruque_lion()+manteau()+jabot()+soleil(8,226,15,8)
    o+=visage_rond()+E(-42,24,17,11,"#e98a78",0).replace("<e",'<e opacity=".6" ',1).replace('<e opacity=".6" llipse','<ellipse opacity=".6"')+E(60,22,16,11,"#e98a78",0).replace("<ellipse",'<ellipse opacity=".6"')
    # de petits yeux sous de lourdes paupieres, un nez de medaille, une bouche minuscule
    o+=E(-22,-28,16,15,"#fff",5)+E(38,-30,17,17,"#fff",5)+dot(-16,-25,6)+dot(45,-27,6.5)
    o+=P("M-41,-28 Q-36,-48 -20,-48 Q-4,-46 -3,-30 Q-22,-36 -41,-28Z",PEAU,4.5)+P("M18,-32 Q22,-52 40,-52 Q56,-50 58,-32 Q38,-40 18,-32Z",PEAU,4.5)+L("M-46,-58 Q-26,-72 -6,-62",7)+L("M18,-70 Q40,-90 64,-72",7)
    o+=P("M6,-32 Q-20,6 -14,20 Q-8,30 4,24 Q16,34 26,22 Q30,14 22,8",PEAU,5.5)
    o+=L("M4,38 Q-10,34 -24,40 Q-34,42 -38,32 M14,38 Q28,34 42,40 Q52,42 56,32",5.5)+P("M-8,50 Q0,44 8,48 Q16,44 26,49 Q22,62 9,62 Q-4,62 -8,50Z","#c45a55",4.5)+L("M26,49 Q32,46 33,40",4)
    o+=L("M-34,72 Q8,92 50,72",4.5)+L("M-40,60 Q-46,64 -44,70",3.5)
    o+=L("M-72,-134 Q-84,-30 -66,42 Q-40,98 8,104 Q58,98 84,42 Q100,-30 86,-134",3.4,"#7d2822")+couronne_carton()
    o+=manche(-150,262,8)+gerbe(-150,236,((-64,6),(-38,-4),(-12,4),(10,-6),(34,4),(62,-2)))+poing(-146,238,0)
    return o+f'<g transform="translate(176,226) rotate(14)">{sceptre()}</g>'+manche(166,268,-8)+poing(178,240,0,sx=-1)

# ---------------------------------------------------------------- 2. le Roi au lever
def roi_lever():
    d="M-206,330 Q-208,190 -116,142 Q8,112 132,142 Q224,190 222,330Z"
    o=F(d,CRAM)+clip(d,"".join(soleil(x,y,7,6,False) for x,y in((-172,214),(170,190),(194,250)))+F("M150,130 Q196,220 176,340 H250 V130Z",CRAM2,.55))+P(d,"none",6)
    o+=P("M-34,70 Q-32,110 -60,128 Q8,160 76,128 Q48,110 50,70Z",PEAU2,5.5)
    o+=P("M-58,110 Q-74,220 -60,330 H76 Q90,220 74,110 Q8,134 -58,110Z",LIN,5.5)+L("M8,136 V330",3.5,LIN2)+"".join(dot(8,y,4.5) for y in(168,202,236,270,304))
    o+=P("M-58,104 L-96,128 Q-104,230 -84,330 H-56 Q-70,220 -46,118Z",OR1,5.5)+P("M74,104 L112,128 Q120,230 100,330 H72 Q86,220 62,118Z",OR2,5.5)
    f="M-66,-60 Q-70,-148 8,-150 Q86,-148 82,-60 Q82,-24 94,14 Q100,72 50,92 Q8,106 -34,92 Q-84,72 -78,14 Q-66,-24 -66,-60Z"
    o+=E(-72,-20,14,20,PEAU,5.5)+E(88,-20,14,20,PEAU2,5.5)+ombre(f,PEAU,PEAU2,"M100,-160 V120 H-10 Q62,80 62,4 Q62,-80 30,-160Z",6)
    # la couronne n'est plus la, mais le soleil a laisse sa trace
    o+=clip(f,F("M-80,-74 L-80,-108 L-58,-92 L-40,-122 L-16,-94 L8,-128 L32,-94 L56,-122 L74,-92 L96,-108 V-74 Q8,-56 -80,-74Z","#fdebdc"))+P(f,"none",6)
    o+=L("M0,-150 Q-16,-172 -34,-168 M8,-150 Q8,-178 20,-184 M16,-150 Q34,-166 48,-158",4)
    o+="".join(E(x,22,16,10,"#e98a78",0).replace("<ellipse",'<ellipse opacity=".55"') for x in(-44,62))
    # mal reveille : des poches sous les yeux, une paupiere plus lourde que l'autre
    o+=E(-22,-24,18,16,"#fff",5)+E(38,-28,20,21,"#fff",5)+dot(-13,-20,6.5)+dot(49,-25,7)+P("M-43,-22 Q-38,-46 -20,-45 Q-2,-44 -1,-22 Q-22,-30 -43,-22Z",PEAU,5)+P("M15,-36 Q20,-54 40,-54 Q60,-52 62,-34 Q38,-44 15,-36Z",PEAU,5)
    o+=L("M-38,-2 Q-22,6 -8,-1 M24,0 Q40,8 54,-2",4)+L("M-46,-58 Q-26,-66 -4,-54",7)+L("M16,-74 Q40,-88 66,-68",7)
    o+=P("M8,-28 Q-18,8 -11,20 Q-5,29 6,24 Q18,32 27,21 Q30,14 23,8",PEAU,5.5)
    o+=L("M4,38 Q-10,33 -26,38 Q-38,38 -44,26 M14,38 Q28,33 44,38 Q56,38 62,26",5.5)+L("M-18,54 Q12,70 42,50",6)+L("M37,45 Q45,48 46,56",4.5)+L("M-30,76 Q8,94 46,76",4.5)
    # la perruque, qu'il caresse comme un chat
    g=[(-188,258),(-198,214),(-176,176),(-138,160),(-98,164),(-62,180),(-34,206),(-26,246),(-44,284),(-88,304),(-140,304),(-176,290)]
    w=feston(g,.3); o+=ombre(w,CRIN,CRIN2,"M-60,140 Q-40,240 -120,330 H0 V140Z",6)
    o+="".join(f'<path transform="translate({x},{y}) scale(1.1)" d="M-16,8 Q-22,-14 -2,-16 Q16,-14 12,2 Q6,12 -4,4" fill="none" stroke="{c}" stroke-width="4.5" stroke-linecap="round"/>' for x,y,c in((-160,212,MECHE),(-164,258,INK),(-70,268,MECHE),(-112,284,INK),(-56,222,INK)))
    o+=P("M-176,268 L-206,250 L-204,288Z",OR1,4.5)+P("M-176,268 L-148,252 L-150,288Z",OR1,4.5)+C(-176,269,7,OR2,4)
    o+=ombre("M-46,186 Q40,176 120,196 Q170,214 178,262 Q120,262 60,250 Q0,244 -40,246Z",CRAM,CRAM2,"M-50,232 Q60,226 190,250 V280 H-50Z",6)
    o+=f'<g transform="translate(-46,216) rotate(-88)">{P("M-34,16 Q-44,2 -30,-4 Q-30,-18 -14,-14 Q0,-26 14,-14 Q30,-18 30,-4 Q44,2 34,16Z",LIN,5)}</g>'+poing(-92,212,-6,sx=-1)
    # les cartes depassent de la poche
    return o+"".join(f'<g transform="translate({x},318) rotate({r})">{dame.dos_carte()}</g>' for x,r in((128,-16),(146,2),(166,20)))+P("M100,290 H194 L188,340 H104Z",CRAM,5.5)+L("M102,302 H191",4,OR1)

# ---------------------------------------------------------------- 3. le petit Roi
def couronne_or():
    d="M-78,-44 L-92,-118 L-52,-84 L-36,-136 L0,-88 L36,-136 L52,-84 L92,-118 L78,-44 Q0,-22 -78,-44Z"
    o=ombre(d,OR1,OR2,"M38,-150 H110 V-20 H30Z",6)+"".join(C(x,y,9,c,4.5) for x,y,c in((-92,-122,"#c8402f"),(-36,-140,"#34508f"),(36,-140,"#34508f"),(92,-122,"#c8402f")))
    return o+L("M-74,-58 Q0,-36 74,-58",4)+"".join(P(f"M{x},{y-11} l9,11 l-9,11 l-9,-11Z",c,4) for x,y,c in((-40,-66,"#4c8a3f"),(0,-62,"#c8402f"),(40,-66,"#4c8a3f")))
def roi_petit():
    o='<g transform="translate(0,26)">'
    g=[(8,-118),(-40,-126),(-82,-102),(-100,-60),(-106,-14),(-112,32),(-112,80),(-92,116),(-54,116)]
    d=feston(g+[(8,110)]+[(16-x,y) for x,y in reversed(g[1:])],.3)
    o+=ombre(d,CRIN,CRIN2,"M70,-170 Q110,-20 60,190 H200 V-170Z",6)+"".join(f'<path transform="translate({8+s*(x-8)},{y}) scale({s},1)" d="M-14,7 Q-19,-12 -2,-14 Q14,-12 10,2 Q5,10 -4,4" fill="none" stroke="{c}" stroke-width="4.5" stroke-linecap="round"/>' for s in(1,-1) for x,y,c in((-84,-46,INK),(-88,0,MECHE),(-90,48,INK),(-82,92,MECHE)))
    o+='</g>'+manteau()
    o+='<g transform="translate(0,26)">'
    f="M-60,-40 Q-60,-96 8,-96 Q76,-96 76,-40 Q84,0 70,40 Q50,78 8,80 Q-34,78 -54,40 Q-68,0 -60,-40Z"
    o+=ombre(f,PEAU,PEAU2,"M96,-120 V100 H10 Q62,60 58,0 Q56,-60 40,-120Z",6)+"".join(E(x,30,17,11,"#ec8f80",0).replace("<ellipse",'<ellipse opacity=".7"') for x in(-38,56))+"".join(dot(x,y,2.6,"#b9714c") for x,y in((-46,20),(-36,16),(-28,24),(46,18),(56,13),(64,22)))
    o+=E(-20,-10,23,26,"#fff",5.5)+dot(-12,-6,9)+dot(-9,-10,3,"#fff")+E(40,-10,23,26,"#fff",5.5)+dot(48,-6,9)+dot(51,-10,3,"#fff")
    o+=P("M8,6 Q-4,20 4,24 Q12,28 20,22",PEAU,5)
    o+=P("M-26,38 Q10,50 48,32 Q48,68 14,70 Q-20,68 -26,38Z","#5c1a22",5.5)+P("M-22,41 Q10,51 45,34 L42,45 Q10,58 -18,51Z","#fff",3.5)+F("M4,45 L18,43 L18,56 L5,57Z","#5c1a22")+F("M-8,65 Q14,52 34,61 Q14,74 -8,65Z","#d4574f")
    # la couronne est trop grande : elle lui tombe sur un oeil
    o+=L("M-46,-50 Q-26,-58 -6,-46",6)+f'<g transform="translate(18,-26) rotate(17) scale(1.12)">{couronne_or()}</g></g>'
    o+=manche(-150,266,8)+gerbe(-150,240,((-58,4),(-30,-4),(-6,4),(20,-4),(48,4)),.9)+poing(-146,242,0)
    # une sucette en guise de sceptre
    suc=P("M-5,10 V-96 H5 V10Z",LIN,4.5)+C(0,-124,34,"#c8402f",5.5)+L("M0,-124 Q8,-132 12,-122 Q10,-106 -6,-108 Q-22,-114 -16,-134 Q-4,-150 16,-142",6,"#fff6e0")
    return o+f'<g transform="translate(176,236) rotate(12)">{suc}</g>'+manche(164,270,-8)+poing(176,244,0,sx=-1)
ROIS=(("carton",roi_carton),("lever",roi_lever),("petit",roi_petit))
