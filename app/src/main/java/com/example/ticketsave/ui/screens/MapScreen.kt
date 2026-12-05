package com.example.ticketsave.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.PastelOrangeBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.PrimaryOrangeDark
import com.example.ticketsave.ui.theme.PrimaryOrangeLight
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: TicketViewModel,
    onTicketClick: (Ticket) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tickets by viewModel.tickets.collectAsState()
    val selectedLocationStr by viewModel.selectedLocation.collectAsState()

    // Từ khóa tìm kiếm sự kiện / địa điểm
    var searchQuery by remember { mutableStateOf("") }

    // Thành phố lựa chọn
    var activeCity by remember { mutableStateOf(getCityName(selectedLocationStr, null)) }

    // Danh sách vé hiển thị trên map
    val filteredTickets = remember(tickets, searchQuery, activeCity) {
        tickets.filter { ticket ->
            val matchSearch = searchQuery.isBlank() ||
                    ticket.title.contains(searchQuery, ignoreCase = true) ||
                    ticket.location.contains(searchQuery, ignoreCase = true) ||
                    ticket.venueName.contains(searchQuery, ignoreCase = true) ||
                    ticket.category.contains(searchQuery, ignoreCase = true)

            val matchCity = activeCity == "Tất cả" ||
                    ticket.location.contains(activeCity, ignoreCase = true) ||
                    (activeCity == "TP.HCM" && (ticket.location.contains("Hồ Chí Minh", ignoreCase = true) || ticket.location.contains("TP.HCM", ignoreCase = true))) ||
                    (activeCity == "Hà Nội" && (ticket.location.contains("Hà Nội", ignoreCase = true) || ticket.location.contains("Mỹ Đình", ignoreCase = true)))

            matchSearch && matchCity
        }.ifEmpty { tickets }
    }

    var selectedTicket by remember { mutableStateOf(filteredTickets.firstOrNull()) }

    // Tọa độ người dùng đứng (Xác định linh hoạt theo thành phố/vé đã chọn)
    var userCurrentLocation by remember(activeCity, selectedTicket) {
        mutableStateOf(getUserLocation(activeCity, selectedTicket))
    }

    val initialCameraLatLng = remember(selectedTicket) {
        selectedTicket?.let { getTicketLatLng(it) } ?: userCurrentLocation
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialCameraLatLng, 12.8f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Bản Đồ Sự Kiện • Google Maps", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
                        Text("Vị trí bạn: $activeCity • ${filteredTickets.size} sự kiện", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SecondaryBlue)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 🌐 Native Google Maps View (Hiển thị bản đồ giao thông, sông ngòi & ghim sự kiện đỏ)
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    zoomGesturesEnabled = true,
                    scrollGesturesEnabled = true,
                    rotationGesturesEnabled = true,
                    tiltGesturesEnabled = true
                )
            ) {
                // Marker Vị Trí Người Dùng (Xanh Dương Azure)
                Marker(
                    state = MarkerState(position = userCurrentLocation),
                    title = "📍 Vị trí của bạn ($activeCity)",
                    snippet = "Bạn đang ở đây • Trung tâm $activeCity",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )

                // Markers Các Sự Kiện / Concert / Sân Vận Động (Màu Đỏ)
                filteredTickets.forEach { ticket ->
                    val latLng = getTicketLatLng(ticket)
                    Marker(
                        state = MarkerState(position = latLng),
                        title = ticket.title,
                        snippet = "${ticket.venueName.ifBlank { ticket.location }} • ${formatVnd(ticket.price)}",
                        onClick = {
                            selectedTicket = ticket
                            false
                        }
                    )
                }
            }

            // 🔍 Thanh Tìm Kiếm Sự Kiện Nổi Ở Đầu Màn Hình
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = PrimaryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Tìm tên địa điểm, sân vận động, concert...", fontSize = 12.sp, color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 🎯 Nút Định Vị My Location Bật Tròn Ở Góc Dưới Bên Phải (Như ảnh chụp màn hình)
            IconButton(
                onClick = {
                    userCurrentLocation = getUserLocation(activeCity, selectedTicket)
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(userCurrentLocation, 14.5f)
                    Toast.makeText(context, "📍 Đã định vị về vị trí của bạn tại $activeCity!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 160.dp, end = 16.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                    .shadow(6.dp, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "My Location",
                    tint = Color(0xFF1E293B),
                    modifier = Modifier.size(26.dp)
                )
            }

            // Thẻ Thông Tin Sự Kiện Được Chọn & Danh Sách Đổ Ngang
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                selectedTicket?.let { ticket ->
                    MapSelectedEventCard(
                        ticket = ticket,
                        onTicketClick = { onTicketClick(ticket) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        val isSelected = ticket.id == selectedTicket?.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) PrimaryOrange else Color.White)
                                .border(1.dp, if (isSelected) PrimaryOrange else Color.LightGray, RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedTicket = ticket
                                    val latLng = getTicketLatLng(ticket)
                                    cameraPositionState.position = CameraPosition.fromLatLngZoom(latLng, 14.5f)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${ticket.category} • ${ticket.distance}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getUserLocation(selectedLocation: String, selectedTicket: Ticket?): LatLng {
    val targetLoc = selectedTicket?.location ?: selectedLocation
    return when {
        targetLoc.contains("Hồ Chí Minh", ignoreCase = true) || targetLoc.contains("TP.HCM", ignoreCase = true) || targetLoc.contains("TPHCM", ignoreCase = true) -> {
            LatLng(10.7769, 106.7009) // Q1, TP. Hồ Chí Minh
        }
        targetLoc.contains("Đà Nẵng", ignoreCase = true) -> {
            LatLng(16.0544, 108.2022) // Đà Nẵng
        }
        targetLoc.contains("Đà Lạt", ignoreCase = true) -> {
            LatLng(11.9404, 108.4583) // Đà Lạt
        }
        targetLoc.contains("Hải Phòng", ignoreCase = true) -> {
            LatLng(20.8449, 106.6881) // Hải Phòng
        }
        else -> {
            LatLng(21.0285, 105.8542) // Hà Nội
        }
    }
}

private fun getCityName(selectedLocation: String, selectedTicket: Ticket?): String {
    val targetLoc = selectedTicket?.location ?: selectedLocation
    return when {
        targetLoc.contains("Hồ Chí Minh", ignoreCase = true) || targetLoc.contains("TP.HCM", ignoreCase = true) || targetLoc.contains("TPHCM", ignoreCase = true) -> "TP.HCM"
        targetLoc.contains("Đà Nẵng", ignoreCase = true) -> "Đà Nẵng"
        targetLoc.contains("Đà Lạt", ignoreCase = true) -> "Đà Lạt"
        targetLoc.contains("Hải Phòng", ignoreCase = true) -> "Hải Phòng"
        else -> "Hà Nội"
    }
}

/**
 * Tọa độ thực tế chính xác cho từng sự kiện
 */
private fun getTicketLatLng(ticket: Ticket): LatLng {
    val loc = "${ticket.title} ${ticket.venueName} ${ticket.location}"
    val baseLatLng = when {
        loc.contains("Mỹ Đình", ignoreCase = true) -> LatLng(21.0205, 105.7642) // SVĐ Mỹ Đình
        loc.contains("Hàng Đẫy", ignoreCase = true) -> LatLng(21.0285, 105.8340) // SVĐ Hàng Đẫy
        loc.contains("Quần Ngựa", ignoreCase = true) -> LatLng(21.0378, 105.8152) // Cung thể thao Quần Ngựa
        loc.contains("Quân Khu 7", ignoreCase = true) -> LatLng(10.8038, 106.6660) // SVĐ Quân Khu 7 TPHCM
        loc.contains("Nhà Hát Thành Phố", ignoreCase = true) -> LatLng(10.7766, 106.7032) // Nhà hát TPHCM
        loc.contains("Vincom", ignoreCase = true) -> LatLng(10.7780, 106.7018) // Vincom Đồng Khởi
        loc.contains("Nguyễn Du", ignoreCase = true) -> LatLng(10.7745, 106.6920) // Sân vận động Nguyễn Du
        loc.contains("Gigamall", ignoreCase = true) -> LatLng(10.8275, 106.7215) // Gigamall Thủ Đức
        loc.contains("Quảng trường", ignoreCase = true) -> LatLng(10.7725, 106.7010) // Phố đi bộ / Quảng trường TPHCM
        loc.contains("Lạch Tray", ignoreCase = true) -> LatLng(20.8449, 106.6881) // SVĐ Lạch Tray Hải Phòng
        loc.contains("Tiên Sơn", ignoreCase = true) -> LatLng(16.0354, 108.2230) // Tuyên Sơn Đà Nẵng
        loc.contains("Lâm Viên", ignoreCase = true) -> LatLng(11.9404, 108.4583) // Lâm Viên Đà Lạt
        loc.contains("Emirates", ignoreCase = true) -> LatLng(51.5549, -0.1084) // SVĐ Emirates London
        else -> when {
            loc.contains("Hồ Chí Minh", ignoreCase = true) || loc.contains("TP.HCM", ignoreCase = true) -> LatLng(10.7769, 106.7009)
            loc.contains("Đà Nẵng", ignoreCase = true) -> LatLng(16.0544, 108.2022)
            else -> LatLng(21.0285, 105.8340)
        }
    }

    val hash = (ticket.id.hashCode() and 0x7FFFFFFF)
    val latJitter = ((hash % 80) - 40) * 0.00035
    val lngJitter = (((hash / 80) % 80) - 40) * 0.00035

    return LatLng(baseLatLng.latitude + latJitter, baseLatLng.longitude + lngJitter)
}

@Composable
private fun MapSelectedEventCard(
    ticket: Ticket,
    onTicketClick: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onTicketClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Soft3DIconBadge(
                    imageVector = Icons.Default.ConfirmationNumber,
                    containerColor = PastelOrangeBg,
                    gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange, PrimaryOrangeDark),
                    containerSize = 52.dp,
                    iconSize = 26.dp,
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = DiscountBadgeRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${ticket.venueName.ifBlank { ticket.location }} • ${ticket.distance}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = formatVnd(ticket.price),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Nút Mở Google Maps
                OutlinedButton(
                    onClick = {
                        val searchQuery = "${ticket.venueName.ifBlank { ticket.title }}, ${ticket.location}"
                        val mapUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(searchQuery)}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        try {
                            context.startActivity(mapIntent)
                        } catch (e: Exception) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryBlue),
                    border = BorderStroke(1.dp, SecondaryBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Chỉ Đường",
                        tint = SecondaryBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("🧭 Chỉ Đường Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Nút Xem Chi Tiết Vé
                Button(
                    onClick = onTicketClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    modifier = Modifier.height(38.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text("Xem Vé", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
