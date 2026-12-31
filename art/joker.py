# Le Joker, marionnettiste de la cour, en trois humeurs. Meme origine que le Valet et la Dame : le milieu du visage.
# Il tient le villageois au bout de ses ficelles. Il n'est pas encore dans le jeu : ses calques attendent que
# exporter.sh les exporte, comme ceux de la Dame. Apercu : docs/joker.webp, fait par identite.sh.
from pathlib import Path
from dessin import *
ROUGE,ROUGE2="#c8402f","#8f2620"; VIO,VIO2="#6a58b8","#463a86"; HABIT,HABIT2="#5b4aa6","#3c3078"; TON="#5a49a4"
OR1,OR2="#e6a92f","#b97d1c"; LIN,LIN2="#fbf6ec","#d9cdb8"; GANT="#f6eedb"; POUDRE,POUDRE2="#f8ecdc","#dcc3ab"; BOIS,BOIS2="#a9683f","#8a5434"
VILLAGEOIS=Path(__file__).resolve().parent.parent/"shared/composeResources/files/journey/face.webp" # celui de la carte
def losange(x,y,k,c): return F(f"M{x},{y-22*k} L{x+13*k},{y} L{x},{y+22*k} L{x-13*k},{y}Z",c)
def grelot(x,y,r=14,w=6): return C(x,y,r,OR1,w)+L(f"M{x-r*.5},{y+3} H{x+r*.5}",w*.6)+L(f"M{x},{y+3} V{y+r*.7}",w*.6)

# --- le bonnet : deux cornes qui tombent de chaque cote du visage, une pointe derriere
CORNE="M-10,-66 L2,-132 C-30,-176 -98,-172 -126,-126 C-146,-92 -150,-48 -140,-10 C-130,-46 -116,-62 -84,-56Z"
POINTE="M-50,-110 C-58,-190 -20,-238 32,-236 C70,-234 92,-212 92,-182 C74,-200 54,-194 52,-170 C50,-150 54,-130 56,-110Z"
def pointe(motif=True): # les losanges sont ton sur ton : l'or reste au bandeau, et a la couronne sur l'icone
    lo="".join(losange(x,y,1.05,TON) for x,y in((-20,-190),(22,-206),(12,-158))) if motif else ""
    return F("M-40,-150 H40 V-70 H-40Z",VIO2)+P(POINTE,VIO2,6)+clip(POINTE,lo)+P(POINTE,"none",6)+grelot(94,-170)
def corne(c,c2): return ombre(CORNE,c,c2,"M-160,-60 Q-120,-110 -70,-40 V0 H-160Z",6)+grelot(-140,2)
def bandeau(): return P("M-82,-86 Q0,-112 82,-86 L80,-54 Q62,-46 54,-60 Q40,-48 27,-64 Q13,-52 0,-66 Q-13,-52 -27,-64 Q-40,-48 -54,-60 Q-62,-46 -80,-54Z",OR1,6)

# --- le costume
def habit():
    g="M8,104 L-64,122 Q-172,152 -186,312 H8Z"; d="M8,104 L80,122 Q188,152 202,312 H8Z"
    o=F(g,HABIT)+clip(g,F("M-200,250 Q-120,250 -70,320 H-200Z",HABIT2)+"".join(losange(x,y,1.15,OR1) for x,y in((-52,254),(-104,214),(-112,290))))+P(g,"none",6)
    o+=shaded(d,ROUGE,ROUGE2,"M110,120 Q176,200 164,320 H230 V120Z",6)+L("M8,190 V312",5)+"".join(C(8,y,8,OR1,4.5) for y in(246,284))
    pelerine="M-72,116 L-90,166 L-62,158 L-42,194 L-18,166 L8,206 L34,166 L58,194 L78,158 L106,166 L88,116Z"
    return o+shaded(pelerine,OR1,OR2,"M58,100 L50,220 H130 V100Z",5.5)+"".join(grelot(x,y+4,9,4.5) for x,y in((-90,168),(-42,196),(8,208),(58,196),(106,168)))
def fraise(cy=110,rx=86,ry=28,n=20): # la collerette plissee
    a=[2*math.pi*i/n for i in range(n)]; pts=[(8+rx*math.cos(t),cy+ry*math.sin(t)) for t in a]
    d=f"M{pts[0][0]:.0f},{pts[0][1]:.0f} "+"".join(f"Q{8+rx*1.2*math.cos(t+math.pi/n):.0f},{cy+ry*1.34*math.sin(t+math.pi/n):.0f} {x:.0f},{y:.0f} " for t,(x,y) in zip(a,pts[1:]+pts[:1]))+"Z"
    return P(d,LIN,5.5)+clip(d,F("M34,40 H208 V170 H-2 Q68,124 34,40Z",LIN2))+"".join(L(f"M{8+(x-8)*.55:.0f},{cy+(y-cy)*.5:.0f} L{8+(x-8)*.94:.0f},{cy+(y-cy)*.94:.0f}",3) for x,y in pts)+P(d,"none",5.5)
def manche(): # le bras plie, le coude dehors, et la manchette a pointes
    o=ombre("M162,202 L206,158 Q246,202 236,312 H184 Q190,232 156,196Z",HABIT,HABIT2,"M212,160 Q232,230 210,320 H260 V160Z",6)
    return o+f'<g transform="translate(177,174) rotate(-46)">{P("M-34,18 L-34,-12 L-17,2 L0,-14 L17,2 L34,-12 L34,18Z",OR1,5)}</g>'
def main(): # un poing gante, qui tient la croix par le bout
    return f'<g transform="translate(150,151) rotate(24)">'+P("M34,-20 Q42,10 26,20 L-10,22 Q-24,20 -18,10 Q-28,2 -18,-4 Q-26,-14 -14,-18 Q-18,-28 -4,-28 L18,-30 Q30,-28 34,-20Z",GANT,5.5)+L("M-18,-4 L2,-4 M-18,10 L2,9 M-14,-18 L4,-17",3.5)+'</g>'
# le pantin se dessine autour du milieu de la croix, qui est au bout de la main
def croix(): return P("M-64,-8 H60 V8 H-64Z",BOIS,5.5)+P("M-10,-38 H6 V38 H-10Z",BOIS2,5.5)
FILS={"malin":"M-58,6 L-28,82 M54,6 L24,82 M-2,0 V62","furieux":"M-58,6 Q14,60 -18,82 M54,6 Q-26,50 14,78 M-2,-6 Q24,60 -4,88","hilare":"M-58,6 L6,106 M54,6 L56,76 M-2,0 L28,70"}
def villageois(): return f'<image href="file://{VILLAGEOIS}" x="-52" y="0" width="104" height="118"/>' # le haut du chapeau en (0,10)

# L'humeur en mouvement : de combien les cornes se dressent, la croix penche, et la place du villageois (x, y, angle).
POSE={"malin":(0,0,(-2,52,0)),"furieux":(26,-9,(-4,166,172)),"hilare":(-7,7,(10,58,-20))}

# Les calques de la marionnette, du fond vers le devant, comme pour le Valet. Le visage est un peu agrandi.
def calques(humeur):
    t=lambda o:f'<g transform="translate(8,60) scale(1.08) translate(-8,-60)">{o}</g>'
    boude=humeur=="furieux"; c={}
    # furieux, il gonfle les joues
    f="M-64,-104 Q-72,0 -58,34 Q-50,66 -26,78 Q-8,92 8,92 Q24,92 42,78 Q66,66 74,34 Q88,0 80,-104Z" if boude else "M-64,-104 Q-70,8 -42,54 Q-20,90 8,92 Q36,90 58,54 Q86,8 80,-104Z"
    joue,vif=("#e2705f",.8) if boude else ("#e88f78",.5); y=24 if boude else 22
    c["visage"]=ombre(f,POUDRE,POUDRE2,"M44,-110 Q60,30 6,96 H110 V-110Z",6)+E(-32,y,16,10,joue,0).replace("<ellipse",f'<ellipse opacity="{vif}"')+E(52,y-2,16,10,joue,0).replace("<ellipse",f'<ellipse opacity="{vif}"')+P("M-22,2 L-13,20 L-22,40 L-31,20Z",ROUGE,4)
    c["nez"]=L("M12,-12 Q-2,14 8,20 Q16,24 26,16",5.5)
    if humeur=="malin":
        # il a tout son temps : les paupieres lourdes, le regard en coin, un sourire ferme
        c["yeux"]=E(-22,-18,19,17,"#fff",5.5)+E(40,-22,21,22,"#fff",5.5)
        c["pupilles"]=dot(-12,-15,7)+dot(51,-20,7.5)
        c["paupieres"]=P("M-45,-18 Q-38,-42 -20,-40 Q-4,-40 1,-20 Q-22,-26 -45,-18Z",POUDRE,5)+P("M17,-28 Q24,-50 42,-50 Q60,-48 64,-26 Q40,-36 17,-28Z",POUDRE,5)+L("M-46,-48 Q-24,-60 -2,-50",6)+L("M16,-62 Q42,-78 66,-56",6)
        c["bouche"]=L("M-22,48 Q14,70 52,38",6.5)+L("M46,30 Q56,34 57,44",5.5)+L("M4,72 Q14,76 24,70",4.5)
        c["parle"]=P("M-20,46 Q14,58 50,36 Q48,70 16,72 Q-12,70 -20,46Z","#5c1a22",5.5)+P("M-17,48 Q14,58 48,39 L45,49 Q14,64 -13,57Z","#fff",3.5)
    elif boude:
        # vexe : il ne crie pas, il boude, et sa poudre s'envole
        c["yeux"]=E(-22,-20,19,17,"#fff",5.5)+E(40,-22,20,18,"#fff",5.5)
        c["pupilles"]=dot(-29,-17,6.5)+dot(32,-19,6.5)
        c["paupieres"]=P("M-46,-22 Q-40,-44 -22,-42 Q-4,-40 1,-14 Q-20,-26 -46,-22Z",POUDRE,5)+P("M17,-16 Q22,-44 42,-44 Q62,-44 64,-24 Q42,-28 17,-16Z",POUDRE,5)+L("M-50,-62 Q-26,-60 -4,-44",7.5)+L("M68,-64 Q44,-62 22,-46",7.5)
        c["bouche"]=L("M-8,56 Q6,44 22,54",6.5)+L("M-12,62 Q-14,54 -8,50 M26,60 Q28,52 22,48",4.5)
        c["parle"]=P("M-12,60 Q6,38 26,58 Q24,72 7,72 Q-10,72 -12,60Z","#5c1a22",5.5)
    else:
        # il rit aux larmes
        c["yeux"]=L("M-44,-16 Q-24,-42 -4,-18",7)+L("M18,-20 Q40,-48 64,-22",7)
        c["paupieres"]=L("M-46,-54 Q-24,-70 -2,-58",6)+L("M16,-66 Q42,-82 66,-62",6)
        dents=P("M-21,44 Q14,57 50,37 L47,49 Q14,66 -17,55Z","#fff",3.5)
        c["bouche"]=P("M-24,42 Q14,56 52,34 Q52,76 16,78 Q-18,76 -24,42Z","#5c1a22",5.5)+dents+F("M-4,72 Q14,58 36,68 Q16,80 -4,72Z","#d4574f")
        c["parle"]=P("M-24,42 Q14,56 52,34 Q54,84 16,86 Q-20,84 -24,42Z","#5c1a22",5.5)+dents+F("M-4,79 Q14,63 36,75 Q16,88 -4,79Z","#d4574f")
        c["extras"]=P("M72,-18 q14,14 8,26 q-14,2 -8,-26Z","#8fd0ea",4)
    if humeur!="hilare": c["fermes"]=L("M-43,-16 Q-22,-6 -1,-16",7)+L("M17,-20 Q40,-8 63,-20",7)
    c={n:t(o) for n,o in c.items()}
    if boude: c["extras"]="".join(C(x,y,r,LIN,4.5) for x,y,r in((-112,12,15),(-134,-4,11),(-128,24,10),(128,12,15),(150,-4,11),(146,24,10)))
    c["fils"]=L(FILS[humeur],2.8,GANT)
    return c

# Communs aux trois humeurs. Les cornes, la croix et le villageois bougent d'un bloc : voir POSE.
COMMUNS=("habit","fraise","pointe","corne-g","corne-d","bandeau","manche","villageois","croix","main")
def commun(nom):
    if nom=="corne-g": return corne(ROUGE,ROUGE2)
    if nom=="corne-d": return f'<g transform="scale(-1,1)">{corne(VIO,VIO2)}</g>'
    return {"habit":habit,"fraise":fraise,"pointe":pointe,"bandeau":bandeau,"manche":manche,"villageois":villageois,"croix":croix,"main":main}[nom]()
ORDRE=("habit","fraise","visage","yeux","pupilles","fermes","paupieres","nez","bouche","parle","extras","pointe","corne-d","corne-g","bandeau","manche","fils","villageois","croix","main")
BONNET=(8,-31); PANTIN=(106,150)
def place(nom,humeur): # ou chaque calque commun se pose, au repos
    dresse,penche,(x,y,r)=POSE[humeur]; b=f"translate({BONNET[0]},{BONNET[1]})"; p=f"translate({PANTIN[0]},{PANTIN[1]}) scale(.88)"
    return {"pointe":b,"bandeau":f"{b} translate(0,6)","corne-g":f"{b} rotate({dresse} -40 -80)","corne-d":f"{b} rotate({-dresse} 40 -80)",
            "fils":p+f" rotate({penche})","croix":p+f" rotate({penche})","villageois":p+f" translate({x},{y}) rotate({r})"}.get(nom,"")
def joker(humeur,sauf=()): # l'image entiere, au repos
    c=calques(humeur)
    return "".join(f'<g transform="{place(n,humeur)}">{commun(n) if n in COMMUNS else c[n]}</g>' for n in ORDRE if n not in ("fermes","parle",*sauf) and (n in COMMUNS or n in c))
