# Les six cartes du menu, dans le cadre des cartes du jeu : un chiffre romain, une scene, et un bandeau vide pour le titre.
import base64
from images import *
VILLAGEOIS=Path(__file__).resolve().parent.parent/"shared/composeResources/files/journey/face.webp"
def image(f,x,y,w,h): return f'<image href="data:image/webp;base64,{base64.b64encode(f.read_bytes()).decode()}" x="{x}" y="{y}" width="{w}" height="{h}"/>'
def lampion(x,y): return L(f"M{x},{y} V{y+58}",9,INK)+L(f"M{x},{y} V{y+58}",4,"#8a5434")+P(f"M{x-10},{y-24} h20 v24 h-20Z","#ffe27f",4)+P(f"M{x-13},{y-24} L{x},{y-36} L{x+13},{y-24}Z","#6b3d22",4)
def aventure(): # les jardins, le chateau peint, et quelqu'un de beaucoup trop content d'y aller
    o='<rect y="50" width="300" height="380" fill="#f09a5a"/>'+F("M0,170 Q150,120 300,170 V300 H0Z","#ffcf86")+rayons(150,214,16,"#fff1c0",.4)+nimbe(150,196,104)
    o+=P("M18,206 H282 V266 H18Z","#f0d6a0",4.5)+P("M12,206 L30,180 H112 V206Z M288,206 L270,180 H188 V206Z","#5b6a94",4.5)+P("M106,186 H194 V266 H106Z","#f7e2b4",4.5)+P("M98,186 L116,152 H184 L202,186Z","#5b6a94",4.5)
    o+="".join(P(f"M{x},220 h13 v26 h-13Z","#a8743f",3) for x in(34,60,84,204,228,254))+"".join(P(f"M{x},202 h13 v30 h-13Z","#a8743f",3) for x in(118,170))
    o+=P("M-10,262 H310 V430 H-10Z","#4c8a3f",5)+L("M30,300 q18,-16 30,0 t30,0 M214,290 q18,-16 30,0 t30,0",3.5,"#7fb866")
    o+=P("M96,430 L122,262 H178 L204,430Z","#c8402f",5)+L("M106,424 L130,266 M194,424 L170,266",3.5,OR)
    return o+lampion(56,316)+lampion(244,316)+image(VILLAGEOIS,54,176,196,220)
def table(): # le Valet attend derriere sa table
    o='<rect y="50" width="300" height="380" fill="#452b41"/>'+rayons(150,180,16,OR,.16)+nimbe(150,176,108)
    o+=f'<g transform="translate(148,168) scale(.7)">{valet("malin")}</g>'
    o+=P("M-10,296 Q150,266 310,296 V430 H-10Z","#8a5434",5.5)+P("M-10,310 Q150,281 310,310 V430 H-10Z","#2f6f6a",5)
    c=lambda x,y,r,f,s:f'<g transform="translate({x},{y}) rotate({r})">'+P("M-19,-25 h38 v50 h-38Z",f,4)+dot(0,0,8,s)+'</g>'
    return o+c(98,326,-14,"#8f2f3c","#e6a92f")+c(204,326,12,"#fff6e0","#c8402f")
PIQUE="M0,-30 Q-30,-4 -28,10 Q-24,26 -6,16 L-12,32 H12 L6,16 Q24,26 28,10 Q30,-4 0,-30Z"; COEUR="M0,30 Q-34,4 -28,-16 Q-16,-32 0,-12 Q16,-32 28,-16 Q34,4 0,30Z"; TREFLE="M0,-30 A14,14 0 0 1 11,-7 A14,14 0 1 1 6,14 L12,32 H-12 L-6,14 A14,14 0 1 1 -11,-7 A14,14 0 0 1 0,-30Z"
def classique(): # trois cartes ordinaires, avec un seul roi
    o='<rect y="50" width="300" height="380" fill="#2f6f6a"/>'+parquet("#7fc0ae",.3)+rayons(150,300,16,"#fff1c0",.14)+nimbe(150,226,122)
    def c(r,t,d,f): return f'<g transform="translate(150,420) rotate({r}) translate(0,-188)">'+P("M-58,-88 Q-58,-98 -48,-98 H48 Q58,-98 58,-88 V88 Q58,98 48,98 H-48 Q-58,98 -58,88Z","#fff6e0",5.5)+T(-34,-58,38,t,f)+f'<g transform="translate(6,16) scale(1.35)">{F(d,f)}</g></g>'
    return o+c(-28,"V",TREFLE,INK)+c(26,"D",COEUR,"#c8402f")+c(-1,"R",PIQUE,INK)
def collection(): # trois cartes epinglees sur le velours, et la loupe pour les regarder de pres
    o='<rect y="50" width="300" height="380" fill="#6e3248"/>'+parquet("#d98aa6",.14)+rayons(150,220,16,"#fff1c0",.16)+nimbe(150,214,116)
    def c(x,y,r,f,fond):
        return f'<g transform="translate({x},{y}) rotate({r})">'+P("M-44,-62 H44 V62 H-44Z",fond,4.5)+P("M-44,-62 H44 V-34 H-44Z",f.COULEUR,4.5)+f'<g transform="translate(26,-48) scale(.42)">{f.SYMBOLE(f.COULEUR)}</g>'+C(0,10,24,f.COULEUR,4)+f'<g transform="translate(0,11) scale(.75)">{f.SYMBOLE(f.COULEUR)}</g>'+C(0,-70,7,"#c8402f",3.5)+dot(-2,-72,2.2,"#fff")+'</g>'
    o+=c(82,214,-12,perruques,"#eeb08a")+c(218,212,11,chevaliers,"#b9cbe0")+c(150,190,-1,marionnettes,"#4d5f8c")
    o+=P("M-10,322 H310 V430 H-10Z","#6b3d22",5)+L("M-10,338 H310",3.5,"#8a5434")
    o+='<g transform="translate(184,262) rotate(-32)">'+P("M-10,52 h20 v76 q0,8 -10,8 q-10,0 -10,-8Z","#8a5434",5)+L("M-10,62 h20 M-10,72 h20",3.5,"#e6a92f")+'</g>'
    o+=C(166,234,58,"#e6a92f",6)+'<circle cx="166" cy="234" r="46" fill="#d6f0f6" fill-opacity=".45" stroke="#1c1826" stroke-width="4"/>'
    o+=f'<g transform="translate(166,236) scale(1.7)">{comediens.SYMBOLE(comediens.COULEUR).replace("#fff","#fff6e0")}</g>'+L("M136,212 Q148,198 166,196",5,"#fff")
    return o
def reglages(): # un cor de chasse qui ne connait pas le mot « moderato »
    o='<rect y="50" width="300" height="380" fill="#34508f"/>'+rayons(120,250,16,"#cfe0ff",.2)+nimbe(146,240,118)
    tube="M58,150 Q34,176 60,204 M60,204 A72,72 0 1 0 128,176 Q88,180 70,160"
    o+=f'<g transform="translate(6,10)">'+P("M172,214 Q222,236 272,204 Q292,268 262,330 Q222,292 168,286Z","#e6a92f",5.5)+E(268,267,17,64,"#b97d1c",5.5,-6)+E(270,267,8,46,"#6b3d22",3,-6)
    o+=L("M180,250 A62,62 0 1 1 118,188 Q82,186 62,150",25)+L("M180,250 A62,62 0 1 1 118,188 Q82,186 62,150",14,"#e6a92f")+L("M168,226 A54,54 0 0 0 118,194",4,"#ffe9a8")+P("M48,138 L74,130 L80,146 L56,156Z","#cfd6da",4.5)
    o+=L("M94,208 Q110,290 150,306",6,"#c8402f")+P("M142,300 L164,300 L160,334 H146Z","#c8402f",4)+'</g>'
    n=lambda x,y,s,r:f'<g transform="translate({x},{y}) rotate({r}) scale({s})">'+L("M0,0 V-46 Q18,-40 20,-22",7)+E(-9,2,13,10,INK,2,-20)+L("M0,-2 V-44",2.5,"#fff6e0")+E(-9,2,8,5.5,"#fff6e0",0,-20)+'</g>'
    return o+n(204,170,1,10)+n(254,150,1.15,18)+n(156,150,.8,-10)
def quitter(): # la sortie des artistes
    o='<rect y="50" width="300" height="380" fill="#7a2230"/>'+"".join(F(f"M{x},50 h26 l4,240 h-34Z","#5d1519",.8) for x in(8,66,124,182,240))+rayons(150,330,16,OR,.22)+nimbe(150,236,104)
    o+=P("M-10,286 H310 V430 H-10Z","#a9683f",5)+"".join(L(f"M{150+(x-150)*.7},288 L{x+(x-150)*.35},430",3.5,"#5a2e1c") for x in(-10,50,110,190,250,310))
    o+=P("M196,322 L282,296 L262,254 L186,296Z","#8a5434",5)+E(140,340,86,28,"#120a1c",5.5)
    jambe=lambda x,r,k:f'<g transform="translate({x},342) rotate({r})">'+P("M-13,6 V-66 H13 V6Z","#7d5a33",5)+P("M-14,-62 V-84 H14 V-62Z","#fff6e0",4.5)+P(f"M-15,-82 V-104 Q-12,-118 {k*14},-116 L{k*42},-112 Q{k*46},-96 {k*16},-92 V-82Z","#4a2c1a",5)+'</g>'
    o+=clip("M-20,0 H320 V340 Q220,372 140,364 Q60,366 40,340 H-20Z",jambe(112,-12,-1)+jambe(166,10,1))
    o+='<g transform="translate(222,150) rotate(24) scale(.8)">'+P("M-74,14 Q-40,-10 0,-8 Q42,-10 76,14 Q40,28 0,28 Q-40,28 -74,14Z","#e2bc62",6)+P("M-38,8 Q-38,-48 0,-50 Q40,-48 40,8 Q0,18 -38,8Z","#f0cf7a",6)+P("M-38,-2 Q0,8 40,-2 V10 Q0,20 -38,10Z","#c8402f",5)+'</g>'
    return o+L("M176,190 l-6,16 M204,204 l-4,18",5,"#fff6e0")
def arcane(n,dessin,c):
    return support("#f4ead3",f'''<g clip-path="url(#cadre)"><g filter="url(#main)">{dessin()}{angles(56,352,P("M-6,-6 H27 Q26,24 -6,27Z","#f4ead3",5))}</g><path d="M-5,-5 H305 V56 H-5Z" fill="{c}" stroke="{INK}" stroke-width="5"/><path d="M-5,352 H305 V430 H-5Z" fill="#f4ead3" stroke="{INK}" stroke-width="5"/></g>
<text x="150" y="42" font-size="38" text-anchor="middle" fill="#fff6e0" style="font-family:Cochin,Georgia,serif;font-weight:700;letter-spacing:4px">{n}</text>''')
MENU=(("I",aventure,"#c8402f"),("II",table,"#34508f"),("III",classique,"#2a5b57"),("IIII",collection,"#a8743f"),("V",reglages,"#6a58b8"),("VI",quitter,"#4a2c3a"))
if __name__=="__main__":
    sortie.joinpath("menu.html").write_text(page(6*LW,LH,"".join(f'<g transform="translate({i*LW+16},16)">{arcane(*m)}</g>' for i,m in enumerate(MENU))))
