# Les personnages de la carte, exportes en images par ../exporter.sh : le villageois, de face puis cinq pas vu de dos.
# Le Valet, lui, y est dessine par sa marionnette (desktopApp/src/families/Puppet.kt).
from scene import *
LARG,HAUT_,PIED=240,270,250   # une case, et la ligne ou se posent les pieds
cases=[villageois()]+[villageois(True,k) for k in(-1,-.5,0,.5,1)]
if __name__=="__main__":
    fini="".join(G(LARG*(i+.5),PIED,c) for i,c in enumerate(cases))
    open(OUT,"w").write(page(LARG*len(cases),HAUT_,fini))
