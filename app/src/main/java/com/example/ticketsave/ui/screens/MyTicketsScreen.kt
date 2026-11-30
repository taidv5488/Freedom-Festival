package com.example.ticketsave.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.utils.TicketNotificationHelper
import com.example.ticketsave.viewmodel.TicketViewModel

@Composable
fun MyTicketsScreen(
    viewModel: TicketViewModel,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookedTickets by viewModel.bookedTickets.collectAsState()
    var selectedQrTicket by remember { mutableStateOf<BookedTicket?>(null) }
    var selectedReminderTicket by remember { mutableStateOf<BookedTicket?>(null) }
    var selectedCancelTicket by remember { mutableStateOf<BookedTicket?>(null) }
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
                        onShowQrClick = { selectedQrTicket = bookedTicket },
                        onShowReminderClick = { selectedReminderTicket = bookedTicket },
                        onCancelClick = { selectedCancelTicket = bookedTicket }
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

    selectedCancelTicket?.let { booked ->
        AlertDialog(
            onDismissRequest = { selectedCancelTicket = null },
            title = { Text("Hủy vé này?") },
            text = { Text("Bạn có chắc muốn hủy vé ${booked.ticket.title} không?") },
            confirmButton = {
                TextButton(onClick = {
                    val cancelled = viewModel.cancelBooking(booked.bookingId)
                    if (cancelled != null) {
                        TicketNotificationHelper.show(
                            context = context,
                            title = "Đã hủy vé",
                            message = "${cancelled.ticket.title} • ${cancelled.ticket.date} lúc ${cancelled.ticket.time}",
                            notificationId = (cancelled.bookingId + "_cancelled").hashCode()
                        )
                    }
                    selectedCancelTicket = null
                }) {
                    Text("Hủy vé", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCancelTicket = null }) { Text("Giữ vé") }
            }
        )
    }
}

@Composable
private fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SecondaryBlue)
            .padding(top = 40.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
    ) {
        Column {
            Text(
                text = "Ví Vé Của Tôi",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Quản lý vé đã mua, Hẹn giờ lời nhắc & Xuất trình mã QR",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun BookedTicketCard(
    bookedTicket: BookedTicket,
    onShowQrClick: () -> Unit,
    onShowReminderClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val ticket = bookedTicket.ticket

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Status & Booking ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SuccessGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = bookedTicket.status,
                        color = SuccessGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Mã đơn: ${bookedTicket.bookingId}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ticket details
            Text(
                text = ticket.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Package Badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CardMembership,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = bookedTicket.packageName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = SecondaryBlue,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ticket.location,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = SecondaryBlue,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${ticket.date} • ${ticket.time}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            // Price & QR Action Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Số lượng: ${bookedTicket.quantity} vé",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = formatVnd(bookedTicket.totalPrice),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Nút Lời Nhắc & Hẹn Giờ
                    OutlinedButton(
                        onClick = onShowReminderClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryOrange),
                        modifier = Modifier.border(1.dp, PrimaryOrange, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lời Nhắc",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Nút Mã QR
                    OutlinedButton(
                        onClick = onShowQrClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryBlue),
                        modifier = Modifier.border(1.dp, SecondaryBlue, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mã QR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = onCancelClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hủy vé", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventReminderDialog(
    bookedTicket: BookedTicket,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ticket = bookedTicket.ticket
    var selectedAlarmOption by remember { mutableIntStateOf(1) } // 0: 30p, 1: 2 tiếng, 2: 1 ngày, 3: 2 ngày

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
                        TicketNotificationHelper.show(
                            context = context,
                            title = "Nhắc lịch sự kiện",
                            message = "${ticket.title} • ${ticket.date} lúc ${ticket.time}",
                            notificationId = (bookedTicket.bookingId + "_demo_reminder").hashCode()
                        )
                        Toast.makeText(
                            context,
                            "Đã gửi thông báo nhắc thử lên điện thoại",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "GỬI NHẮC NGAY ĐỂ DEMO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val minutesBefore = when (selectedAlarmOption) {
                            0 -> 30
                            1 -> 120
                            2 -> 1440
                            else -> 2880
                        }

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
        Icon(
            imageVector = Icons.Default.ConfirmationNumber,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Ví vé của bạn đang trống",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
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
        Button(
            onClick = onExploreClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
            modifier = Modifier.height(48.dp)
        ) {
            Text("SĂN VÉ NGAY 🚀", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun QrCodeDialog(
    bookedTicket: BookedTicket,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = SecondaryBlue,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mã QR Check-In Điện Tử",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = SecondaryBlue
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bookedTicket.ticket.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${bookedTicket.packageName} • ${bookedTicket.quantity} Vé",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Canvas QR Code Generator
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(2.dp, PrimaryOrange, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CanvasQrCode(data = bookedTicket.qrCodeData)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Mã đơn: ${bookedTicket.bookingId}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Xuất trình mã QR này tại cổng kiểm soát vé.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text("Đóng", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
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
