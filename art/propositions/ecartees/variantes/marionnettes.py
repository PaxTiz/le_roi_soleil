# Les Marionnettes : la famille royale en caricature, a gaine, comme a la foire.
from outils import *
LILAS,LILAS2="#6a58b8","#483a86"
def mt(w=58,h=62,**k): return tete(w,h,TETE,TETE2,o=False,**k)
def petite_main(x,y,r=0): return moufle(x,y,r)
def chaussette(): # on cherche toujours l'autre
    S,S2="#4f9a8a","#33695e"
    d="M-62,10 Q-66,-74 0,-76 Q66,-74 62,10 Q60,60 52,90 Q56,150 54,220 H-54 Q-56,150 -52,90 Q-60,60 -62,10Z"
    o=F(d,S)+clip(d,"".join(F(f"M-80,{y} Q0,{y+16} 80,{y} V{y+15} Q0,{y+31} -80,{y+15}Z",LIN) for y in(74,104,134))+F("M-80,-90 H80 V-46 Q0,-66 -80,-46Z","#c8402f")+F("M30,-90 Q66,20 36,230 H90 V-90Z",INK,.16))+P(d,"none",5.5)
    o+=miroir(lambda s:L("M52,78 Q86,72 96,44",27)+L("M52,78 Q86,72 96,44",16,S if s>0 else S2))+petite_main(-98,34,-8)+petite_main(98,34,8)
    return o+oeuf(47,45)+joues((-28,16,11),(28,16,11),c="#e2705f",o=.6)+regard(18,-4,14,4,-2,TETE,0)+sourcils(18,-26,9,w=4.5)+C(0,11,5,"#e59a7c",3.5)+P("M-16,20 Q0,28 17,18 Q14,34 0,35 Q-13,34 -16,20Z","#5c1a22",4)+piece(-2,-62,"#e6a92f",8)+g(74,-64,L("M-18,18 Q-4,-6 20,-14",4)+L("M-14,14 L16,-18",5.5,"#cdd6de"))
def dans_couronne(): # la couronne lui sert de chaise haute
    o=g(0,-32,"".join(C(60*math.cos(a),-4+60*math.sin(a),14,LIN if math.cos(a)<.35 else LIN2,4.5) for a in[math.pi*(.9+1.2*i/9) for i in range(10)])+mt(54,52,mi=0,px=-5,p=7.5,n="petit",b="dent",j=.7)+L("M0,-48 Q-12,-38 -2,-30 Q10,-26 8,-38",4.5,"#a8492b"))
    d="M-108,148 L-126,-8 L-76,46 L-44,-2 L0,50 L44,-2 L76,46 L126,-8 L108,148 Q0,172 -108,148Z"
    o+=ombre(d,OR1,OR2,"M60,-20 Q80,80 50,180 H140 V-20Z",6)+"".join(C(x,y,10,"#c8402f",5) for x,y in((-126,-14),(-44,-10),(44,-10),(126,-14)))+L("M-104,92 Q0,116 104,92",4.5,OR2)+"".join(P(f"M{x},{y} l12,14 l-12,14 l-12,-14Z",c,4.5) for x,y,c in((-62,62,"#34609f"),(0,70,"#c8402f"),(62,62,"#4c8a3f")))
    return o+petite_main(-84,26,-20)+petite_main(84,26,20)
def a_l_envers(): # c'est le reste du theatre qui est a l'envers
    R,R2="#c65a2b","#964019"
    o=g(0,-18,P("M-40,-60 Q-52,-120 -84,-230 H84 Q52,-120 40,-60Z",ORANGE,5.5)+L("M-20,-100 Q-30,-150 -40,-220 M8,-100 V-220",3.5,ORANGE2)+miroir(lambda s:ombre("M30,-70 Q74,-62 92,-20 L116,-34 Q102,-106 46,-122Z",ORANGE if s>0 else ORANGE2,ORANGE2,"M60,-120 Q106,-90 112,-30 L124,-50 V-130Z",5.5))+petite_main(-106,-12,190)+petite_main(106,-12,170))
    o+=miroir(lambda s:"".join(E(40+i*6,62+i*18,12,12,R if s>0 else R2,4.5) for i in range(3))+noeud(56,112,LILAS,.75))
    v=mt(60,62,mi=.05,px=-6,py=3,n="petit",b="trou")+"".join(dot(x,y,2.4,"#b9714c") for x,y in((-40,14),(-33,20),(40,14),(33,20)))
    o+=f'<g transform="rotate(180)">{v}'+P("M0,-70 Q-66,-68 -66,-2 Q-54,-20 -46,-34 Q-22,-22 0,-48 Q22,-22 46,-34 Q54,-20 66,-2 Q66,-68 0,-70Z",R,5)+'</g>'
    o+=g(0,-20,P("M-40,-62 Q-48,-46 -30,-44 H30 Q48,-46 40,-62 Q34,-78 20,-68 Q10,-82 0,-70 Q-10,-82 -20,-68 Q-34,-78 -40,-62Z",LIN,4.5))
    return o+g(-6,104,couronne(.42,186))+L("M-34,84 v12 M26,82 v12",4.5,"#fff6e0")
def boite(): # surtout la surprise
    R="#c65a2b"
    o="".join(L(f"M-38,{y} Q0,{y+18} 38,{y-6}",13)+L(f"M-38,{y} Q0,{y+18} 38,{y-6}",5.5,"#cdd6de") for y in(104,88,72))
    o+=miroir(lambda s:ombre("M20,62 Q66,58 86,22 L108,38 Q96,98 36,100Z",ORANGE if s>0 else ORANGE2,ORANGE2,"M60,100 Q96,80 104,40 L116,60 V110Z",5.5))+petite_main(-104,14,-10)+petite_main(104,14,10)
    o+=miroir(lambda s:P("M44,-38 Q92,-66 104,-22 Q92,-30 86,-12 Q74,-26 54,-10Z",R if s>0 else "#964019",5)+noeud(56,-30,LILAS,.8))
    o+=mt(58,60,mi=0,px=6,py=-3,n="petit",b="trou",j=.8)+"".join(dot(x,y,2.4,"#b9714c") for x,y in((-40,14),(-33,20),(40,14),(33,20)))+P("M0,-68 Q-64,-66 -64,-4 Q-44,-40 0,-44 Q44,-40 64,-4 Q64,-66 0,-68Z",R,5)+g(0,-66,couronne(.42,-10))+P("M-40,64 Q-46,50 -30,48 H30 Q46,50 40,64 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,64Z",LIN,4.5)
    o+=P("M-86,118 L-122,62 L-112,54 L-70,112Z","#8f2620",5)+ombre("M-86,112 H86 V230 H-86Z","#c8402f","#8f2620","M44,100 H100 V240 H40Z",5.5)+P("M-92,104 H92 V120 H-92Z",OR1,5)
    return o+L("M-118,-44 l-14,-10 M118,-44 l14,-10 M-90,-76 l-10,-14 M90,-76 l10,-14",5,"#fff6e0")
def rideau_coupe(): # le rideau est beaucoup plus court
    R="#a8322a"
    o=gaine(LILAS,LILAS2,ORANGE,ORANGE2)+laine("M-58,-20 Q-74,0 -66,18 M58,-20 Q74,0 66,18",R)+mt(60,66,mi=.35,px=7,d=2,b="sourire")+boutons()
    o+=laine("M-44,-48 Q-60,-34 -52,-20 M-28,-58 Q-46,-44 -38,-26 M-10,-62 Q-28,-44 -18,-30 M10,-62 Q-4,-50 2,-36 M28,-58 Q20,-46 26,-36 M44,-48 Q46,-36 52,-28",R)+g(-18,-66,couronne(.58,-12))
    c=g(106,-32,P("M-5,30 L-22,-36 Q-20,-44 -14,-42 L4,24Z","#cdd6de",4)+P("M5,30 L22,-36 Q20,-44 14,-42 L-4,24Z","#dfe6ec",4)+C(0,14,4,INK,0)+f'<circle cx="-12" cy="44" r="11" fill="none" stroke="{INK}" stroke-width="10"/><circle cx="12" cy="44" r="11" fill="none" stroke="{INK}" stroke-width="10"/><circle cx="-12" cy="44" r="11" fill="none" stroke="{OR1}" stroke-width="4"/><circle cx="12" cy="44" r="11" fill="none" stroke="{OR1}" stroke-width="4"/>',1,8)
    o+=c+petite_main(104,26,8)
    m=P("M-26,-6 L-14,-14 L-6,-4 L6,-14 L16,-4 L26,-12 L28,54 "+" ".join(f"Q{28-i*14-7},{72} {28-(i+1)*14},54" for i in range(4))+"Z","#c8402f",5)+L("M-27,52 "+" ".join(f"Q{-27+i*14+7},{68} {-27+(i+1)*14},52" for i in range(4)),4,OR1)+L("M-10,4 V46 M10,4 V46",3.5,"#8f2620")
    return o+g(-108,34,m,1,-6)+petite_main(-106,22,-8)
def langue(): # un pied de feutre
    R="#a8322a"
    o=gaine(LILAS,LILAS2,ORANGE,ORANGE2,bras=True)+petite_main(-106,18,-8)+petite_main(106,20,8)+laine("M-58,-20 Q-74,0 -66,18 M58,-20 Q74,0 66,18",R)
    o+=oeuf(60,68)+E(22,-4,16,17,"#fff",4.5)+dot(26,-4,7)+dot(28.5,-6.5,2.3,"#fff")+L("M-40,2 Q-23,-12 -6,2",6)+sourcils(22,-30,13,3,w=6.5)+nez("moyen")+boutons()
    o+=P("M-26,34 Q0,46 28,31 Q26,52 2,54 Q-22,52 -26,34Z","#5c1a22",4.5)+P("M-13,42 Q2,48 17,40 Q24,80 20,116 Q14,138 0,136 Q-14,132 -14,112 Q-10,78 -13,42Z","#e2606a",5)+L("M3,54 Q8,86 3,116",3.5,"#a83a48")+L("M-10,120 l5,3 M12,122 l5,-3",3,"#fff6e0")
    return o+laine("M-44,-48 Q-60,-34 -52,-20 M-28,-58 Q-46,-44 -38,-26 M-10,-62 Q-28,-44 -18,-30 M10,-62 Q-4,-50 2,-36 M28,-58 Q20,-46 26,-36 M44,-48 Q46,-36 52,-28",R)+g(20,-66,couronne(.6,14))
def roi_(c="#34609f",c2="#24457a"): # le pere, avec sa moustache de laine
    N="#5a3420"
    return gaine(c,c2,LIN,LIN2)+laine("M-54,-30 Q-80,-12 -68,8 Q-82,24 -68,42 M54,-30 Q80,-12 68,8 Q82,24 68,42",N,11)+mt(58,64,mi=.3,px=6,b="sourire",sw=7)+moustache(N,4,42)+P("M0,-70 Q-62,-68 -60,-10 Q-40,-44 0,-46 Q40,-44 60,-10 Q62,-68 0,-70Z",N,5)
def trone(): # pour que personne ne s'assoie dessus
    t=ombre("M-52,0 L-58,-104 Q-30,-130 0,-118 Q30,-130 58,-104 L52,0Z",OR1,OR2,"M26,-140 H80 V10 H22Z",5.5)+P("M-38,-10 L-42,-92 Q0,-108 42,-92 L38,-10Z","#c8402f",4.5)+"".join(dot(x,y,3.6,OR) for x,y in((-20,-72),(20,-72),(0,-54),(-20,-36),(20,-36)))+P("M-66,-22 H66 V2 H-66Z","#c8402f",5)+P("M-70,0 H70 V12 H-70Z",OR1,5)+"".join(P(f"M{x-7},12 H{x+7} V34 H{x-7}Z",OR2,4.5) for x in(-58,58))+C(-58,-110,9,"#c8402f",4.5)+C(58,-110,9,"#c8402f",4.5)
    o=roi_()+g(0,-78,t,.92,-3)
    return o+petite_main(-106,18,-8)+petite_main(106,20,8)
def bagages(): # un voyage de trois pas
    B,B2="#e2b45a","#b98733"
    m=lambda w,h,c,c2:ombre(f"M{-w},0 V{-h} H{w} V0Z",c,c2,f"M{w*.4},{-h-8} H{w+8} V8 H{w*.34}Z",5)+L(f"M{-w*.55},0 V{-h} M{w*.55},0 V{-h}",8)+L(f"M{-w*.55},0 V{-h} M{w*.55},0 V{-h}",3.5,OR1)+P(f"M-8,{-h*.72:.0f} H8 V{-h*.36:.0f} H-8Z",OR1,4)
    o=gaine("#c8402f","#8f2620",LIN,LIN2)+mt(56,62,mi=.15,px=-4,py=-5,b="rire",j=.9)+L("M-38,-4 l-9,-5 M38,-4 l9,-5",4)+dot(33,32,3)+miroir(lambda s:"".join(C(62,y,12,B if s>0 else B2,4.5) for y in(-6,16,36)))+P("M0,-70 Q-62,-68 -60,-8 Q-42,-44 0,-48 Q42,-44 60,-8 Q62,-68 0,-70Z",B,5)
    o+=g(0,-64,m(68,42,BOIS1,BOIS2_),1,2)+g(-6,-106,m(52,34,LILAS,LILAS2),1,-4)+g(4,-141,E(0,0,46,7,"#f0b9c4",4.5)+P("M-34,-2 V-30 H34 V-2 Q0,8 -34,-2Z","#f0b9c4",4.5)+E(0,-30,37,7,"#f8dbe0",4.5)+noeud(0,-16,"#c8402f",.9),1,5)+g(6,-176,couronne(.5,8))
    return o+petite_main(-106,18,-8)+petite_main(106,20,8)
def crocodile(): # le public le crie depuis dix minutes
    K,K2="#5f9a4a","#3f6e30"
    o=ombre("M150,220 V-20 Q148,-96 96,-104 Q56,-104 46,-84 L-70,-70 Q-92,-58 -76,-44 L44,-36 Q70,10 78,220Z",K,K2,"M110,-120 Q120,40 96,230 H170 V-120Z",6)+"".join(P(f"M{x-7},-46 l7,15 l7,-15Z","#fff",3.5) for x in(-58,-38,-18,2,22))+C(74,-98,18,K,5)+C(72,-100,11,"#fff",4.5)+dot(67,-98,5.5)+dot(-66,-64,3.5)+"".join(P(f"M{x},{y} l20,-9 l-4,24Z",OR1,4) for x,y in((140,-50),(148,-10),(150,30)))
    o+=g(-30,50,gaine("#4a5f86","#33456a",ORANGE,ORANGE2)+petite_main(-106,18,-8)+petite_main(106,20,8)+mt(54,60,mi=.1,px=-9,py=-3,sc=None,n="gros",b="o",j=.7)+blancs_sourcils(GRIS1,-30)+rides(TETE2)+laine("M-50,-14 Q-70,0 -60,24 M50,-14 Q70,0 60,24",GRIS1,10)+moustache(GRIS1,0,36)+g(-20,-52,couronne(.44,-16)),.82)
    return o
def cartes(): # quatre, cousues dans la manche
    dos=lambda r,f="":g(0,0,P("M-18,-62 H18 Q22,-62 22,-58 V-4 Q22,0 18,0 H-18 Q-22,0 -22,-4 V-58 Q-22,-62 -18,-62Z","#fff6e0" if f else "#8f2f3c",4.5)+(f or P("M0,-50 L12,-31 L0,-12 L-12,-31Z",OR1,3.5)),1,r)
    o=gaine("#7a4a6a","#563249",ORANGE,ORANGE2)+C(0,-88,28,GRIS1,5)+L("M-18,-94 Q0,-108 18,-94",3.5,GRIS2)+mt(56,62,mi=.35,px=8,py=1,sc="#8d877a",b="sourire")+P("M0,-70 Q-64,-68 -62,2 Q-48,-36 0,-44 Q48,-36 62,2 Q64,-68 0,-70Z",GRIS1,5)+L("M-10,-60 Q-40,-52 -50,-20 M10,-60 Q40,-52 50,-20",3.5,GRIS2)+rides(TETE2)+g(-2,-112,couronne(.36))
    coeur=P("M0,-16 C-24,-34 -14,-52 0,-40 C14,-52 24,-34 0,-16Z","#c8402f",3.5)
    o+=g(110,-2,dos(-24)+dos(-4)+dos(16))+g(-110,-2,dos(-8,coeur))+petite_main(-106,18,-8)+petite_main(106,20,8)
    return o+g(-92,86,P("M-15,-24 H15 V22 H-15Z","#fff6e0",4)+F("M0,-12 l8,11 l-8,11 l-8,-11Z","#c8402f"),1,38)+L("M-118,76 l8,6 M-112,66 l8,6 M-78,106 l8,6",3.5)
def vieux_roi(c="#8f2f3c",c2="#661f2b",motif="",yeux=None):
    o=gaine(c,c2,LIN,LIN2,motif=motif)+petite_main(-106,18,-8)+petite_main(106,20,8)+laine("M-54,-34 Q-82,-16 -70,6 Q-84,24 -72,44 M54,-34 Q82,-16 70,6 Q84,24 72,44",BLANC,11)+oeuf(58,64,"#ecc39c","#c9966b")+joues((-38,16,10),(38,16,10),c="#e2705f",o=.6)
    return o+(yeux or regard(21,-4,15.5,6,0,"#ecc39c",.45))+blancs_sourcils(BLANC)
def mites(): # il parait que c'est la mode
    trou=lambda x,y,s:P(f"M{x-14*s},{y} Q{x-12*s},{y-13*s} {x+2*s},{y-11*s} Q{x+16*s},{y-10*s} {x+13*s},{y+3*s} Q{x+12*s},{y+14*s} {x-2*s},{y+11*s} Q{x-16*s},{y+12*s} {x-14*s},{y}Z",NUITE,4.5)
    mite=lambda x,y,r,s=1:g(x,y,P("M0,0 Q-26,-22 -28,-2 Q-26,12 0,6Z","#d8c49a",4)+P("M0,0 Q26,-22 28,-2 Q26,12 0,6Z","#b9a274",4)+E(0,2,5,11,"#8d6a3c",3.5)+L("M-2,-8 l-6,-9 M2,-8 l6,-9",3)+dot(-2,-3,1.6)+dot(3,-3,1.6),s,r)
    o=vieux_roi()+barbe(84,w=46)+moustache()+nez("gros","#ecc39c")+levres(42)+g(0,-54,couronne(.9))
    o+=trou(-88,66,.9)+trou(90,64,1)+trou(-36,118,1)+trou(46,110,.9)+trou(4,126,.8)
    return o+mite(-106,-46,-14)+mite(108,-52,16)+mite(70,98,-10,.8)
def bonnet(): # on joue tout bas
    dort=L("M-37,0 Q-21,12 -6,0 M6,0 Q21,12 37,0",6)+L("M-32,8 l-4,6 M-21,11 v7 M32,8 l4,6 M21,11 v7",3.5)
    o=vieux_roi("#3f6d8c","#2a4d66",yeux=dort)+barbe(112,w=50)+moustache()+nez("gros","#ecc39c")+E(2,46,8,9,"#5c1a22",4.5)
    o+=ombre("M-60,-28 Q-58,-96 6,-100 Q84,-104 104,-24 Q92,-30 88,-22 Q72,-62 52,-60 Q62,-44 60,-26 Q0,-52 -60,-28Z",LIN,LIN2,"M30,-110 Q70,-60 60,-20 H120 V-110Z",5.5)+L("M-40,-66 Q0,-86 44,-74 M-20,-90 Q16,-100 52,-88",4.5,"#c8402f")+C(100,-10,13,"#c8402f",5)+P("M-64,-22 Q0,-48 64,-22 L62,-38 Q0,-62 -62,-38Z","#c8402f",4.5)+g(-12,-90,couronne(.56,-12))
    z=lambda x,y,s:g(x,y,L("M-10,-10 H10 L-10,10 H10",11)+L("M-10,-10 H10 L-10,10 H10",5,"#fff6e0"),s)
    return o+z(-88,-34,.8)+z(-112,-66,1.05)
A=MARIONNETTES; PA=POSES["marionnette"]
def a(i,titre,hist): return (titre,hist,A[i],*PA[i])
MARIONNETTES=(
 (a(0,"LE HOCHET","Il appelle dès qu’on le pose. Sans personne au bout du bras, il tombe tout plat."),("LA CHAUSSETTE","Cousu dans une chaussette. Quand il appelle, on cherche l’autre.",chaussette,1,250),("LA COURONNE","La couronne lui sert de chaise haute. Il appelle, et tout le royaume apporte la purée.",dans_couronne,.9,246)),
 (a(1,"LES COULISSES","Elle s’est faufilée derrière le castelet. Elle a vu à qui étaient les pieds."),("LE SAUT","Elle s’est faufilée par le toit. Selon elle, c’est le reste du théâtre qui est à l’envers.",a_l_envers,.88,240),("LA BOÎTE","Elle s’est faufilée dans la boîte à surprise. Tout le monde a sursauté, surtout la surprise.",boite,.96,246)),
 (a(2,"LA MAIN","Interdit de regarder sous sa robe. Il a regardé. Il y avait une main."),("LES CISEAUX","Interdit de toucher aux ciseaux. Le rideau est maintenant beaucoup plus court.",rideau_coupe,1,252),("LA LANGUE","Interdit de tirer la langue au Roi. La sienne est en feutre, et mesure un pied.",langue,.98,240)),
 (a(3,"LES MARMOTS","Elle porte un enfant au bout de chaque bras. Personne ne lui a demandé son avis."),("LE TRÔNE","Il porte son trône sur la tête. Comme ça, personne ne s’assoit dessus.",trone,.82,292),("LES BAGAGES","Elle porte les bagages de toute la cour. Le castelet fait trois pas de large.",bagages,.78,298)),
 (a(4,"LE BÂTON","Elle devine la fin de la pièce : quelqu’un va recevoir un coup de bâton. C’est elle qui a le bâton."),("LE CROCODILE","Il devine qu’il y a quelque chose derrière lui. Le public le crie depuis dix minutes.",crocodile,.94,252),("LES CARTES","Elle devine toujours ta carte. Elle en a cousu quatre dans sa manche.",cartes,.94,268)),
 (a(5,"LE FIL","Recousu quarante fois. Il impose le respect, et qu’on ne tire surtout pas sur le fil."),("LES MITES","Les mites ont mangé la moitié de son manteau. Il impose qu’on dise que c’est la mode.",mites,.9,254),("LE BONNET","Il dort depuis le premier acte. Il impose qu’on joue tout bas.",bonnet,.92,254)))
