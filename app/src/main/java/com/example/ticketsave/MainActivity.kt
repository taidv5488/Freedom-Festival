package com.example.ticketsave

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import com.example.ticketsave.ui.components.Soft3DGradientIcon
import com.example.ticketsave.ui.screens.CalendarScreen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.repository.SessionManager
import com.example.ticketsave.ui.screens.AccountScreen
import com.example.ticketsave.ui.screens.DetailScreen
import com.example.ticketsave.ui.screens.ExploreScreen
import com.example.ticketsave.ui.screens.FavoritesScreen
import com.example.ticketsave.ui.screens.HomeScreen
import com.example.ticketsave.ui.screens.LoginScreen
import com.example.ticketsave.ui.screens.MapScreen
import com.example.ticketsave.ui.screens.MyTicketsScreen
import com.example.ticketsave.ui.screens.SplashScreen
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.SecondaryBlueDark
import com.example.ticketsave.ui.theme.SecondaryBlueLight
import com.example.ticketsave.ui.theme.TicketSaveTheme
import com.example.ticketsave.viewmodel.TicketViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Khởi tạo Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Khởi tạo & Nhận mã Token Firebase Cloud Messaging (FCM)
        initFirebaseMessagingToken()

        // Android 13+ cần người dùng cho phép app hiện thông báo.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val ticketViewModel: TicketViewModel = viewModel()
            val isDarkMode by ticketViewModel.isDarkMode.collectAsState()
            var showSplashScreen by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                ticketViewModel.loadSavedDataFromFirebaseAndLocal(this@MainActivity)
            }

            TicketSaveTheme(darkTheme = isDarkMode) {
                if (showSplashScreen) {
                    SplashScreen(onSplashFinished = { showSplashScreen = false })
                } else {
                    MainAppScreen(ticketViewModel = ticketViewModel)
                }
            }
        }
    }

    private fun initFirebaseMessagingToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Lấy token thất bại", task.exception)
                return@addOnCompleteListener
            }

            // Nhận mã token FCM
            val token = task.result
            Log.d("FCM", "Mã đăng ký FCM của bạn: $token")
        }
    }

    override fun onStart() {
        super.onStart()
        // Kiểm tra quá hạn 7 ngày không hoạt động -> Tự động đăng xuất & Thông báo
        val isSessionExpired = SessionManager.checkAndHandleSessionTimeout(this)
        if (isSessionExpired) {
            Toast.makeText(
                this,
                "Phiên đăng nhập đã hết hạn sau 7 ngày không hoạt động, vui lòng đăng nhập lại!",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

enum class NavigationTab(
    val title: String,
    val icon: ImageVector
) {
    HOME("Trang chủ", Icons.Default.Home),
    CALENDAR("Lịch", Icons.Default.CalendarMonth),
    TICKETS("Vé của tôi", Icons.Default.ConfirmationNumber),
    FAVORITES("Yêu thích", Icons.Default.Favorite),
    ACCOUNT("Tài khoản", Icons.Default.Person)
}

@Composable
fun MainAppScreen(
    ticketViewModel: TicketViewModel = viewModel()
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    var showLoginScreen by remember { mutableStateOf(false) }
    var showSearchScreen by remember { mutableStateOf(false) }
    var showMapScreen by remember { mutableStateOf(false) }
    var pendingTicketForCheckout by remember { mutableStateOf<Ticket?>(null) }
    val selectedTicket by ticketViewModel.selectedTicket.collectAsState()

    val homeLazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Tự động nạp dữ liệu vé đã mua & vé yêu thích từ SQLite Local và Firebase Cloud khi mở app
    LaunchedEffect(Unit) {
        ticketViewModel.loadSavedDataFromFirebaseAndLocal(context)
    }

    Scaffold(
        bottomBar = {
            // Hide bottom bar when viewing DetailScreen, LoginScreen, SearchScreen or MapScreen
            if (selectedTicket == null && !showLoginScreen && !showSearchScreen && !showMapScreen) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            ambientColor = SecondaryBlue.copy(alpha = 0.14f),
                            spotColor = SecondaryBlue.copy(alpha = 0.16f)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavigationTab.entries.forEach { tab ->
                            val isSelected = currentTab == tab
                            val interactionSource = remember { MutableInteractionSource() }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                    ) {
                                        if (currentTab == tab && tab == NavigationTab.HOME) {
                                            coroutineScope.launch {
                                                homeLazyListState.animateScrollToItem(0)
                                            }
                                        } else {
                                            currentTab = tab
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isSelected) {
                                    Soft3DGradientIcon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        gradientColors = listOf(SecondaryBlueLight, SecondaryBlue, SecondaryBlueDark),
                                        modifier = Modifier.size(25.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        tint = Color(0xFF8392A7),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = tab.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) SecondaryBlue else Color(0xFF7B8A9E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSelected) SecondaryBlue else Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val currentTicket = selectedTicket

        if (showLoginScreen) {
            LoginScreen(
                onLoginSuccess = { name, email ->
                    ticketViewModel.loginUser(name, email, context)
                    ticketViewModel.loadSavedDataFromFirebaseAndLocal(context)
                    showLoginScreen = false
                    // Sau khi đăng nhập thành công -> Tự động quay trở lại Màn hình Đặt Vé đang dở!
                    if (pendingTicketForCheckout != null) {
                        ticketViewModel.selectTicket(pendingTicketForCheckout)
                        pendingTicketForCheckout = null
                    }
                },
                onBackClick = {
                    showLoginScreen = false
                    if (pendingTicketForCheckout != null) {
                        ticketViewModel.selectTicket(pendingTicketForCheckout)
                        pendingTicketForCheckout = null
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (currentTicket != null) {
            // Màn hình Chi Tiết Vé
            DetailScreen(
                ticket = currentTicket,
                viewModel = ticketViewModel,
                onBackClick = { ticketViewModel.selectTicket(null) },
                onGoToMyTickets = {
                    ticketViewModel.selectTicket(null)
                    currentTab = NavigationTab.TICKETS
                },
                onNavigateToLogin = {
                    pendingTicketForCheckout = currentTicket
                    ticketViewModel.selectTicket(null)
                    showLoginScreen = true
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (showMapScreen) {
            MapScreen(
                viewModel = ticketViewModel,
                onTicketClick = { ticket ->
                    showMapScreen = false
                    ticketViewModel.selectTicket(ticket)
                },
                onBackClick = { showMapScreen = false },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (showSearchScreen) {
            ExploreScreen(
                viewModel = ticketViewModel,
                onTicketClick = { ticket ->
                    showSearchScreen = false
                    ticketViewModel.selectTicket(ticket)
                },
                onBackClick = { showSearchScreen = false },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            when (currentTab) {
                NavigationTab.HOME -> {
                    HomeScreen(
                        viewModel = ticketViewModel,
                        onTicketClick = { ticket ->
                            ticketViewModel.selectTicket(ticket)
                        },
                        onCategoryClick = { category ->
                            ticketViewModel.onCategorySelected(category)
                            showSearchScreen = true
                        },
                        onSearchNavigation = {
                            ticketViewModel.onCategorySelected("Tất cả")
                            showSearchScreen = true
                        },
                        onMapClick = { showMapScreen = true },
                        listState = homeLazyListState,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                NavigationTab.CALENDAR -> {
                    CalendarScreen(
                        viewModel = ticketViewModel,
                        onTicketClick = { ticket ->
                            ticketViewModel.selectTicket(ticket)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                NavigationTab.TICKETS -> {
                    MyTicketsScreen(
                        viewModel = ticketViewModel,
                        onExploreClick = {
                            ticketViewModel.onCategorySelected("Tất cả")
                            showSearchScreen = true
                        },
                        onTicketClick = { ticket ->
                            ticketViewModel.selectTicket(ticket)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                NavigationTab.FAVORITES -> {
                    FavoritesScreen(
                        viewModel = ticketViewModel,
                        onTicketClick = { ticket ->
                            ticketViewModel.selectTicket(ticket)
                        },
                        onExploreClick = {
                            ticketViewModel.onCategorySelected("Tất cả")
                            showSearchScreen = true
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                NavigationTab.ACCOUNT -> {
                    AccountScreen(
                        viewModel = ticketViewModel,
                        onNavigateToLogin = { showLoginScreen = true },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
