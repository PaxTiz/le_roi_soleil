# Les deux familles cote scene, du bebe a l'ancetre : les Marionnettes (a gaine, comme a la foire) et les Comediens.
# Chaque buste se dessine autour du milieu du visage ; une case de la pyramide mesure 300 x 400.
from familles import *
from roi import feston
TETE,TETE2="#f4cfa9","#d8a478"
def g(x,y,o,s=1,r=0): return f'<g transform="translate({x},{y}) rotate({r}) scale({s})">{o}</g>'
def miroir(f): return f(1)+f'<g transform="scale(-1,1)">{f(-1)}</g>'
def couronne(s=1,r=0): return g(0,0,P("M-54,8 L-62,-46 L-34,-22 L-22,-60 L0,-26 L22,-60 L34,-22 L62,-46 L54,8 Q0,24 -54,8Z","#e6a92f",6/s**.5)+"".join(C(x,y,7,"#c8402f",5) for x,y in((-62,-50),(-22,-64),(22,-64),(62,-50)))+L("M-52,-4 Q0,10 52,-4",5,"#b97d1c"),s,r)
def noeud(x,y,c,s=1): return g(x,y,P("M0,0 L-20,-12 V12Z",c,4)+P("M0,0 L20,-12 V12Z",c,4)+C(0,0,5,c,3.5),s)
def laine(d,c,w=8): return L(d,w+8)+L(d,w,c)
def oeuf(w,h,c=TETE,c2=TETE2,bas=.86): # un visage lisse, sans angle
    d=f"M0,{-h} C{w*.72:.0f},{-h} {w},{-h*.5:.0f} {w},{-h*.02:.0f} C{w},{h*.55:.0f} {w*.6*bas:.0f},{h} 0,{h} C{-w*.6*bas:.0f},{h} {-w},{h*.55:.0f} {-w},{-h*.02:.0f} C{-w},{-h*.5:.0f} {-w*.72:.0f},{-h} 0,{-h}Z"
    return ombre(d,c,c2,f"M{w*1.3},{-h*1.1} V{h*1.1} H0 Q{w*.74},{h*.66} {w*.68},{-h*.05} Q{w*.64},{-h*.7} {w*.26},{-h}Z")
def regard(e,y,r,px,py,c,mi=.35,p=6.5): # des yeux ronds, et des paupieres plus ou moins lourdes
    o=""
    for s in(-1,1):
        x=s*e; o+=E(x,y,r,r*1.08,"#fff",4.5)+dot(x+px,y+py,p)+dot(x+px+p*.35,y+py-p*.35,p*.32,"#fff")
        if mi: o+=clip(f"M{x-r-1},{y-r*1.3} H{x+r+1} V{y-r*1.08+r*2.16*mi:.1f} Q{x},{y-r*1.08+r*2.16*mi-6:.1f} {x-r-1},{y-r*1.08+r*2.16*mi:.1f}Z",E(x,y,r,r*1.08,c,4.5))+L(f"M{x-r*.96:.1f},{y-r*1.08+r*2.16*mi:.1f} Q{x},{y-r*1.08+r*2.16*mi-6:.1f} {x+r*.96:.1f},{y-r*1.08+r*2.16*mi:.1f}",4.5)
    return o
def sourcils(e,y,l,d=0,c=INK,w=6): return L(f"M{-e-l},{y+4} Q{-e},{y-10} {-e+l},{y+d}",w,c)+L(f"M{e-l},{y-2+d} Q{e},{y-15} {e+l},{y}",w,c)
def sourire(y,l=22,c=INK): return L(f"M{-l},{y} Q2,{y+16} {l},{y-4}",5.5,c)+L(f"M{l-5},{y-8} Q{l+4},{y-5} {l+4},{y+3}",4.5,c)

# ------------------------------------------------------------------ les Marionnettes : une tete peinte sur un gant de tissu
def moufle(x,y,r=0,c=TETE): return g(x,y,P("M-13,12 Q-20,-10 -6,-18 Q6,-24 14,-12 Q24,-14 22,-3 Q20,6 13,8 L12,14Z",c,4.5),1,r)
def gaine(c,c2,col,col2,bras=True,motif="",h=210):
    o=""
    if bras: o+=miroir(lambda s:ombre("M30,66 Q70,60 88,26 L112,42 Q100,104 46,122Z",c if s>0 else c2,c2,"M60,110 Q100,90 108,44 L120,60 V130 H50Z",5.5)+P("M82,22 Q90,12 100,18 Q112,20 118,34 Q122,46 112,50 Q100,44 94,36 Q84,32 82,22Z",col,4.5)) # les manches et leurs poignets
    d=f"M-30,48 Q-44,110 -84,{h} H84 Q44,110 30,48Z"
    return o+F(d,c)+clip(d,motif+F(f"M26,40 Q40,120 52,{h} H100 V40Z",c2))+P(d,"none",5.5)+L(f"M-22,96 Q-34,150 -46,{h-6} M4,104 Q6,150 4,{h-6}",3.5,c2)+P("M-40,62 Q-48,46 -30,44 H30 Q48,46 40,62 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,62Z",col,4.5)
def piece(x,y,c,r=0): return g(x,y,P("M-15,-13 H15 V13 H-15Z",c,3.5)+L("M-19,-7 h8 M-19,5 h8 M11,-7 h8 M11,5 h8 M-6,-17 v8 M6,-17 v8 M-6,9 v8 M6,9 v8",3),1,r) # une piece recousue
ORANGE,ORANGE2="#d98a2b","#a9641a"
def marion1(): # le nouveau-ne
    o=gaine(LIN,LIN2,ORANGE,ORANGE2)+moufle(-106,18,-8)+g(104,16,L("M0,10 V-28",9)+L("M0,10 V-28",3.5,"#e6a92f")+C(0,-42,17,"#c8402f",4.5)+L("M-15,-42 H15",4,OR)+noeud(0,-22,"#6a58b8",.6),1,14)+moufle(104,20,8)
    o+="".join(C(66*math.cos(a),-6+66*math.sin(a),15,LIN if math.cos(a)<.35 else LIN2,4.5) for a in[math.pi*(.88+1.24*i/9) for i in range(10)])+oeuf(58,56)+L("M0,-50 Q-12,-40 -2,-32 Q10,-28 8,-40",4.5,"#a8492b")
    return o+joues((-34,18,12),(34,18,12),c="#e2705f",o=.55)+regard(20,-4,15,4,1,TETE,.2)+sourcils(20,-28,10,w=4.5)+C(0,13,5.5,"#e59a7c",3.5)+L("M-14,26 Q0,40 14,26",5)+P("M-5,33 Q0,46 8,32Z","#d4574f",3.5)
def marion2(): # l'infante
    R="#c65a2b"
    o=gaine(ORANGE,ORANGE2,LIN,LIN2)+moufle(-106,18,-8)+moufle(106,20,8)
    def natte(s): return "".join(E(64+i*7,8+i*19,12,13,R if s>0 else "#964019",4.5) for i in range(3))+noeud(84,62,"#6a58b8",.75)+laine("M84,74 l-7,16 M85,74 l1,18 M87,74 l8,15",R,3)
    o+=miroir(natte)+oeuf(60,62)+P("M0,-70 Q-66,-68 -66,-2 Q-54,-20 -46,-34 Q-22,-22 0,-48 Q22,-22 46,-34 Q54,-20 66,-2 Q66,-68 0,-70Z",R,5)+L("M-10,-62 Q-38,-56 -52,-30 M10,-62 Q38,-56 52,-30",3.5,"#964019")+g(0,-70,couronne(.42))
    o+=joues((-36,20,12),(36,20,12),c="#e2705f",o=.55)+"".join(dot(x,y,2.4,"#b9714c") for x,y in((-40,14),(-33,20),(40,14),(33,20)))+regard(21,0,15.5,7,-1,TETE,.12)+sourcils(21,-25,10,w=4.5)
    return o+L("M-4,12 Q0,19 6,13",4.5)+P("M-20,28 Q0,38 20,26 Q18,46 0,47 Q-18,46 -20,28Z","#5c1a22",4.5)+P("M-15,31 Q-4,35 -1,35 V42 Q-12,42 -15,31Z M5,35 Q14,33 17,29 Q15,40 5,42Z","#fff",2.5)
def marion3(): # le Dauphin ; il vient de regarder sous sa robe
    R="#a8322a"
    o=gaine("#6a58b8","#483a86",ORANGE,ORANGE2,motif="".join(F(f"M{x},{y} l6,9 l-6,9 l-6,-9Z",OR) for x,y in((-30,120),(6,138),(-46,166),(-10,178))))+moufle(-106,18,-8)+moufle(106,20,8)
    o+=laine("M-58,-20 Q-74,0 -66,18 M58,-20 Q74,0 66,18 M-52,-34 Q-70,-22 -72,-6 M52,-34 Q70,-22 72,-6",R)+oeuf(60,68)
    o+=regard(22,-2,16,3,8,TETE,.38)+sourcils(22,-28,13,3,w=6.5)+L("M-3,12 Q-10,24 2,25",4.5)+"".join(dot(x,y,3.2,"#d9694f") for x,y in((-42,20),(-35,28),(42,18)))
    o+=laine("M-44,-48 Q-60,-34 -52,-20 M-28,-58 Q-46,-44 -38,-26 M-10,-62 Q-28,-44 -18,-30 M10,-62 Q-4,-50 2,-36 M28,-58 Q20,-46 26,-36 M44,-48 Q46,-36 52,-28",R)+g(20,-66,couronne(.62,14))
    return o+L("M-16,42 Q-2,36 16,44",5.5)
def marion4(): # la Reine, un enfant au bout de chaque main
    B,B2="#e2b45a","#b98733"
    petit=lambda c,c2,r:P("M-15,20 Q-20,44 -28,64 H28 Q20,44 15,20Z",c,4.5)+P("M-16,26 Q-24,16 -12,14 H12 Q24,16 16,26 Q0,34 -16,26Z",LIN,3.5)+g(0,-4,oeuf(25,25),1)+dot(-8,-3,3.6)+dot(9,-3,3.6)+L("M-7,7 Q1,14 9,6",3.5)+laine("M-20,-16 Q-10,-32 0,-22 Q12,-34 21,-15",r,5)
    o=gaine("#c8402f","#8f2620",LIN,LIN2)+g(-108,-6,petit("#6a58b8","#483a86","#a8322a"),.95,-7)+g(108,-4,petit(ORANGE,ORANGE2,"#c65a2b"),.95,7)
    o+=ombre(feston([(0,-150),(-34,-148),(-56,-124),(-66,-92),(-70,-58),(-68,-24),(-60,2)]+[(0,0)]+[(60,2),(68,-24),(70,-58),(66,-92),(56,-124),(34,-148)],.28),B,B2,"M26,-180 Q60,-60 30,20 H110 V-180Z",5.5)+L("M-36,-112 Q0,-136 36,-112 M-44,-86 Q0,-110 44,-86",4,B2)+oeuf(56,66)+P("M0,-72 Q-60,-70 -60,-10 Q-42,-46 0,-50 Q42,-46 60,-10 Q60,-70 0,-72Z",B,5)+g(0,-148,couronne(.66))
    o+=joues((-34,20,12),(34,20,12),c="#d9503f",o=.6)+regard(21,-2,15.5,6,0,TETE,.4)+sourcils(21,-28,11,w=4.5)+L("M-36,-4 l-9,-5 M36,-5 l9,-5",4)+L("M2,8 Q-5,20 4,21",4.5)+dot(32,34,3)
    return o+P("M-15,36 Q-6,30 0,34 Q6,30 15,35 Q10,46 0,46 Q-10,46 -15,36Z","#c8384a",4)+L("M-13,37 Q0,41 14,35",3)
def marion5(): # la Reine mere, qui connait la piece par coeur
    G1,G2="#d3cfc8","#a39e95"
    o=gaine("#7a4a6a","#563249",ORANGE,ORANGE2)+moufle(-106,18,-8)+piece(-34,150,"#c8953f",-8)
    o+=C(0,-88,30,G1,5)+L("M-20,-94 Q0,-110 20,-94 M-24,-80 Q0,-96 24,-80",3.5,G2)+oeuf(58,64)+P("M0,-72 Q-66,-70 -64,2 Q-50,-36 0,-44 Q50,-36 64,2 Q66,-70 0,-72Z",G1,5)+L("M-10,-62 Q-42,-54 -54,-22 M10,-62 Q42,-54 54,-22",3.5,G2)
    o+=joues((-36,26,11),(36,26,11),c="#e2705f",o=.5)+regard(22,2,16,5,2,TETE,.3)
    for s in(-1,1): o+=f'<circle cx="{s*22}" cy="2" r="21" fill="none" stroke="{INK}" stroke-width="10"/><circle cx="{s*22}" cy="2" r="21" fill="none" stroke="#e6a92f" stroke-width="4.5"/>'
    o+=sourcils(23,-28,11,c="#8d877a",w=5)+L("M0,14 Q-8,26 2,27",4.5)+sourire(40,18)+L("M-46,34 q4,6 0,10 M46,34 q-4,6 0,10",3,TETE2)
    baton=P("M-8,40 L-10,-84 Q0,-94 10,-84 L8,40Z","#a9683f",4.5)+L("M-3,-76 V-20",3,"#c98a55")
    return o+g(106,10,baton,1,16)+moufle(106,20,8)
def marion6(): # le vieux Roi, recousu quarante fois
    B,B2="#f5f1e6","#cdc6b5"
    o=gaine("#8f2f3c","#661f2b",LIN,LIN2,motif="")+moufle(-106,18,-8)+moufle(106,20,8)
    o+=laine("M-54,-34 Q-82,-16 -70,6 Q-84,24 -72,44 M54,-34 Q82,-16 70,6 Q84,24 72,44 M-50,-14 Q-68,4 -60,28 M50,-14 Q68,4 60,28",B,11)
    o+=oeuf(58,66,"#ecc39c","#c9966b")+g(0,-54,couronne(.98))
    barbe=feston([(0,26),(-32,18),(-54,26),(-60,58),(-54,92),(-38,122),(-16,142),(0,152),(16,142),(38,122),(54,92),(60,58),(54,26),(32,18)],.24)
    o+=ombre(barbe,B,B2,"M22,10 Q40,90 0,170 H80 V10Z",5)+L("M-30,64 Q-34,92 -22,114 M0,70 V128 M30,64 Q34,92 22,114",3.5,B2)
    o+=regard(21,-4,15.5,6,1,"#ecc39c",.48)+L("M-40,-26 Q-24,-42 -6,-28 M6,-30 Q24,-46 42,-28",13)+L("M-40,-26 Q-24,-42 -6,-28 M6,-30 Q24,-46 42,-28",7,B)+L("M-2,6 Q-11,20 1,22",5)
    o+=P("M0,28 Q-22,14 -42,32 Q-50,38 -52,28 Q-36,8 0,20 Q36,8 52,28 Q50,38 42,32 Q22,14 0,28Z",B,4.5)+L("M-15,42 Q0,54 17,40",5)
    return o+g(-82,72,piece(0,0,"#6a58b8",-24),.72)+g(84,74,piece(0,0,"#4c8a3f",20),.72)+L("M112,46 q20,12 8,28 q-16,14 4,26 q14,10 2,24",6.5)+L("M112,46 q20,12 8,28 q-16,14 4,26 q14,10 2,24",3,"#f4ead3") # le fil qu'il ne faut pas tirer

# ------------------------------------------------------------------ les Comediens : une famille de la balle
V,V2="#4c8a3f","#34632b"
def cou(c=PEAU2): return P("M-20,40 H20 V84 H-20Z",c,5)
def buste(c,c2,w=78,y=70): return ombre(f"M{-w},220 Q{-w-4},{y+28} {-w*.5},{y} H{w*.5} Q{w+4},{y+28} {w},220Z",c,c2,f"M{w*.46},{y-10} H{w*1.4} V220 H{w*.24} Q{w*.66},{y+50} {w*.46},{y-10}Z")
def plume(x,y,c,c2,s=1,r=0): return g(x,y,P("M0,0 Q-22,-40 -4,-66 Q14,-90 40,-78 Q30,-66 38,-58 Q24,-54 30,-44 Q16,-38 18,-28 Q8,-20 8,0Z",c,5)+L("M2,-6 Q-4,-44 22,-68",3.5,c2),s,r)
def comedien1(fille=False): # ne dans la malle aux costumes
    o=P("M-112,40 L-100,-84 Q0,-112 100,-84 L112,40Z","#8a5434",5.5)+P("M-94,34 L-84,-70 Q0,-94 84,-70 L94,34Z","#8f2f3c",4.5)+L("M-60,-100 L-66,36 M60,-100 L66,36",5,"#e6a92f")
    if fille: o+=miroir(lambda s:P("M44,-4 Q78,-22 92,2 Q82,0 86,14 Q74,8 72,24 Q58,14 46,16Z","#c65a2b" if s>0 else "#964019",4.5)+noeud(56,4,"#e889a8",.8))
    o+=oeuf(54,54,PEAU,PEAU2)+joues((-34,16,12),(34,16,12))+regard(20,-2,16,5,1,PEAU,0,7.5)+L("M-4,14 Q0,20 5,14",4)+P("M-20,22 Q0,32 21,20 Q18,40 0,41 Q-17,40 -20,22Z","#5c1a22",4.5)+P("M-5,28 v8 h10 v-9Z","#fff",3)
    o+=plume(34,-44,"#c8402f","#8f2620",.95,18)+P("M-44,-34 Q-44,-82 2,-84 Q46,-82 46,-36Z",V,5.5)+P("M-45,-42 Q0,-56 46,-44 V-32 Q0,-44 -46,-30Z","#e6a92f",4)+P("M-84,-18 Q-58,-44 0,-42 Q62,-44 86,-26 Q66,-20 50,-22 Q0,-34 -48,-18 Q-70,-10 -84,-18Z",V2,5.5)
    o+=P("M-96,64 Q-104,38 -74,40 Q-60,26 -42,40 Q-22,32 -14,52 L-20,90 H-96Z",ORANGE,5)+P("M96,64 Q104,36 72,40 Q52,28 36,44 Q18,38 10,54 L20,90 H96Z","#6a58b8",5)+P("M-30,58 Q-10,40 8,54 Q24,42 36,62 L30,90 H-30Z",LIN,4.5)
    o+=ombre("M-118,74 H118 L108,220 H-108Z","#a9683f","#7c4a2b","M70,60 H130 V230 H50Z",5.5)+P("M-122,66 H122 V86 H-122Z","#8a5434",5)+L("M-66,88 V216 M66,88 V216",9)+L("M-66,88 V216 M66,88 V216",3.5,"#e6a92f")
    return o+P("M-17,76 H17 V112 Q0,126 -17,112Z","#e6a92f",4.5)+dot(0,96,5)+P("M-58,64 Q-64,46 -48,46 Q-36,44 -34,58 L-36,74 H-54Z",PEAU,4.5)+P("M58,64 Q64,46 48,46 Q36,44 34,58 L36,74 H54Z",PEAU,4.5)
def comedien2(): # il joue l'arbre
    A,A2="#6aa84f","#478034"
    o=P("M-46,60 Q-36,130 -58,220 H58 Q36,130 46,60Z","#a9683f",5.5)+L("M-18,110 Q-12,160 -24,214 M16,104 Q12,160 22,214",4,"#7c4a2b")
    o+=L("M-40,104 Q-84,100 -98,58",26)+L("M-40,104 Q-84,100 -98,58",15,"#a9683f")+L("M40,104 Q84,100 98,58",26)+L("M40,104 Q84,100 98,58",15,"#7c4a2b")
    o+=E(-100,40,25,21,A,5)+E(102,40,25,21,A2,5)
    o+=ombre(feston([(0,-118),(-46,-112),(-82,-82),(-98,-38),(-92,8),(-66,46),(-26,66),(26,66),(66,46),(92,8),(98,-38),(82,-82),(46,-112)],.34),A,A2,"M40,-150 Q90,-20 30,90 H150 V-150Z",6)+L("M-70,-60 q10,-12 20,0 M48,-84 q10,-12 20,0 M-76,14 q10,-12 20,0",4,A2)
    o+="".join(C(x,y,11,"#c8402f",4.5)+L(f"M{x},{y-11} q2,-8 8,-9",3.5) for x,y in((-64,-26),(70,-44),(60,26),(-20,-92)))
    return o+oeuf(50,52,PEAU,PEAU2)+joues((-32,16,11),(32,16,11))+regard(18,-6,15,6,-1,PEAU,0,7)+sourcils(18,-31,10,w=5)+L("M-4,9 Q0,15 5,9",4)+P("M-21,20 Q0,30 22,17 Q20,39 0,40 Q-19,39 -21,20Z","#5c1a22",4.5)+P("M-17,23 Q0,31 18,20 L16,28 Q0,37 -14,30Z","#fff",2.5)+F("M2,28 h8 v6 h-8Z","#5c1a22")
def comedien3(): # la tragedie ? quelle barbe
    o=cou()+buste("#8f2f3c","#661f2b",80)+P("M-62,80 Q-30,62 0,84 Q30,62 62,80 Q70,104 48,110 Q0,90 -48,110 Q-70,104 -62,80Z",LIN,5)+"".join(F(f"M{x},{y} l4,8 l-4,6 l-4,-6Z",INK) for x,y in((-42,82),(-20,84),(20,84),(42,82)))
    cv="M-58,-16 Q-70,-76 -14,-82 Q18,-96 44,-74 Q68,-58 58,-12"
    o+=P(cv+" Q0,-60 -58,-16Z","#3a2a3a",5.5)+miroir(lambda s:E(60,6,9,13,PEAU if s>0 else PEAU2,4.5))+oeuf(58,70,PEAU,PEAU2)+P("M-58,-10 Q-66,-74 -10,-76 Q34,-84 56,-36 Q60,-20 57,-10 Q50,-38 24,-40 Q-2,-30 -18,-44 Q-46,-36 -58,-10Z","#3a2a3a",5)
    o+=regard(22,-4,17,2,-9,PEAU,.32,7)+sourcils(22,-32,12,2)+L("M-2,8 Q-12,24 0,26",5)+"".join(dot(x,y,3.2,"#d9694f") for x,y in((-42,18),(44,14),(38,24)))+L("M-16,44 Q2,38 16,46",5.5)
    # la fausse barbe ne tient plus que d'un cote
    b=ombre("M-34,0 Q-40,40 -24,66 Q-8,92 4,112 Q16,90 30,64 Q44,38 36,0 Q18,14 0,12 Q-18,14 -34,0Z","#f5f1e6","#cdc6b5","M12,-10 Q26,50 2,120 H60 V-10Z",5)+L("M-18,34 Q-16,56 -6,76 M2,34 V88 M20,34 Q18,56 10,76",3.5,"#cdc6b5")
    b+=P("M-15,18 Q1,26 17,17 Q14,32 1,32 Q-12,32 -15,18Z","#8f2f3c",4)+P("M1,8 Q-16,-8 -36,4 Q-50,10 -56,-2 Q-42,-24 1,-8 Q42,-24 58,-2 Q52,10 38,4 Q18,-8 1,8Z","#f5f1e6",4.5)
    o+=L("M62,2 Q76,16 68,34",3.5,"#7c4a2b")+g(58,46,b,.92,-30)+L("M108,18 q14,-2 16,10 q0,8 -8,8",3.5,"#7c4a2b")
    return o+g(-4,-70,couronne(.9,-10))
def comedien4(): # toute la distribution, a elle seule
    o=cou()+buste(V,V2,80)+P("M-46,76 Q0,112 46,76 L38,66 H-38Z",LIN,5)+miroir(lambda s:"".join(C(62-i*2,2+i*24,15-i,"#7a4326" if s>0 else "#54290f",4.5) for i in range(3)))
    o+=oeuf(56,66,PEAU,PEAU2)+P("M0,-66 Q-62,-66 -62,-4 Q-46,-40 0,-44 Q46,-40 62,-4 Q62,-66 0,-66Z","#7a4326",5)
    o+=joues((-35,20,12),(35,20,12))+regard(21,0,16,6,0,PEAU,.1,7)+sourcils(21,-26,11,w=5)+L("M0,10 Q-8,22 3,23",4.5)+P("M-23,34 Q0,44 25,31 Q22,53 0,54 Q-20,53 -23,34Z","#5c1a22",4.5)+P("M-19,37 Q0,45 21,34 L19,42 Q0,51 -16,44Z","#fff",2.5)
    o+=P("M2,29 Q20,19 36,30 Q46,35 50,26 Q46,42 32,39 Q16,35 2,34Z","#3a2a3a",3.5) # la moitie d'une moustache
    # les chapeaux, du valet au roi
    o+=P("M-76,-44 Q-40,-62 0,-60 Q40,-62 76,-44 Q62,-30 46,-38 Q0,-50 -46,-38 Q-62,-30 -76,-44Z","#3a4f86",5)+P("M-46,-50 Q-44,-82 0,-84 Q44,-82 46,-50 Q0,-62 -46,-50Z","#3a4f86",5)+L("M-44,-56 Q0,-68 44,-56",4,"#e6a92f")
    o+=P("M-50,-80 Q-54,-108 -36,-112 Q0,-124 36,-112 Q54,-108 50,-80 Q0,-94 -50,-80Z",LIN,5)+L("M-28,-112 l-3,24 M0,-116 V-90 M28,-112 l3,24",3.5,LIN2)+noeud(0,-86,"#e889a8",.9)
    o+=P("M-38,-108 Q-38,-146 0,-148 Q38,-146 38,-108 Q0,-120 -38,-108Z",ACIER,5)+L("M0,-146 V-118 M-24,-124 H-8 M8,-124 H24",4)+plume(8,-142,"#c8402f","#8f2620",.62,30)
    return o+g(-6,-146,couronne(.58,-9))
def comedien5(): # la souffleuse, dans son trou
    G1,G2="#d3cfc8","#a39e95"
    o=ombre("M-122,96 Q-126,-108 0,-112 Q126,-108 122,96Z","#a9683f","#7c4a2b","M60,-120 Q100,0 90,110 H140 V-120Z",6)+L("M0,-110 V-70 M-62,-90 L-44,-52 M62,-90 L44,-52 M-106,-32 L-84,-10 M106,-32 L84,-10",4,"#7c4a2b")+P("M-98,100 Q-102,-76 0,-80 Q102,-76 98,100Z","#2b2030",5)
    o+=buste("#7a4a6a","#563249",66,62)+P("M-40,68 Q0,96 40,68 L32,56 H-32Z",LIN,4.5)+C(-4,-64,22,G1,4.5)+miroir(lambda s:E(55,8,8,12,PEAU if s>0 else PEAU2,4))+oeuf(52,60,PEAU,PEAU2)+P("M0,-66 Q-60,-64 -58,4 Q-44,-34 0,-40 Q44,-34 58,4 Q60,-64 0,-66Z",G1,5)+L("M-10,-56 Q-38,-48 -48,-20 M10,-56 Q38,-48 48,-20",3.5,G2)
    o+=joues((-33,24,11),(33,24,11))+regard(20,2,15,-4,3,PEAU,.25,6.5)
    for s in(-1,1): o+=f'<circle cx="{s*20}" cy="2" r="19.5" fill="none" stroke="{INK}" stroke-width="9.5"/><circle cx="{s*20}" cy="2" r="19.5" fill="none" stroke="#e6a92f" stroke-width="4.5"/>'
    o+=sourcils(21,-26,10,c="#8d877a",w=5)+L("M0,12 Q-8,24 2,25",4.5)+E(4,40,8,7,"#5c1a22",4.5)
    # la main en porte-voix, et le texte
    o+=P("M30,62 Q22,44 32,32 Q40,20 50,26 Q60,24 60,36 Q68,42 62,52 Q62,68 48,72Z",PEAU,4.5)+L("M34,38 Q40,44 38,54 M48,30 Q52,40 49,50",3)
    o+=P("M-2,112 Q-50,86 -112,100 L-104,156 Q-46,142 0,166 Q46,142 104,156 L112,100 Q50,86 -2,112Z","#fff6e0",5)+L("M0,112 V164",4.5)+L("M-88,112 Q-50,104 -16,120 M-84,126 Q-50,118 -16,134 M88,112 Q50,104 16,120 M84,126 Q50,118 16,134",3.5,"#a8916a")
    return o+P("M-132,148 H132 V230 H-132Z","#8a5434",5.5)+L("M-128,162 H128",4,"#e6a92f")
def comedien6(): # il meurt depuis le deuxieme acte
    B,B2="#f5f1e6","#cdc6b5"; c,c2="#eec19a","#c9946a"
    o=P("M-20,40 H20 V84 H-20Z",c2,5)+buste(LIN,LIN2,82)+P("M-66,86 Q-10,120 76,92 L82,138 Q6,160 -44,220 H-84Z",V,5.5)+L("M-48,112 Q0,134 64,116 M-62,142 Q-34,150 -10,160",4,V2)
    o+=miroir(lambda s:E(60,4,9,14,c if s>0 else c2,4.5))+oeuf(58,70,c,c2)
    for s in(-1,1): o+=f'<g transform="scale({s},1)">'+"".join(g(x,y,P("M0,-15 Q10,0 0,13 Q-10,0 0,-15Z","#e6a92f" if s<0 else "#b97d1c",4),1,r) for x,y,r in((60,-22,-8),(54,-44,18),(38,-60,42),(18,-69,66)))+'</g>'
    o+=L("M-28,-44 Q0,-52 26,-45",3.5,c2)+joues((-37,20,11),(37,20,11))
    # un oeil ferme, l'autre qui verifie que le public regarde
    o+=L("M-38,-2 Q-22,8 -6,-2",6)+E(23,-4,16,17,"#fff",4.5)+dot(31,-2,7)+dot(33.5,-4.5,2.3,"#fff")+L("M-42,-22 Q-24,-40 -4,-34 M6,-34 Q26,-48 44,-28",12.5)+L("M-42,-22 Q-24,-40 -4,-34 M6,-34 Q26,-48 44,-28",6.5,B)+L("M0,6 Q-10,22 2,24",5)
    barbe=feston([(0,40),(-28,34),(-46,42),(-46,70),(-32,92),(-12,106),(10,106),(30,92),(46,70),(46,42),(28,34)],.24)
    o+=ombre(barbe,B,B2,"M20,20 Q34,70 0,120 H70 V20Z",5)+P("M-18,42 Q0,48 20,40 Q16,60 1,60 Q-14,60 -18,42Z","#5c1a22",4.5)+P("M0,34 Q-20,22 -38,38 Q-46,42 -46,32 Q-30,16 0,27 Q30,16 46,32 Q46,42 38,38 Q20,22 0,34Z",B,4.5)
    # la dague de theatre, coincee sous le bras, et la main sur le front
    o+=g(56,122,P("M-7,-6 L-5,36 H5 L7,-6Z","#cdd6de",4)+P("M-24,-16 H24 V-4 H-24Z","#e6a92f",4.5)+P("M-7,-46 H7 V-16 H-7Z","#8a5434",4.5)+C(0,-52,9,"#c8402f",4.5),1,26)
    o+=ombre("M-74,120 Q-136,70 -104,-18 L-74,-10 Q-92,58 -44,92Z",LIN,LIN2,"M-90,110 Q-110,40 -84,-16 L-60,-10 V120Z",5.5)
    return o+g(-74,-34,P("M-26,22 Q-34,2 -18,-10 L14,-26 Q28,-30 28,-20 Q40,-20 34,-9 Q42,-2 32,4 Q34,14 20,16 L-4,26 Q-18,32 -26,22Z",c,5)+L("M28,-20 L12,-12 M34,-9 L15,-2 M32,4 L16,8",3.5),.95)

MARIONNETTES=(marion1,marion2,marion3,marion4,marion5,marion6); COMEDIENS=(comedien1,comedien2,comedien3,comedien4,comedien5,comedien6)
MESURES={"marionnette":((.8,262),(.88,248),(.96,236),(.96,250),(.97,242),(1.04,232)),"comedien":((.8,258),(.86,248),(.97,250),(.98,256),(.98,244),(1.02,240))} # la pyramide : les petits sont petits
def pyramide(n,f,fond,rayon):
    o=f'<rect width="1800" height="400" fill="{fond}"/><g transform="translate(900,420) scale(2.2) translate(-900,-420)">{rayons(900,420,24,rayon,.13)}</g>'
    for i,d in enumerate(f): k,y=MESURES[n][i]; o+=f'<svg x="{i*300}" width="300" height="400"><g filter="url(#main)">{g(150,y,d(),k)}</g></svg>'
    return o

# ------------------------------------------------------------------ dans le cadre des cartes : des esquisses
RIDEAU="".join(f'<g transform="{t}">'+P("M-10,80 H34 Q32,240 4,360 H-10Z","#8f2f3c",5)+L("M10,84 Q10,220 -4,330",4,"#5d1f2a")+'</g>' for t in("","translate(300,0) scale(-1,1)"))
LAMBREQUIN=P("M-10,80 H310 V116 "+" ".join(f"Q{310-i*40-20},{146} {310-i*40-40},116" for i in range(8))+"Z","#c8402f",5)+L("M-10,112 "+" ".join(f"Q{-10+i*40+20},{140} {-10+i*40+40},112" for i in range(8)),4,"#e6a92f") # le haut du castelet
TABLETTE=P("M-10,352 H310 V430 H-10Z","#a9683f",5)+L("M-10,364 H310",4,"#e6a92f")
SYM["marionnette"]=lambda h:f'<circle cy="-13" r="11.5" fill="#fff"/><path d="M-6,-1 H6 L9,4 L22,-9 Q28,-10 27,-3 L13,12 L17,25 H-17 L-13,12 L-27,-3 Q-28,-10 -22,-9 L-9,4Z" fill="#fff" stroke="#fff" stroke-width="2" stroke-linejoin="round"/><circle cx="-4" cy="-14" r="2.2" fill="{h}"/><circle cx="4" cy="-14" r="2.2" fill="{h}"/><path d="M-4,-8.5 Q0,-5 4,-8.5" stroke="{h}" stroke-width="2.2" fill="none" stroke-linecap="round"/>'
SYM["comedien"]=lambda h:f'<path d="M-22,-21 Q0,-13 22,-21 Q26,8 14,19 Q0,30 -14,19 Q-26,8 -22,-21Z" fill="#fff"/><path d="M-14,-5 Q-9,-12 -4,-5 M4,-5 Q9,-12 14,-5" stroke="{h}" stroke-width="3.8" fill="none" stroke-linecap="round"/><path d="M-12,4 Q0,9 12,4 Q9,18 0,18 Q-9,18 -12,4Z" fill="{h}"/>'
COULEUR.update({"marionnette":"#cf7f1f","comedien":"#4c8a3f"})
POSES={"marionnette":((1.02,246),(1.02,246),(1,250),(.8,292),(.98,252),(.86,262)),"comedien":((.98,236),(.98,238),(.98,262),(.86,286),(.94,232),(.98,240))}
TITRES={"marionnette":("LE HOCHET","LES COULISSES","LA MAIN","LES MARMOTS","LE BÂTON","LE FIL"),"comedien":("LA MALLE","L’ARBRE","LA BARBE","LES RÔLES","LA SOUFFLEUSE","L’AGONIE")}
def esquisse(f,age):
    k,y=POSES[f][age-1]; d=(MARIONNETTES if f=="marionnette" else COMEDIENS)[age-1]
    def dessin():
        if f=="marionnette": return ciel("#4d5f8c","#dfe6ff",150,250,.16)+nimbe(150,240,106)+g(150,y,d(),k)+LAMBREQUIN
        return ciel("#6b3348","#ffb0a0",150,250,.16)+nimbe(150,240,112)+RIDEAU+g(150,y,d(),k)
    return proposition(f,age,dessin,TITRES[f][age-1],0)
