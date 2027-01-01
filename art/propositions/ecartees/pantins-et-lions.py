# Deux familles de scene, du bebe a l'ancetre : les Pantins (la famille royale en caricature) et les Lions du Roi.
# Chaque buste se dessine autour du milieu du visage ; une case mesure 300 x 400, le sol est en bas.
from familles import *
from roi import feston,CRIN,CRIN2,MECHE
CORDE,CORDE2="#f0e6cf","#c9b88f"; LI,LI2="#e0a345","#b4762a"
def g(x,y,o,s=1,r=0): return f'<g transform="translate({x},{y}) rotate({r}) scale({s})">{o}</g>'
def miroir(f): return f(1)+f'<g transform="scale(-1,1)">{f(-1)}</g>'

# ------------------------------------------------------------------ les Pantins : le bois vieillit avec eux
def tete(w,h,bois,bois2,m=34): # une tete taillee dans une buche, et sa machoire a charniere (m : sa largeur)
    d=f"M0,{-h} Q{-w},{-h} {-w},{-h*.55} V{h*.6} Q{-w*.96},{h} {-w*.55},{h} H{w*.55} Q{w*.96},{h} {w},{h*.6} V{-h*.55} Q{w},{-h} 0,{-h}Z"
    return ombre(d,bois,bois2,f"M{w*1.3},{-h*1.1} V{h*1.1} H0 Q{w*.72},{h*.8} {w*.7},{h*.1} V{-h*.4} Q{w*.66},{-h*.8} {w*.3},{-h}Z")
def machoire(y,b,l,bois,dents="",ouverte=30):
    return P(f"M{-l},{y} H{l} V{b} H{-l}Z",bois,5)+P(f"M{-l+6},{y+4} Q0,{y+14} {l-6},{y+2} Q{l-9},{y+ouverte} 0,{y+ouverte+2} Q{-l+9},{y+ouverte} {-l+6},{y+4}Z","#5c1a22",4.5)+dents
def rangee(y,l): return P(f"M{-l+10},{y+6} Q0,{y+14} {l-10},{y+4} L{l-13},{y+15} Q0,{y+23} {-l+13},{y+16}Z","#fff",3)
def yeux(e,y,a,b,px=6,py=2,p=8): return oeil(-e,y,a,b,-e+px,y+py,p)+oeil(e,y-1,a+1,b+1,e+px,y+py-1,p)
def epaules(w,c,c2,h=100,cou="#b0763f"): # le cou monte derriere la tete
    h=max(h,190); return P("M-22,-56 H22 V26 H-22Z",cou,5)+ombre(f"M{-w},{h} Q{-w},34 {-w*.55},16 H{w*.55} Q{w},34 {w},{h}Z",c,c2,f"M{w*.45},0 H{w*1.3} V{h} H{w*.2} Q{w*.62},60 {w*.45},0Z")
def ficelles(*xs): return "".join(L(f"M{x},-400 L{x2},{y}",3,"#f6eedb") for x,x2,y in xs)
def couronne(s=1): return g(0,0,P("M-54,8 L-62,-46 L-34,-22 L-22,-60 L0,-26 L22,-60 L34,-22 L62,-46 L54,8 Q0,24 -54,8Z","#e6a92f",7)+"".join(C(x,y,7,"#c8402f",5) for x,y in((-62,-50),(-22,-64),(22,-64),(62,-50)))+L("M-52,-4 Q0,10 52,-4",5,"#b97d1c"),s)
def noeud(x,y,c,s=1): return g(x,y,P("M0,0 L-20,-12 V12Z",c,4)+P("M0,0 L20,-12 V12Z",c,4)+C(0,0,5,c,3.5),s)
def pantin1(): # encore un peu arbre : une feuille lui pousse sur la tete
    b,b2="#f0cb96","#cf9f63"
    o=g(0,58,epaules(50,LIN,LIN2,90)+P("M-34,18 Q0,52 34,18 L28,8 H-28Z","#cf7f1f",4.5))+ficelles((-30,-26,-50),(30,26,-50))
    o+=L("M0,-58 Q-2,-76 6,-88",9)+L("M0,-58 Q-2,-76 6,-88",3.5,"#6e9a3f")+P("M6,-88 Q10,-116 40,-116 Q40,-90 6,-88Z","#7fb84a",4.5)+P("M4,-80 Q-18,-98 -34,-84 Q-22,-68 4,-80Z","#5f9638",4.5)
    return o+tete(58,58,b,b2)+joues((-38,16,10),(38,16,10))+yeux(22,-10,19,21)+L("M-40,-40 Q-24,-50 -8,-42 M8,-42 Q24,-52 40,-42",5)+C(0,10,7,"#c8402f",4)+machoire(24,58,26,b,P("M-7,32 v11 h14 v-11Z","#fff",3),24)
def pantin2(): # l'infante : des nattes en ficelle, et un clou en guise de tache de rousseur
    b,b2="#e6b579","#bf8848"
    o=g(0,76,epaules(62,"#cf7f1f","#9a5a14",104)+P("M-44,26 Q-40,10 -24,14 H24 Q40,10 44,26 Q36,40 26,30 Q14,44 0,32 Q-14,44 -26,30 Q-36,40 -44,26Z",LIN,4.5))+ficelles((-34,-34,-70),(34,34,-70))
    def natte(s): return "".join(E(66+i*5,-20+i*24,14,15,CORDE if s>0 else CORDE2,4.5) for i in range(4))+noeud(82,78,"#c8402f",.9)+P("M74,84 L70,110 L82,102 L94,110 L90,84Z",CORDE,4)
    o+=miroir(natte)+tete(66,70,b,b2)
    o+=P("M0,-76 Q-72,-76 -72,-14 Q-56,-44 -30,-46 Q-10,-40 0,-54 Q10,-40 30,-46 Q56,-44 72,-14 Q72,-76 0,-76Z",CORDE,5)+L("M0,-74 V-56 M-26,-68 Q-46,-58 -56,-36 M26,-68 Q46,-58 56,-36",3,CORDE2)+noeud(0,-78,"#c8402f",1.2)
    o+=joues((-44,20,10),(44,20,10))+yeux(25,-8,19,21)+L("M-44,-36 Q-26,-46 -10,-38 M10,-38 Q26,-48 44,-38",5)+"".join(dot(x,y,2.6,b2) for x,y in((-36,26),(-28,20),(36,26),(28,20)))+P("M-6,6 L0,24 L8,8Z",b,4)
    return o+machoire(30,70,30,b,rangee(30,30)+F("M2,42 h11 v11 h-11Z","#5c1a22"),28)
def pantin3(): # le Dauphin : des meches rouges, des noeuds d'acne, la couronne de travers
    b,b2=BOIS,BOIS2
    o=g(0,92,epaules(72,"#cf7f1f","#9a5a14",110)+P("M-34,8 L-46,34 L-22,30 L-10,48 L2,30 L16,48 L26,30 L48,34 L36,8Z",LIN,5))+L("M-44,-400 V-210 q-4,8 2,14 M44,-400 V-190 q6,6 2,14 M-44,-100 Q-60,-130 -40,-140 M50,-90 Q66,-112 54,-128",3,"#f6eedb")
    m="M-52,-74 Q-66,-104 -48,-110 M-34,-82 Q-42,-116 -22,-118 M-12,-86 Q-10,-120 8,-118"
    o+=L(m,15)+L(m,6.5,"#c8402f")+tete(70,86,b,b2)+g(34,-88,couronne(.6),1,16)
    o+=yeux(29,-14,21,23,8,3)+P("M-52,-22 Q-44,-42 -28,-40 Q-12,-38 -8,-24 Q-32,-28 -52,-22Z",b,4.5)+L("M-54,-50 L-12,-44",7.5)+L("M10,-52 Q32,-66 54,-50",7.5)+"".join(E(x,y,4.5,6,b2,2.5) for x,y in((-52,18),(54,22),(46,10),(-44,30)))+P("M-6,-2 L-2,22 Q-14,26 -16,16Z",b,4.5)
    return o+machoire(36,86,40,b,rangee(36,40),34)
def pantin4(): # la Reine : ses anglaises sont des copeaux, et elle porte ses petits au bout de ses propres ficelles
    b,b2="#cf9359","#9f6632"
    o=g(0,100,epaules(84,"#cf7f1f","#9a5a14",110))+ficelles((-50,-46,-120),(50,46,-120))
    cop,cop2="#f3d29c","#d3a561"
    o+=ombre("M0,-176 Q-58,-178 -62,-130 Q-92,-112 -84,-60 H84 Q92,-112 62,-130 Q58,-178 0,-176Z",cop,cop2,"M30,-190 Q60,-120 40,-50 H110 V-190Z")
    sp=lambda x,y,s=1:f'<path transform="translate({x},{y}) scale({s})" d="M-16,8 Q-22,-14 -2,-16 Q16,-14 12,2 Q6,12 -4,4" fill="none" stroke="#9f6632" stroke-width="4" stroke-linecap="round"/>'
    o+=sp(-30,-140)+sp(28,-142)+sp(-52,-98)+sp(54,-100)+sp(0,-112,.9)
    def anglaise(s): return "".join(C(80,-36+i*28,16-i,cop if s>0 else cop2,4.5)+sp(80,-34+i*28,.5) for i in range(4))
    o+=miroir(anglaise)+tete(70,92,b,b2)+P("M-70,-50 Q-60,-92 0,-94 Q60,-92 70,-50 Q40,-76 0,-76 Q-40,-76 -70,-50Z",cop,5)+g(0,-172,couronne(.72))
    o+=joues((-46,22,13),(46,22,13),c="#d9503f",o=.7)+yeux(28,-16,20,22,7,-2)+L("M-50,-50 Q-30,-64 -10,-52 M10,-54 Q32,-70 52,-52",5)+L("M-48,-26 L-60,-34 M50,-28 L62,-36 M-40,-36 l-7,-8 M42,-38 l7,-8",4)+P("M-6,2 L0,24 L10,4Z",b,4.5)
    o+=machoire(36,92,38,b,rangee(36,38)+L("M-33,40 Q0,50 33,38",5,"#c8384a"),32)
    o+=g(0,104,collerette(90,74,20,18))
    # ses petits
    for s,x in((1,-118),(-1,118)):
        o+=L(f"M{x*.5},150 Q{x*1.1},150 {x},96",34)+L(f"M{x*.5},150 Q{x*1.1},150 {x},96",23,"#cf7f1f" if s>0 else "#9a5a14")
        o+=L(f"M{x-17},72 L{x-10},104 M{x+17},72 L{x+10},104",2.5,"#f6eedb")+P(f"M{x-25},64 H{x+25} V72 H{x-25}Z","#a9683f",4)
        o+=P(f"M{x-20},124 L{x-27},160 H{x+27} L{x+20},124Z","#c8402f",4)+g(x,116,tete(19,19,"#f0cb96","#cf9f63")+dot(-7,-3,3.6)+dot(7,-3,3.6)+L("M-7,7 Q0,13 7,7",3))
        o+=P(f"M{x-20},62 Q{x-24},46 {x-10},44 H{x+10} Q{x+24},46 {x+20},62 Q{x+10},76 {x},74 Q{x-10},76 {x-20},62Z",b,4.5)
    return o

def pantin5(): # la Reine mere : un chignon de corde grise, des besicles, le bois ride
    b,b2="#b98a5e","#896039"; gr,gr2="#cfcabf","#a29c90"
    o=g(0,104,epaules(78,"#7a4a6a","#573249",110)+P("M-60,24 Q0,64 60,24 L50,10 H-50Z","#cf7f1f",5)+L("M-44,34 l-6,14 M-22,44 l-4,14 M0,48 v14 M22,44 l4,14 M44,34 l6,14",4,"#e9b45a"))+ficelles((-44,-40,-90),(44,40,-90))
    o+=C(0,-112,32,gr,5)+L("M-22,-118 Q0,-136 22,-118 M-26,-104 Q0,-120 26,-104",3.5,gr2)+L("M-40,-132 L42,-94",9)+L("M-40,-132 L42,-94",3.5,"#e6a92f")
    o+=tete(68,84,b,b2)+P("M0,-90 Q-76,-90 -76,-26 Q-58,-58 0,-62 Q58,-58 76,-26 Q76,-90 0,-90Z",gr,5)+L("M-60,-46 Q-46,-72 -12,-78 M60,-46 Q46,-72 12,-78",3.5,gr2)
    for s in(-1,1): o+=f'<circle cx="{s*29}" cy="-10" r="25" fill="#fff" stroke="{INK}" stroke-width="12"/><circle cx="{s*29}" cy="-10" r="25" fill="none" stroke="#e6a92f" stroke-width="5"/>'+dot(s*29+7,-7,9)+dot(s*29+10,-10,3,"#fff")
    o+=L("M-56,-44 Q-34,-56 -12,-44 M12,-46 Q34,-60 56,-46",6,"#8a8478")+L("M-58,24 q8,4 4,12 M58,24 q-8,4 -4,12 M-62,10 q6,2 8,8 M62,10 q-6,2 -8,8",3.5,b2)
    return o+P("M-4,2 Q-20,20 -12,30 Q0,36 12,26 L8,2Z",b,4.5)+machoire(40,84,36,b,P("M-22,47 l1,12 h10 l1,-10Z M10,48 l1,11 h10 l1,-13Z","#fff",3),28)
def pantin6(): # le vieux Roi fondateur : vermoulu, rafistole, la barbe en corde jusqu'aux genoux
    b,b2="#93806f","#67574b"
    o=g(0,104,epaules(82,"#6b2733","#4a1a24",110)+P("M-64,20 Q0,50 64,20 L56,6 H-56Z",LIN,5)+"".join(F(f"M{x},{y} l5,8 l-5,6 l-5,-6Z",INK) for x,y in((-46,16),(-24,24),(24,24),(46,16))))+ficelles((-44,-44,-100),(44,44,-100))
    o+=miroir(lambda s:P("M58,-30 Q86,-34 80,-10 Q96,0 84,18 Q94,34 78,46 Q72,62 58,56Z","#f3efe4" if s>0 else "#cfc8b8",4.5))
    o+=tete(70,92,b,b2)+L("M-20,-92 L-10,-70 L-22,-56 L-12,-40",5)+L("M50,-60 L40,-46 L50,-34",4)
    o+="".join(E(x,y,r,r+1.5,"#3a2c26",0) for x,y,r in((-50,-58,4),(-42,-68,3),(-56,-44,3),(52,10,4),(58,22,3),(44,-72,3.5),(-58,16,3.5),(-50,26,3),(24,-78,3)))
    o+=g(0,-94,couronne(.95))+P("M26,-96 l20,-8 l6,16 l-20,7Z","#cdd6de",4)+dot(33,-93,2.4)+dot(44,-97,2.4) # une plaque clouee
    o+=yeux(28,-10,20,21,6,1,7.5)+P("M-50,-12 Q-44,-34 -28,-34 Q-10,-33 -7,-14 Q-28,-22 -50,-12Z",b,4.5)+P("M7,-14 Q12,-36 30,-36 Q46,-34 51,-13 Q28,-24 7,-14Z",b,4.5)+P("M-58,-34 Q-36,-58 -8,-40 Q-30,-40 -46,-26Z","#f3efe4",4.5)+P("M58,-36 Q36,-62 8,-42 Q30,-42 46,-28Z","#f3efe4",4.5)
    o+=P("M-5,0 Q-22,22 -12,32 Q2,38 14,28 L8,0Z",b,4.5)
    barbe="M-46,44 Q-58,90 -44,128 Q-34,176 -14,196 Q-4,178 0,200 Q8,178 18,194 Q38,170 46,126 Q58,90 46,44 Q26,34 0,42 Q-26,34 -46,44Z"
    o+=ombre(barbe,"#f3efe4","#cfc8b8","M20,20 Q34,120 0,210 H70 V20Z",5)+L("M-28,84 Q-30,130 -18,164 M0,92 V176 M28,84 Q30,130 20,164",3.5,"#b0a78f")
    return o+P("M-30,48 Q0,58 30,46 Q28,76 0,78 Q-28,76 -30,48Z","#5c1a22",4.5)+P("M4,53 l1,13 h12 l1,-15Z","#fff",3)+P("M0,38 Q-26,26 -48,44 Q-58,50 -62,40 Q-44,18 0,30 Q44,18 62,40 Q58,50 48,44 Q26,26 0,38Z","#f3efe4",4.5)

# ------------------------------------------------------------------ les Lions : la criniere pousse, blanchit, puis tombe
def oreilles(x,y,r,c=LI,c2=LI2): return miroir(lambda s:E(x,y,r,r,c if s>0 else c2,5)+E(x,y+1,r*.48,r*.48,"#7a4530",0))
def face(w,h,c=LI,c2=LI2): return ombre(f"M0,{-h} Q{-w},{-h} {-w},{-h*.2} Q{-w*1.02},{h*.45} {-w*.66},{h*.8} Q{-w*.4},{h} 0,{h} Q{w*.4},{h} {w*.66},{h*.8} Q{w*1.02},{h*.45} {w},{-h*.2} Q{w},{-h} 0,{-h}Z",c,c2,f"M{w*1.3},{-h*1.1} V{h*1.1} H0 Q{w*.74},{h*.7} {w*.72},{-h*.1} Q{w*.68},{-h*.8} {w*.3},{-h}Z")
def museau(y,s=1,c="#f6e2b4",bouche="",moust=True): # le nez, les babines, et la bouche dessous
    o=bouche+P("M0,2 Q-38,-10 -52,10 Q-56,38 -24,40 Q-6,40 0,26 Q6,40 24,40 Q56,38 52,10 Q38,-10 0,2Z",c,5/s)+P("M-22,-20 Q0,-30 22,-20 Q18,2 0,6 Q-18,2 -22,-20Z","#7a3f48",5/s)+"".join(dot(x,z,2.8) for x,z in((-36,16),(-24,24),(-36,28),(36,16),(24,24),(36,28)))
    return g(0,y,o+(L("M-50,14 L-82,6 M-50,24 L-82,28 M50,14 L82,6 M50,24 L82,28",3/s) if moust else ""),s)
def gueule(dents): return P("M-26,38 Q0,30 26,38 Q24,68 0,69 Q-24,68 -26,38Z","#5c1a22",5)+F("M-14,62 Q0,48 14,61 Q0,70 -14,62Z","#d4574f")+dents
def lion1(): # aucune criniere, deux oreilles enormes
    o=g(0,60,epaules(46,LI,LI2,90,LI2))+oreilles(50,-44,25)+face(60,56)+"".join(dot(x,y,3.5,LI2) for x,y in((-14,-44),(0,-48),(14,-44),(-7,-36),(8,-36)))
    o+=yeux(24,-8,20,22,5,3,9)+L("M-42,-38 Q-26,-46 -10,-40 M10,-40 Q26,-48 42,-40",5)
    return o+museau(22,.62,bouche=gueule(P("M-7,40 v12 h14 v-12Z","#fff",4)))+P("M-30,72 Q0,92 30,72 L26,62 Q0,74 -26,62Z","#4c8a3f",4.5)
def lion2(): # une houppe, et une moustache dessinee au charbon
    o=g(0,80,epaules(58,LI,LI2,104,LI2))+oreilles(54,-52,22)
    m="M-12,-66 Q-20,-98 -2,-104 M2,-68 Q4,-104 22,-104 M14,-64 Q30,-88 42,-84"; o+=L(m,15)+L(m,6.5,"#9a5a24")+face(66,68)
    o+=yeux(26,-14,20,22,7,1,8.5)+L("M-46,-46 Q-28,-54 -10,-46 M10,-48 Q28,-58 46,-48",5.5)
    o+=museau(26,.74,bouche=gueule(P("M-16,38 L-10,52 L-3,38Z M6,38 L12,50 L18,38Z","#fff",3.5)),moust=False)
    return o+L("M-10,30 Q-32,20 -48,32 Q-58,38 -60,24 M10,30 Q32,20 48,32 Q58,38 60,24",7)+g(0,90,collerette(-2,54,14,16))
def lion3(): # la criniere pousse enfin, par touffes et pas partout
    o=g(0,96,epaules(68,LI,LI2,110,LI2))
    for a,l in((-118,26),(-92,40),(-70,22),(-34,44),(-16,30),(8,48),(30,28),(62,40),(88,24),(112,42),(128,22)):
        o+=f'<g transform="rotate({a}) scale(1,1.08)">'+P(f"M-13,-60 Q-16,{-76-l*.5:.0f} 4,{-76-l} Q14,{-74-l*.4:.0f} 13,-60Z","#9a5a24",4.5)+'</g>'
    o+=oreilles(56,-60,19)+face(68,80)+"".join(dot(x,y,4,"#c8602f") for x,y in((-50,8),(-42,20),(52,4),(46,18),(-10,-62)))
    o+=yeux(28,-20,21,23,8,2,8.5)+P("M-51,-26 Q-44,-48 -28,-46 Q-12,-45 -7,-28 Q-30,-34 -51,-26Z",LI,4.5)+P("M7,-30 Q12,-50 30,-50 Q46,-48 52,-30 Q30,-38 7,-30Z",LI,4.5)+L("M-54,-54 Q-32,-66 -10,-54 M10,-58 Q34,-72 54,-56",7)
    return o+museau(30,.82,bouche=gueule(P("M-22,36 Q0,32 22,36 L20,48 Q0,43 -20,48Z","#fff",3.5)+L("M-18,42 H18",3.5,"#8795a6")))+noeud(0,112,"#4c8a3f",1.5)
def lion4(): # la criniere d'un pere, et toute sa portee dedans
    o=g(0,104,epaules(84,LI,LI2,110,LI2))
    b=[(0,-142),(-40,-146),(-80,-126),(-108,-92),(-122,-50),(-124,-6),(-118,38),(-98,78),(-64,106),(-28,116)]
    o+=ombre(feston(b+[(0,112)]+[(-x,y) for x,y in reversed(b[1:])],.3),"#9a5a24","#6e3c17","M40,-190 Q110,-20 40,130 H160 V-190Z",6)
    o+=L("M-92,-60 Q-104,-20 -94,20 M-70,-100 Q-88,-84 -94,-72 M92,-60 Q104,-20 94,20 M-78,64 Q-62,86 -44,92 M78,64 Q62,86 44,92",4,"#6e3c17")
    petit=oreilles(28,-26,14)+face(34,32)+oeil(-12,-4,11,12,-9,-2,5)+oeil(13,-5,11,12,16,-3,5)+museau(13,.36,moust=False,bouche=gueule(""))
    o+=g(-84,-98,petit,.86,-20)+g(90,-84,petit,.8,18)+g(4,-136,petit,.84,4)
    o+=oreilles(60,-66,19)+face(72,84)+yeux(28,-16,21,22,5,1,8.5)+L("M-54,-46 Q-32,-60 -10,-48",8)+L("M10,-52 Q34,-68 56,-50",8)
    return o+museau(34,.92,bouche=gueule(P("M-24,36 Q0,30 24,36 L21,48 Q0,42 -21,48Z","#fff",3.5)))
def lion5(): # la grand-mere : le museau gris, un bonnet de dentelle, des besicles
    c,c2="#d3ab6b","#a5803f"
    o=g(0,100,epaules(76,"#4c6a3f","#34502b",110,"#a5803f")+P("M-56,22 Q0,60 56,22 L46,8 H-46Z",LIN,5))
    o+="".join(C(86*math.cos(a),-20+80*math.sin(a),17,LIN if math.cos(a)<.3 else LIN2,4.5) for a in[math.pi*(.94+1.12*i/9) for i in range(10)])+oreilles(66,-50,17,c,c2)+face(70,80,c,c2)+P("M-72,-34 Q-66,-90 0,-92 Q66,-90 72,-34 Q40,-62 0,-62 Q-40,-62 -72,-34Z",LIN,5)+noeud(0,-82,"#4c8a3f",1.3)
    for s in(-1,1): o+=f'<circle cx="{s*29}" cy="-10" r="25" fill="#fff" stroke="{INK}" stroke-width="12"/><circle cx="{s*29}" cy="-10" r="25" fill="none" stroke="#e6a92f" stroke-width="5"/>'+dot(s*29+6,-7,9)+dot(s*29+9,-10,3,"#fff")
    o+=L("M-54,-44 Q-34,-54 -12,-44 M12,-46 Q34,-58 54,-46",5.5,"#f2ead8")+L("M-58,20 q8,2 8,10 M58,20 q-8,2 -8,10",3.5,c2)
    return o+museau(34,.84,c="#f2ead8",bouche=gueule(P("M-16,37 l2,12 h9 l1,-13Z M8,36 l1,12 h9 l1,-11Z","#fff",3.5)))
def lion6(): # l'ancetre : chauve, sous une perruque qui glisse
    c,c2="#c9a877","#977848"
    o=g(0,104,epaules(80,c,c2,110,c2))
    b=[(0,-136),(-36,-144),(-74,-130),(-102,-98),(-114,-58),(-120,-14),(-122,32),(-112,76),(-84,104),(-54,96)]
    o+=g(8,-6,ombre(feston(b+[(0,90)]+[(-x,y) for x,y in reversed(b[1:])],.3),POUDRE,POUDRE2,"M40,-190 Q100,-20 40,130 H160 V-190Z",6)+"".join(f'<path transform="translate({s*x},{y}) scale({s},1)" d="M-16,8 Q-22,-14 -2,-16 Q16,-14 12,2 Q6,12 -4,4" fill="none" stroke="#8f7ba6" stroke-width="4.5" stroke-linecap="round"/>' for s in(1,-1) for x,y in((-60,-104),(-86,-62),(-94,-16),(-92,30),(-82,74))),1,9)
    o+=oreilles(66,-44,18,c,c2)+face(72,84,c,c2)+L("M-14,-78 q-4,-14 4,-20 M0,-80 q2,-14 10,-16",3.5)+L("M-20,-62 H18 M-14,-54 H14",3.5,c2)
    o+=yeux(28,-14,20,21,7,2,8)+P("M-50,-14 Q-44,-38 -28,-37 Q-10,-36 -7,-16 Q-28,-24 -50,-14Z",c,4.5)+P("M7,-18 Q12,-40 30,-40 Q46,-38 51,-17 Q28,-28 7,-18Z",c,4.5)+L("M-56,-40 Q-34,-58 -8,-44 M8,-48 Q34,-64 56,-44",10)+L("M-56,-40 Q-34,-58 -8,-44 M8,-48 Q34,-64 56,-44",5,"#fff6e0")
    o+=L("M-46,10 q12,7 24,2 M24,12 q12,5 24,-2",3.5,c2)+museau(36,.94,c="#f2ead8",bouche=gueule(P("M4,37 l1,13 h11 l1,-14Z","#fff",3.5)))
    return o+P("M-10,98 Q0,104 10,98 Q12,122 0,136 Q-12,122 -10,98Z","#fff6e0",4.5)
PANTINS=(pantin1,pantin2,pantin3,pantin4,pantin5,pantin6); LIONS=(lion1,lion2,lion3,lion4,lion5,lion6)
ECHELLE=(.74,.86,.95,.94,.97,1); HAUT=(284,262,240,246,244,232) # les petits sont petits
def pyramide(f,fond,rayon):
    o=f'<rect width="1800" height="400" fill="{fond}"/>'+f'<g transform="translate(900,420) scale(2.2) translate(-900,-420)">{rayons(900,420,24,rayon,.13)}</g>'
    for i,d in enumerate(f): o+=f'<svg x="{i*300}" width="300" height="400"><g filter="url(#main)">{g(150,HAUT[i],d(),ECHELLE[i])}</g></svg>'
    return o

# les memes, dans le cadre des cartes : des esquisses, le decor de chaque gag viendra ensuite
RIDEAU="".join(f'<g transform="{t}">'+P("M-10,80 H38 Q36,240 6,360 H-10Z","#8f2f3c",5)+L("M10,84 Q10,220 -4,330",4,"#5d1f2a")+'</g>' for t in("","translate(300,0) scale(-1,1)"))
POSES={"pantin":((1.14,236),(1.06,238),(1,262),(.8,292),(.98,264),(.95,270)),"lion":((1.18,226),(1.06,236),(1,250),(.88,262),(1,242),(.94,256))}
TITRES={"pantin":("LA POUSSE","LES NŒUDS","LES CISEAUX","LES FICELLES","LA COMMODE","LES TERMITES"),"lion":("LE CRI","LA MOUSTACHE","LA CRINIÈRE","LA PORTÉE","LE PREMIER RANG","LA PERRUQUE")}
SYM["lion"]=lambda h:'<path d="'+" ".join(f"M0,0 L{26*math.cos(a-.22):.1f},{26*math.sin(a-.22):.1f} L{26*math.cos(a+.22):.1f},{26*math.sin(a+.22):.1f}Z" for a in[2*math.pi*i/12 for i in range(12)])+f'" fill="#fff"/><circle r="17" fill="{h}"/><circle r="13.5" fill="#fff"/><circle cx="-5" cy="-3" r="2.6" fill="{h}"/><circle cx="5" cy="-3" r="2.6" fill="{h}"/><path d="M-4,3 H4 L0,8Z" fill="{h}"/>'
COULEUR["lion"]="#4c8a3f"
def esquisse(f,age):
    k,y=POSES[f][age-1]
    def dessin(): return (ciel("#54475f","#d9b8f0",150,250)+nimbe(150,240,108) if f=="pantin" else ciel("#6b3348","#ffb0a0",150,250,.16)+nimbe(150,240,112)+RIDEAU)+g(150,y,(PANTINS if f=="pantin" else LIONS)[age-1](),k)
    return proposition(f,age,dessin,TITRES[f][age-1],0)
