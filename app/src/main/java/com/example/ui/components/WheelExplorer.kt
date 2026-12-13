package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.UiStrings
import com.example.model.Dish
import com.example.ui.theme.DesiVermilion
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedInk
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.VegGreen
import com.example.ui.theme.WheelArcDark
import com.example.ui.theme.WheelArcDeep
import com.example.ui.theme.WheelArcRing
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WheelExplorerSection(
    dishes: List<Dish>,
    activeIndex: Int,
    selectedVarieties: Map<String, String>,
    favoriteIds: Set<String>,
    strings: UiStrings,
    onIndexChanged: (Int) -> Unit,
    onVarietySelected: (String, String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectDish: (Dish) -> Unit,
    modifier: Modifier = Modifier
) {
    if (dishes.isEmpty()) {
        FrostedGlassCard(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp)
            ) {
                Text(
                    text = "🍽️",
                    fontSize = 36.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.emptyFilterTip,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkBlack,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    val safeIndex = activeIndex.coerceIn(0, dishes.lastIndex)
    val wheelAnim = remember { Animatable(safeIndex.toFloat()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(safeIndex, dishes.size) {
        wheelAnim.animateTo(
            targetValue = safeIndex.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val activeDish = dishes[safeIndex]
    val activeVariety = selectedVarieties[activeDish.id] ?: activeDish.varieties.firstOrNull()
    val isFavorite = activeDish.id in favoriteIds

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Left-side sleek dark semi-circle arc geometry
        val arcCenterX = -widthPx * 0.22f
        val arcCenterY = heightPx * 0.50f
        val wheelRadiusPx = (heightPx * 0.43f).coerceAtMost(widthPx * 0.56f)
        val arcBackdropRadius = wheelRadiusPx * 1.24f

        // Left-side rotating wheel area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(dishes.size) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val deltaIndex = -dragAmount / 135f
                                val nextVal = (wheelAnim.value + deltaIndex)
                                    .coerceIn(0f, dishes.lastIndex.toFloat())
                                wheelAnim.snapTo(nextVal)
                            }
                        },
                        onDragEnd = {
                            val target = wheelAnim.value.roundToInt().coerceIn(0, dishes.lastIndex)
                            onIndexChanged(target)
                            scope.launch {
                                wheelAnim.animateTo(
                                    target.toFloat(),
                                    spring(dampingRatio = 0.72f, stiffness = 360f)
                                )
                            }
                        }
                    )
                }
        ) {
            // Sleek dark left-side semi-circle arc
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(arcCenterX, arcCenterY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WheelArcDark, WheelArcDeep),
                        center = c,
                        radius = arcBackdropRadius
                    ),
                    radius = arcBackdropRadius,
                    center = c
                )
                drawCircle(
                    color = WheelArcRing,
                    radius = arcBackdropRadius,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = WheelArcRing.copy(alpha = 0.14f),
                    radius = wheelRadiusPx,
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                // Active focal notch indicator at 0 degrees on the wheel track
                val notchCenter = Offset(arcCenterX + wheelRadiusPx * 1.21f, arcCenterY)
                drawCircle(
                    color = DesiVermilion,
                    radius = 5.dp.toPx(),
                    center = notchCenter
                )
            }

            // Visible dishes positioned smoothly along the semi-circle arc
            val currentFloatIdx = wheelAnim.value
            val startIdx = (currentFloatIdx.roundToInt() - 2).coerceAtLeast(0)
            val endIdx = (currentFloatIdx.roundToInt() + 2).coerceAtMost(dishes.lastIndex)

            for (i in startIdx..endIdx) {
                val dish = dishes[i]
                val diff = i - currentFloatIdx
                val angleDeg = diff * 34f
                val angleRad = angleDeg * (PI / 180.0)

                val itemX = arcCenterX + (cos(angleRad) * wheelRadiusPx).toFloat()
                val itemY = arcCenterY + (sin(angleRad) * wheelRadiusPx).toFloat()

                val proximity = (1f - abs(diff) * 0.42f).coerceIn(0.45f, 1f)
                val plateSizeDp = if (abs(diff) < 0.35f) 84.dp else 58.dp
                val halfSizePx = with(density) { (plateSizeDp / 2).toPx() }
                val isCenter = i == safeIndex

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (itemX - halfSizePx).roundToInt(),
                                (itemY - halfSizePx).roundToInt()
                            )
                        }
                        .zIndex(if (isCenter) 5f else 2f - abs(diff))
                        .scale(proximity)
                        .alpha(if (abs(diff) > 1.85f) 0.35f else 1f)
                        .clickable { onIndexChanged(i) }
                        .testTag("wheel_dish_${dish.id}")
                ) {
                    DishPlateVisual(
                        dish = dish,
                        size = plateSizeDp,
                        isFloating = isCenter
                    )
                    // Subtle Veg/Non-Veg ring dot on wheel node
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                            .border(1.5.dp, if (dish.pureVeg) VegGreen else NonVegRed, CircleShape)
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(if (dish.pureVeg) VegGreen else NonVegRed)
                        )
                    }
                }
            }

            // Up/Down quick wheel spin buttons on the left edge
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .fillMaxHeight(0.86f)
            ) {
                IconButton(
                    onClick = { if (safeIndex > 0) onIndexChanged(safeIndex - 1) },
                    enabled = safeIndex > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x66000000))
                        .testTag("wheel_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Previous dish",
                        tint = PureWhite.copy(alpha = if (safeIndex > 0) 1f else 0.35f)
                    )
                }
                IconButton(
                    onClick = { if (safeIndex < dishes.lastIndex) onIndexChanged(safeIndex + 1) },
                    enabled = safeIndex < dishes.lastIndex,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x66000000))
                        .testTag("wheel_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Next dish",
                        tint = PureWhite.copy(alpha = if (safeIndex < dishes.lastIndex) 1f else 0.35f)
                    )
                }
            }

            // Right-side Frosted Glass Featured Dish Card (1st image aesthetic)
            FrostedGlassCard(
                cornerRadius = 36.dp,
                strongFill = true,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp, top = 8.dp, bottom = 8.dp)
                    .fillMaxWidth(0.61f)
                    .fillMaxHeight()
                    .testTag("active_dish_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Header: Veg/Non-Veg + Favorite Heart
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        VegNonVegBadge(pureVeg = activeDish.pureVeg, strings = strings)
                        IconButton(
                            onClick = { onToggleFavorite(activeDish.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("favorite_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (isFavorite) NonVegRed else InkBlack
                            )
                        }
                    }

                    // Dish plate thumbnail + Name + Origin
                    Column {
                        Text(
                            text = activeDish.stateOrOrigin,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeDish.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkBlack,
                            fontSize = 19.sp,
                            lineHeight = 23.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeDish.shortDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBlack.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Interactive Varieties Selector (e.g. Plain, Mysore, Cheese, Rava for Masala Dosa)
                    if (activeDish.varieties.isNotEmpty()) {
                        Column {
                            Text(
                                text = strings.varietyLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                activeDish.varieties.forEach { variety ->
                                    val chosen = variety == activeVariety
                                    val chipBg by animateColorAsState(
                                        if (chosen) InkBlack else Color(0x88FFFFFF),
                                        label = "var_bg"
                                    )
                                    val chipFg by animateColorAsState(
                                        if (chosen) PureWhite else InkBlack,
                                        label = "var_fg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(chipBg)
                                            .border(1.dp, GlassBorder, CircleShape)
                                            .clickable { onVarietySelected(activeDish.id, variety) }
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                            .testTag("variety_${variety.lowercase()}")
                                    ) {
                                        Text(
                                            text = variety,
                                            color = chipFg,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Prep time + Price row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Prep time",
                                tint = MutedInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeDish.prepTime,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MutedInk
                            )
                        }
                        Text(
                            text = "₹${activeDish.priceInr}",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }

                    // Solid Black Pill CTA Button
                    BlackPillButton(
                        text = strings.addSelectCta,
                        onClick = { onSelectDish(activeDish) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wheel_add_select_button"
                    )
                }
            }
        }
    }
}
