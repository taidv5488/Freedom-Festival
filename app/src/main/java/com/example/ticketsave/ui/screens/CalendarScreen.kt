package com.example.ticketsave.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.TextPrimary
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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

    // Events for selected date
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
    ) {
        // Top Header Bar
        Surface(
            color = SecondaryBlue,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📅 Lịch Sự Kiện & Ví Vé",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Badge(containerColor = PrimaryOrange) {
                        Text(
                            text = "${bookedTickets.size} Vé đã đặt",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Lịch hiển thị biểu tượng 🎟️ (Vé đã đặt) và ❤️ (Sự kiện yêu thích)",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        // Month Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    .background(SecondaryBlue.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Tháng trước", tint = SecondaryBlue)
            }

            Text(
                text = "${CalendarHelper.monthNames[month]}, $year",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            IconButton(
                onClick = {
                    val cal = currentCalendar.clone() as Calendar
                    cal.add(Calendar.MONTH, 1)
                    currentCalendar = cal
                },
                modifier = Modifier
                    .background(SecondaryBlue.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Tháng sau", tint = SecondaryBlue)
            }
        }

        // Weekday Headers
        val weekDays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            weekDays.forEach { wDay ->
                Text(
                    text = wDay,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Calendar Month Grid (7 columns)
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.48f)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(daysInMonth) { day ->
                val isSelected = day.dateString == selectedDateStr
                val hasBooked = day.bookedTitles.isNotEmpty()
                val hasFav = day.favoriteTitles.isNotEmpty()

                Card(
                    onClick = { selectedDateStr = day.dateString },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isSelected -> PrimaryOrange
                            hasBooked -> SecondaryBlue.copy(alpha = 0.5f)
                            hasFav -> MaterialTheme.colorScheme.surfaceVariant
                            day.isCurrentMonth -> MaterialTheme.colorScheme.surfaceVariant
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                        }
                    ),
                    border = if (isSelected) BorderStroke(1.5.dp, Color.White) else null,
                    modifier = Modifier
                        .aspectRatio(0.85f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = day.dayNumber.toString(),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected || hasBooked || hasFav) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                isSelected || hasBooked || hasFav -> Color.White
                                day.isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            }
                        )

                        // Icons for Booked (🎟️) and Favorite (❤️)
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (hasBooked) {
                                Text(text = "🎟️", fontSize = 10.sp)
                            }
                            if (hasFav) {
                                Text(text = "❤️", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.4f))

        // Selected Date Event Details Section
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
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
                    Text(
                        text = "📅 Sự kiện ngày: $selectedDateStr",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryBlue
                    )
                    Text(
                        text = "${selectedBookedTickets.size + selectedFavoriteTickets.size} sự kiện",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedBookedTickets.isEmpty() && selectedFavoriteTickets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.EventAvailable,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Không có vé đã đặt hoặc sự kiện yêu thích vào ngày này.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Booked Tickets
                        items(selectedBookedTickets) { booked ->
                            Card(
                                onClick = { onTicketClick(booked.ticket) },
                                colors = CardDefaults.cardColors(containerColor = SecondaryBlue.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(SecondaryBlue, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "🎟️ [ĐÃ ĐẶT VÉ]", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = booked.packageName, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                        }
                                        Text(
                                            text = booked.ticket.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "📍 ${booked.ticket.location} • ⏰ ${booked.ticket.time}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }

                        // Favorite Tickets
                        items(selectedFavoriteTickets) { favTicket ->
                            Card(
                                onClick = { onTicketClick(favTicket) },
                                colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.06f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color.Red, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "❤️ [YÊU THÍCH]", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                                        Text(
                                            text = favTicket.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "📍 ${favTicket.location} • ⏰ ${favTicket.time}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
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
