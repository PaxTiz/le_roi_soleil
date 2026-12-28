package solitaire.app.board

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/**
 * Lumière de la table, calculée sur la même grille de pixels que les cartes et tramée comme sur une
 * vieille console. Elle ondule quand on joue, puis s'immobilise avec le reste de la scène.
 */
private const val SHADER = """
uniform float2 size;      // en pixels d'écran
uniform float unit;
uniform float phase;
uniform float progress;   // 0 : début de partie, 1 : tout est rangé
uniform float3 pulse;     // centre de l'onde (pixels d'art) et avancement, de 0 à 1

float bayer2(float2 a) { a = floor(a); return fract(a.x / 2.0 + a.y * a.y * 0.75); }
float bayer4(float2 a) { return bayer2(0.5 * a) * 0.25 + bayer2(a); }

half4 main(float2 coord) {
    float2 p = floor(coord / unit);
    float2 res = size / unit;
    float2 uv = (p - res * float2(0.62, 0.34)) / res.y;

    float wave = sin(uv.x * 2.6 + phase * 0.5 + 1.3 * sin(uv.y * 2.1 - phase * 0.35))
               + sin(uv.y * 3.1 - phase * 0.4 + 1.4 * sin(uv.x * 1.7 + phase * 0.3));
    float light = exp(-dot(uv, uv) * 1.15) * 0.62 + (wave * 0.25 + 0.5) * 0.30;

    float ring = (length(p - pulse.xy) - pulse.z * 260.0) / 16.0;
    light += exp(-ring * ring) * (1.0 - pulse.z) * 0.38;

    const float levels = 10.0;
    float level = clamp(floor(light * levels + (bayer4(p) - 0.47) * 0.75 + 0.5) / levels, 0.0, 1.0);

    float3 teal = float3(0.10, 0.52, 0.50);
    float3 violet = float3(0.36, 0.30, 0.82);
    float3 ember = float3(0.93, 0.40, 0.22);
    float3 glow = progress < 0.5 ? mix(teal, violet, progress * 2.0) : mix(violet, ember, progress * 2.0 - 1.0);
    float3 deep = mix(float3(0.025, 0.075, 0.105), glow * 0.12, 0.5);
    return half4(half3(mix(deep, glow, level)), 1.0);
}
"""

@Composable
fun Backdrop(stage: Stage, unit: Int, boardLeft: Int, modifier: Modifier) {
    val builder = remember { RuntimeShaderBuilder(RuntimeEffect.makeForShader(SHADER)) }
    Canvas(modifier) {
        stage.frame // abonne ce dessin à l'animation
        builder.uniform("size", size.width, size.height)
        builder.uniform("unit", unit.toFloat())
        builder.uniform("phase", stage.phase)
        builder.uniform("progress", stage.progress)
        builder.uniform("pulse", stage.pulseCenter.x + boardLeft, stage.pulseCenter.y, stage.pulse)
        drawRect(ShaderBrush(builder.makeShader().asComposeShader()))
    }
}
