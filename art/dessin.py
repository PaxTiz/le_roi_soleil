# Outils de dessin communs a toutes les images du jeu.
import math
INK="#1c1826"; OR="#ffd98a"
def P(d,f="none",w=5.5,extra=""): return f'<path d="{d}" fill="{f}" stroke="{INK}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round" {extra}/>'
def L(d,w=4.5,c=INK): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>'
def F(d,f,o=1): return f'<path d="{d}" fill="{f}" opacity="{o}"/>'
def C(x,y,r,f,w=5): return f'<circle cx="{x}" cy="{y}" r="{r}" fill="{f}" stroke="{INK}" stroke-width="{w}"/>'
def E(x,y,a,b,f,w=5,rot=0): return f'<ellipse cx="{x}" cy="{y}" rx="{a}" ry="{b}" fill="{f}" stroke="{INK}" stroke-width="{w}" transform="rotate({rot} {x} {y})"/>'
def dot(x,y,r,f=INK): return f'<circle cx="{x}" cy="{y}" r="{r}" fill="{f}"/>'
def clip(d,o):
    clip.n+=1
    return f'<clipPath id="s{clip.n}"><path d="{d}"/></clipPath><g clip-path="url(#s{clip.n})">{o}</g>'
clip.n=0
def shaded(d,f,sh,shape,w=5.5): # une forme et son ombre franche
    return F(d,f)+clip(d,F(shape,sh))+P(d,"none",w)
def ombre(d,f,sh,shape,w=5.5): # la meme, avec les hachures d'une gravure
    return shaded(d,f,sh,shape,w)+f'<g opacity=".38">{clip(d,F(shape,"url(#fin)"))}</g>'
def rayons(cx,cy,n,c,o=.17):
    pts=[(cx+600*math.cos(math.pi*i/n),cy+600*math.sin(math.pi*i/n)) for i in range(2*n)]
    return f'<g opacity="{o}">'+"".join(F(f"M{cx},{cy} L{pts[i][0]:.0f},{pts[i][1]:.0f} L{pts[i+1][0]:.0f},{pts[i+1][1]:.0f}Z",c) for i in range(0,2*n,2))+'</g>'
def nimbe(cx,cy,r): # aureole graduee
    return f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{OR}" opacity=".3"/><g transform="translate({cx},{cy})" opacity=".85" fill="none" stroke="{OR}"><circle r="{r}" stroke-width="3.5"/><circle r="{r-11}" stroke-width="2"/>'+"".join(f'<path transform="rotate({a})" d="M0,{-r} V{-r+11}" stroke-width="2"/>' for a in range(0,360,12))+'</g>'
def T(x,y,s,t,f=INK,a="middle",w=800): return f'<text x="{x}" y="{y}" font-size="{s}" font-weight="{w}" fill="{f}" text-anchor="{a}">{t}</text>'
def fire(x,y,s,r=0): return f'<g transform="translate({x},{y}) rotate({r}) scale({s})">'+P("M-22,0 Q-30,-26 -14,-40 Q-12,-26 -4,-28 Q-10,-54 10,-70 Q8,-48 20,-40 Q24,-34 24,-28 Q34,-12 22,0Z","#f08a24",4)+F("M-11,0 Q-16,-16 -4,-24 Q0,-14 6,-28 Q18,-12 11,0Z","#ffd65a")+'</g>'
