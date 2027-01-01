# La planche a cliquer : python3 page_variantes.py dossier (qui contient deja les images famille-age-lettre.webp).
import sys,json; from pathlib import Path
from variantes import toutes
AGES="Bébé","Enfant","Ado","Parent","Grand-parent","Ancêtre"; VERBES="appelle","se faufile","désobéit","porte","devine","impose"
FAM=(("chevaliers","Les Chevaliers","#34609f","L’armure est trop grande, puis à la bonne taille, puis rouillée.","abbacc"),
 ("perruques","Les Perruques","#c8402f","Une famille de nobles. Plus on est vieux, plus la coiffure est haute.","abaaaa"),
 ("comediens","Les Comédiens","#4c8a3f","Une famille de théâtre ambulant. L’âge se lit au rôle que chacun joue.","cacaab"),
 ("marionnettes","Les Marionnettes","#cf7f1f","La famille royale en caricature, sur la scène d’un castelet.","acbaba"))
CAMPS=(("Côté cour",FAM[:2]),("Côté scène",FAM[2:]))
from page_variantes_titres import titre
def famille(k,nom,c,idee,choix):
    o=f'<section class="fam" style="--c:{c}"><header><h2>{nom}</h2><p>{idee}</p></header><div class="ages">'
    for a,vs in enumerate(toutes(k)):
        o+=f'<div class="age" id="{k}-{a+1}"><h3><span>{a+1}</span>{AGES[a]} <small>{VERBES[a]}</small></h3><div class="trois">'
        for i,(t,h,*_) in enumerate(vs):
            l="abc"[i]; o+=f'<button type="button" id="b-{k}-{a+1}-{l}" data-c="{k}-{a+1}" data-v="{l}" aria-pressed="{str(l==choix[a]).lower()}"><img src="{k}-{a+1}-{l}.webp" width="498" height="678" loading="lazy" alt=""><b>{l.upper()}. {titre(t)}</b><span>{h}</span></button>'
        o+='</div></div>'
    return o+'</div></section>'
apercu="".join(f'<div class="camp"><h2>{n}</h2><div class="rang">'+"".join(f'<a href="#{k}-{a+1}"><img id="r-{k}-{a+1}" src="{k}-{a+1}-{c[a]}.webp" width="498" height="678" alt="{nom}, {AGES[a]}"></a>' for k,nom,_,_,c in fs for a in range(6))+'</div></div>' for n,fs in CAMPS)
depart={f"{k}-{a+1}":c[a] for k,_,_,_,c in FAM for a in range(6)}; noms={k:nom[4:] for k,nom,*_ in FAM}
html=f'''<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Les quatre familles</title>
<meta name="claude:search" content="Planche de choix pour un jeu de cartes de théâtre : quatre familles de six âges (Chevaliers, Perruques, Comédiens, Marionnettes), avec trois dessins par carte. On clique sur ses préférés, le jeu composé se met à jour en haut de la page, puis on copie sa sélection. Dessins au trait épais sur fond vert de table de jeu.">
<meta name="viewport" content="width=device-width,initial-scale=1">
<link href="https://fonts.googleapis.com/css2?family=Lexend:wght@400;600;800&family=Sorts+Mill+Goudy&display=swap" rel="stylesheet">
<style>
/* Une table de jeu : le tapis vert, les cartes dessus, et des titres graves comme sur les cartes. */
:root{{color-scheme:dark;--feutre:#24524f;--creux:#1b403e;--encre:#1c1826;--or:#ffd98a;--clair:#eaf1ea;--titre:Cochin,"Sorts Mill Goudy",Georgia,serif}}
*{{box-sizing:border-box;min-width:0}}html{{scroll-padding-top:24px}}body{{margin:0;background:var(--feutre);color:var(--clair);font:400 16px/1.5 Lexend,system-ui,sans-serif;overflow-x:clip}}
h1,h2{{font-family:var(--titre);margin:0;line-height:1.08;text-wrap:balance}}h1{{font-size:clamp(34px,5vw,50px)}}h2{{font-size:clamp(28px,4vw,38px);color:var(--or)}}h3{{margin:0;font-size:18px;font-weight:800;display:flex;align-items:center;gap:10px}}p{{margin:0;max-width:64ch}}
img{{display:block;width:100%;height:auto}}.dedans,.fam{{max-width:1240px;margin:auto;padding:40px 20px}}
.table{{background:var(--creux)}}.table .dedans{{display:grid;gap:24px}}.tete{{display:flex;flex-wrap:wrap;gap:20px 40px;justify-content:space-between;align-items:end}}.tete>div{{display:grid;gap:10px}}
.camp{{display:grid;gap:10px}}.camp h2{{font-size:24px}}.rang{{display:grid;grid-template-columns:repeat(12,minmax(0,1fr));gap:8px}}.rang a{{border-radius:8px}}.rang a:nth-child(7){{margin-left:0}}
.fam{{display:grid;gap:28px}}.fam header{{display:grid;gap:8px}}.ages{{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:40px 36px}}.age{{display:grid;gap:14px;align-content:start}}
h3 span{{width:32px;height:32px;border-radius:8px;background:var(--c);color:#fff;display:grid;place-items:center;border:2.5px solid var(--encre)}}h3 small{{font-size:14px;font-weight:400;opacity:.8}}
.trois{{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:10px}}
button{{font:inherit;color:inherit;cursor:pointer}}.trois button{{background:none;border:0;border-radius:14px;padding:8px;text-align:left;display:flex;flex-direction:column;gap:8px;position:relative}}
.trois b{{font-size:15px;line-height:1.25}}.trois span{{font-size:13.5px;line-height:1.42}}.trois button:hover{{background:#ffffff14}}
.trois [aria-pressed=true]{{background:var(--or);color:var(--encre)}}.trois [aria-pressed=true]:hover{{background:var(--or)}}
.copie{{background:var(--or);color:var(--encre);font-weight:800;border:3px solid var(--encre);border-radius:12px;padding:12px 20px;min-height:48px}}.texte{{background:var(--creux);border-radius:12px;padding:16px 18px;white-space:pre-line;user-select:all;justify-self:start}}
:focus-visible{{outline:3px solid #fff;outline-offset:2px}}
@media(max-width:900px){{.ages{{grid-template-columns:minmax(0,1fr)}}}}
@media(max-width:640px){{.rang{{grid-template-columns:repeat(6,minmax(0,1fr));gap:6px}}.trois{{display:flex;overflow-x:auto;scroll-snap-type:x mandatory;margin-inline:-20px;padding-inline:20px;scroll-padding-inline:20px}}.trois button{{flex:0 0 62%;scroll-snap-align:start}}}}
</style></head><body>
<div class="table"><div class="dedans"><div class="tete"><div><h1>Les quatre familles</h1><p>Trois dessins par carte. Clique sur tes préférés plus bas : ils prennent leur place ici. J’ai déjà posé les miens.</p></div><button class="copie" type="button">Copier ma sélection</button></div>{apercu}</div></div>
{"".join(famille(*f) for _,fs in CAMPS for f in fs)}
<div class="table"><div class="dedans"><h2>Ta sélection</h2><p>Copie-la dans la conversation. Tu peux aussi mélanger, par exemple « le 3A avec le chapeau du 3C ».</p><div class="texte" id="texte"></div><div><button class="copie" type="button">Copier ma sélection</button></div></div></div>
<script>{{
const depart={json.dumps(depart)},noms={json.dumps(noms,ensure_ascii=False)},cle="familles-choix-1";
const choix={{...depart}};
try{{const s=JSON.parse(localStorage.getItem(cle)||"{{}}");for(const k in depart)if("abc".includes(s[k]||"-"))choix[k]=s[k]}}catch{{}}
const texte=()=>Object.entries(noms).map(([f,n])=>n+" : "+[1,2,3,4,5,6].map(a=>a+choix[f+"-"+a].toUpperCase()).join(" ")).join("\\n");
const montre=()=>{{
  for(const b of document.querySelectorAll(".trois button"))b.setAttribute("aria-pressed",choix[b.dataset.c]===b.dataset.v);
  for(const k in choix)document.getElementById("r-"+k).src=k+"-"+choix[k]+".webp";
  document.getElementById("texte").textContent=texte();
}};
document.addEventListener("click",async e=>{{
  const b=e.target.closest("button");if(!b)return;
  if(b.dataset.c){{choix[b.dataset.c]=b.dataset.v;try{{localStorage.setItem(cle,JSON.stringify(choix))}}catch{{}}montre();return}}
  let mot="Copié";try{{await navigator.clipboard.writeText(texte())}}catch{{mot="Sélectionne le texte en bas de page"}}
  b.textContent=mot;setTimeout(()=>b.textContent="Copier ma sélection",2200);
}});
montre();
}}</script></body></html>'''
Path(sys.argv[1],"index.html").write_text(html)
