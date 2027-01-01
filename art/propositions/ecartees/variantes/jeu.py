# Le jeu choisi : 24 cartes, 12 personnages feminins et 12 masculins. python3 jeu.py dossier
# Chaque famille compte trois femmes et trois hommes, et chaque age deux et deux.
import variantes, chevaliers, perruques as P_, comediens, scene
from outils import *
def face_a_main(): # lui, il devine tout, sauf le chat
    o=habit("#34609f","#24457a")+coiffe(tete(52,64,c=VP,c2=VP2,px=6,mi=.35,sc="#8d877a",n="gros",b="sourire")+rides(VP2)+moustache(GRIS1,4,36),haut=172,w=64,c="#e9e6ea",c2="#b9b2c2",trait="#9c93a8")
    o+=g(18,-122,P_.chat(),.95)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",13)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",7,"#3a3444")
    return o+besicles(21,19)+bras(56,106,84,86,"#34609f")+L("M40,8 L84,78",10)+L("M40,8 L84,78",4.5,OR1)+P("M70,88 Q64,70 78,66 H94 Q106,72 100,86 Q96,96 84,94 Q74,96 70,88Z",VP,4.5)
VP,VP2=P_.VP,P_.VP2
def lustre(): # meme visage que les autres ancetres ; elle n'a rien remarque
    F1,F2,T="#f4f1f4","#c5bdcd","#a89fb5"
    b=L("M0,-250 V-196",9)+L("M0,-250 V-196",4,OR1)+L("M-128,-196 Q0,-150 128,-196",16)+L("M-128,-196 Q0,-150 128,-196",8,OR1)
    for x,y in((-126,-198),(-82,-184),(82,-184),(126,-198)): b+=P(f"M{x-8},{y-4} v-22 h16 v22Z","#fff6e0",4)+fire(x,y-26,.3)+P(f"M{x-15},{y-6} h30 l-6,11 h-18Z",OR1,4.5)
    b+=fire(-38,-116,1.05,-16)+fire(38,-116,1.05,16)+fire(0,-124,1.4)
    v=tete(50,66,c="#ecc8ab",c2="#c6997a",px=5,mi=.5,sc=None,n="gros",b="sourire",j=.9)+blancs_sourcils(F1)+rides("#c6997a")+cils()+dot(34,38,3.2)
    o=habit(BORD_,BORD2_,80)+coiffe(v,haut=136,w=62,c=F1,c2=F2,trait=T)+P("M-34,-118 Q-20,-98 -6,-112 Q6,-94 18,-110 Q30,-100 36,-118 Q18,-138 0,-138 Q-20,-138 -34,-118Z","#4a3a44",4.5)
    o+="".join(C(x,y,6,"#fff",3.5) for x,y in((-34,74),(-18,83),(0,86),(18,83),(34,74)))
    return b+o+L("M-70,-150 q-10,-12 2,-22 q8,-10 0,-20 M72,-148 q10,-12 0,-22",4.5,"#6b5560")
BORD_,BORD2_=P_.BORD,P_.BORD2
def roles(): # une moitie de princesse, une moitie de roi
    o=cou()+buste(V,V2,80)+P("M-46,76 Q0,112 46,76 L38,66 H-38Z",LIN,5)+miroir(lambda s:E(57,6,8,12,PEAU if s>0 else PEAU2,4.5))+oeuf(56,66,PEAU,PEAU2)+P("M0,-66 Q-60,-66 -60,-6 Q-50,-38 0,-44 Q50,-38 60,-6 Q60,-66 0,-66Z","#7a4326",5)
    o+=joues((-35,20,14),c="#e0506a",o=.85)+joues((35,20,11))+regard(21,0,16,6,0,PEAU,.1,7)+L("M-32,-24 Q-22,-36 -10,-28",5)+L("M9,-26 Q24,-40 36,-26",9)+L("M-37,-4 l-9,-5 M-35,-10 l-6,-8",4)+nez("moyen")
    o+=P("M-23,36 Q0,46 25,33 Q22,55 0,56 Q-20,55 -23,36Z","#5c1a22",4.5)+P("M-19,39 Q0,47 21,36 L19,44 Q0,53 -16,46Z","#fff",2.5)
    o+=P("M2,31 Q20,17 38,30 Q48,36 54,24 Q52,46 34,43 Q16,38 2,36Z","#3a2a3a",3.5)+"".join(dot(x,y,1.7,"#8a5434") for x,y in((-8,30),(-15,33),(-22,30),(-28,35),(-14,27)))
    o+=P("M-76,-44 Q-40,-62 0,-60 Q40,-62 76,-44 Q62,-30 46,-38 Q0,-50 -46,-38 Q-62,-30 -76,-44Z","#3a4f86",5)+P("M-46,-50 Q-44,-82 0,-84 Q44,-82 46,-50 Q0,-62 -46,-50Z","#3a4f86",5)+L("M-44,-56 Q0,-68 44,-56",4,"#e6a92f")
    o+=P("M-50,-80 Q-54,-108 -36,-112 Q0,-124 36,-112 Q54,-108 50,-80 Q0,-94 -50,-80Z",LIN,5)+L("M-28,-112 l-3,24 M0,-116 V-90 M28,-112 l3,24",3.5,LIN2)+noeud(0,-86,"#e889a8",.9)
    o+=P("M-38,-108 Q-38,-146 0,-148 Q38,-146 38,-108 Q0,-120 -38,-108Z",ACIER,5)+L("M0,-146 V-118 M-24,-124 H-8 M8,-124 H24",4)+plume(8,-142,"#c8402f","#8f2620",.62,30)
    return o+g(-6,-146,couronne(.58,-9))
def souffleur():
    o=ombre("M-122,96 Q-126,-108 0,-112 Q126,-108 122,96Z",BOIS1,BOIS2_,"M60,-120 Q100,0 90,110 H140 V-120Z",6)+L("M0,-110 V-70 M-62,-90 L-44,-52 M62,-90 L44,-52 M-106,-32 L-84,-10 M106,-32 L84,-10",4,BOIS2_)+P("M-98,100 Q-102,-76 0,-80 Q102,-76 98,100Z",NUITE,5)
    o+=buste("#4a5f86","#33456a",66,62)+P("M-40,68 Q0,96 40,68 L32,56 H-32Z",LIN,4.5)
    o+=miroir(lambda s:E(55,8,8,12,PEAU if s>0 else PEAU2,4)+P("M44,-34 Q74,-32 70,0 Q66,14 54,6 Q56,-12 42,-20Z",GRIS1 if s<0 else GRIS2,4.5))+oeuf(52,60,PEAU,PEAU2)+rides(PEAU2)+joues((-33,24,11),(33,24,11))+regard(20,2,15,-4,3,PEAU,.25,6.5)
    o+=g(0,2,besicles(20,19.5))+blancs_sourcils(GRIS1,-26)+L("M-8,-58 q-6,-14 6,-16 M4,-60 q4,-12 14,-10",4.5,GRIS1)+nez("gros")+moustache(GRIS1,2,32)+E(4,46,8,7,"#5c1a22",4.5)
    o+=g(6,4,P("M30,62 Q22,44 32,32 Q40,20 50,26 Q60,24 60,36 Q68,42 62,52 Q62,68 48,72Z",PEAU,4.5)+L("M34,38 Q40,44 38,54 M48,30 Q52,40 49,50",3))
    o+=P("M-2,112 Q-50,86 -112,100 L-104,156 Q-46,142 0,166 Q46,142 104,156 L112,100 Q50,86 -2,112Z","#fff6e0",5)+L("M0,112 V164",4.5)+L("M-88,112 Q-50,104 -16,120 M-84,126 Q-50,118 -16,134 M88,112 Q50,104 16,120 M84,126 Q50,118 16,134",3.5,"#a8916a")
    return o+P("M-132,148 H132 V230 H-132Z","#8a5434",5.5)+L("M-128,162 H128",4,"#e6a92f")
def marmots(): # la Reine, avec les boucles de la voyageuse
    B,B2="#e2b45a","#b98733"
    petit=lambda c,c2,r:P("M-15,20 Q-20,44 -28,64 H28 Q20,44 15,20Z",c,4.5)+P("M-16,26 Q-24,16 -12,14 H12 Q24,16 16,26 Q0,34 -16,26Z",LIN,3.5)+g(0,-4,oeuf(25,25),1)+dot(-8,-3,3.6)+dot(9,-3,3.6)+L("M-7,7 Q1,14 9,6",3.5)+laine("M-20,-16 Q-10,-32 0,-22 Q12,-34 21,-15",r,5)
    o=gaine("#c8402f","#8f2620",LIN,LIN2)+g(-110,-6,petit("#6a58b8","#483a86","#a8322a"),.95,-7)+g(110,-4,petit(ORANGE,ORANGE2,"#c65a2b"),.95,7)
    o+=miroir(lambda s:"".join(C(62,y,12.5,B if s>0 else B2,4.5) for y in(-6,17,39)))+oeuf(56,64)+joues((-34,20,12),(34,20,12),c="#d9503f",o=.6)+regard(21,-2,15.5,6,0,TETE,.4)+sourcils(21,-28,11,w=4.5)+L("M-36,-4 l-9,-5 M36,-5 l9,-5",4)+L("M2,8 Q-5,20 4,21",4.5)+dot(32,34,3)
    o+=P("M0,-70 Q-62,-68 -60,-8 Q-42,-44 0,-48 Q42,-44 60,-8 Q62,-68 0,-70Z",B,5)+L("M-12,-62 Q-38,-54 -48,-28 M12,-62 Q38,-54 48,-28",3.5,B2)+g(0,-66,couronne(.72))
    return o+P("M-15,36 Q-6,30 0,34 Q6,30 15,35 Q10,46 0,46 Q-10,46 -15,36Z","#c8384a",4)+L("M-13,37 Q0,41 14,35",3)
def ingenue(): return bras(-58,120,-92,96,"#b75c7c")+comediens.ingenue()
def prise(f,age,l): return variantes.toutes(f)[age-1]["abc".index(l)]
def nouv(v,titre=None,hist=None,d=None,k=None,y=None): return (titre or v[0],hist or v[1],d or v[2],k or v[3],y or v[4])
_=prise
JEU={"chevaliers":(("M",_("chevaliers",1,"a")),
  ("F",nouv(_("chevaliers",2,"b"),hist="Elle s’est faufilée dans l’armure de son père. Elle a même ajouté une porte.",d=lambda:chevaliers.trappe(True))),
  ("F",nouv(_("chevaliers",3,"c"),hist="Casque obligatoire. Elle a fait percer le sien pour laisser passer sa mèche.",d=lambda:chevaliers.meche(True))),
  ("M",_("chevaliers",4,"a")),("F",_("chevaliers",5,"c")),("M",_("chevaliers",6,"b"))),
 "perruques":(("F",nouv(_("perruques",1,"a"),"L’HÉRITIÈRE","Sa perruque pèse plus lourd qu’elle. Quand elle appelle, on soulève tout pour vérifier qu’elle est dessous.",lambda:P_.heritier(True))),
  ("M",_("perruques",2,"a")),("M",nouv(_("perruques",3,"a"),d=lambda:P_.teinture(True))),("F",_("perruques",4,"a")),
  ("M",nouv(_("perruques",5,"a"),hist="Il devine les dettes, les amants et l’heure du souper. Pas le chat qui vit dans sa coiffure.",d=face_a_main)),
  ("F",("LE LUSTRE","Sa perruque a pris feu. Elle impose qu’on fasse comme si de rien n’était.",lustre,.86,286))),
 "comediens":(("F",nouv(_("comediens",1,"a"),hist="Née dans la malle aux costumes. Elle appelle, et le public croit que c’est dans la pièce.",d=lambda:scene.comedien1(True))),
  ("M",_("comediens",2,"c")),("F",nouv(_("comediens",3,"c"),hist="Interdit de répondre au public. Elle ne répond pas : elle renvoie.",d=lambda:comediens.tomate(True))),
  ("M",nouv(_("comediens",4,"a"),hist="Il porte tous les rôles. Il a rasé la moitié de sa moustache pour jouer aussi la princesse.",d=roles)),
  ("M",nouv(_("comediens",5,"a"),"LE SOUFFLEUR","Il devine le trou de mémoire avant l’acteur. Il lui souffle la réplique, et la fin de la pièce.",souffleur)),
  ("F",nouv(_("comediens",6,"b"),d=ingenue))),
 "marionnettes":(("M",_("marionnettes",1,"c")),("F",_("marionnettes",2,"c")),("M",_("marionnettes",3,"b")),("F",nouv(_("marionnettes",4,"a"),d=marmots,k=.94,y=262)),
  ("F",_("marionnettes",5,"c")),("M",_("marionnettes",6,"c")))}
if __name__=="__main__":
    import sys; from pathlib import Path
    genres=[[x for x,_ in v] for v in JEU.values()]; assert all(r.count("F")==3 for r in genres) and all(c.count("F")==2 for c in zip(*genres))
    Path(sys.argv[1],"jeu.html").write_text(variantes.page(6*LW,4*LH,"".join(f'<g transform="translate({a*LW+16},{i*LH+16})">{variantes.carte_variante(f,a+1,v)}</g>' for i,(f,vs) in enumerate(JEU.items()) for a,(_,v) in enumerate(vs))))
