# La Dame, joueuse de salon, en trois humeurs. Meme origine que le Valet : le milieu du visage.
# Une coiffure a la Fontange (la dentelle dressee sur la tete), cinq cartes serrees contre elle, l'eventail ferme.
from dessin import *
ROBE,ROBE2="#7a3a6e","#5a2852"; ROSE,ROSE2="#e889a8","#c4637f"; OR1,OR2="#e6a92f","#b97d1c"
DENTELLE,DENTELLE2="#fbf6ec","#d9cdb8"; CRIN,CRIN2="#a8492b","#7c321d"; LEVRES="#c8384a"
def peau(humeur): return ("#f9d2c4","#e5ab98") if humeur=="furieux" else ("#f8dccb","#e2b49d")

def dos_carte(): # le dos d'une carte du jeu, le bas au point d'origine
    return P("M-20,-80 h40 v80 h-40Z","#8f2f3c",5)+"".join(f'<path transform="translate(0,-40) rotate({a})" d="M-4,-8 L0,-17 L4,-8Z" fill="{OR1}"/>' for a in range(0,360,45))+C(0,-40,9,OR1,3)
PEAU="#f8dccb"
def engageantes(x,y): # les volants de dentelle au bout de la manche
    return P(f"M{x-36},{y+10} Q{x-50},{y-6} {x-32},{y-12} Q{x-38},{y-28} {x-18},{y-26} Q{x-12},{y-40} {x+4},{y-30} Q{x+18},{y-40} {x+26},{y-24} Q{x+44},{y-24} {x+36},{y-8} Q{x+50},{y+2} {x+36},{y+10}Z",DENTELLE,5)+L(f"M{x-26},{y-8} Q{x},{y-2} {x+26},{y-8}",3,DENTELLE2)
def main_gauche(): # une main de dessin : le dos de la main, le bout des doigts en festons sur les cartes
    o=P("M-206,320 Q-204,290 -186,276 L-130,276 Q-118,298 -124,320Z",ROBE,6)
    o+=P("M-172,264 Q-170,242 -166,226 L-146,226 Q-146,246 -142,264Z",PEAU,5)+engageantes(-158,268)
    o+=P("M-172,236 Q-182,204 -162,192 L-114,190 Q-98,194 -106,204 Q-96,212 -106,218 Q-98,228 -110,232 Q-108,242 -122,240 L-144,242 Q-160,244 -172,236Z",PEAU,5.5)
    return o+L("M-106,204 L-128,206 M-106,218 L-128,219 M-110,232 L-130,231",3.5)
def eventail(): # ferme, tenu dans la main ; le gland rose qui pend
    o=P("M204,320 Q202,292 186,280 L136,280 Q126,300 130,320Z",ROBE,6)
    o+=P("M160,270 Q162,250 160,240 L182,236 Q184,254 190,270Z",PEAU,5)+engageantes(172,276)
    o+=P("M148,266 L90,122 Q104,106 124,116 L168,258Z",DENTELLE,5.5)+P("M90,122 Q104,106 124,116 L114,142 Q104,136 98,142Z",ROSE,4.5)
    o+=L("M152,258 L100,134 M160,256 L112,130",3,DENTELLE2)+L("M148,266 L92,124",5)
    o+=P("M194,212 Q202,240 186,250 L150,252 Q136,250 142,240 Q132,232 142,226 Q134,216 146,212 Q142,202 156,202 L178,200 Q190,202 194,212Z",PEAU,5.5)
    return o+L("M142,226 L162,226 M142,240 L162,239 M146,212 L164,213",3.5)+L("M164,268 Q176,288 170,302",3.5)+P("M164,298 Q170,292 176,298 L180,320 H160Z",ROSE,4)

# Les calques de la marionnette, du fond vers le devant, comme pour le Valet.
def calques(humeur):
    pe,om=peau(humeur)
    c={}
    # la robe a epaules basses, le corsage pique d'une echelle de rubans, le collier de perles
    corps=P("M-28,56 Q-30,108 -78,128 Q-126,140 -136,164 H152 Q142,140 94,128 Q46,108 44,56Z",pe,5.5)
    corps+=shaded("M-198,320 Q-206,196 -146,160 Q8,190 162,160 Q222,196 214,320Z",ROBE,ROBE2,"M110,150 Q170,220 150,330 H230 V150Z",6)
    corps+=P("M-150,162 Q-140,176 -128,166 Q-118,182 -104,170 Q-92,186 -78,174 Q-64,188 -50,177 Q-36,190 -22,180 Q-8,192 8,182 Q24,192 38,180 Q52,190 66,177 Q80,188 94,174 Q108,186 120,170 Q134,182 144,166 Q156,176 166,162",DENTELLE,4.5)
    corps+=P("M-40,186 Q8,196 56,186 L22,322 H-6Z",ROSE,5.5)+F("M30,190 L56,186 L22,322 H12Z",ROSE2)
    for y,w in ((210,26),(250,21),(288,16)):
        corps+=P(f"M8,{y} L{8-w},{y-11} V{y+11}Z",ROSE2,4)+P(f"M8,{y} L{8+w},{y-11} V{y+11}Z",ROSE2,4)+C(8,y,5,ROSE,3.5)
    corps+="".join(C(x,y,4.6,"#fff",2.5) for x,y in ((-38,112),(-28,121),(-17,128),(-5,133),(8,135),(21,133),(33,128),(44,121),(54,112)))
    corps+=C(8,148,6.5,"#fff",3)
    c["corps"]=corps
    # les boucles qui tombent sur les epaules, derriere la tete
    boucles="".join(C(x,y,r,CRIN,5) for x,y,r in ((-80,20,20),(-88,52,19),(-82,84,17),(96,20,20),(104,52,19),(98,84,17)))
    c["cheveux"]=shaded("M8,-150 Q-72,-152 -84,-94 Q-94,-46 -78,0 L94,0 Q110,-46 100,-94 Q88,-152 8,-150Z",CRIN,CRIN2,"M60,-160 V10 H130 V-160Z",6)+boucles+L("M-80,34 Q-70,22 -86,12 M-88,66 Q-76,54 -92,44 M96,34 Q86,22 102,12 M104,66 Q92,54 108,44",3.5)
    # la Fontange : des etages de dentelle dresses sur la tete, un noeud rose a la base
    feston=lambda x0,x1,y,h,n: "".join(f" Q{x0+(x1-x0)*(i+.5)/n:.0f},{y-h-abs(i+.5-n/2)*-1.2:.0f} {x0+(x1-x0)*(i+1)/n:.0f},{y+abs(i+1-n/2)*2.2:.0f}" for i in range(n))
    haut="M-92,-222"+feston(-92,108,-222,18,9)+" L60,-130 H-44Z"
    fontange=shaded(haut,DENTELLE,DENTELLE2,"M50,-250 L120,-220 L60,-120 H30Z",5.5)
    fontange+=L("M-36,-136 L-78,-214 M-16,-134 L-40,-226 M8,-134 V-232 M32,-134 L56,-226 M52,-136 L94,-214",3,DENTELLE2)
    fontange+=P("M-62,-178"+feston(-62,78,-178,14,7)+" L58,-150 Q8,-162 -42,-150Z",DENTELLE,4.5)
    fontange+=L("M-44,-150 Q8,-164 60,-150",4)
    fontange+=P("M8,-140 L-30,-156 Q-36,-140 -30,-124Z",ROSE,4.5)+P("M8,-140 L46,-156 Q52,-140 46,-124Z",ROSE,4.5)+C(8,-140,8,ROSE2,4)
    c["coiffe"]=fontange
    # le visage, un ovale plus fin que celui du Valet, les joues roses, et les frisettes du front
    c["visage"]=shaded("M-58,-62 Q-62,-120 8,-122 Q76,-120 72,-60 Q74,8 44,58 Q26,86 8,88 Q-10,86 -28,58 Q-60,8 -58,-62Z",pe,om,"M90,-130 V100 H0 Q40,70 46,-10 Q48,-80 20,-130Z",6)
    c["visage"]+=E(-30,10,15,9,"#f08a96",0)+E(50,8,14,9,"#f08a96",0) if humeur!="furieux" else E(-30,10,18,11,"#ee6f80",0)+E(50,8,17,11,"#ee6f80",0)
    c["visage"]+=P("M8,-142 Q-62,-142 -70,-84 Q-74,-60 -62,-44 Q-58,-92 -22,-102 Q-4,-96 8,-110 Q20,-96 38,-102 Q72,-92 78,-44 Q90,-60 86,-84 Q78,-142 8,-142Z",CRIN,6)
    c["visage"]+=L("M-30,-104 q-6,10 4,14 q10,-2 4,-12 M46,-104 q6,10 -4,14 q-10,-2 -4,-12",3.5)+L("M-6,-130 Q-40,-128 -56,-90 M22,-130 Q56,-128 70,-90",3.5)
    c["nez"]=L("M12,-24 Q2,0 6,8 Q12,14 22,8",5)+dot(42,34,3.6)  # et la mouche, au coin de la bouche
    if humeur=="malin":
        # elle sait : un oeil plisse, l'autre sourcil tres haut, le regard en coin
        c["yeux"]=E(-22,-30,17,15,"#fff",5)+E(38,-32,19,20,"#fff",5)
        c["pupilles"]=dot(-12,-28,6.5)+dot(49,-31,7)
        c["fermes"]=L("M-40,-28 Q-22,-20 -4,-28",6)+L("M18,-30 Q38,-20 58,-30",6)
        c["paupieres"]=P("M-42,-30 Q-30,-50 -2,-42 L-3,-32 Q-24,-36 -40,-24Z",pe,4.5)+L("M-42,-31 Q-24,-40 -2,-34",5.5)+L("M-44,-50 Q-24,-56 -2,-48",5.5)+L("M18,-72 Q40,-90 64,-66",5.5)
        c["cils"]=L("M-41,-30 L-52,-38",5)+L("M18,-40 Q38,-58 60,-40 L70,-48",6.5)+L("M24,-48 l-4,-8 M36,-52 l0,-9 M48,-50 l4,-8",3.5)
        c["bouche"]=P("M-16,48 Q-6,38 6,44 Q14,38 32,42 Q28,60 8,62 Q-8,62 -16,48Z",LEVRES,4.5)+L("M-14,48 Q8,52 30,43",3.5)+L("M32,42 Q38,38 40,32",3.5)+F("M2,54 Q10,52 16,55",  "#e86a78")
        c["parle"]=P("M-16,46 Q8,38 32,44 Q28,72 8,72 Q-10,72 -16,46Z","#5c1a22",4.5)+P("M-14,46 Q8,40 30,45 L28,52 Q8,48 -12,53Z","#fff",3)+L("M-16,46 Q8,38 32,44",4.5,LEVRES)
    elif humeur=="furieux":
        # outree : elle nous fusille du regard, les sourcils fins plonges, les dents serrees entre ses levres rouges
        c["yeux"]=E(-22,-30,18,18,"#fff",5)+E(38,-30,19,19,"#fff",5)
        c["pupilles"]=dot(-16,-27,5.5)+dot(32,-27,5.5)
        c["fermes"]=L("M-40,-28 Q-22,-22 -4,-28",6)+L("M18,-28 Q38,-22 58,-28",6)
        c["paupieres"]=P("M-42,-34 Q-30,-50 -2,-38 L-2,-32 Q-24,-40 -42,-29Z",pe,4.5)+P("M18,-38 Q46,-50 58,-34 L58,-29 Q40,-40 18,-32Z",pe,4.5)+L("M-50,-62 Q-28,-60 -4,-44",6.5)+L("M66,-64 Q44,-62 20,-44",6.5)
        c["cils"]=L("M-42,-32 Q-22,-42 -2,-36 M18,-36 Q38,-42 58,-32",5.5)+L("M-42,-32 L-54,-40 M58,-32 L70,-40",5)+L("M-30,-40 l-3,-7 M44,-40 l3,-7",3)
        c["bouche"]=P("M-14,50 Q8,40 30,50 Q8,62 -14,50Z","#fff",4.5)+L("M-6,46 V56 M4,44 V58 M14,44 V58 M23,46 V56",3)+L("M-16,49 Q-4,38 8,42 Q20,38 32,49",5.5,LEVRES)+L("M-14,53 Q8,66 30,53",5.5,LEVRES)
        c["parle"]=P("M-14,46 Q8,36 30,46 Q30,74 8,76 Q-14,74 -14,46Z","#5c1a22",4.5)+P("M-10,47 Q8,40 26,47 L24,54 Q8,50 -8,54Z","#fff",3)+L("M-14,46 Q-2,36 8,40 Q18,36 30,46",5.5,LEVRES)
        c["extras"]=L("M62,-104 q6,6 0,12 M70,-110 q6,6 12,0 M70,-90 q6,-6 12,0 M88,-104 q-6,6 0,12",4.5,"#d0303c")+"".join(C(x,y,r,"#d8d0dc",4.5) for x,y,r in ((-118,-30,10),(-136,-46,14),(134,-30,10),(152,-46,14)))
    else:
        # elle rit aux eclats, les yeux fermes en croissants
        c["yeux"]=L("M-42,-26 Q-22,-50 -2,-28",7)+L("M18,-28 Q38,-54 60,-30",7)
        c["paupieres"]=L("M-44,-56 Q-24,-70 -2,-60",5.5)+L("M18,-64 Q40,-80 62,-62",5.5)
        c["cils"]=L("M-42,-26 L-52,-30 M60,-30 L70,-34",5)+L("M-34,-38 l-5,-6 M-22,-42 l0,-8 M-10,-38 l4,-6 M26,-42 l-4,-7 M38,-46 l0,-8 M50,-42 l4,-7",3)
        c["bouche"]=P("M-24,40 Q8,50 40,38 Q38,80 8,82 Q-22,80 -24,40Z","#5c1a22",4.5)+P("M-21,41 Q8,51 37,39 L35,50 Q8,58 -19,51Z","#fff",3)+F("M-10,74 Q8,60 26,72 Q8,84 -10,74Z","#d4574f")+L("M-24,40 Q8,50 40,38",5,LEVRES)
        c["parle"]=P("M-24,40 Q8,50 40,38 Q40,92 8,94 Q-24,92 -24,40Z","#5c1a22",4.5)+P("M-21,41 Q8,51 37,39 L35,50 Q8,58 -19,51Z","#fff",3)+F("M-10,84 Q8,68 26,82 Q8,96 -10,84Z","#d4574f")+L("M-24,40 Q8,50 40,38",5,LEVRES)
        c["extras"]=P("M-54,-18 q-14,12 -8,24 q14,2 8,-24Z","#8fd0ea",4)+P("M70,-20 q14,12 8,24 q-14,2 -8,-24Z","#8fd0ea",4)
    return c

# Communs aux trois humeurs.
COMMUNS=("corps","cheveux","coiffe","carte-0","carte-1","carte-2","carte-3","carte-4","main","eventail")
EVENTAIL_CARTES=(-36,-18,0,18,36)
def commun(nom):
    if nom.startswith("carte-"):
        a=EVENTAIL_CARTES[int(nom[-1])]; return f'<g transform="translate(-128,214) rotate({a}) translate(0,-6)">{dos_carte()}</g>'
    if nom=="main": return main_gauche()
    if nom=="eventail": return eventail()
    return calques("malin")[nom]

ORDRE=("cheveux","corps","visage","coiffe","yeux","pupilles","fermes","paupieres","cils","nez","bouche","parle","extras","carte-0","carte-1","carte-2","carte-3","carte-4","main","eventail")
def dame(humeur): # l'image entiere, au repos
    c=calques(humeur)
    return "".join(commun(n) if n in COMMUNS else c[n] for n in ORDRE if n not in ("fermes","parle") and (n in COMMUNS or n in c))
