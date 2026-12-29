# Le Valet, domestique de grande maison, en trois humeurs. Origine au milieu du visage.
from dessin import *
BLEU,BLEU2="#34508f","#243a6d"; GILET,GILET2="#a83a30","#7d2822"; OR1,OR2="#e6a92f","#b97d1c"; LIN,LIN2="#f6eedb","#cfc2a6"; CRIN,CRIN2="#6b3f26","#472818"
def carte(x,y,r): return f'<g transform="translate({x},{y}) rotate({r})">'+P("M-19,-54 h38 v72 h-38Z","#8f2f3c",5)+"".join(f'<path transform="translate(0,-24) rotate({a})" d="M-4,-8 L0,-17 L4,-8Z" fill="{OR1}"/>' for a in range(0,360,45))+C(0,-24,9,OR1,3)+'</g>'
def livree():
    o=P("M-44,96 H58 L74,130 L80,310 H-66 L-60,130Z",GILET,6)+F("M40,130 H74 L80,310 H44Z",GILET2)+"".join(C(7,y,7,OR1,4) for y in(226,258,290))
    o+=shaded("M-190,310 Q-186,168 -98,132 L-34,106 Q-58,200 -46,310Z",BLEU,BLEU2,"M-34,100 Q-74,200 -62,310 H-40Z",6)
    o+=shaded("M200,310 Q194,168 110,132 L48,106 Q72,200 60,310Z",BLEU,BLEU2,"M210,100 V320 H112 Q142,220 104,110Z",6)
    return o+L("M-52,128 Q-72,216 -60,310",9)+L("M-52,128 Q-72,216 -60,310",4,OR1)+L("M66,128 Q86,216 74,310",9)+L("M66,128 Q86,216 74,310",4,OR2) # un seul galon
def cravate(): # un linge noue simplement, le bout en dentelle
    o=P("M-10,118 Q-26,160 -28,196 Q-20,206 -11,197 Q-2,208 7,198 Q16,208 25,197 Q34,206 42,196 Q40,160 24,118Z",LIN,5.5)+L("M-6,146 L-11,182 M8,146 V184 M21,146 L27,182",3,LIN2)
    return o+P("M-32,70 H48 V108 Q8,132 -32,108Z",LIN,5.5)+P("M-14,104 Q8,96 30,104 L26,130 Q8,136 -10,130Z",LIN,5)
def main(): # la main gantee qui tient le plateau, et la carte qui depasse de la manche
    o=P("M-206,312 Q-204,276 -178,262 L-122,262 Q-112,286 -120,312Z",BLEU,6)+carte(-120,276,38)+P("M-198,254 L-120,254 L-112,282 L-206,282Z",GILET,5.5)+L("M-202,275 L-116,275",3.5,OR1)
    return o+P("M-190,256 Q-206,236 -190,226 H-128 Q-112,236 -128,256Z",LIN,5.5)+L("M-172,232 V246 M-156,232 V247 M-140,232 V246",3.5)
CARTES=((-20,-186),(-3,-160),(15,-134))
def plateau(): return E(-160,214,68,11,"#dfe3ea",5.5)+L("M-206,212 Q-160,220 -124,211",3.5,"#9aa2b2")
def peau(humeur): return ("#ef9a78","#cf6f52") if humeur=="furieux" else ("#f2c6a2","#d99f78")

# Les calques de la marionnette, du fond vers le devant. La tete pivote sur le cou ; le reste suit le corps.
def calques(humeur):
    pe,om=peau(humeur)
    bas={"hilare":"62,50 Q42,100 8,102 Q-28,100 -50,50"}.get(humeur,"58,42 Q38,86 8,88 Q-24,86 -46,44")
    c={}
    c["corps"]=F("M-54,50 H70 V124 H-54Z",INK)+livree()
    c["cheveux"]=shaded("M8,-158 Q-72,-164 -88,-104 Q-106,-66 -94,-34 Q-118,-8 -102,28 Q-126,56 -106,88 Q-88,116 -58,104 Q-40,98 -42,80 H58 Q56,98 74,104 Q104,116 122,88 Q142,56 118,28 Q134,-8 110,-34 Q122,-66 104,-104 Q88,-164 8,-158Z",CRIN,CRIN2,"M60,-170 V120 H140 V-170Z",6)+L("M-82,-26 Q-100,0 -84,30 M-86,40 Q-106,64 -90,84 Q-76,92 -70,78 Q-70,68 -80,70 M98,-26 Q116,0 100,30 M102,40 Q122,64 106,84 Q92,92 86,78 Q86,68 96,70",4)
    c["cravate"]=cravate()
    # deux meches de part et d'autre d'une raie
    c["visage"]=shaded(f"M-62,-70 Q-66,-126 6,-130 Q78,-126 76,-66 Q78,0 {bas} Q-62,6 -62,-70Z",pe,om,"M90,-134 V105 H-10 Q46,60 48,-10 Q50,-80 20,-134Z",6)+P("M8,-150 Q-50,-158 -74,-112 Q-86,-72 -67,-32 Q-60,-88 8,-108Z",CRIN,6)+P("M8,-150 Q66,-158 90,-112 Q100,-72 81,-32 Q74,-88 8,-108Z",CRIN2,6)+L("M-8,-134 Q-48,-132 -65,-86 M24,-134 Q62,-132 79,-86",3.5)
    c["nez"]=P("M6,-26 Q-18,8 -9,15 Q4,23 19,12",pe,5.5)+L("M8,27 Q-14,18 -34,30 Q-52,36 -52,14",6.5)+L("M8,27 Q30,17 50,28 Q68,32 66,10",6.5)
    if humeur=="malin":
        c["yeux"]=E(-22,-34,21,23,"#fff",5.5)+E(38,-38,24,28,"#fff",5.5)
        c["pupilles"]=dot(-12,-33,7.5)+dot(51,-37,8)
        c["fermes"]=L("M-43,-32 Q-22,-22 -1,-32",7)+L("M14,-36 Q38,-24 62,-36",7)
        c["paupieres"]=P("M-46,-36 Q-34,-60 -4,-50 L-3,-38 Q-26,-44 -42,-28Z",pe,5)+L("M-50,-52 Q-26,-62 0,-50",7)+L("M14,-78 Q38,-94 64,-72",7)
        c["bouche"]=P("M-32,42 Q12,52 52,32 Q48,70 12,70 Q-22,68 -32,42Z","#fff",5.5)+L("M-14,47 V64 M2,48 V69 M18,46 V69 M34,41 V63",3.5)+P("M18,46 L34,41 V64 L18,69Z",OR1,3.5)
        c["parle"]=P("M-32,42 Q12,52 52,32 Q52,84 12,86 Q-26,84 -32,42Z","#5c1a22",5.5)+P("M-30,43 Q12,53 50,34 L48,50 Q12,62 -28,55Z","#fff",3.5)+P("M18,47 L34,42 V55 L18,59Z",OR1,3)+F("M-10,78 Q12,64 34,76 Q12,88 -10,78Z","#d4574f")
    elif humeur=="furieux":
        c["yeux"]=E(-22,-34,22,22,"#fff",5.5)+E(36,-34,23,24,"#fff",5.5)
        c["pupilles"]=dot(-14,-30,5.5)+dot(27,-30,5.5)
        c["fermes"]=L("M-44,-30 Q-22,-26 0,-30",7)+L("M13,-30 Q36,-26 59,-30",7)
        c["paupieres"]=L("M-50,-66 L-2,-44",10)+L("M66,-68 L16,-44",10)+L("M2,-62 V-52 M12,-62 V-52",4)
        c["bouche"]=P("M-36,66 Q-28,36 10,38 Q50,36 56,64 Q12,54 -36,66Z","#fff",5.5)+L("M-18,43 V59 M-2,39 V57 M14,39 V56 M32,40 V58",3.5)+P("M14,39 L32,40 V58 L14,56Z",OR1,3.5)
        c["parle"]=P("M-38,70 Q-32,28 10,30 Q54,28 58,68 Q12,82 -38,70Z","#5c1a22",5.5)+P("M-30,40 Q10,30 50,40 L48,52 Q10,44 -28,52Z","#fff",3.5)+P("M14,35 L30,36 V48 L14,46Z",OR1,3)
        c["extras"]="".join(C(x,y,r,"#d8d0dc",4.5) for x,y,r in((-128,-26,11),(-147,-41,15),(144,-26,11),(164,-41,15)))
    else:
        c["yeux"]=L("M-46,-30 Q-24,-56 0,-32",8)+L("M16,-34 Q40,-62 66,-36",8)
        c["paupieres"]=L("M-48,-62 Q-26,-78 -2,-66",7)+L("M14,-70 Q40,-88 66,-68",7)
        c["bouche"]=P("M-38,36 Q10,48 58,30 Q58,88 10,90 Q-34,86 -38,36Z","#5c1a22",5.5)+P("M-34,38 Q10,49 55,32 L52,48 Q10,62 -32,52Z","#fff",3.5)+P("M20,44 L35,40 V54 L20,57Z",OR1,3.5)+F("M-14,80 Q10,56 38,76 Q12,92 -14,80Z","#d4574f")
        c["parle"]=P("M-38,36 Q10,48 58,30 Q60,100 10,102 Q-36,98 -38,36Z","#5c1a22",5.5)+P("M-34,38 Q10,49 55,32 L52,48 Q10,62 -32,52Z","#fff",3.5)+P("M20,44 L35,40 V54 L20,57Z",OR1,3.5)+F("M-14,90 Q10,64 38,86 Q12,104 -14,90Z","#d4574f")
        c["extras"]=P("M-58,-22 q-14,12 -8,24 q14,2 8,-24Z","#8fd0ea",4)+P("M74,-24 q14,12 8,24 q-14,2 -8,-24Z","#8fd0ea",4)
    return c

# Communs aux trois humeurs : ils ne changent pas avec elle.
COMMUNS=("corps","cheveux","cravate","main","carte-0","carte-1","carte-2","plateau","eclat")
def commun(nom):
    if nom.startswith("carte-"):
        r,x=CARTES[int(nom[-1])]; return f'<g transform="translate(22,0)">{carte(x,196,r)}</g>'
    if nom=="main": return f'<g transform="translate(22,0)">{main()}</g>'
    if nom=="plateau": return f'<g transform="translate(22,0)">{plateau()}</g>'
    if nom=="eclat": return '<path transform="translate(30,48)" d="M0,-16 L4,-4 L16,0 L4,4 L0,16 L-4,4 L-16,0 L-4,-4Z" fill="#fff8d0" stroke="#1c1826" stroke-width="3" stroke-linejoin="round"/>'
    return calques("malin")[nom]

ORDRE=("corps","cheveux","cravate","visage","yeux","pupilles","fermes","paupieres","nez","bouche","parle","extras","eclat","main","carte-0","carte-1","carte-2","plateau")
def valet(humeur): # l'image entiere, au repos : pour le menu
    c=calques(humeur)
    return "".join(commun(n) if n in COMMUNS else c[n] for n in ORDRE if n not in ("fermes","parle","eclat") and (n in COMMUNS or n in c))
