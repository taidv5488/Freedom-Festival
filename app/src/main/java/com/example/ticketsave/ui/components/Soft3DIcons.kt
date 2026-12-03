package com.example.ticketsave.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.ui.theme.BlueButtonGradient
import com.example.ticketsave.ui.theme.BrandGold
import com.example.ticketsave.ui.theme.BrandGoldDark
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.OrangeButtonGradient
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PastelGreenBg
import com.example.ticketsave.ui.theme.PastelOrangeBg
import com.example.ticketsave.ui.theme.PastelPurpleBg
import com.example.ticketsave.ui.theme.PastelRedBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.PrimaryOrangeDark
import com.example.ticketsave.ui.theme.PrimaryOrangeLight
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.SuccessGreenDark

/**
 * Applies a glossy 3D vertical/diagonal gradient onto any vector icon, matching the Soft-3D icon set.
 */
@Composable
fun Soft3DGradientIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    gradientColors: List<Color> = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
    modifier: Modifier = Modifier.size(24.dp)
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = Color.White,
        modifier = modifier
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithCache {
                val brush = Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
                }
            }
    )
}

/**
 * Circular or rounded-square pastel container with a Soft-3D gradient icon inside (Image 1 style).
 */
@Composable
fun Soft3DIconBadge(
    imageVector: ImageVector,
    contentDescription: String? = null,
    containerColor: Color = PastelBlueBg,
    gradientColors: List<Color> = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
    containerSize: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = CircleShape,
    showRedDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(containerSize)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            containerColor.copy(alpha = 0.72f),
                            containerColor
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.7f), shape),
            contentAlignment = Alignment.Center
        ) {
            Soft3DGradientIcon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                gradientColors = gradientColors,
                modifier = Modifier.size(iconSize)
            )
        }
        if (showRedDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = 2.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(DiscountBadgeRed)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * TicketSave slanted glossy blue ticket logo (Images 1, 2, 7).
 */
@Composable
fun TicketSaveLogoIcon(
    modifier: Modifier = Modifier.size(38.dp),
    tiltDegrees: Float = -18f,
    showStar: Boolean = true
) {
    Box(
        modifier = modifier.rotate(tiltDegrees),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padY = h * 0.16f
            val rectTop = padY
            val rectBottom = h - padY
            val rectH = rectBottom - rectTop
            val corner = rectH * 0.28f
            val notchR = rectH * 0.18f

            // Soft drop shadow
            drawRoundRect(
                color = SecondaryBlue.copy(alpha = 0.24f),
                topLeft = Offset(w * 0.06f, rectTop + h * 0.08f),
                size = Size(w * 0.88f, rectH),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Main glossy ticket body
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF5FB0FF), SecondaryBlue, SecondaryBlueDark),
                    start = Offset(0f, rectTop),
                    end = Offset(w, rectBottom)
                ),
                topLeft = Offset(w * 0.06f, rectTop),
                size = Size(w * 0.88f, rectH),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Subtle glossy top highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.09f, rectTop + rectH * 0.06f),
                size = Size(w * 0.82f, rectH * 0.42f),
                cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f)
            )

            // Left & right ticket notches
            drawCircle(
                color = Color.White,
                radius = notchR,
                center = Offset(w * 0.06f, h * 0.5f)
            )
            drawCircle(
                color = Color.White,
                radius = notchR,
                center = Offset(w * 0.94f, h * 0.5f)
            )

            if (showStar) {
                // White center star (Image 1 & 7)
                val cx = w * 0.5f
                val cy = h * 0.5f
                val outerR = rectH * 0.30f
                val innerR = outerR * 0.46f
                val starPath = Path().apply {
                    for (i in 0 until 10) {
                        val angle = Math.toRadians((i * 36.0) - 90.0)
                        val r = if (i % 2 == 0) outerR else innerR
                        val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                        val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(starPath, color = Color.White)
            } else {
                // Two crisp white perforation dots (Image 2 logo)
                drawCircle(
                    color = Color.White,
                    radius = rectH * 0.09f,
                    center = Offset(w * 0.5f, h * 0.41f)
                )
                drawCircle(
                    color = Color.White,
                    radius = rectH * 0.09f,
                    center = Offset(w * 0.5f, h * 0.59f)
                )
            }
        }
    }
}

/**
 * Official TicketSave App Squircle Logo Badge (white soft-rounded tile + glossy blue star ticket).
 * Matches the app launcher icon and Splash brand logo.
 */
@Composable
fun TicketSaveAppLogo(
    size: Dp = 44.dp,
    elevation: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val corner = size * 0.28f
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = SecondaryBlue.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.20f)
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFF4F8FF), Color(0xFFE7F0FF))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.9f), shape),
        contentAlignment = Alignment.Center
    ) {
        TicketSaveLogoIcon(
            modifier = Modifier.size(size * 0.66f),
            tiltDegrees = -18f,
            showStar = true
        )
    }
}

/**
 * Orange horizontal ticket icon inside white circle for Profile avatar (Image 5).
 */
@Composable
fun OrangeTicketAvatarIcon(
    modifier: Modifier = Modifier.size(44.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padY = h * 0.20f
        val rectH = h - padY * 2
        val corner = rectH * 0.32f
        val notchR = rectH * 0.19f

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFB24A), PrimaryOrange, PrimaryOrangeDark),
                start = Offset(0f, padY),
                end = Offset(w, h - padY)
            ),
            topLeft = Offset(w * 0.05f, padY),
            size = Size(w * 0.90f, rectH),
            cornerRadius = CornerRadius(corner, corner)
        )

        drawCircle(color = Color.White, radius = notchR, center = Offset(w * 0.05f, h * 0.5f))
        drawCircle(color = Color.White, radius = notchR, center = Offset(w * 0.95f, h * 0.5f))

        // Three vertical perforation dots
        val dotR = rectH * 0.07f
        drawCircle(color = Color.White, radius = dotR, center = Offset(w * 0.5f, h * 0.37f))
        drawCircle(color = Color.White, radius = dotR, center = Offset(w * 0.5f, h * 0.50f))
        drawCircle(color = Color.White, radius = dotR, center = Offset(w * 0.5f, h * 0.63f))
    }
}

/**
 * Golden 3D Crown icon for TicketSave Point banner (Image 5).
 */
@Composable
fun Crown3DIcon(
    modifier: Modifier = Modifier.size(30.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val crownPath = Path().apply {
            moveTo(w * 0.14f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.92f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.78f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFE066), BrandGold, BrandGoldDark)
            )
        )
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.14f, h * 0.76f),
            size = Size(w * 0.72f, h * 0.12f),
            cornerRadius = CornerRadius(h * 0.06f, h * 0.06f)
        )
        // Crown tips
        drawCircle(color = Color(0xFFFFEA85), radius = w * 0.055f, center = Offset(w * 0.09f, h * 0.28f))
        drawCircle(color = Color(0xFFFFEA85), radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.18f))
        drawCircle(color = Color(0xFFFFEA85), radius = w * 0.055f, center = Offset(w * 0.91f, h * 0.28f))
    }
}

/**
 * Soft-3D Category Icon tile for HomeScreen (Image 2).
 */
@Composable
fun CategorySoft3DTile(
    categoryName: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, iconVector, gradientColors) = when (categoryName) {
        "Ca sĩ" -> Triple(
            PastelBlueBg,
            Icons.Default.Mic,
            listOf(Color(0xFF4CA3FF), SecondaryBlue, Color(0xFF1E3A8A))
        )
        "Bóng đá" -> Triple(
            PastelBlueBg,
            Icons.Default.SportsSoccer,
            listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))
        )
        "Concert" -> Triple(
            PastelBlueBg,
            Icons.Default.MusicNote,
            listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark)
        )
        "Lễ hội" -> Triple(
            PastelBlueBg,
            Icons.Default.Celebration,
            listOf(Color(0xFFFF8A3D), DiscountBadgeRed, SecondaryBlue)
        )
        "Hài kịch" -> Triple(
            PastelBlueBg,
            Icons.Default.TheaterComedy,
            listOf(SecondaryBlueLight, SecondaryBlue, Color(0xFFFFB020))
        )
        "Triển lãm" -> Triple(
            PastelOrangeBg,
            Icons.Default.Photo,
            listOf(PrimaryOrangeLight, PrimaryOrange, SuccessGreen)
        )
        else -> Triple(
            PastelBlueBg,
            Icons.Default.FlightTakeoff,
            listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark)
        )
    }

    Box(
        modifier = modifier
            .size(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bgColor.copy(alpha = 0.7f), bgColor)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Soft3DGradientIcon(
            imageVector = iconVector,
            contentDescription = categoryName,
            gradientColors = gradientColors,
            modifier = Modifier.size(27.dp)
        )
    }
}

/**
 * Glossy Gradient CTA Button with soft colored glow (Images 1, 4, 6, 7).
 */
@Composable
fun Soft3DGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOrange: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 50.dp,
    cornerRadius: Dp = 25.dp,
    fontSize: TextUnit = 15.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp)
) {
    val brush = if (isOrange) OrangeButtonGradient else BlueButtonGradient
    val shadowColor = if (isOrange) PrimaryOrange else SecondaryBlue

    Box(
        modifier = modifier
            .height(height)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = shadowColor.copy(alpha = 0.35f),
                spotColor = shadowColor.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush = brush)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.4f), Color.Transparent)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clickable(onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Wallpaper placeholder illustration with layered photo frame + blue "+" circle badge (Image 7).
 */
@Composable
fun WallpaperPlaceholderIllustration(
    modifier: Modifier = Modifier.size(92.dp, 72.dp)
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft blue cloud backdrop
            drawCircle(
                color = PastelBlueBg,
                radius = h * 0.42f,
                center = Offset(w * 0.25f, h * 0.52f)
            )
            drawCircle(
                color = PastelBlueBg,
                radius = h * 0.36f,
                center = Offset(w * 0.72f, h * 0.45f)
            )

            // Back tilted card
            drawRoundRect(
                color = Color(0xFFBBD7FF),
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.62f, h * 0.66f),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )

            // Front white photo frame
            val cardLeft = w * 0.20f
            val cardTop = h * 0.08f
            val cardW = w * 0.60f
            val cardH = h * 0.66f

            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cardLeft, cardTop),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF93C5FD),
                topLeft = Offset(cardLeft, cardTop),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Sky inside frame
            val innerPad = 5.dp.toPx()
            val innerL = cardLeft + innerPad
            val innerT = cardTop + innerPad
            val innerW = cardW - innerPad * 2
            val innerH = cardH - innerPad * 2
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFD6EAFF), Color(0xFFF0F7FF))
                ),
                topLeft = Offset(innerL, innerT),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Sun
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFD84D), Color(0xFFFFA000))),
                radius = innerH * 0.18f,
                center = Offset(innerL + innerW * 0.76f, innerT + innerH * 0.28f)
            )

            // Green hills
            val hill1 = Path().apply {
                moveTo(innerL, innerT + innerH)
                lineTo(innerL, innerT + innerH * 0.68f)
                quadraticTo(
                    innerL + innerW * 0.28f, innerT + innerH * 0.30f,
                    innerL + innerW * 0.58f, innerT + innerH * 0.72f
                )
                lineTo(innerL + innerW * 0.58f, innerT + innerH)
                close()
            }
            drawPath(hill1, color = SuccessGreen)

            val hill2 = Path().apply {
                moveTo(innerL + innerW * 0.38f, innerT + innerH)
                quadraticTo(
                    innerL + innerW * 0.70f, innerT + innerH * 0.44f,
                    innerL + innerW, innerT + innerH * 0.70f
                )
                lineTo(innerL + innerW, innerT + innerH)
                close()
            }
            drawPath(hill2, color = SuccessGreenDark)

            // Little sparkle rays on left
            drawLine(
                color = SecondaryBlue,
                start = Offset(w * 0.04f, h * 0.30f),
                end = Offset(w * 0.11f, h * 0.36f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = SecondaryBlue,
                start = Offset(w * 0.02f, h * 0.46f),
                end = Offset(w * 0.10f, h * 0.47f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Blue "+" badge at bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-4).dp, y = (-2).dp)
                .size(28.dp)
                .shadow(4.dp, CircleShape, spotColor = SecondaryBlue)
                .clip(CircleShape)
                .background(BlueButtonGradient)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Soft-3D Empty Calendar illustration with checkmark (Image 3).
 */
@Composable
fun EmptyCalendarIllustration(
    modifier: Modifier = Modifier.size(72.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft cloud circle
        drawCircle(
            color = PastelBlueBg,
            radius = w * 0.44f,
            center = Offset(w * 0.5f, h * 0.56f)
        )

        val calL = w * 0.18f
        val calT = h * 0.22f
        val calW = w * 0.64f
        val calH = h * 0.60f

        // Calendar body
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(calL, calT),
            size = Size(calW, calH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF7B8CA6),
            topLeft = Offset(calL, calT),
            size = Size(calW, calH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Calendar header bar
        drawRoundRect(
            color = Color(0xFF7B8CA6),
            topLeft = Offset(calL, calT),
            size = Size(calW, calH * 0.26f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        // Binding rings
        drawLine(
            color = Color(0xFF7B8CA6),
            start = Offset(calL + calW * 0.28f, calT - 5.dp.toPx()),
            end = Offset(calL + calW * 0.28f, calT + 5.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF7B8CA6),
            start = Offset(calL + calW * 0.72f, calT - 5.dp.toPx()),
            end = Offset(calL + calW * 0.72f, calT + 5.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Checkmark inside
        val checkPath = Path().apply {
            moveTo(calL + calW * 0.34f, calT + calH * 0.62f)
            lineTo(calL + calW * 0.47f, calT + calH * 0.74f)
            lineTo(calL + calW * 0.68f, calT + calH * 0.50f)
        }
        drawPath(
            path = checkPath,
            color = Color(0xFF64748B),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
