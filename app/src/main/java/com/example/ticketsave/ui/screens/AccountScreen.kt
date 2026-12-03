package com.example.ticketsave.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketsave.ui.components.TicketSaveAppLogo
import coil.compose.AsyncImage
import com.example.ticketsave.ui.components.Soft3DGradientButton
import com.example.ticketsave.ui.components.Soft3DIconBadge
import com.example.ticketsave.ui.theme.BlueButtonGradient
import com.example.ticketsave.ui.theme.DiscountBadgeRed
import com.example.ticketsave.ui.theme.PastelBlueBg
import com.example.ticketsave.ui.theme.PastelRedBg
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.ProfileHeaderGradient
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.SoftBlueSurface
import com.example.ticketsave.ui.theme.SuccessGreen
import com.example.ticketsave.ui.theme.TextSecondary
import com.example.ticketsave.viewmodel.TicketViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun AccountScreen(
    viewModel: TicketViewModel,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val user by viewModel.user.collectAsState()
    val currentLanguage by viewModel.language.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val bgThemeId by viewModel.backgroundThemeId.collectAsState()
    val bgWallpaperUrl by viewModel.backgroundWallpaperUrl.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // User Profile Header + Integrated TicketSave Point Banner (Image 5)
        if (user.isLoggedIn) {
            ProfileHeaderImage(
                name = user.name,
                email = user.email,
                avatarUrl = user.avatarUrl,
                onEditClick = { showEditProfileDialog = true },
                onExchangePointsClick = {
                    Toast.makeText(context, "Bạn đang có 1.250 điểm TicketSave Point!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            LoyaltyPointBanner()
        } else {
            GuestLoginHeader(onLoginClick = onNavigateToLogin)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Account Settings Group (Image 5)
        if (user.isLoggedIn) {
            SettingsGroup(title = "Tài khoản của tôi") {
                SettingsItem(
                    icon = Icons.Default.History,
                    title = "Lịch sử đặt vé",
                    iconTint = SecondaryBlue,
                    onClick = { showHelpDialog = true }
                )
                SettingsItem(
                    icon = Icons.Default.Notifications,
                    title = "Thông báo",
                    badgeText = "3",
                    iconTint = PrimaryOrange,
                    onClick = { /* Notifications */ }
                )
                SettingsItem(
                    icon = Icons.Default.CreditCard,
                    title = "Phương thức thanh toán",
                    iconTint = SecondaryBlue,
                    onClick = { showPaymentDialog = true }
                )
                SettingsItem(
                    icon = Icons.Default.LocationOn,
                    title = "Địa chỉ nhận vé",
                    subtitle = user.address.ifBlank { null },
                    iconTint = SecondaryBlue,
                    showDivider = false,
                    onClick = { showAddressDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Standalone Dark Mode Card (Image 5)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Soft3DIconBadge(
                            imageVector = Icons.Default.DarkMode,
                            containerColor = SoftBlueSurface,
                            gradientColors = listOf(Color(0xFF334155), Color(0xFF1E293B)),
                            containerSize = 38.dp,
                            iconSize = 20.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "Chế độ tối",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SecondaryBlue,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFCBD5E1)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // App Customizer Group
        SettingsGroup(title = "Cài đặt ứng dụng & Hình nền") {
            SettingsItem(
                icon = Icons.Default.Palette,
                title = "Tùy chỉnh màu nền & hình nền app",
                subtitle = if (bgWallpaperUrl.isNotBlank()) "Hình nền riêng" else "Chủ đề màu nền",
                iconTint = PrimaryOrange,
                onClick = { showThemeDialog = true }
            )

            // Notification Switch Option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryOrange.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Thông báo ưu đãi & Concert",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryOrange
                    )
                )
            }

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), modifier = Modifier.padding(start = 68.dp))

            SettingsItem(
                icon = Icons.Default.Language,
                title = "Ngôn ngữ",
                subtitle = currentLanguage,
                iconTint = SecondaryBlue,
                onClick = { showLanguageDialog = true }
            )

            SettingsItem(
                icon = Icons.Default.Security,
                title = "Bảo mật & Quyền riêng tư",
                iconTint = SecondaryBlue,
                showDivider = false,
                onClick = { /* Security */ }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Support Group
        SettingsGroup(title = "Hỗ trợ") {
            SettingsItem(
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                title = "Trung tâm trợ giúp 24/7",
                iconTint = PrimaryOrange,
                onClick = { showHelpDialog = true }
            )
            SettingsItem(
                icon = Icons.Default.Settings,
                title = "Phiên bản ứng dụng",
                subtitle = "v1.2.0 (Live)",
                iconTint = TextSecondary,
                showArrow = false,
                showDivider = false,
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // App Branding Card
        AppBrandingCard()

        Spacer(modifier = Modifier.height(16.dp))

        // Login / Logout Button
        if (user.isLoggedIn) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DiscountBadgeRed.copy(alpha = 0.1f))
                    .clickable { showLogoutConfirmDialog = true }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = DiscountBadgeRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đăng xuất tài khoản",
                        color = DiscountBadgeRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            Button(
                onClick = onNavigateToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ĐẮNG NHẬP / ĐĂNG KÝ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Dialog Tùy Chỉnh Màu Nền & Hình Nền App (Giống Ảnh 2)
    if (showThemeDialog) {
        BackgroundThemeCustomizerDialog(
            currentThemeId = bgThemeId,
            currentWallpaperUrl = bgWallpaperUrl,
            onDismiss = { showThemeDialog = false },
            onSaveTheme = { themeId, wallpaperUrl ->
                viewModel.setBackgroundTheme(context, themeId, wallpaperUrl)
                showThemeDialog = false
            }
        )
    }

    // Address Dialog
    if (showAddressDialog) {
        AddressDialog(
            currentAddress = user.address,
            onDismiss = { showAddressDialog = false },
            onSaveAddress = { newAddress ->
                viewModel.updateUserAddress(context, newAddress)
                showAddressDialog = false
            }
        )
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        EditProfileDialog(
            currentName = user.name,
            currentPhone = user.phone,
            currentAvatarUrl = user.avatarUrl,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, url ->
                viewModel.updateUserProfile(context, name, phone, "👤", url)
                showEditProfileDialog = false
            }
        )
    }

    // Language Dialog
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            selectedLang = currentLanguage,
            onDismiss = { showLanguageDialog = false },
            onSelectLang = { lang ->
                viewModel.setLanguage(lang)
                showLanguageDialog = false
            }
        )
    }

    // Payment Methods Dialog
    if (showPaymentDialog) {
        PaymentMethodsDialog(onDismiss = { showPaymentDialog = false })
    }

    // Help Center Dialog
    if (showHelpDialog) {
        HelpCenterDialog(onDismiss = { showHelpDialog = false })
    }

    // Logout Confirmation Dialog
    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = { Text("Đăng Xuất", fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng TicketSave?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logoutUser()
                        showLogoutConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscountBadgeRed)
                ) {
                    Text("Đăng xuất", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("Hủy", color = TextSecondary)
                }
            }
        )
    }
}

// Banner Điểm Thưởng Khách Hàng (Giống Ảnh 7)
@Composable
private fun LoyaltyPointBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("👑", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("TicketSave Point", fontSize = 12.sp, color = TextSecondary)
                    Text("1.250 điểm", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable { /* Exchange Points */ }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("Đổi điểm ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
            }
        }
    }
}

@Composable
private fun ProfileHeaderImage(
    name: String,
    email: String,
    avatarUrl: String,
    onEditClick: () -> Unit,
    onExchangePointsClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfileHeaderGradient)
            .statusBarsPadding()
            .padding(top = 0.dp, bottom = 28.dp, start = 18.dp, end = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .shadow(6.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.2f))
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onEditClick),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = "User Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Soft3DIconBadge(
                                imageVector = Icons.Default.Person,
                                containerColor = SoftBlueSurface,
                                gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
                                containerSize = 68.dp,
                                iconSize = 36.dp,
                                shape = CircleShape
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = email,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }

                Soft3DIconBadge(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Cài đặt",
                    containerColor = Color.White.copy(alpha = 0.2f),
                    gradientColors = listOf(Color.White, Color.White),
                    containerSize = 42.dp,
                    iconSize = 22.dp,
                    modifier = Modifier.clickable(onClick = onEditClick)
                )
            }
        }
    }
}

@Composable
private fun GuestLoginHeader(onLoginClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SecondaryBlue)
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                TicketSaveAppLogo(
                    size = 42.dp,
                    elevation = 6.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "TicketSave",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Xin chào, Du khách!",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Đăng nhập để xem vé đã mua & tích điểm thành viên nhận ưu đãi độc quyền.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onLoginClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ĐẮNG NHẬP / ĐĂNG KÝ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    iconTint: Color,
    showArrow: Boolean = true,
    showDivider: Boolean = true,
    onClick: () -> Unit = {}
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Soft3DIconBadge(
                    imageVector = icon,
                    containerColor = iconTint.copy(alpha = 0.12f),
                    gradientColors = listOf(iconTint, iconTint),
                    containerSize = 36.dp,
                    iconSize = 19.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DiscountBadgeRed)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(badgeText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (showArrow) Spacer(modifier = Modifier.width(6.dp))
                }
                if (showArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = Color.LightGray.copy(alpha = 0.3f),
                modifier = Modifier.padding(start = 68.dp)
            )
        }
    }
}

@Composable
private fun AppBrandingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryBlue.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TicketSaveAppLogo(
                size = 50.dp,
                elevation = 6.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "Ứng Dụng TicketSave",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )
                Text(
                    text = "Phiên bản v1.2.0 (Official Live)",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "© 2025 TicketSave Platform. Tất cả quyền được bảo lưu.",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundThemeCustomizerDialog(
    currentThemeId: String,
    currentWallpaperUrl: String,
    onDismiss: () -> Unit,
    onSaveTheme: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedThemeId by remember { mutableStateOf(currentThemeId) }
    var selectedWallpaperUrl by remember { mutableStateOf(currentWallpaperUrl) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedWallpaperUrl = uri.toString()
                Toast.makeText(context, "Đã chọn ảnh nền mới từ thư viện!", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val presetThemes = listOf(
        Pair("THEME_DEFAULT", "🎨 Xanh & Cam Mặc Định"),
        Pair("THEME_OCEAN", "🏞️ Đại Dương Xanh"),
        Pair("THEME_SUNSET", "☀️ Hoàng Hôn Cam"),
        Pair("THEME_MIDNIGHT", "🌙 Đêm Huyền Bí"),
        Pair("THEME_EMERALD", "💙 Xanh Ngọc Bảo"),
        Pair("THEME_PURPLE", "⭐ Tím Huyền Bí")
    )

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
                            .background(SecondaryBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tùy Chỉnh Màu Nền &\nHình Nền App",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = SecondaryBlue
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "1  Chọn Chủ Đề Màu Accent Nền:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetThemes.forEach { (id, label) ->
                        val isSelected = selectedThemeId == id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) SecondaryBlue else Color(0xFFF1F5F9))
                                .border(
                                    1.dp,
                                    if (isSelected) SecondaryBlue else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedThemeId = id }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "2  Đổi Hình Nền Wallpaper Riêng Tự Do:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Dotted-style Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, SecondaryBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedWallpaperUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = selectedWallpaperUrl,
                                contentDescription = "Wallpaper Preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WallpaperPlaceholderIllustration(modifier = Modifier.size(96.dp, 74.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Chưa có hình nền được chọn",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "Nhấn để chọn ảnh từ thư viện",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chọn Ảnh Nền ➔", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                    }

                    if (selectedWallpaperUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { selectedWallpaperUrl = "" },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = DiscountBadgeRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Xóa Ảnh", fontSize = 11.sp, color = DiscountBadgeRed)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveTheme(selectedThemeId, selectedWallpaperUrl)
                    Toast.makeText(context, "Đã cập nhật hình nền ứng dụng!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("ÁP DỤNG NGAY", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun WallpaperPlaceholderIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Decorative background aura clouds
        Box(
            modifier = Modifier
                .size(80.dp, 58.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFE2E8F0).copy(alpha = 0.6f))
        )
        Box(
            modifier = Modifier
                .size(72.dp, 52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFBAE6FD))
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                tint = SecondaryBlue,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.Center)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(24.dp)
                .clip(CircleShape)
                .background(SecondaryBlue),
            contentAlignment = Alignment.Center
        ) {
            Text("+", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddressDialog(
    currentAddress: String,
    onDismiss: () -> Unit,
    onSaveAddress: (String) -> Unit
) {
    val context = LocalContext.current
    var address by remember { mutableStateOf(currentAddress) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Địa Chỉ Nhận Vé & Quà Tặng", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "Nhập địa chỉ nhà / văn phòng của bạn để nhận vé cứng hoặc quà tặng sự kiện:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Địa chỉ chi tiết") },
                    placeholder = { Text("Số nhà, Tên đường, Quận/Huyện, Thành phố...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        val queryAddr = address.ifBlank { "TP. Hồ Chí Minh" }
                        val mapUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(queryAddr)}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                        context.startActivity(mapIntent)
                    },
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
                    Text("🗺️ Xem Vị Trí Trên Google Maps ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveAddress(address)
                    Toast.makeText(context, "Đã cập nhật địa chỉ thành công!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Lưu Thay Đổi", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    currentPhone: String,
    currentAvatarUrl: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(currentName) }
    var phone by remember { mutableStateOf(currentPhone) }
    var selectedAvatarUrl by remember { mutableStateOf(currentAvatarUrl) }

    // Launcher chọn ảnh từ Thư viện (Photo Picker)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedAvatarUrl = uri.toString()
                Toast.makeText(context, "Đã chọn ảnh từ thư viện!", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // Launcher chụp ảnh trực tiếp bằng Camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val file = File(context.cacheDir, "avatar_camera_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                selectedAvatarUrl = file.toURI().toString()
                Toast.makeText(context, "Đã chụp ảnh avatar mới thành công!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi lưu ảnh chụp camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh Sửa Hồ Sơ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar Preview
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray.copy(alpha = 0.3f))
                        .clickable {
                            cameraLauncher.launch(null)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedAvatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = selectedAvatarUrl,
                            contentDescription = "Avatar Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default Avatar",
                            tint = SecondaryBlue,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons: Chụp Camera vs Chọn Thư Viện
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { cameraLauncher.launch(null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chụp Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = SecondaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Thư Viện Ảnh", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Họ và tên") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Số điện thoại") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, selectedAvatarUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text("Lưu Thay Đổi", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun LanguageSelectionDialog(
    selectedLang: String,
    onDismiss: () -> Unit,
    onSelectLang: (String) -> Unit
) {
    val options = listOf("Tiếng Việt", "English", "日本語")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn Ngôn Ngữ", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLang(lang) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = lang == selectedLang,
                            onClick = { onSelectLang(lang) },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryOrange)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = lang, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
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

@Composable
private fun PaymentMethodsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ví & Thẻ Thanh Toán", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Ví Điện Tử MoMo", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Đã liên kết (098****321)", fontSize = 11.sp, color = SuccessGreen)
                    }
                }
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    Icon(Icons.Default.CreditCard, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Thẻ Visa / Mastercard", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("**** **** **** 8899", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
            ) {
                Text("Xong", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun HelpCenterDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trung Tâm Trợ Giúp 24/7", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Cần hỗ trợ về vé hoặc đơn hàng? Vui lòng liên hệ:", fontSize = 13.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hotline: 1900 8888 (Miễn phí)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Email: support@ticketsave.vn", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text("Đã Hiểu", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}
