# Les Chevaliers : l'armure est trop grande, puis a la bonne taille, puis rouillee.
from visages import *
def muraille(): # la pierre d'un chateau, a peine dessinee
    return F("M0,80 H300 V430 H0Z","#a9c0d6")+rayons(150,240,16,"#ffffff",.28)+L("M0,150 H60 M240,150 H300 M30,150 V190 M0,190 H46 M254,190 H300 M270,150 V190 M16,190 V230 M0,230 H40 M262,230 H300 M284,190 V230",3.5,"#7f9ab8")
def gantelet(x,y,r=0,sx=1): return f'<g transform="translate({x},{y}) rotate({r}) scale({sx},1)">'+P("M-22,10 Q-28,-12 -12,-20 H14 Q26,-16 22,-8 Q28,-2 22,4 Q24,14 12,16 H-6 Q-18,18 -22,10Z",ACIER,5)+L("M22,-8 L4,-7 M22,4 L4,4",3.5)+'</g>'
def heaume(): # le bebe des Chevaliers, dans le casque de son pere
    o=muraille()+nimbe(150,240,118)
    o+=ombre("M84,430 Q84,372 116,354 H184 Q216,372 216,430Z",ACIER,ACIER2,"M178,340 H240 V440 H160 Q194,396 178,340Z")+"".join(L(f"M{x},{y} q7,8 14,0",3,"#66768a") for y in(378,392) for x in range(96 if y==378 else 103,196,18))
    o+=P("M164,140 Q176,96 226,104 Q262,112 264,148 Q250,140 244,152 Q232,142 224,156 Q208,148 190,166Z","#c8402f",5.5)+L("M178,146 Q206,118 246,136",3.5,"#8f2620")
    h="M150,140 Q66,142 64,232 L68,326 Q72,350 108,358 H192 Q228,350 232,326 L236,232 Q234,142 150,140Z"
    o+=ombre(h,ACIER,ACIER2,"M250,130 V370 H150 Q208,330 210,240 Q208,170 172,136Z",6)+L("M150,142 V196",5)+P("M58,220 Q50,232 58,246 H78 V220Z","#e6a92f",4.5)+P("M242,220 Q250,232 242,246 H222 V220Z","#b97d1c",4.5)
    # la visiere relevee, et deux yeux tres contents au fond
    f="M88,238 Q88,214 112,212 H188 Q212,214 212,238 V300 Q206,336 150,338 Q94,336 88,300Z"
    o+=P(f,"#2b2334",5.5)+clip(f,C(150,282,60,PEAU,0)+F("M170,210 Q196,280 160,340 H230 V210Z",PEAU2)+joues((106,302,13),(192,302,13)))+P(f,"none",5.5)
    o+=oeil(120,262,23,25,128,268,9)+oeil(177,261,23,25,185,267,9)+L("M143,282 Q150,289 157,282",4)
    o+=P("M118,300 Q150,314 182,298 Q180,328 150,329 Q121,328 118,300Z","#5c1a22",4.5)+P("M143,307 v12 h14 v-12Z","#fff",3)
    o+=P("M76,214 Q82,178 150,176 Q218,178 224,214 Q150,194 76,214Z",ACIER,5.5)+"".join(L(f"M{x},{y} l{d},12",4) for x,y,d in((110,186,-2),(130,183,-1),(170,183,1),(190,186,2)))
    # il appelle, et ca resonne
    o+=L("M46,262 Q32,286 46,312 M28,248 Q6,286 28,326 M254,262 Q268,286 254,312",5,"#fff6e0")
    o+='<g transform="translate(252,352) rotate(24)">'+P("M-8,-10 L-7,-84 L0,-98 L7,-84 L8,-10Z","#dba56a",5)+P("M-24,-12 H24 V0 H-24Z","#a9683f",4.5)+P("M-6,0 H6 V26 H-6Z","#8a5434",4.5)+'</g>'
    return o+P("M214,384 Q206,366 222,362 H242 Q256,368 250,378 Q252,390 238,392 H226 Q216,392 214,384Z",PEAU,5)
def monture(): # son cheval etait fatigue
    CH,CH2="#b9794a","#8d5430"
    o=muraille()+nimbe(150,246,116)
    # le cheval, en travers des epaules
    o+=L("M40,238 Q16,250 22,292 Q24,312 14,324",17)+L("M40,238 Q16,250 22,292 Q24,312 14,324",8,"#4a2c1a")
    d="M36,250 Q30,196 84,188 Q150,172 204,192 L226,160 Q236,150 246,160 L262,168 Q284,200 288,240 Q284,258 268,254 Q254,250 250,228 L240,216 Q226,258 196,262 H70 Q42,266 36,250Z"
    o+=ombre(d,CH,CH2,"M30,236 Q150,250 226,228 L262,262 V290 H20Z",5.5)+P("M92,186 Q140,176 186,188 L190,262 H88Z","#34609f",5)+L("M93,196 Q140,186 187,198",4,"#e6a92f")+soleil_simple(112,222)
    o+=P("M206,194 Q196,160 222,146 Q236,140 240,156 Q226,168 222,196Z","#4a2c1a",5)+P("M234,160 L232,138 L248,154Z",CH,4.5)+E(256,190,10,12,"#fff",4)+dot(259,194,4.5)+L("M244,176 Q254,170 264,178",4.5)+L("M270,232 q6,-2 8,4 M262,246 Q274,246 282,238",4)
    for x0,x1 in((62,70),(84,96),(206,214),(226,236)): o+=L(f"M{x0},250 Q{x0-4},290 {x1-4},332",21)+L(f"M{x0},250 Q{x0-4},290 {x1-4},332",11,CH if x0 in(84,206) else CH2)+P(f"M{x1-15},330 h20 l5,18 h-30Z","#3a2a3a",4)
    # le chevalier, ravi
    o+=ombre("M66,430 Q66,372 112,356 H188 Q234,372 234,430Z",ACIER,ACIER2,"M186,340 H250 V440 H164 Q200,396 186,340Z",5.5)+P("M104,352 Q150,376 196,352 L192,338 H108Z",ACIER,5)
    h="M150,196 Q90,196 90,258 V318 Q94,352 150,356 Q206,352 210,318 V258 Q210,196 150,196Z"
    o+=ombre(h,ACIER,ACIER2,"M224,190 V360 H150 Q194,330 194,260 Q192,214 166,194Z",6)
    f="M104,258 Q104,234 150,234 Q196,234 196,258 V312 Q190,342 150,343 Q110,342 104,312Z"
    o+=ombre(f,PEAU,PEAU2,"M206,230 V350 H150 Q184,320 182,270 Q180,246 166,232Z",5)+joues((116,306,10),(186,306,10))
    o+=oeil(130,266,17,19,136,262,7)+oeil(171,265,18,20,177,261,7.5)+L("M112,246 Q128,234 144,245",6)+L("M158,243 Q174,230 190,243",6)+P("M150,276 Q138,294 146,298 Q154,300 160,294",PEAU,4.5)
    o+=P("M120,310 Q150,322 182,308 Q180,334 150,335 Q123,334 120,310Z","#5c1a22",4.5)+P("M123,312 Q150,322 179,310 L176,320 Q150,329 126,321Z","#fff",3)+P("M150,302 Q130,294 112,310 Q104,314 100,304 Q112,288 150,296 Q188,288 200,304 Q196,314 188,310 Q170,294 150,302Z","#a8492b",4)
    o+=P("M84,232 Q92,188 150,186 Q208,188 216,232 Q150,210 84,232Z",ACIER,5.5)+"".join(L(f"M{x},{y} l{d},12",4) for x,y,d in((112,198,-2),(131,194,-1),(169,194,1),(188,198,2)))
    o+=P("M150,188 Q134,146 156,126 Q176,112 196,130 Q184,134 186,146 Q172,146 172,160 Q162,166 160,188Z","#c8402f",5)
    return o+gantelet(82,306,-4)+gantelet(222,306,4,-1)
def soleil_simple(x,y): return f'<g transform="translate({x},{y})">'+"".join(f'<path transform="rotate({a})" d="M-4,-10 L0,-19 L4,-10Z" fill="#e6a92f"/>' for a in range(0,360,45))+dot(0,0,9,"#e6a92f")+'</g>'
def levres(y=44): return L(f"M-14,{y} Q0,{y+11} 16,{y-2}",5)
def plastron(c=ACIER,c2=ACIER2,w=84,y=66): return buste(c,c2,w,y)+L(f"M0,{y+14} V220",4,c2)+P(f"M-46,{y-4} Q0,{y+24} 46,{y-4} L40,{y-22} H-40Z",c,5)+"".join(dot(x,y+26,3.4) for x in(-w+22,w-22))
def casque(c=ACIER,c2=ACIER2,pl="#c8402f",pl2="#8f2620"): # derriere, puis la visiere relevee
    a=(plume(4,-84,pl,pl2,.9,18) if pl else "")+ombre("M0,-84 Q-76,-84 -76,-10 V42 Q-70,80 0,84 Q70,80 76,42 V-10 Q76,-84 0,-84Z",c,c2,"M90,-90 V90 H0 Q62,60 58,-10 Q56,-66 20,-88Z",5.5)
    v=P("M-82,-32 Q-72,-94 0,-96 Q72,-94 82,-32 Q0,-64 -82,-32Z",c,5.5)+"".join(L(f"M{x},{y} l{k},12",4) for x,y,k in((-42,-78,-3),(-20,-84,-1),(20,-84,1),(42,-78,3)))+C(-76,-28,7,OR1,4)+C(76,-28,7,OR2,4)
    return a,v
def dans_casque(t,**k): a,v=casque(**k); return a+t+v
def frange(c,w=58): return P(f"M{-w},-6 Q{-w-8},-70 0,-72 Q{w+8},-70 {w},-6 Q{w*.7:.0f},-40 {w*.1:.0f},-46 Q{-w*.5:.0f},-34 {-w},-6Z",c,5)
def trappe(): # elle s'est faufilee dans l'armure de son pere
    a,v=casque(); o=g(0,-96,a+P("M-60,-20 Q-60,-44 0,-46 Q60,-44 60,-20 V10 Q50,40 0,62 Q-50,40 -60,10Z",ACIER,5)+L("M-46,-12 H-8 M8,-12 H46",9)+L("M0,0 V44 M-18,8 V34 M18,8 V34",4),.66)
    o+=ombre("M-124,170 Q-134,-30 -56,-50 H56 Q134,-30 124,170Z",ACIER,ACIER2,"M70,-60 Q110,40 80,180 H150 V-60Z",6)+miroir(lambda s:P("M60,-48 Q126,-50 134,24 Q100,40 78,20Z",ACIER if s>0 else ACIER2,5.5))+"".join(dot(x,y,3.6) for x,y in((-92,140),(92,140),(-70,0),(70,0)))
    o+=P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z",NUITE,6)
    o+=clip("M-58,-4 H58 V116 H-58Z",g(0,60,tete(56,58,mi=0,px=-6,n="petit",b="trou")+frange("#c65a2b")+cils()+tresse(-60,14,2,"#c65a2b",OR1,-2),.84)+P("M-50,108 Q-54,92 -38,92 Q-26,92 -26,104 V120 H-48Z",PEAU,4.5))+P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z","none",6)
    o+=tresse(43,76,3,"#c65a2b",OR1,1,11)
    return o+ombre("M58,2 L112,-14 V122 L58,110Z",ACIER,ACIER2,"M90,-20 H130 V130 H84Z",5)+C(100,54,5,OR1,3.5)+P("M52,10 h12 v16 h-12Z M52,84 h12 v16 h-12Z",OR2,3.5)
def meche(): # casque obligatoire, mais perce
    R="M10,-96 Q-6,-132 26,-132 M24,-92 Q22,-126 50,-118 M-4,-94 Q-30,-122 -10,-134"
    o=plastron()+dans_casque(tete(54,60,o=False,px=5,py=-5,mi=.3,d=2,b="moue")+boutons(),pl=None)+L(R,16)+L(R,8,"#c8402f")
    o+=P("M-6,-64 Q-60,-58 -50,18 Q-34,2 -28,-16 Q-16,-44 16,-58Z","#c8402f",5)+L("M-14,-54 Q-40,-38 -42,-6",3.5,"#8f2620")+C(78,20,6,OR1,4)+C(78,34,7,"none",4)
    o+=cils()+tresse(-50,66,2,"#c8402f",OR1,-4,14)
    return o+P("M34,86 Q28,56 42,46 Q56,38 66,48 L72,96Z",ACIER,5)+L("M46,52 L52,72 M58,48 L62,70",3.5)
def mailles(): # une maille a l'endroit, une maille en fer
    o=plastron("#b6bcc6","#838c9a")+C(0,-84,24,GRIS1,5)+L("M-16,-90 Q0,-102 16,-90",3.5,GRIS2)+tete(54,64,c="#f0c49e",c2="#cc966c",px=-3,py=5,mi=.2,sc=None,b="sourire")+besicles()+sourcils(21,-28,11,0,"#8d877a",5)+rides("#cc966c")+P("M0,-72 Q-62,-70 -60,2 Q-46,-38 0,-44 Q46,-38 60,2 Q62,-70 0,-72Z",GRIS1,5)+L("M-10,-62 Q-40,-54 -50,-22 M10,-62 Q40,-54 50,-22",3.5,GRIS2)
    t="M-62,96 H62 L70,190 H-70Z"; o+=P(t,"#8795a6",5.5)+clip(t,"".join(L(f"M{x},{y} q7,9 14,0",3.2,"#dfe5ec") for r,y in enumerate(range(104,196,11)) for x in range(-78+(r%2)*7,78,14)))+P(t,"none",5.5)
    for s in(1,-1): o+=f'<g transform="scale({s},1)">'+L("M-104,66 L24,104",9)+L("M-104,66 L24,104",4,"#dba56a")+C(-106,65,7,"#c8402f",4)+'</g>'
    return o+P("M-86,98 Q-92,80 -74,76 L-56,80 Q-46,88 -52,100 Q-60,110 -72,108 Q-82,108 -86,98Z",PEAU,4.5)+P("M86,98 Q92,80 74,76 L56,80 Q46,88 52,100 Q60,110 72,108 Q82,108 86,98Z",PEAU,4.5)
def vieux(**k): return tete(52,62,o=False,c="#e6b88f",c2="#bf8b62",sc=None,n="gros",**k)
def rocher(): # il tire sur cette epee depuis soixante ans
    o=plastron("#aaa79b","#787467")+dans_casque(vieux(px=6,mi=.3)+blancs_sourcils(y=-30)+barbe(150,w=52)+moustache()+levres(44),c="#b9b5a8",c2="#857f70",pl=None)
    o+=g(0,24,ombre("M-150,190 Q-148,126 -100,116 Q-60,92 -10,104 Q50,90 96,114 Q146,124 150,190Z","#8a93a0","#5f6875","M50,90 Q90,140 60,200 H160 V90Z",6)+L("M-96,140 l20,12 l-6,18 M60,130 l-12,16 l16,14",4,"#5f6875")+P("M-118,120 q14,-14 28,-4 q12,-8 20,4 q-22,10 -48,0Z",V,4))
    o+=g(0,136,P("M-9,0 V-18 H9 V0Z","#cdd6de",4.5)+P("M-50,-30 H50 V-18 H-50Z",OR1,4.5)+P("M-7,-30 V-62 H7 V-30Z",BOIS2,4.5)+C(0,-68,9,OR1,4.5)+L("M-14,0 H14",5))
    return o+gantelet(-2,90,0)+L("M-62,92 l-14,-6 M62,92 l14,-6",4.5,"#fff6e0")
def fond(): return muraille()+nimbe(150,242,114)
# Le symbole de la famille, sa couleur, et ses six cartes : titre (le meme que dans CollectionWords.kt), dessin, et la taille
# et la hauteur du personnage sur son fond. Sans taille, le dessin remplit deja la carte : il est seulement decale.
COULEUR="#34609f"
SYMBOLE=lambda h:f'<path d="M-17,24 Q-20,-2 -14,-12 Q-8,-20 0,-20 Q8,-20 14,-12 Q20,-2 17,24 Q0,30 -17,24Z" fill="#fff"/><path d="M0,-20 Q6,-32 24,-26 Q20,-14 12,-13Z" fill="#fff"/><path d="M-17,-1 H-3 M3,-1 H17" stroke="{h}" stroke-width="5"/><path d="M0,4 V24 M-9,9 V19 M9,9 V19" stroke="{h}" stroke-width="3" stroke-linecap="round"/>'
CARTES=(("LE HEAUME",heaume,None,-20),("LA TRAPPE",trappe,.92,256),("LA MÈCHE",meche,.98,262),("LA MONTURE",monture,None,-14),("LES MAILLES",mailles,.94,222),("LE ROCHER",rocher,.94,208))
