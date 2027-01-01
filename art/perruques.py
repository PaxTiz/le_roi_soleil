# Les Perruques, des nobles : plus on est vieux, plus la coiffure est haute.
from visages import *
POUDRE,POUDRE2="#f3ecf4","#c5b6d2"
def fregate(): # la mere, un navire de guerre dans la coiffure
    o=ciel("#eeb08a","#fff3d8")+nimbe(150,236,116)
    o+=F("M0,80 H300 V112 Q150,146 0,112Z","#d98a68")
    o+=P("M36,430 Q40,386 96,374 H204 Q260,386 264,430Z","#c8402f",5.5)+P("M84,380 Q94,390 104,382 Q114,392 126,384 Q138,394 150,386 Q162,394 174,384 Q186,392 196,382 Q206,390 216,380 L204,366 H96Z",LIN,4.5)+P("M128,340 V372 Q150,388 172,372 V340Z",PEAU2,5)
    # la perruque poudree, de plus en plus haute
    d="M150,172 Q106,166 96,196 Q70,204 76,234 Q54,252 68,278 Q52,300 72,320 Q74,344 98,342 L202,342 Q226,344 228,320 Q248,300 232,278 Q246,252 224,234 Q230,204 204,196 Q194,166 150,172Z"
    o+=ombre(d,POUDRE,POUDRE2,"M206,150 Q226,250 190,360 H260 V150Z")
    for x,y in((72,300),(72,334),(228,300),(228,334)): o+=C(x,y,17,POUDRE if x<150 else POUDRE2,5)+L(f"M{x-7},{y+3} Q{x-6},{y-8} {x+3},{y-6} Q{x+9},{y} {x+2},{y+5}",3.5,"#8f7ba6")
    o+=L("M100,232 Q118,200 142,196 M92,262 Q112,222 146,214 M200,232 Q182,200 158,196 M208,262 Q188,222 154,214",4,"#a795bb")
    f="M150,236 Q98,238 100,292 Q102,352 150,362 Q198,352 200,292 Q202,238 150,236Z"
    o+=ombre(f,"#f8dccb","#e2b49d","M214,230 V370 H140 Q184,340 184,292 Q184,256 166,230Z")+joues((116,318,13),(184,318,13),c="#e8607a",o=.75)
    o+=oeil(128,288,18,20,132,281,7)+oeil(174,286,18,21,178,278,7)+L("M108,262 Q126,248 142,260 M160,258 Q176,244 194,260",5.5)+L("M112,276 l-10,-6 M192,274 l10,-6",4.5)+L("M150,294 Q142,308 152,310",4.5)+dot(188,334,3.6)
    o+=P("M122,322 Q150,334 180,318 Q178,350 150,352 Q124,350 122,322Z","#5c1a22",4.5)+P("M125,324 Q150,334 177,320 L174,332 Q150,342 128,334Z","#fff",3)+L("M122,322 Q150,334 180,318",5,"#c8384a")
    # la mer est une rangee de boucles ; le navire tire sa bordee
    o+='<g transform="translate(0,6)">'+L("M150,150 V92 M120,152 V106 M182,152 V104",6)+L("M150,150 V92 M120,152 V106 M182,152 V104",2.5,"#a9683f")
    o+=P("M104,110 Q126,104 138,112 Q142,126 136,138 Q118,144 102,138 Q110,124 104,110Z",LIN,4.5)+P("M132,98 Q156,92 170,100 Q176,120 168,136 Q148,144 130,136 Q138,116 132,98Z",LIN,4.5)+P("M168,108 Q188,102 202,112 Q206,126 200,138 Q182,144 166,138 Q174,124 168,108Z",LIN,4.5)
    o+=P("M82,138 L92,148 H206 L230,128 Q226,168 198,186 H112 Q88,170 82,138Z","#8a5434",5)+L("M92,156 H212",4,"#e6a92f")+"".join(P(f"M{x},162 h13 v11 h-13Z",INK,2) for x in(112,138,164,190))
    o+=P("M202,162 h20 v11 h-20Z","#565269",4)+"".join(C(x,y,r,"#fff6e0",4.5) for x,y,r in((240,150,13),(252,172,16),(234,182,12)))+C(284,160,9,"#2c2a3a",4)+L("M262,150 h10 M266,160 h6",3.5)+'</g>'
    return o+P("M88,196 Q98,176 112,190 Q122,172 138,186 Q150,170 164,186 Q178,172 190,190 Q204,176 214,198 Q204,212 190,204 Q178,216 164,204 Q150,216 136,204 Q122,216 110,204 Q96,212 88,196Z",POUDRE,5)
def habit(c,c2,w=78,y=66): return cou()+buste(c,c2,w,y)+P(f"M-20,{y-4} Q-34,{y+40} -28,{y+66} Q-18,{y+74} -9,{y+66} Q0,{y+76} 10,{y+66} Q20,{y+74} 29,{y+64} Q34,{y+40} 20,{y-4}Z",LIN,4.5)+P(f"M-34,{y-12} Q0,{y+10} 34,{y-12} L30,{y+8} Q0,{y+22} -30,{y+8}Z",LIN,4.5)
def perruque(haut=120,c=POUDRE,c2=POUDRE2,w=64,trait="#a795bb",roul=True): # la masse derriere, puis la ligne du front
    n=max(1,round((haut-70)/36)); cote=[(-w*.55,-haut+4)]+[(-w*(.98 if i%2 else 1.06),-haut+4+(haut-50)*(i+1)/(n+1)) for i in range(n)]+[(-w*1.1,-34),(-w*1.14,8),(-w*.98,44)]
    a=ombre(feston([(0,-haut)]+cote+[(0,46)]+[(-x,y) for x,y in reversed(cote)],.3),c,c2,f"M{w*.36},{-haut-40} Q{w*.9},-40 {w*.3},70 H{w*2} V{-haut-40}Z",5.5)
    a+="".join(L(f"M{-w*.55},{y} Q0,{y-16} {w*.55},{y}",4,trait) for y in range(-88,-haut+20,-30))
    d=P("M0,-72 Q-62,-70 -62,-8 Q-44,-44 0,-48 Q44,-44 62,-8 Q62,-70 0,-72Z",c,5)
    if roul: d+=miroir(lambda s:"".join(C(70,y,13,c if s>0 else c2,4.5)+L(f"M65,{y+3} q1,-8 8,-6 q5,4 0,8",3,trait) for y in(14,38)))
    return a,d
def coiffe(t,**k): a,d=perruque(**k); return a+t+d
ROSE,ROSE2="#d9808f","#a9536a"
BORD,BORD2="#8f2f3c","#661f2b"
def heritiere(): # on souleve la perruque pour verifier qu'elle est dessous
    c=[(0,-138),(-50,-140),(-96,-112),(-122,-66),(-130,-14),(-128,38),(-114,86),(-78,112)]
    o=ombre(feston(c+[(0,112)]+[(-x,y) for x,y in reversed(c[1:])],.3),POUDRE,POUDRE2,"M50,-180 Q110,0 50,130 H170 V-180Z",6)+"".join(L(f"M{x-10},{y+6} q-2,-16 12,-14 q12,4 4,14 q-6,4 -10,-2",4,"#a795bb") for x,y in((-60,-90),(-92,-30),(-94,34),(64,-90),(94,-30),(92,34),(0,-104)))
    o+=P("M-64,96 Q-62,70 0,70 Q62,70 64,96 V170 H-64Z",LIN,5)
    o+=g(0,40,tete(50,50,mi=0,py=-5,p=7.5,n="petit",b="dent"),1)+P("M-66,18 Q-52,-46 0,-46 Q54,-46 66,18 Q46,-8 30,-6 Q16,-22 0,-6 Q-16,-22 -30,-6 Q-48,-8 -66,18Z",POUDRE,5.5)
    return o+"".join(C(x,y,5.5,"#fff",3.5) for x,y in((-30,92),(-16,99),(0,102),(16,99),(30,92)))+cils(20,38)+noeud(50,-92,ROSE,2.3)
def buffet(): # la piece montee avance toute seule
    et=lambda y,w,h,c,c2:ombre(f"M{-w},{y} V{y-h} H{w} V{y}Z",c,c2,f"M{w*.4},{y-h-6} H{w+10} V{y+6} H{w*.3}Z",5)+P(f"M{-w-4},{y-h-4} H{w+4} V{y-h+6} "+" ".join(f"Q{w+4-(i+.5)*(2*w+8)/5:.0f},{y-h+24} {w+4-(i+1)*(2*w+8)/5:.0f},{y-h+6}" for i in range(5))+"Z",LIN,4.5)
    o=tete(52,54,mi=0,px=-8,n="petit",b="trou")+et(-26,66,34,"#f0b9c4","#cf8a9b")+et(-64,46,30,"#f6dfa4","#d6b468")+et(-98,28,24,"#f0b9c4","#cf8a9b")+C(0,-134,10,"#c8402f",4.5)+L("M2,-143 q4,-10 14,-10",3.5)
    o+="".join(C(x,y,5.5,"#c8402f",3.5) for x,y in((-40,-40),(0,-38),(40,-40),(-24,-74),(24,-74)))
    o+=ombre("M-150,66 Q-120,40 -66,48 Q-30,70 0,62 Q36,72 70,48 Q120,42 150,66 V180 H-150Z",LIN,LIN2,"M70,40 Q100,110 60,190 H160 V40Z",5.5)+L("M-100,70 Q-104,120 -116,170 M-50,76 Q-52,130 -60,170 M0,80 V170 M52,78 Q56,130 62,170",4,LIN2)
    return o+P("M-60,62 Q-66,44 -50,42 Q-36,42 -34,56 L-38,70 H-56Z",PEAU,4.5)+P("M60,62 Q66,44 50,42 Q36,42 34,56 L38,70 H56Z",PEAU,4.5)
def teinture(): # perruque blanche obligatoire
    N,N2="#8ecf3f","#5b9a24"
    o=habit(BORD,BORD2)+coiffe(tete(54,64,mi=.3,px=7,d=2,b="sourire")+boutons(),haut=112,c=N,c2=N2,trait=N2)
    o+="".join(P(f"M{x-5},{y} Q{x-8},{y+16} {x},{y+22} Q{x+8},{y+16} {x+5},{y}Z",N,3.5) for x,y in((-72,52),(74,54),(-46,-30)))
    o+=bras(-58,118,-92,100,BORD2)+bras(58,118,96,90,BORD)
    seau=P("M-118,104 Q-118,90 -102,90 H-88 Q-74,92 -76,104 Q-82,116 -98,114 Q-114,116 -118,104Z",PEAU,4.5)
    return o+g(-98,64,P("M-22,-18 H22 L18,34 H-18Z","#9aa2b2",5)+E(0,-18,22,7,N,4.5)+P("M12,-14 q4,20 9,22 q5,-4 1,-22Z",N,3.5))+seau+g(98,48,L("M0,40 V-20",11)+L("M0,40 V-20",5,BOIS1)+P("M-12,-20 H12 V-30 H-12Z",ACIER,4)+P("M-12,-30 L-9,-54 L0,-46 L8,-56 L12,-30Z",N,4),1,12)+P("M84,92 Q78,76 92,72 H106 Q116,78 112,90 Q106,100 96,98 Q86,100 84,92Z",PEAU,4.5)
def chat(): return g(0,0,P("M-24,8 L-28,-26 L-10,-14 H10 L28,-26 L24,8 Q0,26 -24,8Z","#3a3444",4.5)+E(-10,-2,6,7,"#f2d54a",3)+E(10,-2,6,7,"#f2d54a",3)+dot(-9,-2,2.6)+dot(11,-2,2.6)+P("M-3,7 H3 L0,11Z","#e889a8",2.5))
VP,VP2="#f0c9a8","#cb9a74"
def face_a_main(): # il devine tout, sauf le chat
    o=habit("#34609f","#24457a")+coiffe(tete(52,64,c=VP,c2=VP2,px=6,mi=.35,sc="#8d877a",n="gros",b="sourire")+rides(VP2)+moustache(GRIS1,4,36),haut=172,w=64,c="#e9e6ea",c2="#b9b2c2",trait="#9c93a8")
    o+=g(18,-122,chat(),.95)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",13)+L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164",7,"#3a3444")
    return o+besicles(21,19)+bras(56,106,84,86,"#34609f")+L("M40,8 L84,78",10)+L("M40,8 L84,78",4.5,OR1)+P("M70,88 Q64,70 78,66 H94 Q106,72 100,86 Q96,96 84,94 Q74,96 70,88Z",VP,4.5)
def lustre(): # meme visage que les autres ancetres ; elle n'a rien remarque
    F1,F2,T="#f4f1f4","#c5bdcd","#a89fb5"
    b=L("M0,-250 V-196",9)+L("M0,-250 V-196",4,OR1)+L("M-128,-196 Q0,-150 128,-196",16)+L("M-128,-196 Q0,-150 128,-196",8,OR1)
    for x,y in((-126,-198),(-82,-184),(82,-184),(126,-198)): b+=P(f"M{x-8},{y-4} v-22 h16 v22Z","#fff6e0",4)+fire(x,y-26,.3)+P(f"M{x-15},{y-6} h30 l-6,11 h-18Z",OR1,4.5)
    b+=fire(-38,-116,1.05,-16)+fire(38,-116,1.05,16)+fire(0,-124,1.4)
    v=tete(50,66,c="#ecc8ab",c2="#c6997a",px=5,mi=.5,sc=None,n="gros",b="sourire",j=.9)+blancs_sourcils(F1)+rides("#c6997a")+cils()+dot(34,38,3.2)
    o=habit(BORD,BORD2,80)+coiffe(v,haut=136,w=62,c=F1,c2=F2,trait=T)+P("M-34,-118 Q-20,-98 -6,-112 Q6,-94 18,-110 Q30,-100 36,-118 Q18,-138 0,-138 Q-20,-138 -34,-118Z","#4a3a44",4.5)
    o+="".join(C(x,y,6,"#fff",3.5) for x,y in((-34,74),(-18,83),(0,86),(18,83),(34,74)))
    return b+o+L("M-70,-150 q-10,-12 2,-22 q8,-10 0,-20 M72,-148 q10,-12 0,-22",4.5,"#6b5560")
def fond(): return ciel("#eeb08a","#fff3d8",150,250)+nimbe(150,242,114)+F("M0,80 H300 V112 Q150,142 0,112Z","#d98a68")
COULEUR="#c8402f"
SYMBOLE=lambda h:'<path d="M0,-25 Q-20,-25 -18,-10 Q-27,-8 -24,2 Q-30,8 -23,14 Q-22,24 -12,21 Q-6,16 -9,10 Q-13,0 -8,-8 H8 Q13,0 9,10 Q6,16 12,21 Q22,24 23,14 Q30,8 24,2 Q27,-8 18,-10 Q20,-25 0,-25Z" fill="#fff"/>'+f'<path d="M-17,-3 q-4,5 1,8 M17,-3 q4,5 -1,8" fill="none" stroke="{h}" stroke-width="3" stroke-linecap="round"/>'
CARTES=(("L’HÉRITIÈRE",heritiere,.98,246),("LE BUFFET",buffet,.96,262),("LA TEINTURE",teinture,.96,254),("LA FRÉGATE",fregate,None,-4),("LE FACE-À-MAIN",face_a_main,.88,284),("LE LUSTRE",lustre,.86,286))
