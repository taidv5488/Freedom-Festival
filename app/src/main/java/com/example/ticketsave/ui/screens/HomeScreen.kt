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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.ui.components.CategorySoft3DTile
import com.example.ticketsave.ui.components.Soft3DGradientIcon
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.components.TicketSaveAppLogo
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.OrangeButtonGradient
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.PrimaryOrangeLight
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.SoftBlueSurface
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.text.NumberFormat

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
    val notifications by viewModel.notifications.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState()
    var showLocationDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    val unreadNotifsCount = notifications.count { !it.isRead }
    val displayName = if (user.isLoggedIn && user.name.isNotBlank()) user.name else "Tài Liêm"

    // Dynamically filter nearYouTickets based on selectedLocation
    val nearYouTickets = remember(tickets, selectedLocation) {
        val matched = tickets.filter { viewModel.isLocationMatch(it.location, selectedLocation) }
        if (matched.isNotEmpty()) matched else tickets.take(4)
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
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Top Brand & Greeting Header (Image 2)
        item {
            BrandingAndGreetingHeader(
                userName = displayName,
                unreadNotifsCount = unreadNotifsCount,
                onNotificationClick = { showNotificationDialog = true }
            )
        }

        // 2. Sticky Search Bar & Location Selector
        stickyHeader {
            StickySearchBarSection(
                onSearchClick = { onCategoryClick("Tất cả") },
                onLocationClick = { showLocationDialog = true }
            )
        }

        // 3. Horizontal Categories Row
        item {
            Spacer(modifier = Modifier.height(10.dp))
            CategoriesSection(onCategoryClick = onCategoryClick)
        }

        // 4. Section 1: "Sự kiện gần bạn • Hà Nội" (Image 2)
        item {
            SectionHeaderWithAction(
                title = "Sự kiện gần bạn • $selectedLocation",
                showLocationPin = true,
                actionText = "Xem tất cả >",
                onActionClick = { onCategoryClick("Tất cả") }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                items(nearYouTickets.take(6), key = { it.id }) { ticket ->
                    val index = nearYouTickets.indexOf(ticket)
                    NearYouTicketCard(
                        ticket = ticket,
                        isHot = index % 2 == 1 || ticket.discountPercent >= 15,
                        onClick = { onTicketClick(ticket) },
                        onToggleFavorite = { viewModel.toggleFavorite(ticket) }
                    )
                }
            }
        }

        // 5. Featured Promo Ad Banner (Image 2)
        item {
            FeaturedPromoBanner(
                onPromoClick = { onCategoryClick("Tất cả") },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // 6. Section 2: "Đề xuất cho bạn"
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeaderWithAction(
                title = "Đề xuất cho bạn",
                showLocationPin = false,
                actionText = "Xem thêm >",
                onActionClick = { onCategoryClick("Tất cả") }
            )
        }

        // Section 2 Ticket Grid
        items(trendingTickets.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    TrendingTicketCardSquare(
                        ticket = pair[0],
                        onClick = { onTicketClick(pair[0]) },
                        onToggleFavorite = { viewModel.toggleFavorite(pair[0]) }
                    )
                }

                if (pair.size > 1) {
                    Box(modifier = Modifier.weight(1f)) {
                        TrendingTicketCardSquare(
                            ticket = pair[1],
                            onClick = { onTicketClick(pair[1]) },
                            onToggleFavorite = { viewModel.toggleFavorite(pair[1]) }
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    // Location Selector Dialog
    if (showLocationDialog) {
        LocationSelectorDialog(
            currentLocation = selectedLocation,
            onSelectLocation = { newLoc ->
                viewModel.setLocation(newLoc)
                showLocationDialog = false
            },
            onOpenMapClick = {
                showLocationDialog = false
                onMapClick()
            },
            onDismiss = { showLocationDialog = false }
        )
    }

    // Hộp Thoại Thông Báo Hệ Thống (Mở khi bấm vào Bell Icon 🔔)
    if (showNotificationDialog) {
        NotificationCenterDialog(
            viewModel = viewModel,
            onDismiss = { showNotificationDialog = false }
        )
    }
}

@Composable
private fun BrandingAndGreetingHeader(
    userName: String,
    unreadNotifsCount: Int,
    onNotificationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        // Subtle decorative pastel blue aura on top-right (matching Image 2)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 32.dp, y = 26.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(PastelBlueBg.copy(alpha = 0.65f))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TicketSaveAppLogo(
                        size = 32.dp,
                        elevation = 6.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TicketSave",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.4).sp
                    )
                }

                Soft3DIconBadge(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Thông báo",
                    containerColor = PastelBlueBg,
                    gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
                    containerSize = 36.dp,
                    iconSize = 19.dp,
                    showRedDot = unreadNotifsCount > 0,
                    modifier = Modifier.clickable(onClick = onNotificationClick)
                )
            }

            Text(
                text = "Xin chào, $userName!",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Bạn muốn đi đâu hôm nay?",
                fontSize = 13.sp,
                color = TextSecondary,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun StickySearchBarSection(
    onSearchClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextSecondary,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Tìm concert, lễ hội, ca sĩ...",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onLocationClick),
                contentAlignment = Alignment.Center
            ) {
                Soft3DGradientIcon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Select Location",
                    gradientColors = listOf(Color(0xFFFF884D), DiscountBadgeRed, Color(0xFFD92D20)),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoriesSection(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        "Ca sĩ",
        "Bóng đá",
        "Concert",
        "Lễ hội",
        "Hài kịch",
        "Triển lãm",
        "Du lịch"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
    ) {
        Text(
            text = "Danh mục",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { categoryName ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onCategoryClick(categoryName) }
                        .padding(vertical = 2.dp)
                ) {
                    CategorySoft3DTile(categoryName = categoryName)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = categoryName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderWithAction(
    title: String,
    showLocationPin: Boolean,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (showLocationPin) {
                Soft3DGradientIcon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    gradientColors = listOf(Color(0xFFFF884D), DiscountBadgeRed),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryBlue
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SecondaryBlue,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun FeaturedPromoBanner(
    onPromoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = SecondaryBlue.copy(alpha = 0.25f),
                spotColor = Color(0xFF7C3AED).copy(alpha = 0.28f)
            )
            .clickable(onClick = onPromoClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF3E2278),
                            Color(0xFF7036B8),
                            Color(0xFF3B66E8),
                            Color(0xFFE85D88)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-20).dp)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Giảm 50%",
                        color = Color(0xFFE11D48),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column {
                    Text(
                        text = "Concert & V-League tuần này!",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(OrangeButtonGradient)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Mua ngay ➔",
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
private fun NearYouTicketCard(
    ticket: Ticket,
    isHot: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = SecondaryBlue.copy(alpha = 0.08f),
                spotColor = SecondaryBlue.copy(alpha = 0.14f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(SecondaryBlue, PrimaryOrange)
                            )
                        )
                )

                if (ticket.imageUrl.isNotBlank() || ticket.eventUrl.isNotBlank()) {
                    val fallbackPainter = rememberAsyncImagePainter(ticket.eventUrl.ifBlank { ticket.imageUrl })
                    AsyncImage(
                        model = ticket.imageUrl.ifBlank { ticket.eventUrl },
                        contentDescription = ticket.title,
                        contentScale = ContentScale.Crop,
                        placeholder = fallbackPainter,
                        error = fallbackPainter,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isHot) DiscountBadgeRed else SecondaryBlue)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isHot) "Hot" else "Đang mở bán",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                ) {
                    Icon(
                        imageVector = if (ticket.isFavorite) Icons.Default.Star else Icons.Default.Star,
                        contentDescription = "Favorite",
                        tint = if (ticket.isFavorite) PrimaryOrange else Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${ticket.date} • ${ticket.time}",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = ticket.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = DiscountBadgeRed,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = ticket.venueName.ifBlank { ticket.location },
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "từ", fontSize = 9.sp, color = TextSecondary)
                        Text(
                            text = formatVnd(ticket.price),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryOrange
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${ticket.rating}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendingTicketCardSquare(
    ticket: Ticket,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = SecondaryBlue.copy(alpha = 0.08f),
                spotColor = SecondaryBlue.copy(alpha = 0.14f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(SecondaryBlue, PrimaryOrange)
                        )
                    )
            )

            if (ticket.imageUrl.isNotBlank() || ticket.eventUrl.isNotBlank()) {
                val fallbackPainter = rememberAsyncImagePainter(ticket.eventUrl.ifBlank { ticket.imageUrl })
                AsyncImage(
                    model = ticket.imageUrl.ifBlank { ticket.eventUrl },
                    contentDescription = ticket.title,
                    contentScale = ContentScale.Crop,
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(OrangeButtonGradient)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = ticket.category,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
            ) {
                Icon(
                    imageVector = if (ticket.isFavorite) Icons.Default.Star else Icons.Default.Star,
                    contentDescription = "Favorite",
                    tint = if (ticket.isFavorite) PrimaryOrange else Color.LightGray,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = ticket.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatVnd(ticket.price),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${ticket.rating}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationSelectorDialog(
    currentLocation: String,
    onSelectLocation: (String) -> Unit,
    onOpenMapClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val locations = listOf(
        "Tất cả địa điểm",
        "Hà Nội",
        "TP. Hồ Chí Minh",
        "Đà Nẵng",
        "Hải Phòng",
        "Cần Thơ",
        "Nha Trang",
        "Đà Lạt"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Soft3DGradientIcon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    gradientColors = listOf(Color(0xFFFF884D), DiscountBadgeRed),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chọn Thành Phố Vị Trí",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = SecondaryBlue
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Ứng dụng sẽ ưu tiên hiển thị sự kiện & trận đấu bóng đá gần khu vực của bạn:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                OptInLocationFlowRow(
                    locations = locations,
                    currentLocation = currentLocation,
                    onSelectLocation = onSelectLocation
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onOpenMapClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🗺️ Mở Bản Đồ Google Maps Tương Tác →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptInLocationFlowRow(
    locations: List<String>,
    currentLocation: String,
    onSelectLocation: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        locations.forEach { loc ->
            val isSelected = loc == currentLocation
            FilterChip(
                selected = isSelected,
                onClick = { onSelectLocation(loc) },
                label = { Text(loc, fontSize = 12.sp) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryOrange,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

// Hộp Thoại Thông Báo Hệ Thống (Mở khi bấm vào Bell Icon 🔔)
@Composable
private fun NotificationCenterDialog(
    viewModel: TicketViewModel,
    onDismiss: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount = notifications.count { !it.isRead }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PastelBlueBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Thông Báo Hệ Thống", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SecondaryBlue)
                        Text(
                            text = if (unreadCount > 0) "Bạn có $unreadCount thông báo mới" else "Đã đọc tất cả thông báo",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (unreadCount > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { viewModel.markAllNotificationsAsRead() }) {
                            Text("Đánh dấu đã đọc tất cả", fontSize = 12.sp, color = PrimaryOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Render dynamic notifications
                notifications.forEach { notif ->
                    val icon = when (notif.type) {
                        "BOOKING" -> Icons.Default.ConfirmationNumber
                        "LOGIN" -> Icons.Default.Person
                        "PROMO" -> Icons.Default.LocalOffer
                        "SPORTS" -> Icons.Default.SportsSoccer
                        else -> Icons.Default.Notifications
                    }
                    val iconBg = when (notif.type) {
                        "BOOKING" -> SuccessGreen.copy(alpha = 0.15f)
                        "LOGIN" -> SecondaryBlue.copy(alpha = 0.15f)
                        "PROMO" -> PrimaryOrange.copy(alpha = 0.15f)
                        else -> PastelBlueBg
                    }
                    val iconTint = when (notif.type) {
                        "BOOKING" -> SuccessGreen
                        "LOGIN" -> SecondaryBlue
                        "PROMO" -> PrimaryOrange
                        else -> SecondaryBlue
                    }

                    NotificationItemCard(
                        icon = icon,
                        iconBg = iconBg,
                        iconTint = iconTint,
                        title = notif.title,
                        time = notif.time,
                        message = notif.message
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đóng", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun NotificationItemCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    time: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = time, fontSize = 10.sp, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = message, fontSize = 11.sp, color = TextSecondary, lineHeight = 16.sp)
            }
        }
    }
}


