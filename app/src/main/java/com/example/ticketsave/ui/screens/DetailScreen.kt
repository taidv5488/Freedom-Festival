package com.example.ticketsave.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketPackage
import com.example.ticketsave.ui.components.Soft3DGradientButton
import com.example.ticketsave.ui.components.Soft3DGradientIcon
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.theme.BlueButtonGradient
import com.example.ticketsave.ui.theme.BrandGold
import com.example.ticketsave.ui.theme.BrandGoldDark
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.OrangeButtonGradient
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PastelRedBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.PrimaryOrangeDark
import com.example.ticketsave.ui.theme.PrimaryOrangeLight
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.SoftBlueSurface
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DetailScreen(
    ticket: Ticket,
    viewModel: TicketViewModel,
    onBackClick: () -> Unit,
    onGoToMyTickets: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val user by viewModel.user.collectAsState()
    val bookedTickets by viewModel.bookedTickets.collectAsState()

    // Kiểm tra vé này đã được mua trong Ví Vé của người dùng chưa
    val matchingBooking = remember(ticket, bookedTickets) {
        bookedTickets.find { it.ticket.id == ticket.id }
    }
    val isAlreadyPurchased = matchingBooking != null
    var isBuyingMore by remember { mutableStateOf(false) }

    var quantity by remember { mutableIntStateOf(1) }
    var selectedPackage by remember { mutableStateOf(ticket.availablePackages.first()) }
    var showOrderConfirmationDialog by remember { mutableStateOf(false) }
    var showLoginRequiredDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var selectedQrTicketForDialog by remember { mutableStateOf<BookedTicket?>(null) }

    val effectiveUnitPrice = ticket.price * selectedPackage.priceMultiplier

    val isRealAuthenticatedUser = user.isLoggedIn &&
            !user.email.contains("guest", ignoreCase = true) &&
            !user.name.contains("Ẩn Danh", ignoreCase = true) &&
            !user.name.contains("Du khách", ignoreCase = true)

    val shouldShowBookingFlow = !isAlreadyPurchased || isBuyingMore

    Scaffold(
        bottomBar = {
            if (shouldShowBookingFlow) {
                BookingBottomBar(
                    unitPrice = effectiveUnitPrice,
                    quantity = quantity,
                    packageName = selectedPackage.name,
                    onQuantityDecrease = { if (quantity > 1) quantity-- },
                    onQuantityIncrease = { if (quantity < 10) quantity++ },
                    onBookClick = {
                        if (!isNetworkAvailable(context)) {
                            Toast.makeText(context, "⚠️ Không có Wi-Fi/Internet! Vui lòng bật kết nối mạng để tiến hành Đặt Vé.", Toast.LENGTH_LONG).show()
                        } else if (!isRealAuthenticatedUser) {
                            showLoginRequiredDialog = true
                        } else {
                            showOrderConfirmationDialog = true
                        }
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Full-bleed Concert Header Banner với Action Buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1D4ED8), Color(0xFF1E1B4B), Color(0xFF0A0F1F))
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

                // Stage Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Translucent Navigation Bar Buttons (←, ♥, 🔗)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Vé sự kiện: ${ticket.title}")
                                    putExtra(Intent.EXTRA_TEXT, "Tham gia cùng tôi tại sự kiện '${ticket.title}' (${ticket.location}) vào ${ticket.date}! Đặt vé trên app TicketSave.")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ vé sự kiện"))
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Chia sẻ",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleFavorite(ticket, context) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = if (ticket.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Yêu thích",
                                tint = if (ticket.isFavorite) DiscountBadgeRed else Color.White
                            )
                        }
                    }
                }

                // Category Badge & Title Overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrangeButtonGradient)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ticket.category,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = ticket.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 26.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nếu VÉ ĐÃ ĐƯỢC MUA -> Hiển thị Khung Thông Tin Vé Đã Thanh Toán
            if (isAlreadyPurchased && matchingBooking != null) {
                PurchasedTicketCardSection(
                    ticket = ticket,
                    bookedTicket = matchingBooking,
                    onBuyMoreClick = { isBuyingMore = true }
                )
            }

            // Nếu vé chưa mua HOẶC bấm Mua Thêm -> Hiển thị Bảng Chọn Hạng Vé & Địa điểm
            if (shouldShowBookingFlow) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = SecondaryBlue.copy(alpha = 0.08f),
                            spotColor = SecondaryBlue.copy(alpha = 0.12f)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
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
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f", ticket.rating),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = " / 5.0 (${ticket.soldCount}+ đánh giá)",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PastelBlueBg)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = SecondaryBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = ticket.organizer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryBlue
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Soft3DIconBadge(
                                imageVector = Icons.Default.CalendarToday,
                                containerColor = PastelBlueBg,
                                gradientColors = listOf(SecondaryBlueLight, SecondaryBlue),
                                containerSize = 36.dp,
                                iconSize = 18.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Thời gian tổ chức:", fontSize = 11.sp, color = TextSecondary)
                                Text(
                                    text = "${ticket.date} • ${ticket.time}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Clickable Location Card
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SoftBlueSurface)
                                .clickable {
                                    val mapUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(ticket.location)}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                                    context.startActivity(mapIntent)
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Soft3DGradientIcon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange, PrimaryOrangeDark),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Địa điểm tổ chức (Nhấn mở Google Maps →)",
                                    fontSize = 11.sp,
                                    color = SecondaryBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = ticket.location,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BlueButtonGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NearMe,
                                    contentDescription = "Open Google Maps",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Gói Dịch Vụ / Hạng Vé Selection Section
                TicketPackageSelectionSection(
                    packages = ticket.availablePackages,
                    basePrice = ticket.price,
                    selectedPackage = selectedPackage,
                    onPackageSelected = { selectedPackage = it }
                )
            }

            // Highlights Section
            if (ticket.highlights.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Điểm nổi bật sự kiện",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ticket.highlights.forEach { highlight ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "• ",
                                    color = PrimaryOrange,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = highlight,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Detailed Description Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mô tả sự kiện / vé",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ticket.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                }
            }

            // Đánh Giá & Nhận Xét Section
            TicketReviewsSection(
                ticket = ticket,
                onSendReview = { rating, comment ->
                    viewModel.addReviewToTicket(context, ticket.id, rating, comment)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Login Required Dialog
    if (showLoginRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showLoginRequiredDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Yêu Cầu Đăng Nhập",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Bạn cần đăng nhập hoặc đăng ký tài khoản chính chủ trước khi tiến hành đặt vé.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLoginRequiredDialog = false
                        onNavigateToLogin()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ĐẮNG NHẬP NGAY 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginRequiredDialog = false }) {
                    Text("Hủy", color = TextSecondary)
                }
            }
        )
    }

    // Order Confirmation Dialog
    if (showOrderConfirmationDialog) {
        OrderConfirmationDialog(
            ticket = ticket,
            quantity = quantity,
            selectedPackage = selectedPackage,
            totalPrice = effectiveUnitPrice * quantity,
            onDismiss = { showOrderConfirmationDialog = false },
            onConfirmOrder = {
                if (!isNetworkAvailable(context)) {
                    Toast.makeText(context, "⚠️ Không có Wi-Fi/Internet! Vui lòng bật kết nối mạng để tiến hành Đặt Vé.", Toast.LENGTH_LONG).show()
                    return@OrderConfirmationDialog
                }
                viewModel.bookTicket(
                    context = context,
                    ticket = ticket,
                    quantity = quantity,
                    packageName = selectedPackage.name,
                    totalPrice = effectiveUnitPrice * quantity
                )
                showOrderConfirmationDialog = false
                showSuccessDialog = true
            }
        )
    }

    // Booking Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Đặt Vé Thành Công!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = SuccessGreen
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Đơn vé của bạn cho '${ticket.title}' đã được thanh toán và lưu vào Ví Vé!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Mã QR Check-in điện tử đã sẵn sàng.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        viewModel.selectTicket(null)
                        onGoToMyTickets()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("VÀO VÍ VÉ CỦA TÔI ➔", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// Khung Hiển Thị Thông Tin Vé Đã Mua với Nút "Mua Thêm Vé" (Loại bỏ nút "Thêm vào ví")
@Composable
private fun PurchasedTicketCardSection(
    ticket: Ticket,
    bookedTicket: BookedTicket,
    onBuyMoreClick: () -> Unit = {}
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = SecondaryBlue.copy(alpha = 0.08f),
                spotColor = SecondaryBlue.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Badge & Status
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
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${ticket.rating} / 5.0 (500 đã đánh giá)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SuccessGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Đã xác nhận",
                        color = SuccessGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Time & Location Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Soft3DIconBadge(
                    imageVector = Icons.Default.CalendarToday,
                    containerColor = PastelBlueBg,
                    gradientColors = listOf(SecondaryBlueLight, SecondaryBlue),
                    containerSize = 34.dp,
                    iconSize = 17.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Thời gian tổ chức:", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${ticket.date} - ${ticket.time}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Soft3DIconBadge(
                    imageVector = Icons.Default.LocationOn,
                    containerColor = PastelBlueBg,
                    gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange),
                    containerSize = 34.dp,
                    iconSize = 17.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Địa điểm tổ chức", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = ticket.location,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(14.dp))

            // Booking Info & Copy Order Code
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Thông tin vé", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "Mã vé: ${bookedTicket.bookingId}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = SecondaryBlue
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PastelBlueBg)
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Mã vé", bookedTicket.bookingId)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Đã sao chép mã vé!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Sao chép", color = SecondaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: Chia sẻ vé & Mua thêm vé (Kiểu dáng OutlinedButton đồng nhất 100%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Vé sự kiện TicketSave: ${ticket.title}")
                            putExtra(Intent.EXTRA_TEXT, "Tôi đã đặt vé '${ticket.title}' (${bookedTicket.packageName}) trên TicketSave! Mã đơn: ${bookedTicket.bookingId}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ vé sự kiện"))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryBlue),
                    border = BorderStroke(1.dp, SecondaryBlue.copy(alpha = 0.6f))
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ vé", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onBuyMoreClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryOrange),
                    border = BorderStroke(1.dp, PrimaryOrange)
                ) {
                    Icon(imageVector = Icons.Default.ConfirmationNumber, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mua thêm vé", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }
            }
        }
    }
}

@Composable
private fun TicketPackageSelectionSection(
    packages: List<TicketPackage>,
    basePrice: Double,
    selectedPackage: TicketPackage,
    onPackageSelected: (TicketPackage) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Soft3DGradientIcon(
                    imageVector = Icons.Default.ConfirmationNumber,
                    contentDescription = null,
                    gradientColors = listOf(PrimaryOrangeLight, PrimaryOrange),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chọn Gói Dịch Vụ / Hạng Vé",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            packages.forEach { pkg ->
                val isSelected = pkg.id == selectedPackage.id
                val pkgPrice = basePrice * pkg.priceMultiplier

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onPackageSelected(pkg) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) PrimaryOrange.copy(alpha = 0.08f) else MaterialTheme.colorScheme.background
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) PrimaryOrange else Color.LightGray.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onPackageSelected(pkg) },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryOrange)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = pkg.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PrimaryOrange else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = formatDetailVnd(pkgPrice),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryOrange
                            )
                        }

                        if (isSelected && pkg.perks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            pkg.perks.forEach { perk ->
                                Row(
                                    modifier = Modifier.padding(start = 32.dp, top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = perk,
                                        fontSize = 11.sp,
                                        color = TextSecondary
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

@Composable
private fun TicketReviewsSection(
    ticket: Ticket,
    onSendReview: (Double, String) -> Unit
) {
    var rating by remember { mutableStateOf(5.0) }
    var comment by remember { mutableStateOf("") }
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Đánh giá từ khán giả (${ticket.userReviews.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Rating Stars Picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                (1..5).forEach { star ->
                    Icon(
                        imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Star $star",
                        tint = PrimaryOrange,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { rating = star.toDouble() }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$rating / 5.0",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text("Viết đánh giá của bạn...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (comment.isBlank()) {
                        Toast.makeText(context, "Vui lòng nhập nhận xét!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    onSendReview(rating, comment)
                    comment = ""
                    Toast.makeText(context, "Cảm ơn bạn đã gửi đánh giá!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Gửi nhận xét", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (ticket.userReviews.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(10.dp))

                ticket.userReviews.take(5).forEach { rev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SecondaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = rev.userAvatar, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = rev.userName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = rev.date, fontSize = 10.sp, color = TextSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { s ->
                                    Icon(
                                        imageVector = if (s <= rev.rating) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = null,
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(text = rev.comment, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingBottomBar(
    unitPrice: Double,
    quantity: Int,
    packageName: String,
    onQuantityDecrease: () -> Unit,
    onQuantityIncrease: () -> Unit,
    onBookClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Số lượng:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PastelBlueBg)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = onQuantityDecrease,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Giảm", tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "$quantity",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = onQuantityIncrease,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tăng", tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Price Summary
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = packageName, fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = formatDetailVnd(unitPrice * quantity),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Soft3DGradientButton(
                text = "ĐẶT VÉ NGAY",
                onClick = onBookClick,
                isOrange = true,
                leadingIcon = Icons.Default.ConfirmationNumber,
                height = 48.dp,
                cornerRadius = 24.dp,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OrderConfirmationDialog(
    ticket: Ticket,
    quantity: Int,
    selectedPackage: TicketPackage,
    totalPrice: Double,
    onDismiss: () -> Unit,
    onConfirmOrder: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Xác Nhận Đơn Hàng Mua Vé",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = SecondaryBlue
            )
        },
        text = {
            Column {
                Text(text = ticket.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "Thời gian: ${ticket.date} • ${ticket.time}", fontSize = 12.sp, color = TextSecondary)
                Text(text = "Địa điểm: ${ticket.location}", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gói dịch vụ:", fontSize = 12.sp, color = TextSecondary)
                    Text(selectedPackage.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Số lượng:", fontSize = 12.sp, color = TextSecondary)
                    Text("$quantity vé", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tổng thanh toán:", fontSize = 12.sp, color = TextSecondary)
                    Text(formatDetailVnd(totalPrice), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmOrder,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("THANH TOÁN NGAY ➔", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}

private fun formatDetailVnd(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return formatter.format(amount)
}

private fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val activeNetwork = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
}
