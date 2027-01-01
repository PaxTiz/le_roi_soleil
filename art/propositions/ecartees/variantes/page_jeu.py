# La planche du jeu choisi : python3 page_jeu.py dossier (qui contient deja jeu-famille-age.webp et avant-famille-age.webp).
import sys; from pathlib import Path
from jeu import JEU
from page_variantes_titres import titre
AGES="Bébé","Enfant","Ado","Parent","Grand-parent","Ancêtre"
NOMS={"chevaliers":("Les Chevaliers","#34609f"),"perruques":("Les Perruques","#c8402f"),"comediens":("Les Comédiens","#4c8a3f"),"marionnettes":("Les Marionnettes","#cf7f1f")}
CHANGE=(("perruques",6,"Le Lustre","Même visage que les autres ancêtres, comme demandé. Le lustre et le feu restent. C’est maintenant une femme."),("marionnettes",4,"Les Marmots","Les cheveux de la version C : raie simple et boucles sur les côtés."),
 ("chevaliers",2,"La Trappe","Une fille, avec deux tresses."),("chevaliers",3,"La Mèche","Une fille : la mèche ne suffisait pas, une tresse dépasse aussi."),("perruques",1,"L’Héritière","Un bébé fille : collier de perles et nœud dans la perruque."),
 ("perruques",5,"Le Face-à-main","Un homme, avec une moustache grise. Le chat n’a pas bougé."),("comediens",1,"La Malle","Un bébé fille, avec des couettes sous le chapeau."),("comediens",3,"La Tomate","Une fille, avec deux tresses."),
 ("comediens",4,"Les Rôles","Un père. Il a rasé la moitié de sa moustache pour jouer aussi la princesse."),("comediens",5,"Le Souffleur","Un grand-père, avec les mêmes lunettes et le même trou."))
mot={"F":"Féminin","M":"Masculin"}
fam="".join(f'<section style="--c:{c}"><h2>{n}</h2><div class="six">'+"".join(f'<figure><img src="jeu-{f}-{a+1}.webp" width="498" height="678" alt=""><figcaption><b>{a+1}. {titre(v[0])}</b><small class="{g}">{AGES[a]}, {mot[g].lower()}</small>{v[1]}</figcaption></figure>' for a,(g,v) in enumerate(JEU[f]))+'</div></section>' for f,(n,c) in NOMS.items())
bilan='<table><thead><tr><td></td>'+"".join(f'<th scope="col">{a}</th>' for a in AGES)+'</tr></thead><tbody>'+"".join(f'<tr><th scope="row">{n[4:]}</th>'+"".join(f'<td class="{g}">{g}</td>' for g,_ in JEU[f])+'</tr>' for f,(n,_) in NOMS.items())+'</tbody></table>'
av="".join(f'<article><h3>{t}</h3><div class="duo"><figure><img src="avant-{f}-{a}.webp" width="498" height="678" alt="Avant"><figcaption>Avant</figcaption></figure><figure><img src="jeu-{f}-{a}.webp" width="498" height="678" alt="Après"><figcaption>Après</figcaption></figure></div><p>{d}</p></article>' for f,a,t,d in CHANGE)
Path(sys.argv[1],"index.html").write_text(f'''<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Les quatre familles</title>
<meta name="claude:search" content="Planche de validation d’un jeu de cartes de théâtre : les 24 cartes choisies, quatre familles de six âges (Chevaliers, Perruques, Comédiens, Marionnettes), avec la répartition des personnages féminins et masculins et les dessins modifiés en avant et après. Dessins au trait épais sur fond vert de table de jeu.">
<meta name="viewport" content="width=device-width,initial-scale=1">
<link href="https://fonts.googleapis.com/css2?family=Lexend:wght@400;600;800&family=Sorts+Mill+Goudy&display=swap" rel="stylesheet">
<style>
/* Une table de jeu : le tapis vert, les cartes dessus, et des titres graves comme sur les cartes. */
:root{{color-scheme:dark;--feutre:#24524f;--creux:#1b403e;--encre:#1c1826;--or:#ffd98a;--clair:#eaf1ea;--titre:Cochin,"Sorts Mill Goudy",Georgia,serif}}
*{{box-sizing:border-box;min-width:0}}body{{margin:0;background:var(--feutre);color:var(--clair);font:400 16px/1.5 Lexend,system-ui,sans-serif;overflow-x:clip}}
h1,h2,h3{{font-family:var(--titre);margin:0;line-height:1.1;text-wrap:balance}}h1{{font-size:clamp(34px,5vw,50px)}}h2{{font-size:clamp(28px,4vw,38px);color:var(--or)}}h3{{font-size:23px}}p{{margin:0;max-width:64ch}}
img{{display:block;width:100%;height:auto}}figure{{margin:0;display:grid;gap:10px;align-content:start}}figcaption{{font-size:14px;line-height:1.42}}figcaption b{{display:block;font-size:16px}}
header,section{{max-width:1240px;margin:auto;padding:36px 20px;display:grid;gap:22px}}header{{padding-bottom:8px;gap:12px}}
.six{{display:grid;grid-template-columns:repeat(6,minmax(0,1fr));gap:24px 16px}}small{{display:block;font-size:13px;margin:2px 0 6px}}small.F,small.M{{color:var(--or)}}
.creux{{background:var(--creux)}}.bilan{{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1.5fr);gap:20px 48px;align-items:center}}.bilan div{{display:grid;gap:12px}}
table{{border-collapse:separate;border-spacing:6px;width:100%;font-size:14px}}th{{font-weight:600;text-align:center}}th[scope=row]{{text-align:left}}td{{text-align:center;font-weight:800;font-size:17px;border-radius:8px;padding:9px 0}}td.F{{background:var(--or);color:var(--encre)}}td.M{{background:#3d7470;color:#fff}}
.avant{{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:36px 32px}}article{{display:grid;gap:12px;align-content:start}}.duo{{display:grid;grid-template-columns:1fr 1fr;gap:12px}}.duo figure:first-child img{{opacity:.62}}article p{{font-size:15px}}
@media(max-width:900px){{.six{{grid-template-columns:repeat(3,minmax(0,1fr))}}.bilan{{grid-template-columns:minmax(0,1fr)}}.avant{{grid-template-columns:repeat(2,minmax(0,1fr))}}}}
@media(max-width:600px){{.six{{grid-template-columns:repeat(2,minmax(0,1fr))}}.avant{{grid-template-columns:minmax(0,1fr)}}table{{border-spacing:3px;font-size:11px}}thead th{{writing-mode:vertical-rl;transform:rotate(180deg);text-align:left;margin:auto}}}}
</style></head><body>
<header><h1>Les quatre familles</h1><p>Ta sélection, avec tes deux retouches et une répartition équilibrée : 12 personnages féminins, 12 masculins. Les gags n’ont pas changé.</p></header>
{fam}
<div class="creux"><section class="bilan"><div><h2>La répartition</h2><p>Chaque famille compte trois personnages féminins et trois masculins, et chaque âge deux et deux. Avant, il y en avait 9 et 15, sans aucun bébé ni ado fille.</p></div>{bilan}</section></div>
<section><h2>Ce qui a changé</h2><p>Les deux premières cartes sont tes retouches. Les huit autres servent à l’équilibre.</p><div class="avant">{av}</div></section>
</body></html>''')
