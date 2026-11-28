package com.example.ticketsave.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.LogoPinkEnd
import com.example.ticketsave.ui.theme.LogoPinkStart
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: TicketViewModel,
    onTicketClick: (Ticket) -> Unit,
    onCategoryClick: (String) -> Unit = {},
    onMapClick: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val tickets by viewModel.tickets.collectAsState()
    val user by viewModel.user.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    var showLocationDialog by remember { mutableStateOf(false) }
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0: Đề xuất, 1: Gần đây, 2: Mùa lá đỏ

    val displayName = if (user.isLoggedIn && user.name.isNotBlank()) user.name else "Admin"

    // Dynamically filter nearYouTickets based on selectedLocation
    val nearYouTickets = remember(tickets, selectedLocation) {
        val matched = tickets.filter { viewModel.isLocationMatch(it.location, selectedLocation) }
        if (matched.isNotEmpty()) matched else tickets.take(3)
    }
    val trendingTickets = remember(tickets, nearYouTickets) {
        val remaining = tickets.filterNot { nearYouTickets.contains(it) }
        if (remaining.isNotEmpty()) remaining else tickets
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        // 1. Header
        item {
            BrandingAndGreetingHeader(userName = displayName)
        }

        // 2. Sticky Search Bar
        stickyHeader {
            StickySearchBarSection(
                onSearchClick = { onCategoryClick("Tất cả") },
                onLocationClick = { showLocationDialog = true }
            )
        }

        // 3. Categories
        item {
            Spacer(modifier = Modifier.height(8.dp))
            CategoriesSection(onCategoryClick = onCategoryClick)
        }

        // 4. Sự kiện gần bạn (Horizontal Scroll)
        item {
            SectionTitle(
                title = "Sự kiện gần bạn • $selectedLocation",
                icon = Icons.Default.LocationOn,
                iconTint = DiscountBadgeRed
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                items(nearYouTickets) { ticket ->
                    NearYouTicketCard(
                        ticket = ticket,
                        onClick = { onTicketClick(ticket) },
                        onToggleFavorite = { viewModel.toggleFavorite(ticket) }
                    )
                }
            }
        }

        // 5. Klook Style Header Tabs ("Đề xuất", "Gần đây", "Mùa lá đỏ 🍁")
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Đề xuất",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedFilterTab == 0) PrimaryOrange else Color.Gray,
                    modifier = Modifier.clickable { selectedFilterTab = 0 }
                )
                Text(
                    text = "Gần đây",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedFilterTab == 1) PrimaryOrange else Color.Gray,
                    modifier = Modifier.clickable { selectedFilterTab = 1 }
                )
                Text(
                    text = "Mùa lá đỏ 🍁",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedFilterTab == 2) PrimaryOrange else Color.Gray,
                    modifier = Modifier.clickable { selectedFilterTab = 2 }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 6. Klook Style 2-Column Staggered Grid Layout
        // Hàng đầu tiên: Thẻ Quảng Cáo Dọc To ("Toả Sáng Cùng TicketSave K-Beauty") + Thẻ Vé 1
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Thẻ Banner Dọc Klook
                Box(modifier = Modifier.weight(1f)) {
                    KlookStyleVerticalPromoCard(onPromoClick = { onCategoryClick("Tất cả") })
                }

                // Thẻ Vé Cột Phải
                if (trendingTickets.isNotEmpty()) {
                    Box(modifier = Modifier.weight(1f)) {
                        KlookStyleGridCard(
                            ticket = trendingTickets[0],
                            onClick = { onTicketClick(trendingTickets[0]) },
                            onToggleFavorite = { viewModel.toggleFavorite(trendingTickets[0]) }
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Các hàng tiếp theo: Danh sách vé Klook Style So Le
        items(trendingTickets.drop(1).chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    KlookStyleGridCard(
                        ticket = pair[0],
                        onClick = { onTicketClick(pair[0]) },
                        onToggleFavorite = { viewModel.toggleFavorite(pair[0]) }
                    )
                }

                if (pair.size > 1) {
                    Box(modifier = Modifier.weight(1f)) {
                        KlookStyleGridCard(
                            ticket = pair[1],
                            onClick = { onTicketClick(pair[1]) },
                            onToggleFavorite = { viewModel.toggleFavorite(pair[1]) }
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Location Selection Dialog
    if (showLocationDialog) {
        LocationSelectionDialog(
            currentLocation = selectedLocation,
            onLocationSelected = { newLoc ->
                viewModel.setLocation(newLoc)
                showLocationDialog = false
            },
            onOpenMapScreen = {
                showLocationDialog = false
                onMapClick()
            },
            onDismiss = { showLocationDialog = false }
        )
    }
}

@Composable
private fun KlookStyleVerticalPromoCard(
    onPromoClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(235.dp)
            .clickable(onClick = onPromoClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Pink & Magenta Gradient Background (Toả sáng Klook)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF2A7A),
                                Color(0xFFFF6F00),
                                Color(0xFFE11D48)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 50f
                        )
                    )
            )

            // Pager Indicator Top Right "4/5"
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "4/5",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Du lịch cùng TicketSave",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Column {
                    Text(
                        text = "Toả sáng cùng K-Beauty & Festival",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp,
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Xem thêm Pill Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(PrimaryOrange)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Xem thêm",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KlookStyleGridCard(
    ticket: Ticket,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Top Image / Banner Box (Klook Banner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SecondaryBlue, PrimaryOrange)
                        )
                    )
            ) {
                // Location Tag Pill at Bottom-Left (📍 Hồng Kông / Hà Nội)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = ticket.venueCity.ifBlank { "Hà Nội" },
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Favorite Button Top Right
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                ) {
                    Icon(
                        imageVector = if (ticket.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (ticket.isFavorite) DiscountBadgeRed else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Bottom Text Details (White Surface)
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = ticket.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Rating & Review Count (⭐ 4.7 (2.8K))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${ticket.rating}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "(${ticket.soldCount})",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Price (đ 267,327 / Từ đ 1,633,663)
                Text(
                    text = "đ ${formatVndAmountOnly(ticket.price)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun formatVndAmountOnly(amount: Double): String {
    return String.format(Locale.US, "%,.0f", amount)
}

@Composable
private fun BrandingAndGreetingHeader(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(LogoPinkStart, LogoPinkEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = "TicketSave Avatar",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Xin chào, $userName",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Bạn muốn đi đâu hôm nay?",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}

@Composable
private fun StickySearchBarSection(
    onSearchClick: () -> Unit = {},
    onLocationClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F0F0))
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tìm vé cáp treo, concert, bóng đá...",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
            
            Spacer(modifier = Modifier.width(10.dp))
            
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F0F0))
                    .clickable(onClick = onLocationClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Select Location",
                    tint = DiscountBadgeRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocationSelectionDialog(
    currentLocation: String,
    onLocationSelected: (String) -> Unit,
    onOpenMapScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    var inputLocation by remember { mutableStateOf("") }
    val popularLocations = listOf("TP. Hồ Chí Minh", "Hà Nội", "Đà Nẵng", "Mỹ Đình", "Quận 1", "Tất cả địa điểm")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = DiscountBadgeRed,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chọn Vị Trí Của Bạn", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Hiện tại: $currentLocation",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onLocationSelected("TP. Hồ Chí Minh") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dùng Vị Trí GPS TP.HCM Hiện Tại", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = inputLocation,
                    onValueChange = { inputLocation = it },
                    label = { Text("Nhập địa điểm / thành phố") },
                    placeholder = { Text("Ví dụ: TP.HCM, Hà Nội, Quận 1...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (inputLocation.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onLocationSelected(inputLocation) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Text("Áp Dụng Tên Địa Điểm Này", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Hoặc chọn nhanh khu vực:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularLocations.forEach { loc ->
                        FilterChip(
                            selected = loc == currentLocation,
                            onClick = { onLocationSelected(loc) },
                            label = { Text(loc, fontSize = 11.sp) },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryOrange,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onOpenMapScreen,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xem Bản Đồ Google Maps Tương Tác ➔", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun CategoriesSection(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        Pair("🎤", "Ca sĩ"),
        Pair("⚽", "Bóng đá"),
        Pair("🎵", "Concert"),
        Pair("🎉", "Lễ hội"),
        Pair("🎭", "Hài kịch"),
        Pair("🖼️", "Triển lãm"),
        Pair("🏕️", "Du lịch")
    )

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(
            text = "Danh mục",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(categories) { category ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onCategoryClick(category.second) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = category.first, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = category.second,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: ImageVector? = null, iconTint: Color = Color.Black) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun NearYouTicketCard(
    ticket: Ticket,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(190.dp)
            .height(230.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SecondaryBlue.copy(alpha = 0.8f), Color.DarkGray)
                        )
                    )
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.92f)),
                            startY = 100f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = ticket.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(text = ticket.date, color = Color.White, fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(text = ticket.time, color = Color.White, fontSize = 11.sp)
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = DiscountBadgeRed, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${ticket.location} - ${ticket.distance}",
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "từ ${formatVnd(ticket.price)}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Icon(
                imageVector = if (ticket.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Favorite",
                tint = if (ticket.isFavorite) PrimaryOrange else Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(22.dp)
                    .clickable(onClick = onToggleFavorite)
            )
        }
    }
}
