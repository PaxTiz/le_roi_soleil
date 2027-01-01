# Les Marionnettes : la famille royale en caricature, a gaine, dans un castelet.
from visages import *
def laine(d,c,w=8): return L(d,w+8)+L(d,w,c)
def moufle(x,y,r=0,c=TETE): return g(x,y,P("M-13,12 Q-20,-10 -6,-18 Q6,-24 14,-12 Q24,-14 22,-3 Q20,6 13,8 L12,14Z",c,4.5),1,r)
def gaine(c,c2,col,col2,bras=True,motif="",h=210):
    o=""
    if bras: o+=miroir(lambda s:ombre("M30,66 Q70,60 88,26 L112,42 Q100,104 46,122Z",c if s>0 else c2,c2,"M60,110 Q100,90 108,44 L120,60 V130 H50Z",5.5)+P("M82,22 Q90,12 100,18 Q112,20 118,34 Q122,46 112,50 Q100,44 94,36 Q84,32 82,22Z",col,4.5)) # les manches et leurs poignets
    d=f"M-30,48 Q-44,110 -84,{h} H84 Q44,110 30,48Z"
    return o+F(d,c)+clip(d,motif+F(f"M26,40 Q40,120 52,{h} H100 V40Z",c2))+P(d,"none",5.5)+L(f"M-22,96 Q-34,150 -46,{h-6} M4,104 Q6,150 4,{h-6}",3.5,c2)+P("M-40,62 Q-48,46 -30,44 H30 Q48,46 40,62 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,62Z",col,4.5)
LAMBREQUIN=P("M-10,80 H310 V116 "+" ".join(f"Q{310-i*40-20},{146} {310-i*40-40},116" for i in range(8))+"Z","#c8402f",5)+L("M-10,112 "+" ".join(f"Q{-10+i*40+20},{140} {-10+i*40+40},112" for i in range(8)),4,"#e6a92f")
LILAS,LILAS2="#6a58b8","#483a86"
def mt(w=58,h=62,**k): return tete(w,h,TETE,TETE2,o=False,**k)
def petite_main(x,y,r=0): return moufle(x,y,r)
def chaise_haute(): # la couronne lui sert de chaise haute
    o=g(0,-32,"".join(C(60*math.cos(a),-4+60*math.sin(a),14,LIN if math.cos(a)<.35 else LIN2,4.5) for a in[math.pi*(.9+1.2*i/9) for i in range(10)])+mt(54,52,mi=0,px=-5,p=7.5,n="petit",b="dent",j=.7)+L("M0,-48 Q-12,-38 -2,-30 Q10,-26 8,-38",4.5,"#a8492b"))
    d="M-108,148 L-126,-8 L-76,46 L-44,-2 L0,50 L44,-2 L76,46 L126,-8 L108,148 Q0,172 -108,148Z"
    o+=ombre(d,OR1,OR2,"M60,-20 Q80,80 50,180 H140 V-20Z",6)+"".join(C(x,y,10,"#c8402f",5) for x,y in((-126,-14),(-44,-10),(44,-10),(126,-14)))+L("M-104,92 Q0,116 104,92",4.5,OR2)+"".join(P(f"M{x},{y} l12,14 l-12,14 l-12,-14Z",c,4.5) for x,y,c in((-62,62,"#34609f"),(0,70,"#c8402f"),(62,62,"#4c8a3f")))
    return o+petite_main(-84,26,-20)+petite_main(84,26,20)
def boite(): # surtout la surprise
    R="#c65a2b"
    o="".join(L(f"M-38,{y} Q0,{y+18} 38,{y-6}",13)+L(f"M-38,{y} Q0,{y+18} 38,{y-6}",5.5,"#cdd6de") for y in(104,88,72))
    o+=miroir(lambda s:ombre("M20,62 Q66,58 86,22 L108,38 Q96,98 36,100Z",ORANGE if s>0 else ORANGE2,ORANGE2,"M60,100 Q96,80 104,40 L116,60 V110Z",5.5))+petite_main(-104,14,-10)+petite_main(104,14,10)
    o+=miroir(lambda s:P("M44,-38 Q92,-66 104,-22 Q92,-30 86,-12 Q74,-26 54,-10Z",R if s>0 else "#964019",5)+noeud(56,-30,LILAS,.8))
    o+=mt(58,60,mi=0,px=6,py=-3,n="petit",b="trou",j=.8)+"".join(dot(x,y,2.4,"#b9714c") for x,y in((-40,14),(-33,20),(40,14),(33,20)))+P("M0,-68 Q-64,-66 -64,-4 Q-44,-40 0,-44 Q44,-40 64,-4 Q64,-66 0,-68Z",R,5)+g(0,-66,couronne(.42,-10))+P("M-40,64 Q-46,50 -30,48 H30 Q46,50 40,64 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,64Z",LIN,4.5)
    o+=P("M-86,118 L-122,62 L-112,54 L-70,112Z","#8f2620",5)+ombre("M-86,112 H86 V230 H-86Z","#c8402f","#8f2620","M44,100 H100 V240 H40Z",5.5)+P("M-92,104 H92 V120 H-92Z",OR1,5)
    return o+L("M-118,-44 l-14,-10 M118,-44 l14,-10 M-90,-76 l-10,-14 M90,-76 l10,-14",5,"#fff6e0")
def ciseaux(): # le rideau est beaucoup plus court
    R="#a8322a"
    o=gaine(LILAS,LILAS2,ORANGE,ORANGE2)+laine("M-58,-20 Q-74,0 -66,18 M58,-20 Q74,0 66,18",R)+mt(60,66,mi=.35,px=7,d=2,b="sourire")+boutons()
    o+=laine("M-44,-48 Q-60,-34 -52,-20 M-28,-58 Q-46,-44 -38,-26 M-10,-62 Q-28,-44 -18,-30 M10,-62 Q-4,-50 2,-36 M28,-58 Q20,-46 26,-36 M44,-48 Q46,-36 52,-28",R)+g(-18,-66,couronne(.58,-12))
    c=g(106,-32,P("M-5,30 L-22,-36 Q-20,-44 -14,-42 L4,24Z","#cdd6de",4)+P("M5,30 L22,-36 Q20,-44 14,-42 L-4,24Z","#dfe6ec",4)+C(0,14,4,INK,0)+f'<circle cx="-12" cy="44" r="11" fill="none" stroke="{INK}" stroke-width="10"/><circle cx="12" cy="44" r="11" fill="none" stroke="{INK}" stroke-width="10"/><circle cx="-12" cy="44" r="11" fill="none" stroke="{OR1}" stroke-width="4"/><circle cx="12" cy="44" r="11" fill="none" stroke="{OR1}" stroke-width="4"/>',1,8)
    o+=c+petite_main(104,26,8)
    m=P("M-26,-6 L-14,-14 L-6,-4 L6,-14 L16,-4 L26,-12 L28,54 "+" ".join(f"Q{28-i*14-7},{72} {28-(i+1)*14},54" for i in range(4))+"Z","#c8402f",5)+L("M-27,52 "+" ".join(f"Q{-27+i*14+7},{68} {-27+(i+1)*14},52" for i in range(4)),4,OR1)+L("M-10,4 V46 M10,4 V46",3.5,"#8f2620")
    return o+g(-108,34,m,1,-6)+petite_main(-106,22,-8)
def cartes(): # quatre, cousues dans la manche
    dos=lambda r,f="":g(0,0,P("M-18,-62 H18 Q22,-62 22,-58 V-4 Q22,0 18,0 H-18 Q-22,0 -22,-4 V-58 Q-22,-62 -18,-62Z","#fff6e0" if f else "#8f2f3c",4.5)+(f or P("M0,-50 L12,-31 L0,-12 L-12,-31Z",OR1,3.5)),1,r)
    o=gaine("#7a4a6a","#563249",ORANGE,ORANGE2)+C(0,-88,28,GRIS1,5)+L("M-18,-94 Q0,-108 18,-94",3.5,GRIS2)+mt(56,62,mi=.35,px=8,py=1,sc="#8d877a",b="sourire")+P("M0,-70 Q-64,-68 -62,2 Q-48,-36 0,-44 Q48,-36 62,2 Q64,-68 0,-70Z",GRIS1,5)+L("M-10,-60 Q-40,-52 -50,-20 M10,-60 Q40,-52 50,-20",3.5,GRIS2)+rides(TETE2)+g(-2,-112,couronne(.36))
    coeur=P("M0,-16 C-24,-34 -14,-52 0,-40 C14,-52 24,-34 0,-16Z","#c8402f",3.5)
    o+=g(110,-2,dos(-24)+dos(-4)+dos(16))+g(-110,-2,dos(-8,coeur))+petite_main(-106,18,-8)+petite_main(106,20,8)
    return o+g(-92,86,P("M-15,-24 H15 V22 H-15Z","#fff6e0",4)+F("M0,-12 l8,11 l-8,11 l-8,-11Z","#c8402f"),1,38)+L("M-118,76 l8,6 M-112,66 l8,6 M-78,106 l8,6",3.5)
def vieux_roi(c="#8f2f3c",c2="#661f2b",motif="",yeux=None):
    o=gaine(c,c2,LIN,LIN2,motif=motif)+petite_main(-106,18,-8)+petite_main(106,20,8)+laine("M-54,-34 Q-82,-16 -70,6 Q-84,24 -72,44 M54,-34 Q82,-16 70,6 Q84,24 72,44",BLANC,11)+oeuf(58,64,"#ecc39c","#c9966b")+joues((-38,16,10),(38,16,10),c="#e2705f",o=.6)
    return o+(yeux or regard(21,-4,15.5,6,0,"#ecc39c",.45))+blancs_sourcils(BLANC)
def bonnet(): # on joue tout bas
    dort=L("M-37,0 Q-21,12 -6,0 M6,0 Q21,12 37,0",6)+L("M-32,8 l-4,6 M-21,11 v7 M32,8 l4,6 M21,11 v7",3.5)
    o=vieux_roi("#3f6d8c","#2a4d66",yeux=dort)+barbe(112,w=50)+moustache()+nez("gros","#ecc39c")+E(2,46,8,9,"#5c1a22",4.5)
    o+=ombre("M-60,-28 Q-58,-96 6,-100 Q84,-104 104,-24 Q92,-30 88,-22 Q72,-62 52,-60 Q62,-44 60,-26 Q0,-52 -60,-28Z",LIN,LIN2,"M30,-110 Q70,-60 60,-20 H120 V-110Z",5.5)+L("M-40,-66 Q0,-86 44,-74 M-20,-90 Q16,-100 52,-88",4.5,"#c8402f")+C(100,-10,13,"#c8402f",5)+P("M-64,-22 Q0,-48 64,-22 L62,-38 Q0,-62 -62,-38Z","#c8402f",4.5)+g(-12,-90,couronne(.56,-12))
    z=lambda x,y,s:g(x,y,L("M-10,-10 H10 L-10,10 H10",11)+L("M-10,-10 H10 L-10,10 H10",5,"#fff6e0"),s)
    return o+z(-88,-34,.8)+z(-112,-66,1.05)
def marmots(): # la Reine, avec les boucles de la voyageuse
    B,B2="#e2b45a","#b98733"
    petit=lambda c,c2,r:P("M-15,20 Q-20,44 -28,64 H28 Q20,44 15,20Z",c,4.5)+P("M-16,26 Q-24,16 -12,14 H12 Q24,16 16,26 Q0,34 -16,26Z",LIN,3.5)+g(0,-4,oeuf(25,25),1)+dot(-8,-3,3.6)+dot(9,-3,3.6)+L("M-7,7 Q1,14 9,6",3.5)+laine("M-20,-16 Q-10,-32 0,-22 Q12,-34 21,-15",r,5)
    o=gaine("#c8402f","#8f2620",LIN,LIN2)+g(-110,-6,petit("#6a58b8","#483a86","#a8322a"),.95,-7)+g(110,-4,petit(ORANGE,ORANGE2,"#c65a2b"),.95,7)
    o+=miroir(lambda s:"".join(C(62,y,12.5,B if s>0 else B2,4.5) for y in(-6,17,39)))+oeuf(56,64)+joues((-34,20,12),(34,20,12),c="#d9503f",o=.6)+regard(21,-2,15.5,6,0,TETE,.4)+sourcils(21,-28,11,w=4.5)+L("M-36,-4 l-9,-5 M36,-5 l9,-5",4)+L("M2,8 Q-5,20 4,21",4.5)+dot(32,34,3)
    o+=P("M0,-70 Q-62,-68 -60,-8 Q-42,-44 0,-48 Q42,-44 60,-8 Q62,-68 0,-70Z",B,5)+L("M-12,-62 Q-38,-54 -48,-28 M12,-62 Q38,-54 48,-28",3.5,B2)+g(0,-66,couronne(.72))
    return o+P("M-15,36 Q-6,30 0,34 Q6,30 15,35 Q10,46 0,46 Q-10,46 -15,36Z","#c8384a",4)+L("M-13,37 Q0,41 14,35",3)
def fond(): return ciel("#4d5f8c","#dfe6ff",150,250,.16)+nimbe(150,240,106)
DEVANT=LAMBREQUIN
COULEUR="#cf7f1f"
SYMBOLE=lambda h:f'<circle cy="-13" r="11.5" fill="#fff"/><path d="M-6,-1 H6 L9,4 L22,-9 Q28,-10 27,-3 L13,12 L17,25 H-17 L-13,12 L-27,-3 Q-28,-10 -22,-9 L-9,4Z" fill="#fff" stroke="#fff" stroke-width="2" stroke-linejoin="round"/><circle cx="-4" cy="-14" r="2.2" fill="{h}"/><circle cx="4" cy="-14" r="2.2" fill="{h}"/><path d="M-4,-8.5 Q0,-5 4,-8.5" stroke="{h}" stroke-width="2.2" fill="none" stroke-linecap="round"/>'
CARTES=(("LA COURONNE",chaise_haute,.9,246),("LA BOÎTE",boite,.96,246),("LES CISEAUX",ciseaux,1,252),("LES MARMOTS",marmots,.94,262),("LES CARTES",cartes,.94,268),("LE BONNET",bonnet,.92,254))
