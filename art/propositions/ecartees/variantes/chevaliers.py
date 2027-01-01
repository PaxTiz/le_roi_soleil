# Les Chevaliers : l'armure est trop grande, puis a la bonne taille, puis rouillee.
from outils import *
def berceau(): # son berceau est un bouclier
    o=g(0,-10,miroir(lambda s:E(50,4,8,11,PEAU if s>0 else PEAU2,4.5))+tete(52,52,o=False,mi=0,p=7.5,n="petit",b="dent")+casserole())
    o+=ombre("M-118,34 Q0,58 118,34 Q118,120 0,170 Q-118,120 -118,34Z","#34609f","#24457a","M50,30 Q80,100 0,180 H130 V30Z",6)+f'<path d="M-104,48 Q0,70 104,48" fill="none" stroke="{OR1}" stroke-width="5"/>'+g(0,104,soleil_simple(0,0),1.9)
    o+=P("M-62,52 Q-68,32 -50,32 Q-38,30 -36,46 L-38,60 H-58Z",PEAU,4.5)+g(84,-4,L("M0,48 V0",10)+L("M0,48 V0",4.5,BOIS1)+C(0,-14,19,"#9aa2b2",4.5)+"".join(P(f"M-4,-32 L0,-44 L4,-32Z",ACIER,3.5,f'transform="rotate({a} 0 -14)"') for a in range(0,360,60)),1,16)
    return o+P("M70,54 Q64,34 82,34 Q96,32 98,46 L96,58 H74Z",PEAU,4.5)+L("M-132,70 q-10,24 4,48 M132,70 q10,24 -4,48",4.5,"#fff6e0")
def cor(): # il reclame son biberon au cor de chasse
    o=plastron(w=70)+P("M0,-74 Q-70,-72 -68,10 Q-66,66 0,76 Q66,66 68,10 Q70,-72 0,-74Z","#8795a6",5.5)+"".join(L(f"M{x},{y} q6,7 12,0",3,"#5f6d80") for y,xs in((-62,(-18,-4,10)),(-50,(-48,-34,28,42)),(66,(-20,-6,8))) for x in xs)
    o+=tete(52,54,o=False,mi=0,px=8,py=-3,p=7.5,n="petit",b="o",j=.8)
    o+=ombre("M4,28 Q56,78 96,24 Q116,-14 96,-76 L148,-96 Q166,-4 128,52 Q74,112 -2,46Z","#efe1bd","#c9b27e","M120,-90 Q140,10 60,90 H170 V-90Z",5.5)+P("M88,-74 Q118,-72 152,-102 L156,-88 Q122,-56 92,-60Z",OR1,4.5)+P("M44,54 L60,46 L68,66 L50,74Z",OR1,4)+P("M108,0 L134,8 L130,24 L103,14Z",OR1,4)
    return o+gantelet(36,86,-12)+L("M112,-112 l-4,-18 M130,-116 l6,-18 M94,-104 l-14,-12",5,"#fff6e0")
def tournoi(): # lance en bois, casserole, et un fougueux destrier
    o=plastron("#a9b9cc","#7f93aa",66)+g(0,0,tete(54,56,px=8,mi=0,n="petit",b="trou")+casserole())
    o+=P("M-52,150 L-70,70 L-58,66 L-36,150Z",BOIS1,4.5)+ombre("M-60,96 Q-104,98 -126,74 Q-142,66 -132,48 L-86,16 Q-84,-2 -74,-6 L-66,10 Q-38,26 -44,86Z","#b9794a","#8d5430","M-80,10 Q-50,40 -70,100 H-30 V0Z",5)+P("M-70,8 Q-44,8 -36,34 Q-28,60 -36,88 Q-54,70 -52,48 Q-52,24 -70,8Z","#4a2c1a",4.5)+C(-88,40,7,"#fff",3.5)+dot(-90,40,3.4)+dot(-122,60,3)+L("M-112,42 Q-104,60 -94,70 M-94,70 L-54,62",4,"#c8402f")
    return o+g(96,60,L("M0,80 L0,-176",15)+L("M0,80 L0,-176",7,"#dba56a")+P("M-16,-10 H16 L10,-34 H-10Z",OR1,4.5)+P("M2,-170 L44,-158 L2,-142Z","#c8402f",4.5),1,10)+gantelet(88,88,0)
def trappe(fille=False): # il s'est faufile dans l'armure de son pere
    a,v=casque(); o=g(0,-96,a+P("M-60,-20 Q-60,-44 0,-46 Q60,-44 60,-20 V10 Q50,40 0,62 Q-50,40 -60,10Z",ACIER,5)+L("M-46,-12 H-8 M8,-12 H46",9)+L("M0,0 V44 M-18,8 V34 M18,8 V34",4),.66)
    o+=ombre("M-124,170 Q-134,-30 -56,-50 H56 Q134,-30 124,170Z",ACIER,ACIER2,"M70,-60 Q110,40 80,180 H150 V-60Z",6)+miroir(lambda s:P("M60,-48 Q126,-50 134,24 Q100,40 78,20Z",ACIER if s>0 else ACIER2,5.5))+"".join(dot(x,y,3.6) for x,y in((-92,140),(92,140),(-70,0),(70,0)))
    o+=P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z",NUITE,6)
    o+=clip("M-58,-4 H58 V116 H-58Z",g(0,60,tete(56,58,mi=0,px=-6,n="petit",b="trou")+((frange("#c65a2b")+cils()+tresse(-60,14,2,"#c65a2b",OR1,-2)) if fille else ""),.84)+P("M-50,108 Q-54,92 -38,92 Q-26,92 -26,104 V120 H-48Z",PEAU,4.5))+P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z","none",6)
    if fille: o+=tresse(43,76,3,"#c65a2b",OR1,1,11)
    return o+ombre("M58,2 L112,-14 V122 L58,110Z",ACIER,ACIER2,"M90,-20 H130 V130 H84Z",5)+C(100,54,5,OR1,3.5)+P("M52,10 h12 v16 h-12Z M52,84 h12 v16 h-12Z",OR2,3.5)
def table_ronde(): # sous la nappe, avec le poulet
    o=P("M-130,-30 H130 V170 H-130Z",NUITE,0)+g(0,42,tete(54,56,px=-7,mi=.05,n="petit",b="trou",c=PEAU))+g(0,42,L("M-30,-46 Q-26,-66 -8,-62 M-4,-52 Q4,-72 18,-62 M22,-48 Q36,-62 40,-46",13)+L("M-30,-46 Q-26,-66 -8,-62 M-4,-52 Q4,-72 18,-62 M22,-48 Q36,-62 40,-46",6,"#8a5434"))
    o+=plastron("#a9b9cc","#7f93aa",60,106)
    for s in(1,-1): o+=f'<g transform="scale({s},1)">'+ombre("M-146,-60 H-6 Q-22,20 -66,70 Q-92,110 -96,176 H-150Z",LIN,LIN2,"M-60,-60 Q-60,60 -130,176 H-90 Q-60,60 0,-60Z",5.5)+L("M-112,-46 Q-110,60 -126,160 M-78,-46 Q-80,40 -106,110",4,LIN2)+'</g>'
    o+=ombre("M-150,-84 H150 V-54 Q0,-38 -150,-54Z",BOIS1,BOIS2_,"M60,-90 H160 V-40 H60Z",5.5)+P("M-96,-88 Q-96,-112 -62,-114 Q-28,-112 -28,-88Z","#c98542",5)+L("M-40,-106 L-18,-122",11)+L("M-40,-106 L-18,-122",5,LIN)+E(-62,-86,48,6,"#dfe3ea",4.5)+P("M60,-130 H96 Q94,-104 82,-102 V-92 H92 V-86 H64 V-92 H74 V-102 Q62,-104 60,-130Z",OR1,4.5)
    return o+g(72,74,L("M0,22 L0,-8",13)+L("M0,22 L0,-8",6,LIN)+P("M-4,0 Q-28,-18 -18,-44 Q-4,-62 16,-46 Q30,-24 6,0Z","#c98542",5)+F("M14,-46 Q2,-40 8,-28 Q18,-26 23,-32Z",LIN),1,-22)+P("M58,104 Q52,86 68,84 H86 Q98,90 94,102 Q90,114 76,112 Q62,114 58,104Z",PEAU,4.5)
def duel(): # trois avant midi
    o=plastron()+P("M-60,-2 Q-72,-74 0,-84 Q72,-78 60,2 Q66,40 52,52 H-50 Q-66,36 -60,-2Z","#7a3f22",5)+tete(56,66,px=8,mi=.3,d=2,b="sourire")+P("M-60,4 Q-68,-70 -8,-78 Q52,-88 60,-18 Q62,-6 58,6 Q52,-34 22,-40 Q-6,-22 -26,-40 Q-52,-30 -60,4Z","#7a3f22",5)
    o+=boutons()+P("M-44,24 l24,-8 l4,11 l-24,8Z",LIN,3.5)+P("M-36,14 l12,24 l-9,4 l-12,-24Z",LIN,3.5) # le premier a presque touche
    o+=g(-98,44,P("M-5,0 L-3,-150 H3 L5,0Z","#cdd6de",4)+E(0,2,20,9,OR1,4.5)+P("M-5,8 H5 V30 H-5Z",BOIS2_,4),1,-10)+gantelet(-98,66,0)
    rose=C(0,0,12,"#c8402f",4.5)+L("M-5,2 q0,-8 6,-7 q5,3 0,8",3,"#8f2620"); return o+L("M10,48 Q34,56 56,44",7)+L("M10,48 Q34,56 56,44",3,V)+g(64,40,rose)
def blason(): # le lion de la famille tire maintenant la langue
    o=plastron()+P("M-60,0 Q-70,-76 4,-84 Q72,-78 60,2 Q64,36 50,46 H-50 Q-66,34 -60,0Z","#3a2a3a",5)+tete(56,66,px=-5,py=4,mi=.25,d=2,b="sourire")+P("M-60,-2 Q-64,-74 0,-78 Q64,-74 60,-2 Q48,-40 30,-30 Q20,-50 2,-34 Q-14,-52 -28,-32 Q-48,-38 -60,-2Z","#3a2a3a",5)+boutons()
    o+=ombre("M-96,74 Q0,92 96,74 Q100,160 0,214 Q-100,160 -96,74Z","#34609f","#24457a","M46,70 Q70,140 0,220 H110 V70Z",6)+L("M-84,88 Q0,104 84,88",4.5,OR1)
    o+=g(-4,138,ombre(feston([(44*math.cos(a),44*math.sin(a)) for a in[i*math.pi/5 for i in range(10)]],.3),"#c8742a","#96501a","M14,-60 Q34,0 8,60 H60 V-60Z",4.5)+C(-25,-27,9,OR1,4)+C(25,-27,9,OR1,4)+E(0,0,29,28,OR1,4.5)+dot(-11,-6,4)+L("M6,-5 q6,-7 12,0",4)+P("M-6,3 H6 L0,9Z",INK,2)+P("M-5,13 Q-7,32 4,32 Q12,30 8,12Z","#c8402f",3.5)+L("M-15,10 Q-6,17 0,10 Q7,17 16,9",4))
    return o+g(86,96,L("M0,44 L0,-24",11)+L("M0,44 L0,-24",5,BOIS1)+P("M-8,-22 H8 V-32 H-8Z",ACIER,4)+P("M-9,-32 Q-10,-50 2,-58 Q10,-46 9,-32Z","#c8402f",4),1,24)+gantelet(82,112,10)
def meche(fille=False): # casque obligatoire, mais perce
    R="M10,-96 Q-6,-132 26,-132 M24,-92 Q22,-126 50,-118 M-4,-94 Q-30,-122 -10,-134"
    o=plastron()+dans_casque(tete(54,60,o=False,px=5,py=-5,mi=.3,d=2,b="moue")+boutons(),pl=None)+L(R,16)+L(R,8,"#c8402f")
    o+=P("M-6,-64 Q-60,-58 -50,18 Q-34,2 -28,-16 Q-16,-44 16,-58Z","#c8402f",5)+L("M-14,-54 Q-40,-38 -42,-6",3.5,"#8f2620")+C(78,20,6,OR1,4)+C(78,34,7,"none",4)
    if fille: o+=cils()+tresse(-50,66,2,"#c8402f",OR1,-4,14)
    return o+P("M34,86 Q28,56 42,46 Q56,38 66,48 L72,96Z",ACIER,5)+L("M46,52 L52,72 M58,48 L62,70",3.5)
def ecuyers(): # elle porte ses deux ecuyers
    def p(s): return g(0,0,P("M-26,18 Q-32,52 -30,70 H30 Q32,52 26,18Z",ACIER,4.5)+ombre("M0,-38 Q-36,-38 -36,-4 V14 Q-32,32 0,34 Q32,32 36,14 V-4 Q36,-38 0,-38Z",ACIER,ACIER2,"M14,-40 Q34,0 10,40 H44 V-40Z",4.5)+E(0,4,25,22,PEAU,4)+oeil(-10,0,9,10,-8+2*s,1,4)+oeil(11,0,9,10,13+2*s,1,4)+L("M-8,14 Q1,21 10,13",3.5)+P("M-40,-10 Q-36,-44 0,-45 Q36,-44 40,-10 Q0,-26 -40,-10Z",ACIER,4.5))
    o=plastron(w=92)+g(-113,14,p(-1),1,-6)+g(113,14,p(1),1,6)+plume(0,-88,V,V2,.9,14)
    a,v=casque(pl=None); o+=a+miroir(lambda s:P("M54,4 Q72,30 60,70 Q52,82 44,70 Q52,40 46,20Z","#a8492b",4.5))+tete(52,60,o=False,mi=.1,b="rire",j=.8)+L("M-36,-8 l-8,-5 M36,-9 l8,-5",4)+v
    return o+gantelet(-108,92,0)+gantelet(108,92,0,-1)
def porte(): # comme ca, personne n'entre sans lui
    o=ombre("M-128,170 V-60 Q-120,-146 0,-148 Q120,-146 128,-60 V170Z",BOIS1,BOIS2_,"M60,-160 Q100,0 70,180 H140 V-160Z",6)+L("M-84,-128 V170 M-42,-142 V170 M42,-142 V170 M84,-128 V170",4,"#6b3d22")+"".join(P(f"M-128,{y} H128 V{y+16} H-128Z","#6f7788",4.5)+"".join(dot(x,y+8,3.4) for x in(-108,-64,64,108)) for y in(-84,94))+f'<circle cx="104" cy="20" r="14" fill="none" stroke="{INK}" stroke-width="11"/><circle cx="104" cy="20" r="14" fill="none" stroke="{OR1}" stroke-width="5"/>'
    o+=plastron(w=80)+dans_casque(tete(54,62,o=False,mi=.15,b="rire")+moustache("#3a2a3a",2,40))
    return o+gantelet(-112,76,-90)+gantelet(112,76,90,-1)
def moulin(): # un plat a barbe sur la tete, comme un certain hidalgo
    o=g(94,-52,P("M-26,70 L-17,-22 H17 L26,70Z",LIN,4.5)+P("M-22,-20 L0,-46 L22,-20Z","#c8402f",4.5)+"".join(f'<g transform="translate(0,-18) rotate({a})">{P("M-3,0 H3 V-54 H-3Z",BOIS1,3)}{P("M3,-16 H19 V-52 H3Z",LIN,3)}</g>' for a in(20,110,200,290))+C(0,-18,5,OR1,3.5)+P("M-8,70 V50 Q0,40 8,50 V70Z",BOIS2_,3.5),1)
    o+=plastron("#aab4c0","#77828f")+miroir(lambda s:P("M46,10 Q74,18 64,52 Q54,66 44,48Z",BLANC if s>0 else BLANC2,4.5))+tete(52,68,px=8,py=-2,mi=0,sc=None,n="gros",b="o")+blancs_sourcils(y=-32)+rides()
    o+=P("M0,28 Q-10,24 -26,34 Q-38,38 -48,24 Q-40,26 -28,20 Q-12,12 0,22 Q12,12 30,20 Q42,26 50,24 Q40,38 28,34 Q12,24 0,28Z",BLANC,4.5)+P("M-9,56 Q0,62 10,56 Q10,88 0,100 Q-10,88 -9,56Z",BLANC,4.5)
    o+=ombre("M-84,-38 Q-50,-54 -42,-58 Q-36,-92 0,-94 Q36,-92 42,-58 Q52,-54 84,-38 Q0,-62 -84,-38Z",OR1,OR2,"M14,-100 Q30,-60 30,-44 H90 V-100Z",5)
    return o+g(-94,66,L("M0,90 V-170",14)+L("M0,90 V-170",6.5,BOIS1)+P("M-11,-166 L0,-198 L11,-166Z",ACIER,4.5),1,-8)+gantelet(-92,84,0)
def burette(): # son genou annonce la pluie
    o=plastron("#b9b5a8","#8b8474")+dans_casque(tete(54,62,o=False,c="#eec19a",c2="#c9946a",px=-5,py=3,mi=.3,sc=None,n="gros",b="sourire")+blancs_sourcils()+moustache(BLANC,0,44)+levres(44),c="#c7c2b4",c2="#938b79",pl="#9a9184",pl2="#6b6458")
    o+=F("M-70,-54 q10,8 4,20 q-12,0 -4,-20Z M64,40 q10,8 4,20 q-12,0 -4,-20Z",ROUILLE)
    nuage=P("M-30,10 Q-44,8 -40,-6 Q-40,-18 -26,-18 Q-20,-32 -4,-28 Q14,-34 20,-18 Q38,-18 36,-2 Q36,10 24,10Z","#8f9db3",4.5)+L("M-20,20 l-5,12 M0,20 l-5,12 M18,20 l-5,12",4,"#6fb2d8")
    o+=g(104,-76,nuage)
    return o+g(-92,54,P("M-26,44 Q-28,8 0,6 Q28,8 26,44Z","#c8402f",5)+P("M-7,8 V-6 H7 V8Z",OR1,4)+L("M4,-4 Q34,-30 52,-26",9)+L("M4,-4 Q34,-30 52,-26",4,OR1)+L("M-24,20 Q-44,18 -40,36 Q-34,44 -24,38",5)+F("M58,-20 q8,10 0,15 q-8,-5 0,-15Z",INK),1)+gantelet(-94,92,0)
def mailles(): # une maille a l'endroit, une maille en fer
    o=plastron("#b6bcc6","#838c9a")+C(0,-84,24,GRIS1,5)+L("M-16,-90 Q0,-102 16,-90",3.5,GRIS2)+tete(54,64,c="#f0c49e",c2="#cc966c",px=-3,py=5,mi=.2,sc=None,b="sourire")+besicles()+sourcils(21,-28,11,0,"#8d877a",5)+rides("#cc966c")+P("M0,-72 Q-62,-70 -60,2 Q-46,-38 0,-44 Q46,-38 60,2 Q62,-70 0,-72Z",GRIS1,5)+L("M-10,-62 Q-40,-54 -50,-22 M10,-62 Q40,-54 50,-22",3.5,GRIS2)
    t="M-62,96 H62 L70,190 H-70Z"; o+=P(t,"#8795a6",5.5)+clip(t,"".join(L(f"M{x},{y} q7,9 14,0",3.2,"#dfe5ec") for r,y in enumerate(range(104,196,11)) for x in range(-78+(r%2)*7,78,14)))+P(t,"none",5.5)
    for s in(1,-1): o+=f'<g transform="scale({s},1)">'+L("M-104,66 L24,104",9)+L("M-104,66 L24,104",4,"#dba56a")+C(-106,65,7,"#c8402f",4)+'</g>'
    return o+P("M-86,98 Q-92,80 -74,76 L-56,80 Q-46,88 -52,100 Q-60,110 -72,108 Q-82,108 -86,98Z",PEAU,4.5)+P("M86,98 Q92,80 74,76 L56,80 Q46,88 52,100 Q60,110 72,108 Q82,108 86,98Z",PEAU,4.5)
def vieux(c,c2,**k): return tete(52,62,o=False,c="#e6b88f",c2="#bf8b62",sc=None,n="gros",**k)
def rouille(): # le salut, coince en l'air depuis quarante ans
    o=plastron(ROUILLE,ROUILLE2)+F("M-50,120 q16,-8 20,8 q-8,14 -20,-8Z M40,160 q14,-10 22,6 q-10,12 -22,-6Z",ROUILLE2)
    o+=dans_casque(vieux(0,0,px=5,mi=.45)+blancs_sourcils()+barbe(126)+moustache()+levres(44),c=ROUILLE,c2=ROUILLE2,pl="#b7a58f",pl2="#85745f")+F("M-50,-76 q12,-4 14,8 q-8,8 -14,-8Z M46,-62 q10,2 8,12 q-10,2 -8,-12Z",ROUILLE2)
    o+=ombre("M62,128 Q138,110 122,20 L92,24 Q98,76 52,88Z",ROUILLE,ROUILLE2,"M100,120 Q130,80 112,20 H140 V130Z",5.5)+C(118,92,13,ROUILLE2,4.5)
    return o+g(96,-8,P("M-22,34 L-26,2 Q-28,-8 -18,-10 L-34,-44 Q-34,-54 -24,-52 L-4,-16 L14,-10 Q26,-4 24,10 L20,34Z",ROUILLE,5)+L("M-26,-46 L-8,-10 M-14,6 L10,2",3.5,ROUILLE2),1,-20)+L("M128,-28 l14,-8 M130,-8 l16,2",4.5,"#fff6e0")
def rocher(): # il tire depuis soixante ans
    o=plastron("#aaa79b","#787467")+dans_casque(vieux(0,0,px=6,mi=.3)+blancs_sourcils(y=-30)+barbe(150,w=52)+moustache()+levres(44),c="#b9b5a8",c2="#857f70",pl=None)
    o+=g(0,24,ombre("M-150,190 Q-148,126 -100,116 Q-60,92 -10,104 Q50,90 96,114 Q146,124 150,190Z","#8a93a0","#5f6875","M50,90 Q90,140 60,200 H160 V90Z",6)+L("M-96,140 l20,12 l-6,18 M60,130 l-12,16 l16,14",4,"#5f6875")+P("M-118,120 q14,-14 28,-4 q12,-8 20,4 q-22,10 -48,0Z",V,4))
    o+=g(0,136,P("M-9,0 V-18 H9 V0Z","#cdd6de",4.5)+P("M-50,-30 H50 V-18 H-50Z",OR1,4.5)+P("M-7,-30 V-62 H7 V-30Z",BOIS2_,4.5)+C(0,-68,9,OR1,4.5)+L("M-14,0 H14",5))
    return o+gantelet(-2,90,0)+L("M-62,92 l-14,-6 M62,92 l14,-6",4.5,"#fff6e0")
def nid(): # il ne bouge plus, pour les petits
    o=plastron("#aaa79b","#787467")+dans_casque(vieux(0,0,px=4,py=-7,mi=.25)+blancs_sourcils(y=-30)+barbe(128)+moustache()+levres(44),c="#b9b5a8",c2="#857f70",pl=None)
    o+=L("M76,-20 L140,-60 M76,10 L140,30 M78,-6 L136,-14 M96,-32 Q102,-14 96,14 M118,-46 Q126,-14 118,22",3,"#f4f4f4")+L("M-76,60 L-130,90 M-70,74 L-112,124 M-96,72 Q-96,86 -86,96",3,"#f4f4f4")
    o+=P("M-52,-96 Q-56,-124 -30,-120 H32 Q56,-124 52,-94 Q30,-74 0,-74 Q-32,-74 -52,-96Z",BOIS1,5)+L("M-44,-104 L-10,-86 M-20,-116 L24,-84 M8,-116 L44,-98 M-46,-88 L-4,-112 M0,-82 L42,-112",3.5,BOIS2_)
    oiseau=lambda x:g(x,-124,C(0,0,13,"#e8b04a",4)+P("M-6,-3 L0,-16 L6,-3Z","#f08a24",3.5)+dot(-7,-2,2.4)+dot(7,-2,2.4))
    return o+oiseau(-20)+oiseau(10)+g(52,-128,P("M-22,6 Q-20,-18 2,-18 Q22,-16 26,2 L42,6 L24,16 Q0,24 -22,6Z","#3a3444",4.5)+P("M-18,-4 L-36,0 L-19,6Z","#f0a12c",3.5)+dot(-8,-6,3.2,"#fff"),.9)
CHEVALIERS=( # titre, histoire, dessin, taille, hauteur
 (("LE HEAUME","Né dans le casque de son père. Quand il appelle, ça résonne dans tout le château.",heaume,None,-20),("LE BOUCLIER","Son berceau est un bouclier. Quand il appelle, toute la garnison vient bercer.",berceau,.96,222),("LE COR","Il appelle son biberon au cor de chasse. Trois royaumes sont déjà levés.",cor,.94,262)),
 (("LE TOURNOI","Il s’est faufilé entre les jambes des chevaux. Il a gagné, et personne n’a compris comment.",tournoi,.94,262),("LA TRAPPE","Il s’est faufilé dans l’armure de son père. Il a même ajouté une porte.",trappe,.92,256),("LA TABLE RONDE","Il s’est faufilé sous la Table ronde. Il manque une cuisse, et chacun soupçonne l’autre.",table_ronde,.96,248)),
 (("LE DUEL","Duels interdits par ordre du Roi. Il en a trois avant midi.",duel,1,236),("LE BLASON","Interdit de toucher au blason. Le lion de la famille tire maintenant la langue.",blason,.86,200),("LA MÈCHE","Casque obligatoire. Il a fait percer le sien pour laisser passer sa mèche.",meche,.98,262)),
 (("LA MONTURE","Son cheval était fatigué. Il le porte.",monture,None,-14),("LES ÉCUYERS","Elle porte ses deux écuyers sur les épaules. Ils ont peur de salir leurs bottes.",ecuyers,.95,256),("LA PORTE","Il porte la porte du château. Comme ça, personne n’entre sans lui.",porte,.94,252)),
 (("LE MOULIN","Il devine un géant derrière chaque moulin. Les meuniers sont très fâchés.",moulin,1,242),("LA BURETTE","Son genou grince avant l’orage. Il devine la pluie, et sort la burette.",burette,.96,252),("LES MAILLES","Elle devine la taille de chacun d’un coup d’œil. Une maille à l’endroit, une maille en fer.",mailles,.94,222)),
 (("LA ROUILLE","Il impose le salut depuis quarante ans. Son bras est resté coincé en l’air.",rouille,.96,246),("LE ROCHER","Il tire sur cette épée depuis soixante ans. Il impose à tout le monde d’attendre son tour.",rocher,.94,208),("LE NID","Il monte la garde depuis si longtemps qu’un merle niche sur son casque. Il impose le silence, pour les petits.",nid,.9,270)))
