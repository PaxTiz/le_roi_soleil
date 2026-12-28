# Les personnages de la carte, exportes en images par ../exporter.sh : le villageois (de face, puis cinq pas vu de dos) et le Valet en buste.
from scene import *
LARG,HAUT_,PIED=240,270,250   # une case, et la ligne ou se posent les pieds
cases=[villageois()]+[villageois(True,k) for k in(-1,-.5,0,.5,1)]+[G(-3,-124,valet(h),.62) for h in("malin","furieux","hilare")]
if __name__=="__main__":
    fini="".join(G(LARG*(i+.5),PIED,c) for i,c in enumerate(cases))
    open(OUT,"w").write(page(LARG*len(cases),HAUT_,fini))
