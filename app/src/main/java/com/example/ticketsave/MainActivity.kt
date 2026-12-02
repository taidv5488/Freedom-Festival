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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import com.example.ticketsave.ui.screens.CalendarScreen
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
    HOME("Trang chủ", Icons.Default.Explore),
    CALENDAR("Lịch", Icons.Default.CalendarMonth),
    TICKETS("Ví vé", Icons.Default.ConfirmationNumber),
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
                NavigationBar(
                    containerColor = SecondaryBlue,
                    contentColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationTab.entries.forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentTab == tab && tab == NavigationTab.HOME) {
                                    // Bấm lại nút "Trang chủ" khi đang ở Trang chủ -> Trượt mượt về đầu trang
                                    coroutineScope.launch {
                                        homeLazyListState.animateScrollToItem(0)
                                    }
                                } else {
                                    currentTab = tab
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) PrimaryOrange else Color.White.copy(alpha = 0.7f)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PrimaryOrange else Color.White.copy(alpha = 0.7f)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.White.copy(alpha = 0.15f)
                            )
                        )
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
                    ticketViewModel.loginUser(name, email)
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
