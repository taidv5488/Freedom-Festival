package com.example.ticketsave.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.repository.CalendarDayModel
import com.example.ticketsave.data.repository.CalendarHelper
import com.example.ticketsave.ui.components.EmptyCalendarIllustration
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.theme.BlueButtonGradient
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PastelRedBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: TicketViewModel,
    onTicketClick: (Ticket) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookedTickets: List<BookedTicket> by viewModel.bookedTickets.collectAsState()
    val allTickets: List<Ticket> by viewModel.tickets.collectAsState()
    val favoriteTickets = remember(allTickets) { allTickets.filter { it.isFavorite } }

    var currentCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    val year = currentCalendar.get(Calendar.YEAR)
    val month = currentCalendar.get(Calendar.MONTH) // 0-based

    var selectedDateStr by remember {
        mutableStateOf(
            String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, currentCalendar.get(Calendar.DAY_OF_MONTH))
        )
    }

    val daysInMonth: List<CalendarDayModel> = remember(year, month, bookedTickets, favoriteTickets) {
        val rawDays = CalendarHelper.getMonthDays(year, month)
        rawDays.map { day ->
            val bookedForDay: List<String> = bookedTickets.filter { booked: BookedTicket ->
                CalendarHelper.parseDateToStandardString(booked.ticket.date) == day.dateString
            }.map { booked: BookedTicket -> booked.ticket.title }

            val favForDay: List<String> = favoriteTickets.filter { fav: Ticket ->
                CalendarHelper.parseDateToStandardString(fav.date) == day.dateString
            }.map { fav: Ticket -> fav.title }

            day.copy(bookedTitles = bookedForDay, favoriteTitles = favForDay)
        }
    }

    val selectedBookedTickets: List<BookedTicket> = remember(selectedDateStr, bookedTickets) {
        bookedTickets.filter { booked: BookedTicket ->
            CalendarHelper.parseDateToStandardString(booked.ticket.date) == selectedDateStr
        }
    }

    val selectedFavoriteTickets: List<Ticket> = remember(selectedDateStr, favoriteTickets) {
        favoriteTickets.filter { fav: Ticket ->
            CalendarHelper.parseDateToStandardString(fav.date) == selectedDateStr
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Soft Clean Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Soft3DIconBadge(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "Lịch",
                containerColor = PastelBlueBg,
                gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
                containerSize = 48.dp,
                iconSize = 26.dp,
                shape = RoundedCornerShape(15.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lịch Sự Kiện & Vé",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Lịch hiển thị lịch, 🎟️ (Vé đã đặt) và ❤️ (Sự kiện yêu thích)",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Main Calendar Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = SecondaryBlue.copy(alpha = 0.08f),
                    spotColor = SecondaryBlue.copy(alpha = 0.12f)
                ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                // Month Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val cal = currentCalendar.clone() as Calendar
                            cal.add(Calendar.MONTH, -1)
                            currentCalendar = cal
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PastelBlueBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Tháng trước",
                            tint = SecondaryBlue
                        )
                    }

                    Text(
                        text = "Tháng ${month + 1} - $year",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = {
                            val cal = currentCalendar.clone() as Calendar
                            cal.add(Calendar.MONTH, 1)
                            currentCalendar = cal
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PastelBlueBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Tháng sau",
                            tint = SecondaryBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Weekday Labels
                val weekDays = listOf("Th 2", "Th 3", "Th 4", "Th 5", "Th 6", "Th 7", "CN")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    weekDays.forEach { wDay ->
                        Text(
                            text = wDay,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Calendar Days Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(255.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    userScrollEnabled = false
                ) {
                    items(daysInMonth) { day ->
                        val isSelected = day.dateString == selectedDateStr
                        val hasBooked = day.bookedTitles.isNotEmpty()
                        val hasFav = day.favoriteTitles.isNotEmpty()

                        Box(
                            modifier = Modifier
                                .aspectRatio(0.92f)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .shadow(
                                                elevation = 8.dp,
                                                shape = RoundedCornerShape(13.dp),
                                                spotColor = SecondaryBlue.copy(alpha = 0.45f)
                                            )
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(BlueButtonGradient)
                                    } else if (hasBooked) {
                                        Modifier
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(PastelBlueBg)
                                            .border(1.dp, SecondaryBlue.copy(alpha = 0.35f), RoundedCornerShape(13.dp))
                                    } else {
                                        Modifier
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(Color.Transparent)
                                    }
                                )
                                .clickable { selectedDateStr = day.dateString },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = day.dayNumber.toString(),
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected || hasBooked || day.isCurrentMonth) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isSelected -> Color.White
                                        hasBooked -> SecondaryBlue
                                        day.isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                        else -> TextSecondary.copy(alpha = 0.4f)
                                    }
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                    } else {
                                        if (hasBooked) {
                                            Text("🎟️", fontSize = 9.sp)
                                        }
                                        if (hasFav) {
                                            Text("❤️", fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Date Event Details Section
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Soft3DIconBadge(
                            imageVector = Icons.Default.CalendarMonth,
                            containerColor = PastelBlueBg,
                            gradientColors = listOf(SecondaryBlueLight, SecondaryBlue),
                            containerSize = 30.dp,
                            iconSize = 16.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sự kiện ngày: $selectedDateStr",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryBlue
                        )
                    }
                    Text(
                        text = "${selectedBookedTickets.size + selectedFavoriteTickets.size} sự kiện",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedBookedTickets.isEmpty() && selectedFavoriteTickets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            EmptyCalendarIllustration(modifier = Modifier.size(76.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Không có vé đã đặt (🎟️) hoặc sự kiện yêu thích (❤️) nào\nvào ngày này.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(selectedBookedTickets) { booked ->
                            Card(
                                onClick = { onTicketClick(booked.ticket) },
                                colors = CardDefaults.cardColors(containerColor = PastelBlueBg.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Soft3DIconBadge(
                                        imageVector = Icons.Default.ConfirmationNumber,
                                        containerColor = Color.White,
                                        gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
                                        containerSize = 40.dp,
                                        iconSize = 20.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "🎟️ ĐÃ ĐẶT VÉ",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = PrimaryOrange
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = booked.packageName,
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "🎟️ " + booked.ticket.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${booked.ticket.location} • ${booked.ticket.time}",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        items(selectedFavoriteTickets) { favTicket ->
                            Card(
                                onClick = { onTicketClick(favTicket) },
                                colors = CardDefaults.cardColors(containerColor = PastelRedBg.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Soft3DIconBadge(
                                        imageVector = Icons.Default.Favorite,
                                        containerColor = Color.White,
                                        gradientColors = listOf(Color(0xFFFF8086), DiscountBadgeRed),
                                        containerSize = 40.dp,
                                        iconSize = 20.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "❤️ YÊU THÍCH",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DiscountBadgeRed
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "❤️ " + favTicket.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${favTicket.location} • ${favTicket.time}",
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
