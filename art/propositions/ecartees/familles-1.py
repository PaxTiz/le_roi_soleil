# Une carte par famille proposee, dans le cadre du jeu. Une carte mesure 300 x 420 ; l'image se voit de y=112 a y=396.
import sys; from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent))
from images import *
from joker import fraise as collerette
PEAU,PEAU2="#f2bf98","#d99a72"; LIN,LIN2="#fbf6ec","#d9cdb8"; BOIS,BOIS2="#dba56a","#b0763f"
POUDRE,POUDRE2="#f3ecf4","#c5b6d2"; MARBRE,MARBRE2="#dfe5ea","#a3b0bf"; GOUPIL,GOUPIL2="#e0762f","#b0521d"
SYM.update({
"perruque":lambda h:'<path d="M0,-25 Q-20,-25 -18,-10 Q-27,-8 -24,2 Q-30,8 -23,14 Q-22,24 -12,21 Q-6,16 -9,10 Q-13,0 -8,-8 H8 Q13,0 9,10 Q6,16 12,21 Q22,24 23,14 Q30,8 24,2 Q27,-8 18,-10 Q20,-25 0,-25Z" fill="#fff"/>'+f'<path d="M-17,-3 q-4,5 1,8 M17,-3 q4,5 -1,8" fill="none" stroke="{h}" stroke-width="3" stroke-linecap="round"/>',
"fiole":lambda h:f'<path d="M-7,-25 H7 V-18 H5 V-7 Q20,0 20,10 Q20,24 6,24 H-6 Q-20,24 -20,10 Q-20,0 -5,-7 V-18 H-7Z" fill="#fff"/><circle cx="-6" cy="9" r="4" fill="{h}"/><circle cx="6" cy="9" r="4" fill="{h}"/><path d="M-4,18 H4" stroke="{h}" stroke-width="3.5" stroke-linecap="round"/>',
"pantin":lambda h:'<path d="M-24,-22 H24" stroke="#fff" stroke-width="7" stroke-linecap="round"/><path d="M-20,-20 L-19,8 M20,-20 L19,8 M0,-20 V-8" stroke="#fff" stroke-width="2.5"/><circle cy="-5" r="8.5" fill="#fff"/><path d="M0,4 V13 M-19,8 L0,8 L19,8 M0,13 L-9,25 M0,13 L9,25" stroke="#fff" stroke-width="6.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>',
"menagerie":lambda h:'<path d="M0,22 Q-20,24 -17,9 Q-13,-3 0,-3 Q13,-3 17,9 Q20,24 0,22Z" fill="#fff"/><ellipse cx="-19" cy="-6" rx="5.5" ry="8" transform="rotate(-24 -19 -6)" fill="#fff"/><ellipse cx="19" cy="-6" rx="5.5" ry="8" transform="rotate(24 19 -6)" fill="#fff"/><ellipse cx="-7" cy="-16" rx="6" ry="9" fill="#fff"/><ellipse cx="7" cy="-16" rx="6" ry="9" fill="#fff"/>',
"statue":lambda h:'<path d="M0,-26 Q-12,-26 -11,-12 Q-10,-4 -5,-1 V4 Q-20,6 -22,15 H22 Q20,6 5,4 V-1 Q10,-4 11,-12 Q12,-26 0,-26Z M-13,18 H13 V25 H-13Z" fill="#fff"/>'})
COULEUR.update({"perruque":"#c8402f","fiole":"#4c8a3f","pantin":"#cf7f1f","menagerie":"#2f7f86","statue":"#5f7590"})
def ciel(f,r,x=150,y=240,o=.2): return f'<rect y="80" width="300" height="340" fill="{f}"/>'+rayons(x,y,16,r,o)
def joues(*a,c="#e8806a",o=.6): return "".join(f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.65}" fill="{c}" opacity="{o}"/>' for x,y,r in a)
def oeil(x,y,a,b,px,py,p=8): return E(x,y,a,b,"#fff",5)+dot(px,py,p)+dot(px+p*.35,py-p*.35,p*.32,"#fff")

def biberon(): # le bebe des Empoisonneurs ; la nourrice a goute d'abord
    o=ciel("#bcd08a","#fff3c0")+nimbe(146,246,110)
    # une etagere de flacons, et les jambes de la nourrice
    o+=P("M196,176 H310 V188 H196Z","#7a4a2c",4.5)
    for x,c,h in((216,"#6a58b8",26),(246,"#c8402f",34),(276,"#2f7f86",24)): o+=P(f"M{x-5},{176-h-12} h10 v12 q10,4 10,14 v{h-14} h-30 v-{h-14} q0,-10 10,-14Z",c,4)+P(f"M{x-6},{176-h-19} h12 v8 h-12Z","#c99a5b",3.5)
    for x,r in((34,-9),(70,7)):
        b=f"M{x-12},420 L{x-11},238 H{x+11} L{x+12},420Z"
        o+=f'<g transform="rotate({r} {x} 400)">'+F(b,LIN)+clip(b,"".join(F(f"M0,{y} H120 v13 H0Z","#c8402f") for y in range(244,420,28)))+P(b)+P(f"M{x-13},240 V214 Q{x-10},198 {x+6},198 L{x+32},190 Q{x+38},206 {x+14},216 V240Z","#3a2a3a",5)+'</g>'
    # le corps emmaillote
    o+=ombre("M78,430 Q76,352 116,334 H184 Q226,352 222,430Z",LIN,LIN2,"M180,320 H240 V440 H160 Q196,390 180,320Z")+L("M84,378 Q146,402 218,374 M82,404 Q146,428 220,400",4,"#8fb35e")
    # le beguin de dentelle
    o+=P("M146,158 Q56,160 62,256 Q66,334 104,346 H190 Q230,334 232,256 Q238,160 146,158Z",LIN,5.5)+"".join(C(146+92*math.cos(a),250+92*math.sin(a),12,LIN,4.5) for a in [math.pi*(1.02+.96*i/9) for i in range(10)])
    h="M146,178 Q78,180 78,254 Q78,336 146,338 Q216,336 216,254 Q216,180 146,178Z"
    o+=ombre(h,PEAU,PEAU2,"M240,160 V350 H120 Q196,326 196,256 Q196,206 168,170Z")+joues((96,286,15),(192,284,15))
    o+=oeil(116,246,25,28,124,250,9)+oeil(174,244,25,28,182,248,9)+L("M92,206 Q110,194 130,206 M164,202 Q182,192 200,206",7)+L("M142,262 Q150,270 158,262",4.5)+L("M150,182 Q138,190 146,200 Q156,204 156,194",4.5,"#8a5434")
    o+=P("M104,288 Q146,304 186,284 Q184,326 146,328 Q108,326 104,288Z","#5c1a22",5)+P("M136,298 l1,14 h15 l1,-15Z","#fff",3.5)+F("M122,321 Q146,305 170,319 Q146,332 122,321Z","#d4574f")
    o+=P("M118,342 Q146,354 176,342 L172,362 Q146,372 122,362Z","#8fb35e",5)
    # le biberon, et ce qui en sort
    o+='<g transform="rotate(14 240 320)">'+P("M214,290 Q214,276 228,272 H252 Q266,276 266,290 V372 H214Z","#7fd045",5.5)+F("M218,290 Q218,280 228,277 H234 V368 H218Z","#c6f08a",.8)+P("M224,258 H256 V274 H224Z","#c99a5b",5)+P("M232,258 Q230,240 240,236 Q250,240 248,258Z","#f0cf9a",4.5)
    o+=P("M220,304 H260 V350 H220Z","#fff6e0",4)+f'<g transform="translate(240,325) scale(.72)"><path d="M-17,-6 Q-17,-23 0,-23 Q17,-23 17,-6 Q17,2 10,5 V13 H-10 V5 Q-17,2 -17,-6Z" fill="{INK}"/><circle cx="-7" cy="-5" r="5" fill="#fff6e0"/><circle cx="7" cy="-5" r="5" fill="#fff6e0"/><path d="M-16,20 L16,20" stroke="{INK}" stroke-width="6" stroke-linecap="round"/></g></g>'
    o+="".join(C(x,y,r,"#a5e06a",4) for x,y,r in((256,224,11),(272,206,7),(246,206,6)))
    return o+P("M206,352 Q196,334 212,328 L228,330 Q238,334 232,342 Q238,350 230,354 Q230,364 218,364 Q208,364 206,352Z",PEAU,5)+L("M232,342 L220,342 M230,354 L219,353",3.5)

def fregate(): # la mere des Emperruques, un navire de guerre dans la coiffure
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

def ciseaux(): # l'ado des Pantins ; il voulait etre libre
    o=ciel("#54475f","#d9b8f0",150,250)+nimbe(146,252,108)+F("M0,354 H300 V430 H0Z","#3f3348")+L("M0,354 H300",5)+L("M50,356 L30,430 M120,356 L112,430 M186,356 L196,430 M250,356 L274,430",3.5,"#2c2336")
    # la croix reste en l'air, avec ses ficelles coupees
    o+='<g transform="translate(150,128) rotate(-4)">'+P("M-74,-8 H74 V8 H-74Z","#a9683f",5)+P("M-9,-26 H9 V24 H-9Z","#8a5434",5)+'</g>'
    o+=L("M82,134 V168 q-2,8 -8,10 M82,164 q2,8 8,8 M150,152 V160 M218,122 V156 q-2,8 -8,10 M218,152 q4,8 9,6",3.5,"#f6eedb")
    o+=L("M118,198 Q104,176 120,172 Q136,170 128,160 M62,330 Q36,320 44,300 Q52,290 40,280",3.5,"#f6eedb")
    bras=lambda d:L(d,24)+L(d,14,BOIS)
    # un bras est tombe, l'autre brandit les ciseaux
    o+=bras("M98,366 L64,344")+C(98,366,10,BOIS2,4.5)+bras("M58,350 L30,388")+C(60,346,10,BOIS2,4.5)
    o+=ombre("M88,430 Q84,364 120,346 H188 Q222,362 220,430Z","#cf7f1f","#9a5a14","M184,340 H240 V440 H170 Q196,390 184,340Z")+"".join(C(152,y,6,"#ffd98a",4) for y in(374,398))
    o+=bras("M206,372 L246,344")+C(208,372,10,BOIS2,4.5)+bras("M248,338 L244,290")+C(248,342,10,BOIS2,4.5)
    o+=P("M118,342 L102,366 L126,360 L138,378 L152,360 L168,378 L178,360 L202,366 L188,342Z",LIN,5)
    # la tete de bois, sa machoire a charniere
    o+='<g transform="rotate(-9 150 260)">'+L("M96,206 Q84,182 96,176 M110,196 Q102,164 120,164 M130,190 Q132,158 150,162 M152,188 Q164,162 178,172",15)+L("M96,206 Q84,182 96,176 M110,196 Q102,164 120,164 M130,190 Q132,158 150,162 M152,188 Q164,162 178,172",6.5,"#c8402f")
    h="M150,182 Q82,182 82,230 V306 Q84,340 120,344 H180 Q216,340 218,306 V230 Q218,182 150,182Z"
    o+=ombre(h,BOIS,BOIS2,"M236,170 V350 H150 Q198,330 198,290 V230 Q196,196 170,176Z")+L("M96,216 Q112,200 134,198 M94,300 Q92,282 96,266",3.5,BOIS2)
    o+=oeil(118,240,23,24,126,244,8)+oeil(178,238,25,27,188,242,8.5)+P("M92,232 Q104,210 122,214 Q138,216 142,230 Q116,226 92,232Z",BOIS,4.5)+L("M92,206 L134,210",8)+L("M160,196 Q182,184 204,202",8)
    o+=P("M148,246 L150,270 Q138,276 136,266Z",BOIS,4.5)
    o+=P("M108,288 H194 V342 Q186,346 176,346 H124 Q112,346 108,340Z",BOIS,5)+P("M112,290 Q150,302 190,288 Q188,324 152,326 Q116,324 112,290Z","#5c1a22",5)+P("M116,293 Q150,304 186,291 L183,304 Q150,314 120,305Z","#fff",3.5)+L("M134,298 V309 M150,300 V312 M166,298 V309",2.5)
    o+="".join(E(x,y,4.5,6,BOIS2,2.5) for x,y in((98,272),(206,276),(200,222)))+'</g>'
    # les ciseaux, grands ouverts
    o+='<g transform="translate(246,262) rotate(10) scale(1.06)">'+P("M-5,4 L-26,-64 Q-12,-58 7,-4Z","#cfd6da",4.5)+P("M5,4 L26,-64 Q12,-58 -7,-4Z","#aeb8c0",4.5)+f'<circle cx="-15" cy="22" r="12" fill="none" stroke="{INK}" stroke-width="13"/><circle cx="-15" cy="22" r="12" fill="none" stroke="#c8402f" stroke-width="5"/><circle cx="15" cy="22" r="12" fill="none" stroke="{INK}" stroke-width="13"/><circle cx="15" cy="22" r="12" fill="none" stroke="#c8402f" stroke-width="5"/>'+C(0,0,4.5,"#e6a92f",3)+'</g>'
    return o+P("M226,304 Q222,284 234,280 H254 Q266,284 262,304 Q254,314 244,314 Q232,314 226,304Z",BOIS,5)+L("M236,282 V296 M246,281 V296 M255,284 V296",3.5)

def monologue(): # l'ancetre des Fantomes : Hamlet, avec son propre crane
    o=ciel("#35386b","#a9b0ff",140,110,.1)+F("M104,80 H186 L268,420 H22Z","#e9ecff",.2)
    pan="M-10,80 H52 Q48,210 26,300 Q16,360 22,430 H-10Z"
    for t in("","translate(300,0) scale(-1,1)"): o+=f'<g transform="{t}">'+P(pan,"#8f2f3c",5)+L("M18,84 Q18,220 4,330 M36,84 Q34,210 16,320",4,"#5d1f2a")+'</g>'
    o+=F("M0,372 H300 V430 H0Z","#4a2c2c")+nimbe(136,246,108)
    b="M58,430 Q50,350 62,280 Q70,196 136,194 Q202,196 210,280 Q226,350 218,430 Q204,404 188,430 Q168,404 148,430 Q128,404 108,430 Q88,404 58,430Z"
    o+=ombre(b,"#f1eefa","#bdb5dc","M236,180 V440 H146 Q192,360 178,276 Q172,220 156,186Z")
    # l'epee qui l'a tue, toujours en place
    o+=P("M50,352 L70,356 L69,366 L48,362Z","#cfd6da",4)+P("M212,384 L250,390 L268,398 L248,399 L211,394Z","#cfd6da",4)+f'<g transform="rotate(10 46 356)">'+P("M14,351 H44 V362 H14Z","#4a2c2c",4)+P("M42,334 H51 V379 H42Z","#e6a92f",4)+C(11,356,8,"#e6a92f",4)+'</g>'
    # le chapeau a plume
    o+=P("M176,186 Q206,120 258,134 Q244,142 256,152 Q238,154 244,166 Q222,166 224,180 Q204,176 190,196Z","#c8402f",5)+L("M188,186 Q210,152 246,142",3.5,"#8f2620")
    o+=P("M84,196 Q84,142 132,140 Q184,140 186,192Z","#4b3d5c",5.5)+P("M86,188 Q132,172 184,184 L185,198 Q134,186 84,202Z","#e6a92f",4.5)+P("M40,222 Q60,186 136,190 Q214,184 232,208 Q206,212 190,206 Q134,196 84,212 Q62,222 40,222Z","#4b3d5c",5.5)
    # il declame, un oeil sur le public
    o+=oeil(112,240,20,22,121,236,7.5)+oeil(162,238,21,24,173,234,8)+L("M88,216 Q106,206 128,220",7)+L("M146,212 Q166,196 190,212",7)+P("M138,246 Q124,268 132,274 Q140,278 148,270",  "#f1eefa",4.5)
    o+=P("M108,290 Q136,278 170,288 Q172,328 140,330 Q108,328 108,290Z","#43183a",5)+F("M118,320 Q140,304 162,318 Q142,332 118,320Z","#b95a86")+P("M116,290 Q138,283 162,289 L160,298 Q138,292 118,299Z","#fff",3)
    o+=f'<g transform="translate(129,262) scale(.94)">{collerette(92,84,19,18)}</g>'
    o+=P("M138,284 Q112,276 92,292 Q80,298 76,284 Q92,266 138,276 Q186,264 204,282 Q200,298 186,290 Q166,276 138,284Z","#fff",4.5)+P("M118,332 Q140,340 162,332 Q160,352 140,368 Q122,352 118,332Z","#fff",4.5)
    # il tend son crane : meme moustache, meme barbiche
    o+=P("M206,372 Q244,372 250,336 L230,326 Q226,346 202,346Z","#d9d2ee",5.5)
    o+='<g transform="translate(244,276) rotate(-6) scale(1.5)">'+P("M-26,-6 Q-26,-34 0,-34 Q26,-34 26,-6 Q26,6 17,10 V24 H-17 V10 Q-26,6 -26,-6Z","#f6eedb",3.8)+clip("M-26,-6 Q-26,-34 0,-34 Q26,-34 26,-6 Q26,6 17,10 V24 H-17 V10 Q-26,6 -26,-6Z",F("M12,-40 Q20,0 6,30 H40 V-40Z","#cdbf9f"))+E(-10,-6,7,8,INK,0)+E(10,-6,7,8,INK,0)+P("M0,2 L-3,8 H3Z",INK,1.5)+L("M-9,16 V24 M0,16 V24 M9,16 V24",2.5)+P("M0,12 Q-10,8 -18,13 Q-14,18 0,15 Q14,18 18,13 Q10,8 0,12Z","#fff",2.8)+'</g>'
    return o+P("M222,332 Q214,318 230,312 H262 Q274,318 268,326 Q270,336 258,338 L238,340 Q226,340 222,332Z","#f1eefa",5)+L("M240,313 V324 M252,313 V324",3.5)

def poulailler(): # l'enfant de la Menagerie, deguise en poule
    o=ciel("#e9c36c","#fff3c0")+nimbe(150,240,112)+"".join(P(f"M{x},80 h44 V430 h-44Z",c,4) for x,c in((-16,"#a8743f"),(276,"#8f5f30")))+P("M-10,150 H46 M258,150 H310","none",5)
    o+=P("M-10,372 Q30,352 70,366 Q120,350 160,366 Q220,350 310,368 V430 H-10Z","#d9a441",5)+L("M30,384 l20,-10 M84,398 l22,-8 M214,394 l-20,-12 M262,386 l-18,8",4,"#a8743f")
    # les plumes collees au corps
    o+=ombre("M70,430 Q66,350 112,330 H188 Q234,350 230,430Z","#fff6e0","#dccaa4","M186,320 H250 V440 H164 Q200,390 186,320Z")+L("M96,386 q10,12 20,0 M130,400 q10,12 20,0 M170,392 q10,12 20,0 M110,416 q10,10 20,0 M156,420 q10,10 20,0",4,"#c9a86a")
    # les oreilles, la tete
    for s in(1,-1): o+=f'<g transform="translate(150,0) scale({s},1)">'+P("M-74,232 Q-96,172 -84,142 Q-50,156 -30,190Z",GOUPIL if s>0 else GOUPIL2,5.5)+P("M-70,206 Q-80,180 -76,162 Q-58,172 -48,190Z","#3a2430",4)+'</g>'
    h="M150,178 Q84,178 66,236 Q52,258 40,272 Q70,278 82,296 Q106,334 150,350 Q194,334 218,296 Q230,278 260,272 Q248,258 234,236 Q216,178 150,178Z"
    o+=ombre(h,GOUPIL,GOUPIL2,"M270,170 V350 H150 Q206,310 206,256 Q206,206 176,170Z")
    o+=P("M44,272 Q84,262 112,276 Q134,296 150,296 Q166,296 188,276 Q216,262 256,272 Q230,278 218,296 Q194,334 150,350 Q106,334 82,296 Q70,278 44,272Z","#fff6e0",4.5)
    o+=oeil(116,236,21,23,128,238,8)+oeil(184,234,22,25,196,236,8.5)+L("M90,210 L132,216",7)+L("M164,206 Q186,190 208,208",7)
    # la crete : un gant rouge ; le bec : un cornet ficele, et le sourire qui depasse dessous
    o+=P("M118,186 Q104,154 120,146 Q132,144 134,160 Q134,132 150,130 Q166,132 164,160 Q170,142 182,148 Q196,158 180,188 Q150,176 118,186Z","#c8402f",5.5)+L("M134,160 V174 M164,160 V174",4,"#8f2620")
    o+=L("M76,252 Q112,262 130,270 M224,252 Q188,262 170,270",3.5,"#7d2822")
    o+=P("M108,302 Q150,324 194,300 Q190,334 150,338 Q112,334 108,302Z","#5c1a22",5)+P("M112,305 L122,318 L132,313 L142,323 L152,316 L162,323 L171,312 L181,317 L190,303 Q150,324 112,305Z","#fff",3.5)
    o+=P("M126,262 Q150,250 174,262 L154,306 Q150,312 146,306Z","#f0a12c",5.5)+F("M156,262 L172,264 L154,300Z","#c67a16")+L("M140,272 v4 M160,272 v4",4)
    o+="".join(f'<g transform="translate({x},{y}) rotate({r})">'+P("M0,-20 Q12,-4 0,18 Q-12,-4 0,-20Z","#fff6e0",4)+L("M0,-8 V26",2.5)+'</g>' for x,y,r in((44,188,-34),(258,206,40),(36,324,-62),(262,322,70)))
    return o+E(54,384,18,22,"#fff6e0",5,-12)+E(246,388,18,22,"#f2e2c0",5,10)+f'<g transform="translate(142,246) scale(1)">{collerette(104,58,15,16)}</g>'

def pigeon(): # le grand-pere des Statues, qui devine tout ce qui va lui tomber dessus
    o=ciel("#3f5573","#cfe0ff",150,250,.16)+C(54,146,24,"#efe2a6",4.5)+nimbe(150,262,106)
    o+=P("M-10,352 V268 Q0,246 24,256 Q34,236 56,250 Q76,246 76,272 V352Z","#35604f",5)+P("M310,352 V262 Q292,244 274,256 Q256,240 238,258 Q224,262 226,282 V352Z","#2c5244",5)
    o+=P("M62,430 V398 H238 V430Z",MARBRE2,5)+ombre("M58,402 Q62,354 112,342 H188 Q238,354 242,402Z",MARBRE,MARBRE2,"M186,330 H260 V410 H164 Q196,380 186,330Z")+P("M84,366 Q128,400 236,360 L240,384 Q150,412 70,386Z",MARBRE,5)
    h="M150,188 Q92,188 90,246 Q88,300 106,326 H194 Q212,300 210,246 Q208,188 150,188Z"
    o+=E(86,262,11,17,MARBRE,5)+E(214,262,11,17,MARBRE2,5)+ombre(h,MARBRE,MARBRE2,"M226,180 V340 H150 Q194,310 192,252 Q190,210 168,182Z")
    # la barbe bouclee
    d="M92,282 Q78,298 88,312 Q78,330 94,340 Q92,360 112,362 Q120,380 138,372 Q150,386 164,372 Q182,380 190,362 Q210,360 206,340 Q222,330 212,312 Q222,298 208,282 Q194,296 180,290 Q150,282 120,290 Q106,296 92,282Z"
    o+=ombre(d,"#eef2f5",MARBRE2,"M192,276 Q196,340 150,390 H230 V276Z")+"".join(L(f"M{x-8},{y+4} Q{x-10},{y-8} {x},{y-8} Q{x+9},{y-6} {x+5},{y+3}",3.5,"#7f8da0") for x,y in((104,318),(124,342),(150,360),(176,342),(196,318)))
    o+=P("M126,308 Q150,318 176,304 Q174,332 150,334 Q128,332 126,308Z","#3a4356",4.5)+P("M130,311 Q150,319 173,307 L170,317 Q150,325 133,319Z","#fff",3)+P("M150,298 Q128,286 110,300 Q124,312 150,306 Q176,312 190,300 Q172,286 150,298Z","#eef2f5",4.5)
    # des yeux qui montent : il sait
    o+=oeil(124,250,19,21,130,238,7)+oeil(176,248,20,23,172,236,7.5)+L("M100,224 Q118,210 140,222",7)+L("M160,218 Q180,202 202,220",7)+P("M146,254 L142,284 Q152,292 162,282 L156,254",MARBRE,4.5)
    o+=L("M98,300 l8,-14 l-5,-10 M206,232 l-9,10 l6,10",3.5,"#5f6d80")
    # les lauriers, et le cadeau
    for s in(1,-1): o+=f'<g transform="translate(150,0) scale({s},1)">'+"".join(f'<g transform="translate({x},{y}) rotate({r})">{P("M0,-16 Q11,0 0,14 Q-11,0 0,-16Z",MARBRE if s>0 else MARBRE2,4)}</g>' for x,y,r in((-64,232,-10),(-58,210,20),(-42,194,44),(-22,186,66)))+'</g>'
    o+=P("M176,196 Q196,186 210,202 Q218,216 212,240 Q206,250 202,238 Q200,226 194,226 Q190,238 186,226 Q184,212 176,210Z","#fffdf4",4.5)
    o+=L("M140,182 V192 M154,182 V192",5,"#d9765a")+P("M176,164 L206,176 L204,188 L168,180Z","#6f7d93",5)
    o+=ombre("M112,140 Q112,118 130,118 Q148,120 148,140 Q178,142 180,166 Q172,188 142,186 Q112,182 114,154Z","#98a6b8","#6f7d93","M150,136 H190 V190 H120 Q158,176 150,136Z",5)+P("M113,134 L98,142 L114,146Z","#f0a12c",4)+C(128,136,6.5,"#fff",3.5)+dot(127,136,2.8)+L("M116,156 Q128,162 146,152",4,"#4c8a3f")
    return o

EXEMPLES=(("perruque",4,fregate,"LA FRÉGATE",-4),("fiole",1,biberon,"LE BIBERON",-20),("fantome",6,monologue,"LE MONOLOGUE",-22),("pantin",3,ciseaux,"LES CISEAUX",-10),("menagerie",2,poulailler,"LE POULAILLER",-20),("statue",5,pigeon,"LE PIGEON",-14))
def proposition(f,age,dessin,titre,dy):
    sombre=f in("fantome","pantin","statue"); bord="#2a2440" if sombre else "#f4ead3"; c=COULEUR[f]; corps,espace=(20,1) if len(titre)>11 else (25,4)
    return support(bord,f'''<g clip-path="url(#cadre)"><g filter="url(#main)"><rect y="360" width="300" height="70" fill="{INK}"/><g transform="translate(0,{dy})">{dessin()}</g></g>{angles(92,376,P("M-6,-6 H27 Q26,24 -6,27Z",bord,5))}<path d="M-5,-5 H305 V92 H-5Z" fill="{c}" stroke="{INK}" stroke-width="5"/><path d="M-5,376 H305 V430 H-5Z" fill="{bord}" stroke="{INK}" stroke-width="5"/></g>
<text x="20" y="77" font-size="84" font-weight="800" fill="#fff">{age}</text><g transform="translate(247,47) scale(1.42)">{SYM[f](c)}</g>
<text x="{150+espace/2}" y="408" font-size="{corps}" text-anchor="middle" fill="{"#ead9b3" if sombre else "#241b19"}" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:{espace}px">{titre}</text>''')
