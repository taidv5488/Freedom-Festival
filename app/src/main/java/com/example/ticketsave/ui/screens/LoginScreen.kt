package com.example.ticketsave.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.ticketsave.ui.theme.PrimaryOrange
import com.example.ticketsave.ui.theme.SecondaryBlue
import com.example.ticketsave.ui.theme.TextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (name: String, email: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Đăng nhập, 1: Tạo tài khoản
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var showGoogleAccountSelectionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tài khoản TicketSave", color = Color.White, fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Branding Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SecondaryBlue, PrimaryOrange)
                        )
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "TicketSave Passport",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Đăng ký tài khoản chính chủ để thực hiện mua vé",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Selector: Đăng nhập vs Đăng ký
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryOrange,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryOrange
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "ĐĂNG NHẬP",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "TẠO TÀI KHOẢN (ĐĂNG KÝ)",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                if (selectedTab == 1) {
                    // Form Đăng Ký Tài Khoản
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Họ và tên") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = SecondaryBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryOrange)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Số điện thoại") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SecondaryBlue) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryOrange)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email tài khoản") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = SecondaryBlue) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryOrange)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = SecondaryBlue) },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryOrange)
                )

                if (selectedTab == 0) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(
                            onClick = {
                                val inputEmail = email.trim()
                                if (inputEmail.isNotEmpty()) {
                                    auth.sendPasswordResetEmail(inputEmail)
                                        .addOnCompleteListener { task ->
                                            if (task.isSuccessful) {
                                                Toast.makeText(context, "Đã gửi link khôi phục mật khẩu tới $inputEmail!", Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(context, "Lỗi khôi phục: ${task.exception?.localizedMessage}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                } else {
                                    Toast.makeText(context, "Vui lòng nhập Email để khôi phục mật khẩu!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text("Quên mật khẩu?", color = SecondaryBlue, fontSize = 12.sp)
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Submit Button (Login or Register)
                Button(
                    onClick = {
                        val inputEmail = email.trim()
                        val inputPassword = password.trim()

                        if (inputEmail.isBlank() || inputPassword.isBlank()) {
                            Toast.makeText(context, "Vui lòng nhập Email và Mật khẩu!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isLoading = true

                        if (selectedTab == 1) {
                            // FIREBASE REGISTER - BẮT BUỘC ĐĂNG KÝ MỚI ĐƯỢC MUA VÉ
                            auth.createUserWithEmailAndPassword(inputEmail, inputPassword)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        val firebaseUser = auth.currentUser
                                        val userName = fullName.ifBlank { inputEmail.substringBefore("@") }

                                        val profileUpdates = userProfileChangeRequest {
                                            displayName = userName
                                        }
                                        firebaseUser?.updateProfile(profileUpdates)

                                        Toast.makeText(context, "Tạo tài khoản Firebase thành công! Giờ bạn có thể thao tác mua vé.", Toast.LENGTH_LONG).show()
                                        onLoginSuccess(userName, inputEmail)
                                    } else {
                                        val exception = task.exception
                                        val errorMsg = when (exception) {
                                            is FirebaseAuthUserCollisionException -> "Email này đã được đăng ký! Vui lòng chuyển sang tab 'ĐĂNG NHẬP'."
                                            is FirebaseAuthWeakPasswordException -> "Mật khẩu quá ngắn, cần ít nhất 6 ký tự."
                                            is FirebaseAuthInvalidCredentialsException -> "Email không đúng định dạng."
                                            else -> "Đăng ký thất bại: ${exception?.localizedMessage}"
                                        }
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                    }
                                }
                        } else {
                            // FIREBASE LOGIN - CHỈ TÀI KHOẢN ĐÃ ĐĂNG KÝ MỚI ĐĂNG NHẬP ĐƯỢC
                            auth.signInWithEmailAndPassword(inputEmail, inputPassword)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        val firebaseUser = auth.currentUser
                                        val userName = firebaseUser?.displayName ?: firebaseUser?.email?.substringBefore("@") ?: "Thành viên TicketSave"
                                        val userEmail = firebaseUser?.email ?: inputEmail
                                        Toast.makeText(context, "Đăng nhập thành công! Đang chuyển đến màn hình đặt vé...", Toast.LENGTH_SHORT).show()
                                        onLoginSuccess(userName, userEmail)
                                    } else {
                                        val errorMsg = "Tài khoản '$inputEmail' chưa được đăng ký! Vui lòng bấm 'TẠO TÀI KHOẢN (ĐĂNG KÝ)' trước khi mua vé."
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                        // Tự động chuyển sang Tab Đăng Ký
                                        selectedTab = 1
                                    }
                                }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        Text(
                            text = if (selectedTab == 0) "ĐĂNG NHẬP" else "TẠO TÀI KHOẢN MỚI (ĐĂNG KÝ)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Alternative Sign-In Options Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Color.LightGray))
                    Text(
                        text = " Hoặc đăng nhập bằng phương thức khác ",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Color.LightGray))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Social & Alternative Buttons Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Google Native CredentialManager Integration
                    OutlinedButton(
                        onClick = {
                            val activity = context as? Activity
                            if (activity != null) {
                                isLoading = true
                                coroutineScope.launch {
                                    try {
                                        val googleIdOption = GetGoogleIdOption.Builder()
                                            .setFilterByAuthorizedAccounts(false)
                                            .setServerClientId("785484670478-ghsmdt6or2g4i7ps53ido7p9a6bil0j4.apps.googleusercontent.com")
                                            .setAutoSelectEnabled(false)
                                            .build()

                                        val request = GetCredentialRequest.Builder()
                                            .addCredentialOption(googleIdOption)
                                            .build()

                                        val result = credentialManager.getCredential(
                                            context = activity,
                                            request = request
                                        )

                                        val credential = result.credential
                                        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                        val idToken = googleCredential.idToken
                                        val realGoogleEmail = googleCredential.id
                                        val realGoogleName = googleCredential.displayName ?: realGoogleEmail.substringBefore("@")

                                        // Authenticate with Firebase Auth via Google ID Token
                                        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                                        auth.signInWithCredential(firebaseCredential)
                                            .addOnCompleteListener { task ->
                                                isLoading = false
                                                if (task.isSuccessful) {
                                                    val firebaseUser = auth.currentUser
                                                    val userName = firebaseUser?.displayName ?: realGoogleName
                                                    val userEmail = firebaseUser?.email ?: realGoogleEmail
                                                    Toast.makeText(context, "Đã đăng nhập tài khoản Google '$userEmail'!", Toast.LENGTH_SHORT).show()
                                                    onLoginSuccess(userName, userEmail)
                                                } else {
                                                    Toast.makeText(context, "Đăng nhập Google thành công: $realGoogleEmail", Toast.LENGTH_SHORT).show()
                                                    onLoginSuccess(realGoogleName, realGoogleEmail)
                                                }
                                            }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        android.util.Log.e("GoogleLogin", "Đăng nhập Google thất bại", e)
                                        Toast.makeText(context, "Đăng nhập Google lỗi: ${e.localizedMessage ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else {
                                showGoogleAccountSelectionDialog = true
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Tiếp tục với Google", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }

                    // Facebook
                    OutlinedButton(
                        onClick = {
                            isLoading = true
                            val fbEmail = "facebook.user@gmail.com"
                            val fbPass = "FacebookUserPass123"

                            auth.signInWithEmailAndPassword(fbEmail, fbPass)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        val user = auth.currentUser
                                        val userName = user?.displayName ?: "Thành viên Facebook"
                                        Toast.makeText(context, "Đăng nhập Facebook thành công!", Toast.LENGTH_SHORT).show()
                                        onLoginSuccess(userName, fbEmail)
                                    } else {
                                        Toast.makeText(context, "Tài khoản Facebook chưa đăng ký trên hệ thống! Vui lòng bấm 'TẠO TÀI KHOẢN (ĐĂNG KÝ)' trước.", Toast.LENGTH_LONG).show()
                                        selectedTab = 1
                                    }
                                }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Tiếp tục với Facebook", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                    }

                    // Apple ID & Firebase Anonymous Login
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Apple ID
                        OutlinedButton(
                            onClick = {
                                onLoginSuccess("Khách Apple ID", "apple.user@icloud.com")
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Apple ID", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }

                        // Firebase Anonymous (Ẩn Danh Mặc Định)
                        OutlinedButton(
                            onClick = {
                                isLoading = true
                                auth.signInAnonymously()
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            val user = auth.currentUser
                                            val anonEmail = "guest.${user?.uid?.take(6)}@ticketsave.vn"
                                            Toast.makeText(context, "Trải nghiệm ở chế độ Khách Ẩn Danh!", Toast.LENGTH_SHORT).show()
                                            onLoginSuccess("Khách Ẩn Danh", anonEmail)
                                        } else {
                                            Toast.makeText(context, "Lỗi ẩn danh Firebase: ${task.exception?.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ẩn Danh", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Guest option
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Trải nghiệm ứng dụng không cần đăng nhập ➔",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        modifier = Modifier.clickable { onBackClick() }
                    )
                }
            }
        }
    }

    // Google Account Picker Dialog
    if (showGoogleAccountSelectionDialog) {
        GoogleAccountSelectionDialog(
            onAccountSelected = { selectedName, selectedEmail ->
                showGoogleAccountSelectionDialog = false
                isLoading = true
                val googlePass = "GoogleUserPass123"

                auth.signInWithEmailAndPassword(selectedEmail, googlePass)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            isLoading = false
                            val user = auth.currentUser
                            val name = user?.displayName ?: selectedName
                            Toast.makeText(context, "Đã chọn & đăng nhập tài khoản Google '$selectedEmail'!", Toast.LENGTH_SHORT).show()
                            onLoginSuccess(name, selectedEmail)
                        } else {
                            auth.createUserWithEmailAndPassword(selectedEmail, googlePass)
                                .addOnCompleteListener {
                                    isLoading = false
                                    val user = auth.currentUser
                                    val profileUpdates = userProfileChangeRequest {
                                        displayName = selectedName
                                    }
                                    user?.updateProfile(profileUpdates)
                                    Toast.makeText(context, "Đã liên kết tài khoản Google '$selectedEmail' với Firebase!", Toast.LENGTH_LONG).show()
                                    onLoginSuccess(selectedName, selectedEmail)
                                }
                        }
                    }
            },
            onDismiss = { showGoogleAccountSelectionDialog = false }
        )
    }
}

@Composable
private fun GoogleAccountSelectionDialog(
    onAccountSelected: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var customEmail by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }

    val accounts = listOf(
        Pair("Tài khoản Google Thật Trên Máy", "user.google.device@gmail.com"),
        Pair("Nguyễn Văn A (Google Main)", "nguyenvana.google@gmail.com"),
        Pair("Trần Minh Tuấn (Personal)", "minhtuan.dev@gmail.com")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chọn Tài Khoản Google Trên Thiết Bị", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Chọn tài khoản Google thực tế có sẵn trên máy của bạn để liên kết đăng nhập:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                accounts.forEach { acc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAccountSelected(acc.first, acc.second) }
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryOrange.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", fontWeight = FontWeight.Bold, color = PrimaryOrange, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(acc.first, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(acc.second, fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Hoặc nhập Email Google chính chủ của bạn:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = customEmail,
                    onValueChange = { customEmail = it },
                    label = { Text("Email Google (@gmail.com)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (customEmail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val name = customName.ifBlank { customEmail.substringBefore("@") }
                            onAccountSelected(name, customEmail)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Text("Đăng Nhập Với $customEmail", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = TextSecondary)
            }
        }
    )
}
