# Les Perruques : plus on est vieux, plus la coiffure est haute.
from outils import *
ROSE,ROSE2="#d9808f","#a9536a"; BORD,BORD2="#8f2f3c","#661f2b"
def heritier(fille=False): # on souleve la perruque pour verifier qu'il est dessous
    c=[(0,-138),(-50,-140),(-96,-112),(-122,-66),(-130,-14),(-128,38),(-114,86),(-78,112)]
    o=ombre(feston(c+[(0,112)]+[(-x,y) for x,y in reversed(c[1:])],.3),POUDRE,POUDRE2,"M50,-180 Q110,0 50,130 H170 V-180Z",6)+"".join(L(f"M{x-10},{y+6} q-2,-16 12,-14 q12,4 4,14 q-6,4 -10,-2",4,"#a795bb") for x,y in((-60,-90),(-92,-30),(-94,34),(64,-90),(94,-30),(92,34),(0,-104)))
    o+=P("M-64,96 Q-62,70 0,70 Q62,70 64,96 V170 H-64Z",LIN,5)
    o+=g(0,40,tete(50,50,mi=0,py=-5,p=7.5,n="petit",b="dent"),1)+P("M-66,18 Q-52,-46 0,-46 Q54,-46 66,18 Q46,-8 30,-6 Q16,-22 0,-6 Q-16,-22 -30,-6 Q-48,-8 -66,18Z",POUDRE,5.5)
    if fille: return o+"".join(C(x,y,5.5,"#fff",3.5) for x,y in((-30,92),(-16,99),(0,102),(16,99),(30,92)))+cils(20,38)+noeud(50,-92,ROSE,2.3)
    return o+noeud(0,98,BORD,1.3)
def nuage(): # il eternue, et le salon disparait
    nu=lambda x,y,s,c="#fbf6ee":g(x,y,P("M-34,14 Q-52,10 -46,-8 Q-44,-22 -28,-20 Q-20,-38 0,-32 Q22,-38 28,-18 Q48,-16 44,4 Q42,16 28,16Z",c,4.5),s)
    o=nu(-92,-88,1.1,"#ece4dc")+nu(90,-96,1,"#ece4dc")+buste(ROSE,ROSE2,66)+P("M-44,70 Q0,100 44,70 L36,58 H-36Z",LIN,4.5)
    o+=coiffe(oeuf(54,54,PEAU,PEAU2)+joues((-32,18,13),(32,18,13),o=.8)+L("M-34,-10 L-12,0 L-34,8 M34,-12 L12,-2 L34,6",5.5)+nez("petit")+P("M-14,26 Q0,20 16,25 Q20,44 2,46 Q-16,44 -14,26Z","#5c1a22",4.5),haut=92,w=58)
    o+=g(88,46,P("M-7,30 H7 V-4 H-7Z",OR1,4.5)+C(0,-22,27,"#f8dbe0",5)+L("M-14,-26 q4,-10 14,-12 M4,-10 q12,-2 14,-12",3.5,ROSE),1,14)+P("M72,78 Q66,60 84,58 Q102,58 100,74 L98,88 H76Z",PEAU,4.5)
    return o+nu(-92,64,1.25)+nu(-118,-10,.8)+nu(112,-22,.75)+nu(2,112,1.3)+"".join(dot(x,y,3.6,"#fff") for x,y in((-60,-118),(60,-122),(-128,-46),(132,-60),(-70,26),(126,34)))
def couffin(): # la perruque de son oncle, a l'envers
    o=ombre("M-112,18 Q-130,-70 -66,-112 Q0,-146 66,-112 Q130,-70 112,18Z",POUDRE,POUDRE2,"M40,-150 Q110,-60 60,30 H140 V-150Z",5.5)+P("M-88,26 Q-98,-54 0,-76 Q98,-54 88,26Z","#a795bb",5)
    o+=g(0,-30,"".join(C(60*math.cos(a),-4+60*math.sin(a),13,LIN,4.5) for a in[math.pi*(1+i/7) for i in range(8)])+tete(52,50,o=False,mi=0,px=5,py=-3,p=7.5,n="petit",b="dent"))+L("M0,-76 q-12,10 -2,18 q10,2 8,-8",4.5,"#8a5434")
    c=[(-120,30),(-132,66),(-122,104),(-96,136),(-58,156),(-18,164)]
    o+=ombre(feston([(0,34)]+c+[(-x,y) for x,y in reversed(c)],.28),POUDRE,POUDRE2,"M50,20 Q100,90 20,180 H150 V20Z",6)+"".join(L(f"M{x-10},{y+6} q-2,-16 12,-14 q12,4 4,14 q-6,4 -10,-2",4,"#a795bb") for x,y in((-90,76),(-48,104),(0,120),(50,104),(92,76),(-20,70),(24,72)))
    return o+noeud(-112,30,BORD,1.3)+noeud(112,30,BORD,1.3)+P("M-46,42 Q-52,24 -36,22 Q-22,22 -22,36 L-24,48 H-42Z",PEAU,4.5)+P("M46,42 Q52,24 36,22 Q22,22 22,36 L24,48 H42Z",PEAU,4.5)
def buffet(): # la piece montee avance toute seule
    et=lambda y,w,h,c,c2:ombre(f"M{-w},{y} V{y-h} H{w} V{y}Z",c,c2,f"M{w*.4},{y-h-6} H{w+10} V{y+6} H{w*.3}Z",5)+P(f"M{-w-4},{y-h-4} H{w+4} V{y-h+6} "+" ".join(f"Q{w+4-(i+.5)*(2*w+8)/5:.0f},{y-h+24} {w+4-(i+1)*(2*w+8)/5:.0f},{y-h+6}" for i in range(5))+"Z",LIN,4.5)
    o=tete(52,54,mi=0,px=-8,n="petit",b="trou")+et(-26,66,34,"#f0b9c4","#cf8a9b")+et(-64,46,30,"#f6dfa4","#d6b468")+et(-98,28,24,"#f0b9c4","#cf8a9b")+C(0,-134,10,"#c8402f",4.5)+L("M2,-143 q4,-10 14,-10",3.5)
    o+="".join(C(x,y,5.5,"#c8402f",3.5) for x,y in((-40,-40),(0,-38),(40,-40),(-24,-74),(24,-74)))
    o+=ombre("M-150,66 Q-120,40 -66,48 Q-30,70 0,62 Q36,72 70,48 Q120,42 150,66 V180 H-150Z",LIN,LIN2,"M70,40 Q100,110 60,190 H160 V40Z",5.5)+L("M-100,70 Q-104,120 -116,170 M-50,76 Q-52,130 -60,170 M0,80 V170 M52,78 Q56,130 62,170",4,LIN2)
    return o+P("M-60,62 Q-66,44 -50,42 Q-36,42 -34,56 L-38,70 H-56Z",PEAU,4.5)+P("M60,62 Q66,44 50,42 Q36,42 34,56 L38,70 H56Z",PEAU,4.5)
def cachette(): # dans la coiffure de sa mere
    c=[(0,-144),(-52,-142),(-94,-112),(-112,-64),(-118,-12),(-114,40),(-104,88)]
    o=ombre(feston(c+[(-84,130),(84,130)]+[(-x,y) for x,y in reversed(c[1:])],.3),POUDRE,POUDRE2,"M50,-180 Q100,0 50,150 H170 V-180Z",6)
    o+="".join(L(f"M{x-10},{y+6} q-2,-16 12,-14 q12,4 4,14 q-6,4 -10,-2",4,"#a795bb") for x,y in((-74,-84),(-90,-18),(-84,44),(76,-84),(92,-18),(86,44),(0,-118)))
    o+=clip("M-62,-26 Q-62,-86 0,-88 Q62,-86 62,-26 Q62,30 0,32 Q-62,30 -62,-26Z",F("M-80,-100 H80 V50 H-80Z",NUITE)+g(0,-22,tete(50,52,o=False,mi=0,px=7,n="petit",b="trou")))+P("M-62,-26 Q-62,-86 0,-88 Q62,-86 62,-26 Q62,30 0,32 Q-62,30 -62,-26Z","none",5.5)
    o+="".join(C(x,y,13,POUDRE if x<20 else POUDRE2,4.5) for x,y in((-56,14),(-32,30),(0,36),(32,30),(56,14)))
    # le front et le regard de la mere, qui n'a rien remarque
    return o+g(0,136,oeuf(66,74,"#f8dccb","#e2b49d")+P("M0,-82 Q-74,-80 -72,-8 Q-54,-50 0,-56 Q54,-50 72,-8 Q74,-80 0,-82Z",POUDRE,5)+regard(25,-8,17,0,-4,"#f8dccb",.35,7)+sourcils(25,-36,12,w=5)+L("M-44,-10 l-9,-5 M44,-11 l9,-5",4))
def envers(): # on croit qu'il arrive : il s'en va
    o=habit("#34609f","#24457a",68)+tete(56,62,mi=0,px=3,py=3,n="petit",b="trou",sc=None,e=27,r=15)
    c=[(0,-98),(-38,-96),(-62,-72),(-72,-38),(-74,0),(-66,34)]
    o+=ombre(feston(c+[(-44,40),(-46,6),(-30,-18),(0,-24),(30,-18),(46,6),(44,40)]+[(-x,y) for x,y in reversed(c[1:])],.26),POUDRE,POUDRE2,"M26,-120 Q60,-30 50,60 H100 V-120Z",5.5)+L("M-36,-62 Q0,-80 36,-62 M-44,-40 Q0,-58 44,-40",4,"#a795bb")
    return o+P("M-7,-34 Q-10,-8 -7,10 Q-6,20 2,26 Q9,18 8,8 Q10,-10 7,-34Z",POUDRE,4.5)+L("M0,-14 V12",3,"#a795bb")+noeud(0,-36,INK,1.2)+noeud(0,8,INK,.55)+L("M-96,40 h-30 M-92,62 h-22 M-98,18 h-20",5,"#fff6e0")
def teinture(mains=False): # perruque blanche obligatoire
    N,N2="#8ecf3f","#5b9a24"
    o=habit(BORD,BORD2)+coiffe(tete(54,64,mi=.3,px=7,d=2,b="sourire")+boutons(),haut=112,c=N,c2=N2,trait=N2)
    o+="".join(P(f"M{x-5},{y} Q{x-8},{y+16} {x},{y+22} Q{x+8},{y+16} {x+5},{y}Z",N,3.5) for x,y in((-72,52),(74,54),(-46,-30)))
    if mains: o+=bras(-58,118,-92,100,BORD2)+bras(58,118,96,90,BORD)
    seau=P("M-118,104 Q-118,90 -102,90 H-88 Q-74,92 -76,104 Q-82,116 -98,114 Q-114,116 -118,104Z",PEAU,4.5) if mains else ""
    return o+g(-98,64,P("M-22,-18 H22 L18,34 H-18Z","#9aa2b2",5)+E(0,-18,22,7,N,4.5)+P("M12,-14 q4,20 9,22 q5,-4 1,-22Z",N,3.5))+seau+g(98,48,L("M0,40 V-20",11)+L("M0,40 V-20",5,BOIS1)+P("M-12,-20 H12 V-30 H-12Z",ACIER,4)+P("M-12,-30 L-9,-54 L0,-46 L8,-56 L12,-30Z",N,4),1,12)+P("M84,92 Q78,76 92,72 H106 Q116,78 112,90 Q106,100 96,98 Q86,100 84,92Z",PEAU,4.5)
def crete(): # la mode de Londres, avec trois siecles d'avance
    o=habit("#3a2a3a","#241826")+tete(56,66,mi=.32,px=6,d=3,b="sourire")+boutons()+L("M-50,-26 Q-46,-44 -36,-52 M50,-26 Q46,-44 36,-52",3.5,PEAU2)
    o+=ombre("M-22,-52 L-34,-84 L-20,-80 L-26,-116 L-10,-104 L-6,-142 L8,-112 L24,-134 L22,-100 L40,-106 L28,-76 L38,-74 L22,-50 Q0,-62 -22,-52Z",POUDRE,POUDRE2,"M10,-150 Q24,-90 8,-40 H50 V-150Z",5.5)+L("M-6,-66 L-6,-110 M8,-66 L14,-104",3.5,"#a795bb")
    return o+C(58,18,5,OR1,3.5)+C(59,30,6,"none",4)+L("M-64,86 L-40,112 M64,86 L40,112",4,"#8795a6")+"".join(P(f"M{x-5},{y} L{x},{y-13} L{x+5},{y}Z",ACIER,3.5) for x,y in((-58,78),(-42,70),(42,70),(58,78)))
def rat(): # interdit de sortir tete nue
    o=habit("#4c6a3f","#34502b")+tete(56,66,px=-7,mi=.3,d=2,b="moue")+boutons()+F("M-44,-40 Q0,-74 44,-40 Q40,-62 0,-64 Q-40,-62 -44,-40Z",PEAU2,.6)+"".join(L(f"M{x},{y} v-6",2.6,"#8a5434") for x,y in((-26,-50),(-12,-54),(2,-55),(16,-53),(30,-47),(-4,-46),(12,-44)))
    c=[(0,-30),(-26,-24),(-34,4),(-34,34),(-26,60),(-8,72)]
    o+=g(-98,38,ombre(feston(c+[(-x,y) for x,y in reversed(c[1:])],.3),POUDRE,POUDRE2,"M10,-50 Q24,20 0,90 H50 V-50Z",5)+"".join(L(f"M{x-8},{y+5} q-2,-13 10,-11 q10,3 3,11",3.5,"#a795bb") for x,y in((-12,0),(14,14),(-10,36),(12,46)))+noeud(0,62,INK,.8))
    return o+P("M-116,8 Q-122,-10 -104,-14 H-88 Q-76,-8 -80,4 Q-86,14 -98,12 Q-112,16 -116,8Z",PEAU,4.5)+L("M-98,-14 V2 M-90,-13 V0",3)+L("M-118,112 q-8,8 -2,16 M-80,112 q8,8 2,16",4,"#b6a5c8")
def voliere(): # les canaris ne paient pas de loyer
    o=habit("#34609f","#24457a",80)+coiffe(tete(54,64,c="#f8dccb",c2="#e2b49d",py=-5,mi=.05,b="rire",j=.9)+L("M-37,-4 l-9,-5 M37,-5 l9,-5",4),haut=104,w=66)
    o+=P("M-52,-96 Q-56,-214 0,-220 Q56,-214 52,-96 Q0,-82 -52,-96Z","#cfe3ea",0).replace('fill="#cfe3ea"','fill="#cfe3ea" fill-opacity=".55"')
    oi=lambda c,c2,s:P("M-20,4 Q-18,-20 4,-20 Q22,-18 24,0 L40,4 L22,14 Q-2,20 -20,4Z",c,4.5)+P("M-17,-6 L-31,-2 L-18,4Z","#f08a24",3.5)+dot(-7,-8,3.2)+P("M2,-4 Q14,-8 20,4 Q8,10 2,-4Z",c2,3.5)
    o+=g(-12,-124,oi("#f2c93c","#d9a01c",1))+g(16,-172,oi("#e86a5c","#b8403a",1),.82)+L("M-44,-154 H44",5,OR2)
    o+="".join(L(f"M{x},-94 Q{x*1.12},-190 0,-220",4.5) for x in(-52,-28,0,28,52))+L("M-50,-96 Q0,-82 50,-96",11)+L("M-50,-96 Q0,-82 50,-96",5,OR1)+L("M0,-220 v-8",6)+f'<circle cx="0" cy="-236" r="8" fill="none" stroke="{INK}" stroke-width="5"/>'
    return o+g(86,-128,P("M0,-14 Q10,0 0,14 Q-10,0 0,-14Z","#f2c93c",3.5),1,40)+g(-90,-150,P("M0,-14 Q10,0 0,14 Q-10,0 0,-14Z","#e86a5c",3.5),1,-30)
def jardin(): # le jardinier n'est pas redescendu
    o=habit(V,V2,80)+coiffe(tete(54,64,c="#f8dccb",c2="#e2b49d",py=-5,mi=.25,b="sourire",j=.9)+L("M-37,-4 l-9,-5 M37,-5 l9,-5",4),haut=128,w=72)
    o+=ombre("M-92,-112 Q-96,-136 -66,-138 H66 Q96,-136 92,-112 Q0,-92 -92,-112Z","#6aa84f","#478034","M30,-150 H110 V-90 H30Z",5.5)+P("M-12,-104 L-5,-138 H5 L12,-104Z","#f0dca8",3.5)
    cone=lambda x,s:g(x,-134,P("M-4,0 V12 H4 V0Z",BOIS2_,3.5)+ombre("M-20,2 L0,-52 L20,2Z",V,V2,"M4,-60 L10,10 H30 V-60Z",4.5),s)
    boule=lambda x:g(x,-132,L("M0,4 V-14",8)+L("M0,4 V-14",3.5,BOIS1)+C(0,-28,17,V,4.5)+C(0,-52,10,V,4.5))
    o+=cone(-66,1)+cone(66,1)+boule(-36)+boule(36)
    return o+P("M-26,-128 Q0,-118 26,-128 L20,-142 H-20Z","#cfd6da",4.5)+P("M-6,-140 V-170 H6 V-140Z","#cfd6da",4)+L("M0,-172 Q-4,-204 -22,-188 M0,-172 Q4,-204 22,-188 M0,-172 V-204",5,"#8fd0ea")
def chat(): return g(0,0,P("M-24,8 L-28,-26 L-10,-14 H10 L28,-26 L24,8 Q0,26 -24,8Z","#3a3444",4.5)+E(-10,-2,6,7,"#f2d54a",3)+E(10,-2,6,7,"#f2d54a",3)+dot(-9,-2,2.6)+dot(11,-2,2.6)+P("M-3,7 H3 L0,11Z","#e889a8",2.5))
VP,VP2="#f0c9a8","#cb9a74"
def face_a_main(): # elle a tout devine, sauf le chat
    o=habit("#7a4a6a","#563249")+coiffe(tete(52,64,c=VP,c2=VP2,px=6,mi=.35,sc="#8d877a",b="sourire")+rides(VP2),haut=172,w=64,c="#e9e6ea",c2="#b9b2c2",trait="#9c93a8")
    o+=g(18,-122,chat(),.95)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",13)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",7,"#3a3444")
    o+=besicles(21,19)+L("M40,8 L84,78",10)+L("M40,8 L84,78",4.5,OR1)+P("M70,88 Q64,70 78,66 H94 Q106,72 100,86 Q96,96 84,94 Q74,96 70,88Z",VP,4.5)
    return o
def tasse(): # le marc de cafe ne ment jamais
    o=habit(BORD,BORD2)+coiffe(tete(52,66,c=VP,c2=VP2,px=-3,py=7,mi=.35,sc="#8d877a",n="gros",b="sourire")+rides(VP2),haut=166,w=62,c="#e9e6ea",c2="#b9b2c2",trait="#9c93a8")
    o+=f'<circle cx="21" cy="0" r="20" fill="none" stroke="{INK}" stroke-width="9.5"/><circle cx="21" cy="0" r="20" fill="none" stroke="{OR1}" stroke-width="4.5"/>'+L("M36,14 Q50,50 40,80",4)+L("M36,14 Q50,50 40,80",2,OR1)
    o+=g(-66,62,E(0,26,44,9,LIN,4.5)+P("M-28,-10 H28 Q28,24 0,26 Q-28,24 -28,-10Z",LIN,5)+E(0,-10,28,8,"#5a3420",4.5)+L("M-28,-4 Q-46,-4 -42,10 Q-36,18 -24,14",5)+L("M-14,6 q14,8 28,0",3.5,"#34609f"))
    return o+L("M-84,38 q-10,-12 0,-22 q8,-10 0,-20 M-62,38 q-8,-10 0,-18",4.5,"#fff6e0")+P("M-98,92 Q-98,76 -80,78 H-56 Q-38,80 -42,96 Q-50,108 -70,106 Q-92,108 -98,92Z",VP,4.5)
def cornet(): # elle entend tout, surtout ce qu'on ne lui dit pas
    o=habit("#4a5f86","#33456a")+coiffe(tete(52,64,c=VP,c2=VP2,px=8,py=-1,mi=.4,sc="#8d877a",b="sourire")+rides(VP2),haut=176,w=62,c="#e9e6ea",c2="#b9b2c2",trait="#9c93a8")+noeud(-2,-142,ROSE,1.5)
    o+=ombre("M52,2 Q78,6 92,-12 Q104,-34 96,-58 L146,-78 Q160,-20 126,14 Q98,36 54,16Z",OR1,OR2,"M110,-70 Q130,-10 80,40 H170 V-70Z",5.5)+P("M92,-56 Q122,-56 150,-82 L154,-68 Q124,-40 98,-44Z","#f4d27a",4.5)
    return o+P("M72,40 Q66,20 84,14 L100,16 Q112,22 108,36 Q100,48 88,46 Q76,48 72,40Z",VP,4.5)+L("M120,-96 q4,-14 16,-16 M104,-92 q-4,-14 4,-24",4.5,"#fff6e0")+P("M-4,58 q-4,2 -2,6",  "none",0)
def plafond(): # le plafond etait trop bas
    o=habit(BORD,BORD2,80)
    a=ombre(feston([(-60,40),(-68,0),(-62,-44),(-68,-88),(-62,-132),(-66,-176),(-40,-212),(0,-214),(44,-212),(88,-210),(120,-184),(126,-146),(104,-118),(72,-130),(64,-160),(58,-120),(64,-76),(60,-36),(68,0),(60,40),(0,46)],.26),"#f4f1f4","#c5bdcd","M20,-240 Q60,-120 24,60 H150 V-240Z",5.5)
    o+=a+"".join(L(f"M-36,{y} Q0,{y-14} 34,{y}",4,"#a89fb5") for y in(-84,-116,-148,-178))+L("M72,-184 Q96,-182 104,-160",4,"#a89fb5")
    o+=tete(50,66,c="#ecc8ab",c2="#c6997a",px=5,mi=.5,sc=None,n="gros",b="sourire")+blancs_sourcils("#f4f1f4")+rides("#c6997a")+perruque(120,"#f4f1f4","#c5bdcd",trait="#a89fb5")[1]+dot(34,38,3.2)
    return P("M-180,-270 H180 V-214 H-180Z","#e8d3a4",0)+P("M-180,-232 H180 V-216 H-180Z",OR1,5)+L("M-150,-250 q20,14 40,0 M100,-250 q20,14 40,0",4,OR2)+o+L("M-84,-196 l-18,-8 M138,-186 l16,-10 M-82,-178 h-18",4.5,"#fff6e0")
def echafaudage(): # en travaux depuis la Fronde
    o=habit("#4a3a5e","#312544",80)+coiffe(tete(50,66,c="#ecc8ab",c2="#c6997a",px=5,mi=.5,sc=None,n="gros",b="sourire")+blancs_sourcils("#f4f1f4")+rides("#c6997a"),haut=222,w=58,c="#f4f1f4",c2="#c5bdcd",trait="#a89fb5")
    b=lambda d,w=7:L(d,w+6)+L(d,w,"#c08a52"); o+=b("M-92,60 V-226 M92,60 V-226",7)
    o+="".join(P(f"M-104,{y} H104 V{y+11} H-104Z","#c08a52",4.5) for y in(-96,-180)) if False else miroir(lambda s:"".join(P(f"M58,{y} H108 V{y+11} H58Z","#c08a52" if s>0 else "#94683a",4.5) for y in(-60,-128,-196)))
    o+=b("M-92,-60 L-62,-128 M92,-60 L62,-128",5)+L("M-112,60 V-120 M-132,60 V-120",9)+L("M-112,60 V-120 M-132,60 V-120",4,"#dba56a")+"".join(L(f"M-132,{y} H-112",4.5) for y in range(-106,60,22))
    return o+g(84,-212,P("M-15,-20 H15 L12,14 H-12Z","#9aa2b2",4.5)+E(0,-20,15,5,"#fff",4))+g(-84,-206,L("M0,8 V-20",9)+L("M0,8 V-20",4,BOIS1)+P("M-14,-20 H14 V-36 H-14Z","#fff",4))+g(0,-244,P("M-2,18 V-22 L30,-12 L-2,-2","#c8402f",4.5))
PERRUQUES=(
 (("L’HÉRITIER","Sa perruque pèse plus lourd que lui. Quand il appelle, on la soulève pour vérifier qu’il est dessous.",heritier,.98,246),("LE NUAGE","Il appelle, il éternue, et le salon disparaît sous la poudre.",nuage,.96,244),("LE COUFFIN","On n’a pas retrouvé son berceau. Quand il appelle, son oncle réclame sa perruque.",couffin,.94,232)),
 (("LE BUFFET","Il se faufile sous la nappe du banquet. La pièce montée avance toute seule.",buffet,.96,262),("LA CACHETTE","Il s’est faufilé dans la coiffure de sa mère. Elle trouve que le temps est lourd.",cachette,.94,246),("À L’ENVERS","Il se faufile à reculons, perruque à l’envers. On croit qu’il arrive.",envers,1.02,250)),
 (("LA TEINTURE","Perruque blanche obligatoire. La sienne est verte, et le portrait de son père ne s’en remet pas.",teinture,.96,254),("LA CRÊTE","Interdit de changer de coiffure. Il a trois siècles d’avance, et de la cire.",crete,.98,262),("LE RAT","Interdit de sortir tête nue. Il tient sa perruque du bout des doigts, comme un rat mort.",rat,.98,238)),
 (("LA FRÉGATE","Elle porte un navire de guerre dans les cheveux. Il a déjà coulé deux cousins.",fregate,None,-4),("LA VOLIÈRE","Elle porte une volière sur la tête. Les canaris ne paient pas de loyer.",voliere,.78,300),("LE JARDIN","Elle porte les jardins du château. Le jardinier n’est toujours pas redescendu.",jardin,.84,292)),
 (("LE FACE-À-MAIN","Elle devine les dettes, les amants et l’heure du souper. Pas le chat qui vit dans sa coiffure.",face_a_main,.88,284),("LA TASSE","Il devine l’avenir dans le marc de café. Il y voit surtout un deuxième café.",tasse,.88,278),("LE CORNET","Elle devine ce qu’on dit d’elle à l’autre bout du château. Le cornet aide un peu.",cornet,.88,288)),
 (("LE LUSTRE","Sa perruque a pris feu. Il impose qu’on fasse comme si de rien n’était.",lustre,None,-10),("LE PLAFOND","Sa coiffure touche le plafond et repart vers la droite. Il impose qu’on relève le plafond.",plafond,.78,300),("LES TRAVAUX","En travaux depuis la Fronde. Il impose le port du casque à moins de trois pas.",echafaudage,.74,304)))
