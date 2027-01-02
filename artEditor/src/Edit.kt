package solitaire.arteditor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import java.awt.FileDialog
import java.awt.Frame
import java.nio.file.Path
import javax.swing.JOptionPane
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

// L'éditeur d'art : une visionneuse Compose Desktop des scènes du catalogue (Scenes.kt).
// Lancée par `./kotlin run -m artEditor -- editeur` depuis la racine du worktree — la police
// est lue par chemin relatif, comme pour les exports en ligne de commande. Pas de Material,
// comme dans le jeu : quelques textes et des zones cliquables suffisent.

private val FOND = Color(0xFF1E1E24)
private val FOND_LISTE = Color(0xFF232329)
private val FOND_BARRE = Color(0xFF26262E)
private val TEXTE = Color(0xFFC8C8D4)
private val GRIS = Color(0xFF8A8A9A)
private val SURBRILLANCE = Color(0xFF3A3A5A)
private val BOUTON = Color(0xFF4A5AB8)
private val BOUTON_GRIS = Color(0xFF3A3A42)

/** Le facteur de zoom d'un cran de molette, et le zoom maximal de l'aperçu. */
private const val ZOOM_PAS = 1.15f
private const val ZOOM_MAX = 16f

/** L'état de la visionneuse, partagé entre la fenêtre (le clavier) et son contenu. */
private class ÉtatEditeur {
    val scenes = scenes()

    var sélection by mutableStateOf(0)

    /** L'image de la scène choisie, null pendant son rendu. */
    var image by mutableStateOf<Image?>(null)

    var chargement by mutableStateOf(false)

    /** Le dernier message (export écrit, erreur…), affiché sous la barre d'export. */
    var statut by mutableStateOf("")

    /** L'aperçu « jeu » des marionnettes : le compositing des calques comme le jeu l'affiche. */
    var vueJeu by mutableStateOf(false)

    /** Le zoom de l'aperçu (1 = image entière visible) et son déplacement, en pixels. */
    var zoom by mutableStateOf(1f)
    var pan by mutableStateOf(Offset.Zero)

    /** Un export par lot est en cours (le bouton « Tout exporter… » est désactivé). */
    var exportEnCours by mutableStateOf(false)

    /** L'état de l'aperçu « jeu » de chaque marionnette, par dossier d'assets. */
    val étatsJeu = mutableStateMapOf<String, ÉtatJeu>()

    /** Les calques rendus des marionnettes, passés à travers le WebP de l'export ; remplis au premier besoin. */
    val cacheCalques = mutableMapOf<String, List<CalqueRendu>>()

    /** L'état « jeu » de la scène choisie, si c'est une marionnette (Valet ou Dame). */
    fun étatJeuDe(scène: Scene): ÉtatJeu? {
        val marionnette = scène.marionnette ?: return null
        if (scène.humeur == null) return null
        return étatsJeu[marionnette.dossier] ?: ÉtatJeu()
    }
}

/** Ouvre la visionneuse des scènes. À lancer depuis la racine du worktree (police en chemin relatif). */
fun lancerEditeur() {
    System.setProperty("apple.awt.application.name", "Éditeur d'art")
    application {
        val état = remember { ÉtatEditeur() }
        Window(
            onCloseRequest = ::exitApplication,
            title = "Le Roi Soleil — éditeur d'art",
            state = remember { WindowState(size = DpSize(1200.dp, 820.dp)) },
            onPreviewKeyEvent = { event ->
                when (event.key) {
                    Key.DirectionDown -> {
                        état.sélection = (état.sélection + 1) % état.scenes.size
                        true
                    }

                    Key.DirectionUp -> {
                        état.sélection = (état.sélection - 1 + état.scenes.size) % état.scenes.size
                        true
                    }

                    else -> {
                        false
                    }
                }
            },
        ) {
            Editeur(état, window)
        }
    }
}

@Composable
private fun Editeur(
    état: ÉtatEditeur,
    fenetre: Frame,
) {
    val render = remember { Render(FONTE) }
    val scène = état.scenes[état.sélection]
    val jeu = état.étatJeuDe(scène)
    // Changer de scène ou de vue réajuste l'aperçu ; masquer un calque ne le fait pas.
    LaunchedEffect(état.sélection, état.vueJeu) {
        état.zoom = 1f
        état.pan = Offset.Zero
    }
    // Le rendu de la scène choisie, hors du fil de l'interface : certaines scènes prennent
    // une seconde ou deux (le filtre Paper des cartes, le grain du Valet et de la Dame), et
    // les calques d'une marionnette se rendent une première fois en quelques secondes.
    LaunchedEffect(état.sélection, état.vueJeu, jeu) {
        état.image = null
        état.chargement = true
        état.statut = ""
        val marionnette = scène.marionnette
        val humeur = scène.humeur
        withContext(Dispatchers.Default) {
            val image =
                if (jeu != null && état.vueJeu && marionnette != null && humeur != null) {
                    marionnette.composer(calquesDe(état, marionnette, render), humeur, jeu)
                } else {
                    scène.rendre(render)
                }
            ensureActive()
            état.image = image
        }
        état.chargement = false
    }
    Row(Modifier.fillMaxSize().background(FOND)) {
        ListeScènes(état, Modifier.width(260.dp).fillMaxHeight())
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Aperçu(état, Modifier.weight(1f).fillMaxHeight())
                if (jeu != null && état.vueJeu) {
                    PanneauCalques(état, scène, jeu, Modifier.width(230.dp).fillMaxHeight())
                }
            }
            BarreExport(état, fenetre)
        }
    }
}

/** Les calques rendus de la marionnette, avec l'aller-retour WebP de l'export ; mis en cache par dossier. */
private fun calquesDe(
    état: ÉtatEditeur,
    marionnette: Marionnette,
    render: Render,
): List<CalqueRendu> =
    état.cacheCalques.getOrPut(marionnette.dossier) {
        marionnette.rendreCalques(render).map { it.aTraversWebp() }
    }

/** La liste des scènes, groupée par section ; la scène choisie est surlignée. */
@Composable
private fun ListeScènes(
    état: ÉtatEditeur,
    modifier: Modifier,
) {
    Column(modifier.verticalScroll(rememberScrollState()).background(FOND_LISTE).padding(8.dp)) {
        var section: String? = null
        for ((i, scène) in état.scenes.withIndex()) {
            if (scène.section != section) {
                section = scène.section
                BasicText(
                    section,
                    modifier = Modifier.padding(top = if (i == 0) 0.dp else 12.dp, bottom = 4.dp),
                    style = TextStyle(color = GRIS, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                )
            }
            val choisi = i == état.sélection
            BasicText(
                scène.nom,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(if (choisi) SURBRILLANCE else Color.Transparent, RoundedCornerShape(4.dp))
                        .clickable { état.sélection = i }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                style = TextStyle(color = if (choisi) Color.White else TEXTE, fontSize = 14.sp),
            )
        }
    }
}

/** L'aperçu de la scène choisie, sur un damier qui montre la transparence. */
@Composable
private fun Aperçu(
    état: ÉtatEditeur,
    modifier: Modifier,
) {
    Box(
        modifier
            .damier()
            .clipToBounds()
            // Molette : zoom autour du curseur ; glisser : déplacer ; double-clic : réajuster.
            // Tout est suivi dans une seule boucle d'événements : un détecteur de glisser
            // consomme les événements, et concurrencerait le détecteur de double-clic.
            .pointerInput(état) {
                awaitPointerEventScope {
                    var appui: Offset? = null
                    var dernierClic: Pair<Long, Offset>? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        when (event.type) {
                            PointerEventType.Scroll -> {
                                val delta = change.scrollDelta.y
                                if (delta == 0f) continue
                                val z0 = état.zoom
                                val z1 = (z0 * if (delta < 0f) ZOOM_PAS else 1f / ZOOM_PAS).coerceIn(1f, ZOOM_MAX)
                                if (z1 == z0) continue
                                // Le point de l'image sous le curseur y reste : avec u le curseur
                                // relatif au centre, pan' = u - (z'/z) * (u - pan).
                                val centre = Offset(size.width / 2f, size.height / 2f)
                                val u = change.position - centre
                                état.pan = u - (u - état.pan) * (z1 / z0)
                                état.zoom = z1
                            }

                            PointerEventType.Press -> {
                                appui = change.position
                            }

                            PointerEventType.Move -> {
                                val a = appui
                                if (a != null && change.pressed) {
                                    état.pan += change.position - a
                                    appui = change.position
                                }
                            }

                            PointerEventType.Release -> {
                                val a = appui
                                appui = null
                                if (a == null) continue
                                val clic = (change.position - a).getDistance() < 10f
                                val precedent = dernierClic
                                val double =
                                    clic &&
                                        precedent != null &&
                                        change.uptimeMillis - precedent.first < 300 &&
                                        (change.position - precedent.second).getDistance() < 20f
                                if (double) {
                                    état.zoom = 1f
                                    état.pan = Offset.Zero
                                    dernierClic = null
                                } else {
                                    dernierClic = if (clic) change.uptimeMillis to change.position else null
                                }
                            }

                            else -> {}
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = remember(état.image) { état.image?.toComposeImageBitmap() }
        if (bitmap != null) {
            Image(
                bitmap,
                contentDescription = null,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .graphicsLayer {
                            scaleX = état.zoom
                            scaleY = état.zoom
                            translationX = état.pan.x
                            translationY = état.pan.y
                        },
                contentScale = ContentScale.Fit,
            )
        }
        if (état.chargement) {
            BasicText(
                "rendu en cours…",
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                style = TextStyle(color = GRIS, fontSize = 13.sp),
            )
        }
        if (état.zoom != 1f) {
            BasicText(
                "×${f1(état.zoom)}",
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                style = TextStyle(color = GRIS, fontSize = 12.sp),
            )
        }
        BasicText(
            "molette : zoom · glisser : déplacer · double-clic : ajuster",
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
            style = TextStyle(color = GRIS, fontSize = 12.sp),
        )
    }
}

/** Une bascule texte, surlignée quand elle est active, grisée quand elle est désactivée. */
@Composable
private fun Bascule(
    libellé: String,
    active: Boolean,
    enabled: Boolean = true,
    fontSize: TextUnit = 14.sp,
    onClic: () -> Unit,
) {
    val couleur =
        when {
            active -> Color.White
            enabled -> TEXTE
            else -> GRIS
        }
    BasicText(
        libellé,
        modifier =
            Modifier
                .background(if (active) BOUTON else BOUTON_GRIS, RoundedCornerShape(4.dp))
                .clickable(enabled = enabled, onClick = onClic)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        style = TextStyle(color = couleur, fontSize = fontSize),
    )
}

/** Le panneau « jeu » d'une marionnette : les calques que le jeu dessine, à afficher ou masquer. */
@Composable
private fun PanneauCalques(
    état: ÉtatEditeur,
    scène: Scene,
    jeu: ÉtatJeu,
    modifier: Modifier,
) {
    val marionnette = scène.marionnette ?: return
    val humeur = scène.humeur ?: return
    Column(modifier.background(FOND_LISTE).verticalScroll(rememberScrollState()).padding(8.dp)) {
        BasicText(
            "Calques — ce que le jeu dessine",
            modifier = Modifier.padding(bottom = 8.dp),
            style = TextStyle(color = GRIS, fontSize = 13.sp, fontWeight = FontWeight.Bold),
        )
        // Les mimiques que le jeu joue (Puppet.kt, Lady.kt) : yeux fermés et bouche qui parle.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bascule(
                "Yeux fermés",
                jeu.yeuxFermes,
                enabled = marionnette.aYeuxFermes(humeur),
                fontSize = 13.sp,
            ) {
                état.étatsJeu[marionnette.dossier] = jeu.copy(yeuxFermes = !jeu.yeuxFermes)
            }
            Bascule("Parle", jeu.boucheParle, fontSize = 13.sp) {
                état.étatsJeu[marionnette.dossier] = jeu.copy(boucheParle = !jeu.boucheParle)
            }
        }
        // Passer d'une humeur à l'autre, sans perdre les réglages du panneau.
        Row(Modifier.padding(top = 6.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (h in listOf("malin", "furieux", "hilare")) {
                val index = état.scenes.indexOfFirst { it.marionnette == marionnette && it.humeur == h }
                Bascule(h, h == humeur, fontSize = 13.sp) { état.sélection = index }
            }
        }
        for (nom in marionnette.nomsDessines(humeur, jeu.yeuxFermes, jeu.boucheParle)) {
            val visible = nom !in jeu.cachés
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        val cachés = if (visible) jeu.cachés + nom else jeu.cachés - nom
                        état.étatsJeu[marionnette.dossier] = jeu.copy(cachés = cachés)
                    }.padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(13.dp)
                        .background(if (visible) BOUTON else Color.Transparent, RoundedCornerShape(3.dp))
                        .border(1.dp, if (visible) BOUTON else GRIS, RoundedCornerShape(3.dp)),
                )
                BasicText(
                    nom,
                    modifier = Modifier.padding(start = 8.dp),
                    style = TextStyle(color = if (visible) TEXTE else GRIS, fontSize = 13.sp),
                )
            }
        }
    }
}

/** La barre du bas : le nom de la scène, ses dimensions, et le bouton d'export WebP. */
@Composable
private fun BarreExport(
    état: ÉtatEditeur,
    fenetre: Frame,
) {
    val portée = rememberCoroutineScope()
    val scène = état.scenes[état.sélection]
    Column(Modifier.fillMaxWidth().background(FOND_BARRE)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val dimensions = état.image?.let { "${it.width} x ${it.height}" } ?: "…"
            BasicText(
                "${scène.section} — ${scène.nom}   $dimensions",
                modifier = Modifier.weight(1f),
                style = TextStyle(color = TEXTE, fontSize = 14.sp),
            )
            if (scène.marionnette != null) {
                Bascule("Vue jeu", état.vueJeu) { état.vueJeu = !état.vueJeu }
            }
            val libre = !état.exportEnCours
            BasicText(
                "Tout exporter…",
                modifier =
                    Modifier
                        .background(if (libre) BOUTON else BOUTON_GRIS, RoundedCornerShape(4.dp))
                        .clickable(enabled = libre) { toutExporter(fenetre, état, portée) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                style = TextStyle(color = if (libre) Color.White else GRIS, fontSize = 14.sp),
            )
            val pret = état.image != null && !état.chargement
            BasicText(
                "Exporter…",
                modifier =
                    Modifier
                        .background(if (pret) BOUTON else BOUTON_GRIS, RoundedCornerShape(4.dp))
                        .clickable(enabled = pret) { exporter(fenetre, scène, état) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                style = TextStyle(color = if (pret) Color.White else GRIS, fontSize = 14.sp),
            )
        }
        if (état.statut.isNotEmpty()) {
            BasicText(
                état.statut,
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                style = TextStyle(color = GRIS, fontSize = 12.sp),
            )
        }
    }
}

/** Ouvre le dialogue d'enregistrement et écrit l'image montrée en WebP, à la qualité de la scène. */
private fun exporter(
    fenetre: Frame,
    scène: Scene,
    état: ÉtatEditeur,
) {
    val image = état.image ?: return
    // En vue « jeu », l'image montrée est le compositing des calques, pas l'image jointe de la scène.
    val nomFichier = if (scène.marionnette != null && état.vueJeu) "${scène.fichier}-jeu.webp" else "${scène.fichier}.webp"
    val dialogue = FileDialog(fenetre, "Exporter ${scène.fichier}", FileDialog.SAVE)
    dialogue.file = nomFichier
    dialogue.isVisible = true
    val fichier = dialogue.file ?: return
    val dossier = dialogue.directory ?: return
    val chemin = Path.of(dossier, fichier)
    writeWebp(image, chemin, scène.qualite)
    état.statut = "Écrit : $chemin"
}

/**
 * Exporte tout ce que le CLI exporte — les calques du Valet et de la Dame avec leurs calques.txt,
 * les planches de cartes (families et collection), le journey et le menu — dans le dossier choisi,
 * avec la même arborescence que les assets du jeu. Le dialogue d'enregistrement ne sert qu'à
 * choisir le dossier (le nom de fichier proposé est ignoré).
 */
private fun toutExporter(
    fenetre: Frame,
    état: ÉtatEditeur,
    portée: CoroutineScope,
) {
    val dialogue = FileDialog(fenetre, "Exporter tout dans un dossier…", FileDialog.SAVE)
    dialogue.file = "export"
    dialogue.isVisible = true
    val dossier = dialogue.directory ?: return
    val racine = Path.of(dossier)
    // Remplacer les assets du jeu ne se défait pas simplement : demander confirmation.
    if (racine.any { it.toString() == "composeResources" }) {
        val choix =
            JOptionPane.showConfirmDialog(
                fenetre,
                "Ce dossier contient les assets du jeu (composeResources).\nLes remplacer par l'export Kotlin ?",
                "Tout exporter",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
            )
        if (choix != JOptionPane.YES_OPTION) return
    }
    portée.launch {
        état.exportEnCours = true
        try {
            withContext(Dispatchers.Default) {
                état.statut = "Export : valet…"
                exportValet(racine.resolve("valet"))
                état.statut = "Export : dame…"
                exportDame(racine.resolve("dame"))
                état.statut = "Export : cartes (quelques minutes)…"
                exportCartes(racine.resolve("families"), racine.resolve("collection"))
                état.statut = "Export : journey…"
                exportJourney(racine.resolve("journey"))
                état.statut = "Export : menu…"
                exportMenu(racine.resolve("menu"), racine.resolve("journey").resolve("face.webp"))
            }
            état.statut = "Tout exporté dans $racine"
        } finally {
            état.exportEnCours = false
        }
    }
}

/** Un damier gris derrière l'aperçu, pour voir la transparence de l'image. */
private fun Modifier.damier(): Modifier =
    drawBehind {
        val carreau = 16f
        drawRect(Color(0xFF26262E))
        val nx = (size.width / carreau).toInt() + 1
        val ny = (size.height / carreau).toInt() + 1
        for (y in 0 until ny) {
            for (x in 0 until nx) {
                if ((x + y) % 2 == 0) {
                    drawRect(Color(0xFF32323C), Offset(x * carreau, y * carreau), Size(carreau, carreau))
                }
            }
        }
    }
