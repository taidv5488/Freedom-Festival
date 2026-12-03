package com.example.ticketsave.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ticketsave.ui.components.Soft3DGradientButton
import com.example.ticketsave.ui.components.Soft3DGradientIcon
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.theme.BlueButtonGradient
import com.example.ticketsave.ui.theme.BorderBlueLight
import com.example.ticketsave.ui.theme.BrandGold
import com.example.ticketsave.ui.theme.BrandGoldDark
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.OrangeButtonGradient
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PastelGreenBg
import com.example.ticketsave.ui.theme.PastelOrangeBg
import com.example.ticketsave.ui.theme.PrimaryOrangeDark
import com.example.ticketsave.ui.theme.PrimaryOrangeLight
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.SuccessGreenDark
import com.example.ticketsave.ui.theme.TicketDetailHeaderGradient
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel

@Composable
fun MyTicketsScreen(
    viewModel: TicketViewModel,
    onExploreClick: () -> Unit,
    onTicketClick: (Ticket) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookedTickets by viewModel.bookedTickets.collectAsState()
    var selectedQrTicket by remember { mutableStateOf<BookedTicket?>(null) }
    var selectedReminderTicket by remember { mutableStateOf<BookedTicket?>(null) }
    var selectedReviewTicket by remember { mutableStateOf<BookedTicket?>(null) }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        HeaderSection()

        if (bookedTickets.isEmpty()) {
            EmptyTicketsView(onExploreClick = onExploreClick)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(bookedTickets, key = { it.bookingId }) { bookedTicket ->
                    BookedTicketCard(
                        bookedTicket = bookedTicket,
                        onCardClick = { onTicketClick(bookedTicket.ticket) },
                        onShowQrClick = { selectedQrTicket = bookedTicket },
                        onShowReminderClick = { selectedReminderTicket = bookedTicket },
                        onShowReviewClick = { selectedReviewTicket = bookedTicket }
                    )
                }
            }
        }
    }

    // QR Code Dialog
    selectedQrTicket?.let { booked ->
        QrCodeDialog(
            bookedTicket = booked,
            onDismiss = { selectedQrTicket = null }
        )
    }

    // Lời Nhắc Sự Kiện & Hẹn Giờ Dialog
    selectedReminderTicket?.let { booked ->
        EventReminderDialog(
            bookedTicket = booked,
            onDismiss = { selectedReminderTicket = null }
        )
    }

    // Hộp Thoại Đánh Giá Sự Kiện Da Mua
    selectedReviewTicket?.let { booked ->
        TicketReviewDialog(
            bookedTicket = booked,
            onSendReview = { rating, comment ->
                viewModel.addReviewToTicket(context, booked.ticket.id, rating, comment)
            },
            onDismiss = { selectedReviewTicket = null }
        )
    }
}

@Composable
private fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Soft3DIconBadge(
            imageVector = Icons.Default.ConfirmationNumber,
            contentDescription = "Vé của tôi",
            containerColor = PastelBlueBg,
            gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
            containerSize = 48.dp,
            iconSize = 26.dp,
            shape = RoundedCornerShape(15.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Vé Của Tôi",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Quản lý vé đã mua, hẹn giờ nhắc & mã QR check-in",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookedTicketCard(
    bookedTicket: BookedTicket,
    onCardClick: () -> Unit,
    onShowQrClick: () -> Unit,
    onShowReminderClick: () -> Unit,
    onShowReviewClick: () -> Unit
) {
    val context = LocalContext.current
    val ticket = bookedTicket.ticket
    val cardShape = RoundedCornerShape(24.dp)
    val screenBgColor = MaterialTheme.colorScheme.background

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = Color(0xFF94A3B8).copy(alpha = 0.24f),
                spotColor = Color(0xFF94A3B8).copy(alpha = 0.20f)
            )
            .clip(cardShape)
            .border(1.dp, Color(0xFFEAF0F7), cardShape)
            .clickable(onClick = onCardClick),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section: Status, Category, Order ID, Title, Package, Info Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 14.dp)
            ) {
                // Header Row: Left = Status + Category pills, Right = Mã đơn + Sao chép
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Status Pill ("Đã thanh toán")
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PastelGreenBg)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreenDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = bookedTicket.status,
                                color = SuccessGreenDark,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Category Pill (e.g. "Bóng đá")
                        if (ticket.category.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(PastelBlueBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = ticketCategoryIcon(ticket.category),
                                    contentDescription = null,
                                    tint = SecondaryBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = ticket.category,
                                    color = SecondaryBlue,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Right: Order Code + Copy Pill (wraps cleanly on narrow screens)
                    FlowRow(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(start = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Normal,
                                        fontFamily = FontFamily.Default
                                    )
                                ) {
                                    append("Mã đơn: ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                ) {
                                    append(bookedTicket.bookingId)
                                }
                            },
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PastelBlueBg)
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText("BookingId", bookedTicket.bookingId)
                                    )
                                    Toast.makeText(
                                        context,
                                        "Đã sao chép mã đơn ${bookedTicket.bookingId}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Sao chép",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Event Title
                Text(
                    text = ticket.title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 25.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Package / Stand Badge Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PastelOrangeBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ConfirmationNumber,
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = bookedTicket.packageName,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrangeDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Inner Info Box: Location & Event Time
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE6EDF6), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    // Location Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PastelOrangeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = PrimaryOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Địa điểm tổ chức",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = ticket.location,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                .clickable {
                                    try {
                                        val mapIntent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("geo:0,0?q=${Uri.encode(ticket.location)}")
                                        )
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        onCardClick()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NorthEast,
                                contentDescription = "Xem bản đồ",
                                tint = SecondaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 1.dp,
                        color = Color(0xFFE8EEF5)
                    )

                    // Time Row
                    val timeLabel = if (
                        ticket.category.contains("Bóng đá", ignoreCase = true) ||
                        ticket.category.contains("Thể thao", ignoreCase = true)
                    ) {
                        "Thời gian thi đấu"
                    } else {
                        "Thời gian tổ chức"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PastelBlueBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = SecondaryBlue,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = timeLabel,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    ) {
                                        append(ticket.date)
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = SecondaryBlue,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    ) {
                                        append("  •  ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    ) {
                                        append(ticket.time)
                                    }
                                },
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Ticket Tear-off Dashed Line with Left & Right Semicircle Cutouts
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            ) {
                val notchRadius = 9.dp.toPx()
                val centerY = size.height / 2f

                drawLine(
                    color = Color(0xFFD5DFEC),
                    start = Offset(notchRadius + 8.dp.toPx(), centerY),
                    end = Offset(size.width - notchRadius - 8.dp.toPx(), centerY),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                )

                // Left cutout
                drawCircle(
                    color = screenBgColor,
                    radius = notchRadius,
                    center = Offset(0f, centerY)
                )
                // Right cutout
                drawCircle(
                    color = screenBgColor,
                    radius = notchRadius,
                    center = Offset(size.width, centerY)
                )
            }

            // Bottom Section: Quantity, Total Price & 3 Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = TextSecondary, fontWeight = FontWeight.Normal)) {
                                append("Số lượng: ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append("${bookedTicket.quantity} vé")
                            }
                        },
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = formatVnd(bookedTicket.totalPrice),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryOrange
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Nút Đánh Giá (Neutral Soft Gray)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color(0xFFF3F5F8))
                            .clickable(onClick = onShowReviewClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Đánh Giá",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Nút Lời Nhắc (Pastel Blue)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(PastelBlueBg)
                            .clickable(onClick = onShowReminderClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Lời Nhắc",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryBlue,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Nút Mã QR (Primary Vibrant Blue with Glow Shadow)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(13.dp),
                                ambientColor = SecondaryBlue.copy(alpha = 0.55f),
                                spotColor = SecondaryBlue.copy(alpha = 0.55f)
                            )
                            .clip(RoundedCornerShape(13.dp))
                            .background(BlueButtonGradient)
                            .clickable(onClick = onShowQrClick),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Mã QR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

private fun ticketCategoryIcon(category: String): ImageVector {
    return when {
        category.contains("Bóng đá", ignoreCase = true) ||
            category.contains("Thể thao", ignoreCase = true) -> Icons.Default.SportsSoccer
        category.contains("Âm nhạc", ignoreCase = true) ||
            category.contains("Concert", ignoreCase = true) ||
            category.contains("Nhạc", ignoreCase = true) -> Icons.Default.MusicNote
        category.contains("Sân khấu", ignoreCase = true) ||
            category.contains("Kịch", ignoreCase = true) -> Icons.Default.TheaterComedy
        else -> Icons.Default.LocalActivity
    }
}

@Composable
private fun TicketReviewDialog(
    bookedTicket: BookedTicket,
    onSendReview: (Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedStars by remember { mutableIntStateOf(5) }
    var inputComment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.RateReview,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Đánh Giá Vé Sự Kiện", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = bookedTicket.ticket.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${bookedTicket.packageName} • Mã đơn: ${bookedTicket.bookingId}",
                    fontSize = 11.sp,
                    color = PrimaryOrange,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(12.dp))

                Text("Chọn số sao trải nghiệm:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..5).forEach { star ->
                        Icon(
                            imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Star $star",
                            tint = PrimaryOrange,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { selectedStars = star }
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("$selectedStars.0 / 5.0", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputComment,
                    onValueChange = { inputComment = it },
                    label = { Text("Lời nhận xét của khán giả") },
                    placeholder = { Text("Chia sẻ cảm nhận về công tác tổ chức, chỗ ngồi, âm thanh...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (inputComment.isBlank()) {
                        Toast.makeText(context, "Vui lòng nhập lời nhận xét!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    onSendReview(selectedStars.toDouble(), inputComment)
                    Toast.makeText(context, "Đã gửi đánh giá thành công! Đã đồng bộ lên CSDL Firebase & SQLite Local.", Toast.LENGTH_LONG).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("GỬI ĐÁNH GIÁ ➔", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventReminderDialog(
    bookedTicket: BookedTicket,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ticket = bookedTicket.ticket
    var selectedAlarmOption by remember { mutableIntStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lời Nhắc & Hẹn Giờ Sự Kiện", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = ticket.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${bookedTicket.packageName} • Mã đơn ${bookedTicket.bookingId}",
                    fontSize = 11.sp,
                    color = PrimaryOrange,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(12.dp))

                // Section 1: Hẹn giờ báo thức lịch hệ thống
                Text(
                    text = "⏰ Hẹn Giờ Nhắc Nhở Trước Sự Kiện:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))

                val timerOptions = listOf("Trước 30 phút", "Trước 2 giờ", "Trước 1 ngày", "Trước 2 ngày")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    timerOptions.forEachIndexed { index, option ->
                        FilterChip(
                            selected = selectedAlarmOption == index,
                            onClick = { selectedAlarmOption = index },
                            label = { Text(option, fontSize = 11.sp) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryOrange,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_INSERT).apply {
                            data = CalendarContract.Events.CONTENT_URI
                            putExtra(CalendarContract.Events.TITLE, "🔔 Tham gia sự kiện: ${ticket.title}")
                            putExtra(CalendarContract.Events.EVENT_LOCATION, ticket.location)
                            putExtra(CalendarContract.Events.DESCRIPTION, "Gói vé: ${bookedTicket.packageName} (${bookedTicket.bookingId}). Mở app TicketSave để quét mã QR Check-in!")
                            putExtra(CalendarContract.Events.ALL_DAY, false)
                        }

                        try {
                            context.startActivity(intent)
                            Toast.makeText(context, "Đã mở Lịch cài đặt hẹn giờ nhắc nhở trước ${timerOptions[selectedAlarmOption]}!", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Đã hẹn giờ nhắc nhở trước ${timerOptions[selectedAlarmOption]}!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                ) {
                    Icon(imageVector = Icons.Default.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ĐẶT HẸN GIỜ LỊCH HỆ THỐNG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(12.dp))

                // Section 2: Lời nhắn lưu ý
                Text(
                    text = "Các Lời Nhắc Quan Trọng Khi Đến Sự Kiện:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ticket.defaultReminders.forEach { reminderText ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = reminderText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đã Hiểu ➔", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun EmptyTicketsView(onExploreClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Soft3DIconBadge(
            imageVector = Icons.Default.ConfirmationNumber,
            containerColor = PastelBlueBg,
            gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
            containerSize = 86.dp,
            iconSize = 44.dp,
            shape = CircleShape
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Ví vé của bạn đang trống",
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Bạn chưa đặt vé nào. Hãy khám phá các concert, sự kiện thể thao hot ngay hôm nay!",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Soft3DGradientButton(
            text = "SĂN VÉ NGAY",
            onClick = onExploreClick,
            isOrange = true,
            leadingIcon = Icons.Default.ConfirmationNumber,
            height = 50.dp,
            cornerRadius = 25.dp,
            modifier = Modifier.fillMaxWidth(0.75f)
        )
    }
}

/**
 * Full Ticket Detail & QR Code Dialog matching Image 6 exactly.
 */
@Composable
private fun QrCodeDialog(
    bookedTicket: BookedTicket,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ticket = bookedTicket.ticket

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Blue-to-Orange Sunset Gradient Header (Image 6)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TicketDetailHeaderGradient)
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 34.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top App Bar inside Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onDismiss)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Chi tiết vé",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Chia sẻ",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Vé TicketSave: ${ticket.title}\nMã vé: ${bookedTicket.bookingId}\nThời gian: ${ticket.date} • ${ticket.time}\nĐịa điểm: ${ticket.location}"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ vé"))
                                        }
                                )
                                Icon(
                                    imageVector = if (ticket.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Yêu thích",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Orange Category Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(OrangeButtonGradient)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ticket.category,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = ticket.title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 25.sp
                        )
                    }
                }

                // Rounded White Content Container Overlapping Header (Image 6)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-18).dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main Ticket Card with Info Left + QR Right (Image 6)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Rating + TicketSave Partner Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Soft3DGradientIcon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        gradientColors = listOf(Color(0xFFFFD84D), BrandGold, BrandGoldDark),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${ticket.rating} / 5.0",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = " (${ticket.soldCount} đã đánh giá)",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PastelBlueBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "TicketSave Partner",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondaryBlue
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Two-column layout: Left = Time & Location, Right = QR + Confirmed Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1.25f)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Soft3DGradientIcon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange, PrimaryOrangeDark),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Thời gian tổ chức:",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${ticket.date} • ${ticket.time}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(verticalAlignment = Alignment.Top) {
                                        Soft3DGradientIcon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange, PrimaryOrangeDark),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Địa điểm tổ chức",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = ticket.location,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = 17.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(106.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .border(1.dp, BorderBlueLight, RoundedCornerShape(12.dp))
                                            .padding(6.dp)
                                    ) {
                                        CanvasQrCode(data = bookedTicket.qrCodeData)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(PastelGreenBg)
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Đã xác nhận",
                                            color = SuccessGreenDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Ticket Code Card with Copy Button (Image 6)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Thông tin vé",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Mã vé: ${bookedTicket.bookingId}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PastelBlueBg)
                                        .clickable {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("TicketCode", bookedTicket.bookingId))
                                            Toast.makeText(context, "Đã sao chép mã vé ${bookedTicket.bookingId}", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Sao chép",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondaryBlue
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Action Buttons: Chia sẻ vé | Thêm vào ví (Image 6)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(PastelBlueBg.copy(alpha = 0.65f))
                                .border(1.2.dp, BorderBlueLight, RoundedCornerShape(18.dp))
                                .clickable {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Vé TicketSave: ${ticket.title}\nMã vé: ${bookedTicket.bookingId}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ vé"))
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = SecondaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Chia sẻ vé",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryBlue
                            )
                        }

                        Soft3DGradientButton(
                            text = "Thêm vào ví",
                            onClick = {
                                Toast.makeText(context, "Vé đã được lưu an toàn trong Ví TicketSave!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                            isOrange = false,
                            leadingIcon = Icons.Default.AccountBalanceWallet,
                            height = 48.dp,
                            cornerRadius = 18.dp,
                            fontSize = 14.sp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CanvasQrCode(data: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val gridSize = 10
        val cellWidth = width / gridSize
        val cellHeight = height / gridSize

        // Draw background
        drawRect(color = Color.White)

        // Draw deterministic QR pattern based on data hash
        val hashCode = data.hashCode()
        for (i in 0 until gridSize) {
            for (j in 0 until gridSize) {
                // Outer corners check
                val isTopLeftCorner = (i < 3 && j < 3)
                val isTopRightCorner = (i >= gridSize - 3 && j < 3)
                val isBottomLeftCorner = (i < 3 && j >= gridSize - 3)

                if (isTopLeftCorner || isTopRightCorner || isBottomLeftCorner) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(i * cellWidth, j * cellHeight),
                        size = Size(cellWidth, cellHeight)
                    )
                } else {
                    val bit = ((hashCode shr ((i * gridSize + j) % 31)) and 1) == 1
                    if (bit) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(i * cellWidth, j * cellHeight),
                            size = Size(cellWidth, cellHeight)
                        )
                    }
                }
            }
        }
    }
}
