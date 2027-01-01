# Les Comediens : une famille de la balle, l'age se lit au role que chacun joue.
from outils import *
def fraise_(y=70,w=74): return "".join(ombre(f"M{x-13},{y+14} Q{x-18},{y-14} {x},{y-16} Q{x+18},{y-14} {x+13},{y+14} Q{x},{y+22} {x-13},{y+14}Z",LIN,LIN2,f"M{x+4},{y-20} V{y+26} H{x+30} V{y-20}Z",4.5) for x in range(-w,w+1,int(w/3)))
def poignet(x,y,r=0,c=PEAU): return g(x,y,P("M-18,12 Q-24,-8 -10,-14 H10 Q24,-10 19,6 Q14,18 0,17 Q-14,18 -18,12Z",c,4.5)+L("M-4,-12 V0 M6,-12 V0",3),1,r)
def trois_coups(): # a chaque fois, le rideau se leve
    o=buste("#c8402f","#8f2620",66)+fraise_(66,66)+tete(54,54,PEAU,PEAU2,mi=0,px=6,p=7.5,n="petit",b="dent")+L("M0,-50 q-14,8 -4,18 q12,2 8,-10",4.5,"#8a5434")
    b=P("M-9,96 V-118 H9 V96Z",BOIS1,5)+P("M-13,-118 H13 V-52 H-13Z","#c8402f",4.5)+"".join(dot(x,y,3.4,OR) for y in(-106,-84,-64) for x in(-5,5))+P("M-15,-128 H15 V-116 H-15Z",OR1,4.5)+P("M-14,88 H14 V104 H-14Z",OR1,4.5)
    return o+g(92,16,b,1,8)+poignet(90,44)+poignet(-90,66,-20)+"".join(L(d,5.5,"#fff6e0") for d in("M116,96 l16,-10","M116,112 h18","M62,98 l-14,-10"))
def lune(): # on la descend avec une poulie
    o=L("M-40,-120 V-220 M78,-90 V-220",8)+L("M-40,-120 V-220 M78,-90 V-220",3.5,"#dba56a")
    o+=ombre("M40,-122 Q-112,-122 -116,10 Q-110,128 24,130 Q112,126 128,40 Q92,84 34,76 Q-34,62 -34,-8 Q-30,-84 40,-122Z",OR,"#dba23f","M-30,140 Q90,120 140,30 L150,150Z",6)+"".join(C(x,y,r,"#e6b551",3.5) for x,y,r in((-78,-20,9),(-66,40,13),(-20,100,10)))
    o+=ombre("M-34,36 Q10,8 62,18 Q112,28 104,64 Q70,92 26,80 Q-18,70 -34,36Z","#6a58b8","#483a86","M60,0 Q90,60 40,100 H130 V0Z",5)+"".join(F(f"M{x},{y} l3,7 l7,1 l-5,5 l1,7 l-6,-4 l-6,4 l1,-7 l-5,-5 l7,-1Z",OR) for x,y in((6,38),(44,48),(76,36)))
    o+=g(36,-24,miroir(lambda s:"")+tete(48,48,mi=0,px=-5,py=3,p=7,n="petit",b="dent")+P("M-50,-12 Q-52,-56 0,-58 Q40,-60 62,-88 Q66,-40 50,-12 Q0,-34 -50,-12Z",LIN,5)+C(64,-92,10,"#c8402f",4.5))
    return o+poignet(0,34)+poignet(74,32)
def saluts(): # le public n'est pas encore assis
    p=lambda s:f'<g transform="scale({s},1)">'+ombre("M-170,-200 H-4 Q-20,-120 -56,-40 Q-70,30 -40,70 Q-16,130 -14,200 H-170Z","#c8402f","#8f2620","M-70,-200 Q-90,0 -60,200 H10 V-200Z",6)+L("M-132,-200 Q-126,0 -136,200 M-98,-200 Q-104,0 -96,200 M-60,-200 Q-84,-90 -88,-20",4.5,"#8f2620")+'</g>'
    o=P("M-80,-200 H80 V200 H-80Z",NUITE,0)+g(0,-4,buste("#34609f","#24457a",52,56)+fraise_(62,50)+tete(54,58,mi=0,px=6,n="petit",b="trou")+P("M-56,-8 Q-66,-64 0,-68 Q66,-64 56,-8 Q46,-34 26,-32 Q6,-46 -10,-30 Q-38,-38 -56,-8Z","#c98a3a",5))
    o+=p(1)+p(-1)+poignet(-46,44,-20)+poignet(46,44,20)
    return o+P("M-160,118 H160 V200 H-160Z",BOIS1,5.5)+"".join(P(f"M{x-20},132 Q{x-20},108 {x},108 Q{x+20},108 {x+20},132Z",OR1,4.5) for x in(-96,-32,32,96))
def dragon(): # le dragon reclame son gouter
    D,D2="#6aa84f","#478034"
    o=ombre("M-118,140 Q-138,0 -112,-60 Q-92,-118 -40,-112 Q0,-96 40,-112 Q92,-118 112,-60 Q138,0 118,140Z",D,D2,"M60,-130 Q120,0 70,150 H150 V-130Z",6)
    o+=miroir(lambda s:P("M52,-104 L72,-152 L90,-88Z",OR1 if s>0 else OR2,5)+C(50,-84,25,D if s>0 else D2,5)+C(50,-86,16,"#fff",4.5)+dot(54,-84,7)+E(18,-50,5,4,INK,0))
    o+=clip("M-92,-22 Q0,-52 92,-22 Q104,60 80,118 H-80 Q-104,60 -92,-22Z",F("M-120,-60 H120 V140 H-120Z","#5c1a22")+g(0,44,buste(ORANGE,ORANGE2,50,54)+tete(52,56,mi=0,px=-6,n="petit",b="trou")+P("M-54,-10 Q-62,-62 0,-64 Q62,-62 54,-10 Q40,-38 20,-30 Q0,-46 -18,-30 Q-42,-38 -54,-10Z","#8a5434",5)))+P("M-92,-22 Q0,-52 92,-22 Q104,60 80,118 H-80 Q-104,60 -92,-22Z","none",6)
    o+="".join(P(f"M{x-10},{-30+abs(x)*.07:.0f} L{x},{-8+abs(x)*.07:.0f} L{x+10},{-30+abs(x)*.07:.0f}Z","#fff6e0",4) for x in(-76,-50,-25,25,50,76))
    o+=ombre("M-120,104 Q0,132 120,104 L112,180 H-112Z",D,D2,"M60,90 H130 V190 H50Z",5.5)+piece(-70,140,"#d98a2b",-10)
    return o+L("M128,-6 q16,-8 12,-22 M134,14 q20,0 24,-14",4.5,"#fff6e0")
def luth(): # le solo dure encore
    o=cou()+buste("#6a58b8","#483a86",80)+P("M-58,-6 Q-96,30 -72,84 Q-52,70 -44,40Z","#3a2a3a",5)+P("M58,-6 Q96,30 72,84 Q52,70 44,40Z","#2a1d2b",5)+oeuf(56,66,PEAU,PEAU2)+boutons()
    o+=L("M-36,-4 Q-22,8 -8,-4 M8,-6 Q22,6 36,-6",5.5)+sourcils(22,-28,12,2)+nez("moyen")+P("M-20,32 Q2,24 24,32 Q20,56 2,56 Q-16,56 -20,32Z","#5c1a22",4.5)+P("M-14,33 Q2,28 18,33 L16,39 H-12Z","#fff",2.5)
    o+=P("M-60,2 Q-72,-76 -6,-84 Q70,-90 60,0 Q50,-46 26,-36 Q12,-56 -6,-34 Q-30,-50 -42,-26 Q-54,-18 -60,2Z","#3a2a3a",5)
    l=P("M30,-9 H150 V9 H30Z",BOIS2_,4.5)+P("M146,-10 L176,-34 L184,-20 L156,10Z",BOIS2_,4.5)+"".join(L(f"M{x},-9 V9",3,OR) for x in(66,88,108,126))+ombre("M44,0 Q34,-44 -18,-46 Q-66,-38 -68,0 Q-66,38 -18,46 Q34,44 44,0Z","#dba56a","#a9683f","M-80,14 Q0,30 50,4 V60 H-80Z",5.5)+C(4,0,13,"#3a2418",4.5)+P("M-48,-16 h8 v32 h-8Z",BOIS2_,4)+L("M-44,-7 H150 M-44,0 H150 M-44,7 H150",2,"#fff6e0")
    return o+g(-24,104,l,.92,-24)+poignet(-34,102,10)+poignet(78,58,-30)+L("M-104,10 q-12,-16 2,-28 M-124,24 q-16,-22 0,-42 M112,-8 q12,-14 2,-28",5,"#fff6e0")
def tomate(fille=False): # il les renvoie
    T,T2="#d8432f","#9c2a1e"
    o=cou()+buste("#34609f","#24457a",80)+fraise_(72,58)+tete(56,66,mi=.3,px=8,d=2,b="sourire")+P("M-58,-4 Q-68,-74 -4,-80 Q66,-82 58,-4 Q48,-40 22,-38 Q-2,-28 -20,-42 Q-46,-34 -58,-4Z","#c98a3a",5)+boutons()
    o+=P("M-70,-46 L-58,-62 L-62,-82 L-42,-74 L-26,-90 L-18,-70 L4,-72 L-6,-54 L2,-36 L-20,-40 L-30,-20 L-40,-38 L-62,-30Z",T,5)+C(-34,-56,9,"#f08a6a",0)+P("M-38,-26 Q-42,-6 -36,4 Q-28,-4 -32,-26Z",T,3.5)+"".join(C(x,y,2.2,"#ffe2a0",0) for x,y in((-46,-52),(-26,-66),(-20,-50)))
    if fille: o+=miroir(lambda s:tresse(62,24,3,"#c98a3a" if s<0 else "#9c6a26",V,2,13))+cils()
    o+=bras(60,122,96,62,"#34609f") if fille else ""
    t=ombre("M0,-22 Q30,-26 30,2 Q28,26 0,26 Q-28,26 -30,2 Q-30,-26 0,-22Z",T,T2,"M10,-30 Q24,0 0,30 H40 V-30Z",5)+P("M0,-16 L-14,-26 L-3,-25 L2,-36 L6,-25 L17,-24Z",V,3.5)
    o+=g(104,-8,t)+P("M78,18 Q78,2 92,8 Q106,24 124,6 Q134,8 130,24 Q124,42 108,44 L106,66 H86 L84,42Z",PEAU,5)
    return o+"".join(C(x,y,4.5,T,3) for x,y in((-92,-84),(-98,-50),(-10,-106)))+P("M-120,128 Q-118,100 -94,102 Q-72,102 -72,128Z",T,5)
def decor(): # la mer fuit
    o=ombre("M-122,120 V-98 H-96 V-78 H-72 V-98 H-44 V-142 H-22 V-124 H22 V-142 H44 V-98 H72 V-78 H96 V-98 H122 V120Z","#c9b79a","#9c8a70","M60,-160 Q84,0 60,130 H140 V-160Z",6)+L("M-106,-50 h20 M-96,-30 h20 M84,-52 h20 M92,-32 h20 M-30,-106 h16 M12,-104 h16 M-108,20 h18 M92,16 h18",4,"#9c8a70")+P("M0,-142 V-172 L30,-162 L0,-152","#c8402f",4.5)
    nu=lambda x,y,s:g(x,y,P("M-34,14 Q-52,10 -46,-8 Q-44,-22 -28,-20 Q-20,-38 0,-32 Q22,-38 28,-18 Q48,-16 44,4 Q42,16 28,16Z","#fff",5),s)+L(f"M{x},{y-30*s} V-240",3,"#dba56a")
    o+=nu(-108,-118,.8)+nu(112,-122,.7)+cou()+buste("#8f2f3c","#661f2b",78)+miroir(lambda s:L("M36,70 Q46,110 40,200",15)+L("M36,70 Q46,110 40,200",7,BOIS2_))
    o+=tete(56,64,mi=.12,px=-6,b="rire",sw=7)+moustache("#7a4326",2,44)+P("M-58,-8 Q-66,-72 0,-76 Q66,-72 58,-8 Q46,-46 0,-48 Q-46,-46 -58,-8Z","#7a4326",5)+F("M30,-52 q8,10 0,15 q-8,-5 0,-15Z","#8fd0ea")
    v=lambda y,c:P(f"M-170,{y} "+" ".join(f"Q{-170+i*34+4},{y-22} {-170+i*34+26},{y-10} Q{-170+i*34+18},{y+4} {-136+i*34},{y}" for i in range(10))+f" V220 H-170Z",c,5)
    return o+v(104,"#5a9fd0")+v(124,"#34609f")
def hercule(): # mille livres de carton
    o=cou()+ombre("M-88,220 Q-100,96 -50,70 H50 Q100,96 88,220Z",PEAU,PEAU2,"M50,60 Q90,120 60,230 H120 V60Z",5.5)+P("M-34,70 Q-40,140 -84,150 V220 H84 Q74,140 34,70 Q0,128 -34,70Z","#d98a2b",5)+"".join(dot(x,y,4.5,INK) for x,y in((-40,154),(-10,142),(24,150),(-26,176),(8,170),(48,172)))
    o+=miroir(lambda s:ombre("M70,112 Q134,104 132,40 L120,-50 L92,-48 Q96,20 62,66Z",PEAU if s>0 else PEAU2,PEAU2,"M110,110 Q120,40 106,-50 H140 V120Z",5.5)+L("M84,58 Q104,66 110,44",3.5,PEAU2))
    o+=tete(54,62,mi=.15,px=5,b="sourire",sw=8)+P("M-54,-24 Q-50,-68 0,-70 Q50,-68 54,-24 Q24,-44 4,-44 Q-30,-46 -54,-24Z","#3a2a3a",5)+P("M0,30 Q-18,20 -34,32 Q-46,38 -56,24 Q-58,14 -48,14 Q-62,6 -66,22 Q-62,48 -36,44 Q-14,44 0,34 Q14,44 36,44 Q62,48 66,22 Q62,6 48,14 Q58,14 56,24 Q46,38 34,32 Q18,20 0,30Z","#3a2a3a",4)
    o+=L("M-96,-86 Q0,-98 96,-86",17)+L("M-96,-86 Q0,-98 96,-86",8,"#8795a6")
    poids=lambda x,t:g(x,-94,ombre("M0,-46 Q48,-46 48,0 Q48,46 0,46 Q-48,46 -48,0 Q-48,-46 0,-46Z","#4a4458","#2f2a3c","M14,-50 Q36,0 6,50 H60 V-50Z",5.5)+t,.95)
    o+=poids(-112,T_("500",-2,11))+poids(112,T_("500",-2,11)+P("M20,-46 L48,-34 L42,-8 Q30,-16 28,-28Z","#c9a06a",4)+L("M28,-38 l12,8 M32,-28 l10,8",3,"#8d6a3c"))
    return o+poignet(-102,-66)+poignet(102,-66)
def T_(t,x,y): return f'<text x="{x}" y="{y}" text-anchor="middle" font-family="Cochin" font-weight="700" font-size="32" fill="#fff6e0">{t}</text>'
def lorgnette(): # la recette, au bruit des toux
    o=cou()+buste("#4a5f86","#33456a",80)+fraise_(70,58)+tete(54,64,c="#f0c49e",c2="#cc966c",mi=.35,px=8,sc=None,n="gros",b="sourire")+blancs_sourcils(GRIS1)+rides("#cc966c")+miroir(lambda s:P("M50,-22 Q74,-18 70,14 Q66,30 54,24 Q56,0 44,-10Z",GRIS1 if s>0 else GRIS2,4.5))
    o+=P("M-58,-32 Q-50,-84 0,-86 Q50,-84 58,-32 Q0,-52 -58,-32Z","#8f2f3c",5)+P("M-64,-30 Q0,-54 64,-30 L62,-44 Q0,-66 -62,-44Z",OR1,4.5)+L("M8,-84 Q40,-96 44,-70",4)+C(46,-64,8,OR1,4)
    t=P("M-12,-13 H34 V13 H-12Z",OR1,4.5)+P("M34,-17 H74 V17 H34Z",BOIS1,4.5)+P("M74,-22 H112 V22 H74Z",OR1,4.5)+E(112,0,8,22,"#cfe3ea",4.5)+L("M80,-12 H102",3,"#f4d27a")
    return o+g(24,-2,t,1,-14)+poignet(70,2,0,"#f0c49e")+g(-100,54,"".join(E(0,-i*11,26,9,OR1,4.5) for i in range(5)))+P("M-126,70 Q-128,58 -110,58 H-92 Q-74,58 -76,72 Q-84,88 -100,86 Q-122,88 -126,70Z","#f0c49e",4.5)
def boule(): # elle devine vraiment, mais ne le dit pas
    o=cou()+buste("#6a58b8","#483a86",84)+P("M-50,72 Q0,104 50,72 L42,58 H-42Z",OR1,4.5)+miroir(lambda s:L("M62,18 V36",4)+C(62,46,10,OR1 if s>0 else OR2,4.5))+tete(54,64,c="#f0c49e",c2="#cc966c",mi=.3,px=0,py=7,sc="#8d877a",b="sourire")+rides("#cc966c")+L("M-38,-4 l-9,-5 M38,-4 l9,-5",4)
    o+=ombre("M-64,-24 Q-84,-84 -28,-102 Q0,-116 28,-102 Q84,-84 64,-24 Q0,-56 -64,-24Z","#c8402f","#8f2620","M20,-120 Q60,-60 40,-20 H90 V-120Z",5.5)+L("M-60,-40 Q-20,-88 40,-102 M-40,-44 Q0,-72 64,-72",4,"#8f2620")+plume(0,-88,"#4c8a3f",V2,.8,8)+C(0,-62,13,OR1,4.5)+C(0,-62,5,"#34609f",3)
    b=P("M-40,146 L-30,118 H30 L40,146Z",OR1,5)+ombre("M0,38 Q46,40 46,82 Q44,126 0,128 Q-44,126 -46,82 Q-46,40 0,38Z","#a9d4ea","#6fa6cc","M16,30 Q36,80 0,134 H60 V30Z",5.5)+L("M-30,70 Q-26,54 -10,50",5,"#fff")
    b+=g(4,86,P("M-16,-10 Q-20,10 0,16 Q20,10 16,-10 Q0,-4 -16,-10Z","#fff",3.5)+L("M-9,-1 q3,-4 6,0 M3,-1 q3,-4 6,0 M-6,6 Q0,11 6,6",2.8)); o+=g(0,30,b,.84)
    return o+poignet(-56,104,40,"#f0c49e")+poignet(56,104,-40,"#f0c49e")+"".join(F(f"M{x},{y} l3,8 l8,3 l-8,3 l-3,8 l-3,-8 l-8,-3 l8,-3Z",OR) for x,y in((-84,40),(86,34),(-100,70)))
def ingenue(): # seize ans, depuis soixante-dix ans
    J,J2="#f2c94c","#c9992a"; c,c2="#ecc8ab","#c6997a"
    o=cou(c2)+buste("#e889a8","#b75c7c",80)+P("M-46,72 Q0,106 46,72 L38,60 H-38Z",LIN,5)
    def natte(s): return "".join(C(66+i*4,20+i*24,15-i,J if s<0 else J2,5) for i in range(4))+noeud(80,110,"#c8402f",1)
    o+=miroir(natte)+tete(54,66,c=c,c2=c2,o=False,mi=.35,px=4,py=-5,sc=None,n="gros",b="moue" and "sourire",j=1)+blancs_sourcils()+rides(c2)+L("M-37,-2 l-10,-6 M-36,-7 l-7,-9 M37,-3 l10,-6 M36,-8 l7,-9",4)+dot(34,38,3)
    o+=P("M0,-74 Q-66,-72 -62,2 Q-50,-30 0,-46 Q50,-30 62,2 Q66,-72 0,-74Z",J,5)+L("M0,-72 V-48 M-12,-64 Q-42,-54 -52,-24 M12,-64 Q42,-54 52,-24",3.5,J2)+L("M-54,-6 q-12,6 -8,18 M-50,-12 q-14,0 -18,10",4.5,BLANC)
    fl=lambda x,y,cc:g(x,y,"".join(C(8*math.cos(a),8*math.sin(a),6.5,cc,3.5) for a in[i*math.tau/5 for i in range(5)])+C(0,0,5,OR,3))
    o+=fl(-44,-52,"#fff")+fl(-16,-68,"#e889a8")+fl(16,-68,"#fff")+fl(44,-52,"#e889a8")
    return o+g(-92,62,L("M0,40 V-8",8)+L("M0,40 V-8",3.5,V)+"".join(P("M0,0 Q-9,-16 0,-28 Q9,-16 0,0Z","#fff",3.5,f'transform="translate(0,-14) rotate({a})"') for a in range(0,360,45))+C(0,-14,8,OR1,4))+poignet(-92,92,0,c)+g(-118,40,P("M0,0 Q-9,-16 0,-28 Q9,-16 0,0Z","#fff",3.5),1,-60)
def rappel(): # il salue depuis hier soir
    c,c2="#e6b88f","#bf8b62"
    o=P("M-20,40 H20 V84 H-20Z",c2,5)+buste("#3a2a3a","#241826",82)+fraise_(70,62)+tete(54,64,c=c,c2=c2,mi=.5,px=4,sc=None,n="gros",b="sourire",j=.8)+blancs_sourcils()+barbe(96)+moustache()+levres(44)+L("M-20,-50 q-6,-20 6,-28 M0,-60 q0,-16 12,-20 M20,-52 q8,-12 4,-24",8)+L("M-20,-50 q-6,-20 6,-28 M0,-60 q0,-16 12,-20 M20,-52 q8,-12 4,-24",3.5,BLANC)
    fl=lambda x,y,cc,s=1:g(x,y,"".join(C(10*math.cos(a),10*math.sin(a),8,cc,4) for a in[i*math.tau/5 for i in range(5)])+C(0,0,6,OR,3.5),s)
    def bouquet(x,y,cc,cd,r,s=1): return g(x,y,P("M-34,-8 L0,62 L34,-8Z","#fff6e0",5)+L("M-12,2 L0,50 M12,2 L0,50",3.5,LIN2)+P("M-42,-8 Q-34,-26 0,-22 Q34,-26 42,-8 Q0,8 -42,-8Z",V,4.5)+fl(-24,-20,cc)+fl(24,-20,cc)+fl(0,-34,cd)+fl(0,-10,cd),s,r)
    o+=bouquet(-98,74,"#e889a8","#fff",-16)+bouquet(100,70,"#c8402f",OR,18)+bouquet(-46,118,"#6a58b8","#e889a8",-10,.9)+bouquet(52,116,"#fff","#c8402f",12,.9)+fl(8,112,"#e889a8",1.1)
    return o+fl(-30,-128,"#c8402f",.8)+fl(84,-98,"#e889a8",.8)+fl(-106,-60,"#fff",.8)+L("M-30,-150 v-16 M84,-120 v-16 M-106,-82 v-16",4,"#fff6e0")
A=COMEDIENS; PA=POSES["comedien"]
def a(i,titre,hist): return (titre,hist,A[i],*PA[i])
COMEDIENS=(
 (a(0,"LA MALLE","Né dans la malle aux costumes. Il appelle, et le public croit que c’est dans la pièce."),("LES TROIS COUPS","Il appelle en frappant trois coups. À chaque fois, le rideau se lève.",trois_coups,.96,246),("LA LUNE","Il dort dans la lune du décor. Quand il appelle, on la descend avec une poulie.",lune,.96,244)),
 (a(1,"L’ARBRE","Il joue l’arbre. Il s’est faufilé du fond du décor jusqu’au premier rang de la scène."),("LES SALUTS","Il se faufile entre les rideaux avant la pièce. Il a déjà salué quatre fois.",saluts,1,238),("LE DRAGON","Il s’est faufilé dans le dragon. Depuis, le dragon réclame un goûter.",dragon,.92,250)),
 (a(2,"LA BARBE","La tragédie ? Quelle barbe. Interdit de changer la fin : ce soir, tout le monde survit."),("LE LUTH","Interdit d’improviser. Il a pris un solo de luth, et le solo dure encore.",luth,.94,234),("LA TOMATE","Interdit de répondre au public. Il ne répond pas : il renvoie.",tomate,.98,244)),
 (a(3,"LES RÔLES","Elle porte tous les rôles. Au dernier acte, elle se bat en duel contre elle-même, et elle perd."),("LE DÉCOR","Il porte un château, deux nuages et la mer. La mer fuit.",decor,.92,258),("L’HERCULE","Il porte mille livres à bout de bras. Ne lui dis pas que le carton se voit.",hercule,.9,262)),
 (a(4,"LA SOUFFLEUSE","Elle devine le trou de mémoire avant l’acteur. Elle lui souffle la réplique, et la fin de la pièce."),("LA RECETTE","Il devine la recette du soir au bruit des toux dans la salle.",lorgnette,.98,248),("LA BOULE","Elle joue la voyante depuis trente ans. Elle devine vraiment, mais ne le dit à personne.",boule,.94,238)),
 (a(5,"L’AGONIE","Il meurt depuis le deuxième acte. Il impose qu’on l’applaudisse avant son dernier soupir."),("L’INGÉNUE","Elle joue Juliette depuis soixante-dix ans. Elle impose qu’on lui en donne seize.",ingenue,.96,240),("LE RAPPEL","Il salue depuis hier soir. Il impose un rappel, puis encore un.",rappel,.94,248)))
