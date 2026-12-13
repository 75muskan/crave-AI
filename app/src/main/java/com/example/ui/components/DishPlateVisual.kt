package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.Dish
import com.example.model.DishVisualStyle
import com.example.ui.theme.StoneDeepShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DishPlateVisual(
    dish: Dish,
    size: Dp,
    modifier: Modifier = Modifier,
    isFloating: Boolean = false
) {
    val floatOffset = if (isFloating) {
        val transition = rememberInfiniteTransition(label = "plate_float")
        val y by transition.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "plate_y"
        )
        y
    } else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .offset { IntOffset(0, floatOffset.roundToInt()) }
            .size(size)
            .shadow(
                elevation = if (isFloating) 18.dp else 10.dp,
                shape = CircleShape,
                ambientColor = StoneDeepShadow.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFAF6F0), Color(0xFFE7DFD6))
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White, Color(0xFFD5CCC2))
                ),
                shape = CircleShape
            )
    ) {
        val resId = dish.drawableRes
        if (resId != null) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape)
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(CircleShape)
            ) {
                drawTopDownDishArtwork(dish.visualStyle, dish.pureVeg)
            }
        }
    }
}

private fun DrawScope.drawTopDownDishArtwork(style: DishVisualStyle, pureVeg: Boolean) {
    val c = center
    val r = size.minDimension / 2f

    // Ceramic inner well
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFBF8F3), Color(0xFFEBE4DB)),
            center = c,
            radius = r
        ),
        radius = r
    )

    when (style) {
        DishVisualStyle.POHA_JALEBI -> {
            // Spiced yellow poha bed + crunchy jalebi coils + pomegranate rubies
            drawCircle(color = Color(0xFFF2C94C), radius = r * 0.72f, center = Offset(c.x + r * 0.08f, c.y))
            // Pomegranate dots
            val seeds = listOf(
                Offset(c.x + r * 0.25f, c.y - r * 0.2f),
                Offset(c.x + r * 0.12f, c.y + r * 0.28f),
                Offset(c.x + r * 0.42f, c.y + r * 0.1f),
                Offset(c.x - r * 0.05f, c.y - r * 0.35f)
            )
            seeds.forEach { drawCircle(Color(0xFFC81E3A), radius = r * 0.055f, center = it) }
            // Coriander flecks
            drawCircle(Color(0xFF2E7D32), radius = r * 0.06f, center = Offset(c.x + r * 0.22f, c.y + r * 0.05f))
            drawCircle(Color(0xFF2E7D32), radius = r * 0.05f, center = Offset(c.x + r * 0.35f, c.y - r * 0.15f))
            // Crispy golden jalebi swirls on left
            val jCenter = Offset(c.x - r * 0.32f, c.y)
            for (ring in 1..3) {
                drawCircle(
                    color = Color(0xFFE67E22),
                    radius = r * (0.11f * ring),
                    center = jCenter,
                    style = Stroke(width = r * 0.065f)
                )
            }
        }

        DishVisualStyle.CHAAT_PLATTER -> {
            // Crisp golden tokri / tikki base
            drawCircle(color = Color(0xFFD97706), radius = r * 0.7f, center = c)
            drawCircle(color = Color(0xFFFEF3C7), radius = r * 0.56f, center = c)
            // Mint & tamarind chutney swirls
            drawCircle(color = Color(0xFF16A34A), radius = r * 0.24f, center = Offset(c.x - r * 0.18f, c.y - r * 0.12f))
            drawCircle(color = Color(0xFF7C2D12), radius = r * 0.22f, center = Offset(c.x + r * 0.2f, c.y + r * 0.15f))
            // Crisp golden sev lines & pomegranate
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = c,
                    end = Offset(c.x + (cos(angle) * r * 0.48f).toFloat(), c.y + (sin(angle) * r * 0.48f).toFloat()),
                    strokeWidth = r * 0.045f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(Color(0xFFDC2626), radius = r * 0.06f, center = Offset(c.x + r * 0.15f, c.y - r * 0.22f))
            drawCircle(Color(0xFFDC2626), radius = r * 0.06f, center = Offset(c.x - r * 0.22f, c.y + r * 0.2f))
        }

        DishVisualStyle.DOSA_THALI -> {
            // Banana-leaf tint plate + crispy golden triangle/roll dosa + 3 katori bowls
            drawCircle(color = Color(0xFF3F7D44), radius = r * 0.88f, center = c)
            val dosaPath = Path().apply {
                moveTo(c.x - r * 0.55f, c.y + r * 0.42f)
                lineTo(c.x + r * 0.58f, c.y + r * 0.16f)
                lineTo(c.x - r * 0.15f, c.y - r * 0.46f)
                close()
            }
            drawPath(dosaPath, color = Color(0xFFD98A2B))
            drawPath(dosaPath, color = Color(0xFF9A5612), style = Stroke(width = r * 0.04f))
            // Sambar, coconut chutney, tomato chutney bowls
            drawCircle(Color(0xFFF5F5F4), radius = r * 0.19f, center = Offset(c.x + r * 0.34f, c.y - r * 0.32f))
            drawCircle(Color(0xFFB45309), radius = r * 0.15f, center = Offset(c.x + r * 0.34f, c.y - r * 0.32f))
            drawCircle(Color(0xFFF5F5F4), radius = r * 0.17f, center = Offset(c.x - r * 0.42f, c.y - r * 0.26f))
            drawCircle(Color(0xFFFEFCE8), radius = r * 0.13f, center = Offset(c.x - r * 0.42f, c.y - r * 0.26f))
            drawCircle(Color(0xFFF5F5F4), radius = r * 0.17f, center = Offset(c.x + r * 0.04f, c.y + r * 0.48f))
            drawCircle(Color(0xFFDC2626), radius = r * 0.13f, center = Offset(c.x + r * 0.04f, c.y + r * 0.48f))
        }

        DishVisualStyle.BIRYANI_BOWL -> {
            drawCircle(color = Color(0xFF292524), radius = r * 0.88f, center = c)
            drawCircle(color = Color(0xFFFDF6E3), radius = r * 0.76f, center = c)
            // Saffron rice clusters
            for (i in 0 until 7) {
                val a = i * (2 * PI / 7)
                drawCircle(
                    color = Color(0xFFF59E0B),
                    radius = r * 0.22f,
                    center = Offset(c.x + (cos(a) * r * 0.34f).toFloat(), c.y + (sin(a) * r * 0.34f).toFloat())
                )
            }
            // Mint leaf center & caramelized onions
            drawCircle(Color(0xFF78350F), radius = r * 0.14f, center = Offset(c.x + r * 0.16f, c.y - r * 0.14f))
            drawCircle(Color(0xFF15803D), radius = r * 0.14f, center = c)
            if (!pureVeg) {
                drawCircle(Color(0xFF9A3412), radius = r * 0.16f, center = Offset(c.x - r * 0.22f, c.y + r * 0.14f))
            }
        }

        DishVisualStyle.CURRY_BREAD -> {
            // Rich copper curry bowl + golden naan/baati
            drawCircle(
                color = if (pureVeg) Color(0xFFD97706) else Color(0xFFB91C1C),
                radius = r * 0.56f,
                center = Offset(c.x + r * 0.18f, c.y - r * 0.1f)
            )
            // Cream swirl
            drawCircle(
                color = Color(0xFFFFFBEB),
                radius = r * 0.26f,
                center = Offset(c.x + r * 0.18f, c.y - r * 0.1f),
                style = Stroke(width = r * 0.055f)
            )
            // Toasted golden bread/baati/pav
            drawOval(
                color = Color(0xFFE7B872),
                topLeft = Offset(c.x - r * 0.72f, c.y + r * 0.02f),
                size = Size(r * 0.76f, r * 0.54f)
            )
            drawCircle(Color(0xFF15803D), radius = r * 0.08f, center = Offset(c.x + r * 0.2f, c.y - r * 0.1f))
        }

        DishVisualStyle.STREET_BUN -> {
            // Toasted pav/bun + golden vada + green chili + red garlic chutney
            drawRoundRect(
                color = Color(0xFFEAB676),
                topLeft = Offset(c.x - r * 0.52f, c.y - r * 0.48f),
                size = Size(r * 1.04f, r * 0.96f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
            )
            drawCircle(color = Color(0xFFD97706), radius = r * 0.34f, center = c)
            drawCircle(color = Color(0xFFDC2626), radius = r * 0.14f, center = Offset(c.x - r * 0.28f, c.y + r * 0.28f))
            drawLine(
                color = Color(0xFF15803D),
                start = Offset(c.x + r * 0.22f, c.y + r * 0.34f),
                end = Offset(c.x + r * 0.58f, c.y + r * 0.12f),
                strokeWidth = r * 0.1f,
                cap = StrokeCap.Round
            )
        }

        DishVisualStyle.MOMOS_STEAMER -> {
            // Bamboo steamer rim + 5 pleated dumplings + fiery red chili bowl
            drawCircle(color = Color(0xFFD4A373), radius = r * 0.88f, center = c, style = Stroke(width = r * 0.16f))
            drawCircle(color = Color(0xFF3B2F2F), radius = r * 0.76f, center = c)
            for (i in 0 until 5) {
                val angle = i * (2 * PI / 5) - PI / 2
                val pos = Offset(c.x + (cos(angle) * r * 0.44f).toFloat(), c.y + (sin(angle) * r * 0.44f).toFloat())
                drawCircle(color = Color(0xFFFDFBF7), radius = r * 0.18f, center = pos)
                drawCircle(color = Color(0xFFD6CFC7), radius = r * 0.08f, center = pos, style = Stroke(width = 2f))
            }
            drawCircle(color = Color(0xFFDC2626), radius = r * 0.2f, center = c)
        }

        DishVisualStyle.DHOKLA_FARSAN -> {
            // Steamed bright saffron-yellow dhokla squares + mustard seeds + green chili
            val sq = r * 0.42f
            val offsets = listOf(
                Offset(c.x - sq - 4f, c.y - sq - 4f),
                Offset(c.x + 4f, c.y - sq - 4f),
                Offset(c.x - sq - 4f, c.y + 4f),
                Offset(c.x + 4f, c.y + 4f)
            )
            offsets.forEach { pos ->
                drawRoundRect(
                    color = Color(0xFFFACC15),
                    topLeft = pos,
                    size = Size(sq, sq),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(Color(0xFF1F2937), radius = r * 0.03f, center = Offset(pos.x + sq * 0.3f, pos.y + sq * 0.4f))
                drawCircle(Color(0xFF15803D), radius = r * 0.045f, center = Offset(pos.x + sq * 0.65f, pos.y + sq * 0.6f))
            }
        }

        DishVisualStyle.SWEETS_BOWL -> {
            // Golden syrupy dessert pearls + pistachio & saffron strands
            drawCircle(color = Color(0xFF78350F), radius = r * 0.78f, center = c)
            drawCircle(color = Color(0xFFFEF3C7), radius = r * 0.68f, center = c)
            val pearls = listOf(
                Offset(c.x - r * 0.24f, c.y - r * 0.14f),
                Offset(c.x + r * 0.24f, c.y - r * 0.12f),
                Offset(c.x, c.y + r * 0.24f)
            )
            pearls.forEach { p ->
                drawCircle(Color(0xFFFFFBEB), radius = r * 0.22f, center = p)
                drawCircle(Color(0xFF65A30D), radius = r * 0.045f, center = Offset(p.x + 4f, p.y - 4f))
                drawCircle(Color(0xFFEA580C), radius = r * 0.03f, center = Offset(p.x - 5f, p.y + 3f))
            }
        }

        DishVisualStyle.RAMEN_BOWL -> {
            drawCircle(color = Color(0xFF292524), radius = r * 0.88f, center = c)
            drawCircle(color = Color(0xFFB45309), radius = r * 0.76f, center = c)
            drawCircle(color = Color(0xFFFDE68A), radius = r * 0.56f, center = c, style = Stroke(width = r * 0.12f))
            drawCircle(Color(0xFF1C1917), radius = r * 0.24f, center = Offset(c.x - r * 0.28f, c.y - r * 0.28f))
            drawCircle(Color(0xFFFFFFFF), radius = r * 0.2f, center = Offset(c.x + r * 0.28f, c.y + r * 0.18f))
            drawCircle(Color(0xFFF59E0B), radius = r * 0.12f, center = Offset(c.x + r * 0.28f, c.y + r * 0.18f))
            drawCircle(Color(0xFF16A34A), radius = r * 0.13f, center = c)
        }

        DishVisualStyle.PIZZA_SLICE -> {
            // Woodfire crust + blistered mozzarella + red sauce + basil leaves
            drawCircle(color = Color(0xFFD99B52), radius = r * 0.84f, center = c)
            drawCircle(color = Color(0xFFDC2626), radius = r * 0.7f, center = c)
            for (i in 0 until 6) {
                val a = i * (2 * PI / 6)
                val p = Offset(c.x + (cos(a) * r * 0.36f).toFloat(), c.y + (sin(a) * r * 0.36f).toFloat())
                drawCircle(Color(0xFFFEF9C3), radius = r * 0.18f, center = p)
                drawCircle(Color(0xFF15803D), radius = r * 0.07f, center = p)
            }
            drawCircle(Color(0xFF15803D), radius = r * 0.1f, center = c)
        }

        DishVisualStyle.PASTA_BOWL -> {
            // Creamy pasta swirl + herbs & truffle/sauce flecks
            drawCircle(color = Color(0xFFFDE68A), radius = r * 0.72f, center = c)
            for (ring in 1..3) {
                drawCircle(
                    color = Color(0xFFF59E0B),
                    radius = r * 0.18f * ring,
                    center = c,
                    style = Stroke(width = r * 0.06f)
                )
            }
            drawCircle(Color(0xFF15803D), radius = r * 0.09f, center = c)
            drawCircle(Color(0xFF78350F), radius = r * 0.06f, center = Offset(c.x + r * 0.25f, c.y - r * 0.2f))
        }

        DishVisualStyle.SUSHI_PLATE -> {
            // Slate plate + 4 crisp sushi maki rolls + wasabi + soy cup
            drawRoundRect(
                color = Color(0xFF1F2937),
                topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.56f),
                size = Size(r * 1.44f, r * 1.12f),
                cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
            )
            val rollPositions = listOf(
                Offset(c.x - r * 0.3f, c.y - r * 0.2f),
                Offset(c.x + r * 0.16f, c.y - r * 0.2f),
                Offset(c.x - r * 0.3f, c.y + r * 0.22f),
                Offset(c.x + r * 0.16f, c.y + r * 0.22f)
            )
            rollPositions.forEach { pos ->
                drawCircle(Color(0xFF111827), radius = r * 0.18f, center = pos)
                drawCircle(Color(0xFFFFFFFF), radius = r * 0.15f, center = pos)
                drawCircle(
                    color = if (pureVeg) Color(0xFF22C55E) else Color(0xFFFB7185),
                    radius = r * 0.08f,
                    center = pos
                )
            }
            drawCircle(Color(0xFF84CC16), radius = r * 0.09f, center = Offset(c.x + r * 0.48f, c.y + r * 0.22f))
        }

        DishVisualStyle.TACOS_MEXICAN -> {
            // 3 stuffed corn tacos + lime + guacamole
            for (idx in -1..1) {
                val y = c.y + idx * r * 0.34f
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(c.x - r * 0.55f, y - r * 0.13f),
                    size = Size(r * 1.1f, r * 0.26f),
                    cornerRadius = CornerRadius(r * 0.13f, r * 0.13f)
                )
                drawCircle(Color(0xFF16A34A), radius = r * 0.09f, center = Offset(c.x - r * 0.2f, y))
                drawCircle(Color(0xFFDC2626), radius = r * 0.08f, center = Offset(c.x + r * 0.18f, y))
            }
        }

        DishVisualStyle.BURGER_PLATE -> {
            // Brioche sesame bun + melted cheddar + charred patty + lettuce
            drawCircle(color = Color(0xFF22C55E), radius = r * 0.68f, center = c)
            drawCircle(color = Color(0xFF78350F), radius = r * 0.6f, center = c)
            drawCircle(color = Color(0xFFF59E0B), radius = r * 0.54f, center = c)
            drawCircle(color = Color(0xFFD97706), radius = r * 0.48f, center = c)
            // Sesame seeds
            val seeds = listOf(
                Offset(c.x - r * 0.18f, c.y - r * 0.15f),
                Offset(c.x + r * 0.16f, c.y - r * 0.18f),
                Offset(c.x, c.y + r * 0.2f),
                Offset(c.x - r * 0.2f, c.y + r * 0.12f)
            )
            seeds.forEach { drawCircle(Color(0xFFFEF3C7), radius = r * 0.035f, center = it) }
        }

        DishVisualStyle.KOREAN_STREET -> {
            // Fiery gochujang glaze + chewy rice cakes / cheese + toasted sesame
            drawCircle(color = Color(0xFFDC2626), radius = r * 0.72f, center = c)
            for (i in 0 until 5) {
                val a = i * (2 * PI / 5)
                drawRoundRect(
                    color = Color(0xFFFEF9C3),
                    topLeft = Offset(
                        c.x + (cos(a) * r * 0.28f).toFloat() - r * 0.14f,
                        c.y + (sin(a) * r * 0.28f).toFloat() - r * 0.08f
                    ),
                    size = Size(r * 0.28f, r * 0.16f),
                    cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                )
            }
            drawCircle(Color(0xFF16A34A), radius = r * 0.08f, center = c)
        }
    }
}
