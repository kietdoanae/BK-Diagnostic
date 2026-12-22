package com.example.bkdiagnostic

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bkdiagnostic.ui.screens.BrandSelectionScreen
import com.example.bkdiagnostic.ui.screens.DashboardScreen
import com.example.bkdiagnostic.ui.screens.DiagnosticScreen
import com.example.bkdiagnostic.ui.screens.ModelSelectionScreen
import com.example.bkdiagnostic.ui.screens.ForgotPasswordScreen
import com.example.bkdiagnostic.ui.screens.LoginScreen
import com.example.bkdiagnostic.ui.screens.RegisterScreen
import com.example.bkdiagnostic.ui.screens.ResetPasswordScreen
import com.example.bkdiagnostic.ui.screens.SplashScreen
import com.example.bkdiagnostic.SettingsViewModel
import com.example.bkdiagnostic.ui.screens.SettingsScreen
import com.example.bkdiagnostic.ui.screens.ObdScreen
import com.example.bkdiagnostic.ui.theme.BKDiagnosticTheme
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.lab.LabToolNavigator
import com.example.bkdiagnostic.kiosk.KioskManager
import com.example.bkdiagnostic.ui.screens.lab.LabCheckInScreen
import com.example.bkdiagnostic.ui.screens.lab.LabHomeScreen
import com.example.bkdiagnostic.ui.screens.lab.LabQuizScreen
import com.example.bkdiagnostic.ui.screens.lab.LabReportScreen
import com.example.bkdiagnostic.ui.screens.lab.LabSessionScreen
import com.example.bkdiagnostic.ui.screens.lab.LabStepPanelHost
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Giao diện thống nhất một ngôn ngữ (tiếng Anh); nội dung bài học từ máy chủ vẫn là tiếng Việt.
        val lang = "en"
        val locale = java.util.Locale.forLanguageTag(lang)
        java.util.Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LabStation.init(applicationContext)   // Lab v3: hàng đợi offline + trạm thực hành

        // Xử lý deep link khi app được mở từ email
        handleAuthDeeplink(intent)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val displaySettings by settingsViewModel.displaySettings.collectAsStateWithLifecycle()

            SideEffect {
                val flags = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                if (displaySettings.keepScreenOn) window.addFlags(flags)
                else window.clearFlags(flags)
            }

            // Locale switching: khi language thay đổi → lưu vào SharedPreferences → recreate()
            var prevLanguage by remember { mutableStateOf(displaySettings.language) }
            LaunchedEffect(displaySettings.language) {
                if (displaySettings.language != prevLanguage) {
                    prevLanguage = displaySettings.language
                    getSharedPreferences("bk_settings", Context.MODE_PRIVATE)
                        .edit()
                        .putString("language", displaySettings.language)
                        .apply()
                    recreate()
                }
            }


            BKDiagnosticTheme(displaySettings = displaySettings) {
                val authViewModel: AuthViewModel = viewModel()
                val userProfile by authViewModel.userProfile.collectAsStateWithLifecycle()
                val isAdmin        = userProfile?.isAdmin == true
                val canViewRawFrame = userProfile?.canViewRawFrame == true

                val navController = rememberNavController()
                val isTeacher = userProfile?.let { it.isAdmin || it.isModerator || it.isInstructor } == true

                // Activity log: theo dõi màn hình hiện tại (route pattern — không chứa id/PII)
                androidx.compose.runtime.DisposableEffect(navController) {
                    val screenListener = androidx.navigation.NavController.OnDestinationChangedListener { _, dest, _ ->
                        ActivityLogger.setScreen(dest.route)
                    }
                    navController.addOnDestinationChangedListener(screenListener)
                    onDispose { navController.removeOnDestinationChangedListener(screenListener) }
                }

                // Lắng nghe navigation event từ deep link handler
                LaunchedEffect(Unit) {
                    NavigationManager.events.collect { route ->
                        navController.navigate(route) {
                            // Xóa cả splash khỏi backstack để LaunchedEffect của nó không tiếp tục chạy
                            popUpTo("splash") {
                                inclusive = true
                            }
                        }
                    }
                }

                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                                onNavigateToMain = {
                                    // Session đã tồn tại — reload profile trên Activity ViewModel
                                    authViewModel.reloadProfile()
                                    navController.navigate("main") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    // Login thành công — reload profile trên Activity-scoped ViewModel
                                    // để isAdmin được cập nhật đúng cho DiagnosticScreen
                                    authViewModel.reloadProfile()
                                    navController.navigate("main") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                },
                                onNavigateToForgotPassword = {
                                    navController.navigate("forgot_password")
                                }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                onNavigateToLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("forgot_password") {
                            ForgotPasswordScreen(
                                onNavigateToLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("reset_password") {
                            ResetPasswordScreen(
                                onPasswordUpdated = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("main") {
                            DashboardScreen(
                                authViewModel = authViewModel,
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onDiagnosticsClick = {
                                    navController.navigate("brand_selection")
                                },
                                // Hiện chỉ có một xe (Ford Ranger 2019 trên bench) nên vào thẳng công cụ,
                                // bỏ qua màn chọn hãng/dòng xe. Thêm xe thì đổi lại thành brand_selection.
                                onCanMonitorClick = {
                                    navController.navigate("diagnostic/${LabToolNavigator.BRAND}/${LabToolNavigator.MODEL}?view=RAW_MONITOR")
                                },
                                onActiveTestClick = {
                                    navController.navigate("diagnostic/${LabToolNavigator.BRAND}/${LabToolNavigator.MODEL}?view=ACTIVE_TEST")
                                },
                                onLabModeClick = {
                                    // Lab v3: vào thẳng trạm thực hành (không chọn hãng/xe)
                                    navController.navigate("lab_home")
                                },
                                onSettingsClick = {
                                    navController.navigate("settings")
                                },
                                onObdClick = {
                                    navController.navigate("obd")
                                }
                            )
                        }
                        composable("obd") {
                            ObdScreen(onBack = { navController.popBackStack() })
                        }
                        composable("settings") {
                            SettingsScreen(
                                onBack = { navController.popBackStack() },
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                authViewModel    = authViewModel,
                                settingsViewModel = settingsViewModel
                            )
                        }
                        composable("brand_selection?view={view}") { backStack ->
                            val view = backStack.arguments?.getString("view") ?: ""
                            BrandSelectionScreen(
                                onBrandSelected = { brand ->
                                    navController.navigate("model_selection/${brand.id}?view=$view")
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("model_selection/{brandId}?view={view}") { backStack ->
                            val brandId = backStack.arguments?.getString("brandId") ?: "ford"
                            val view = backStack.arguments?.getString("view") ?: ""
                            ModelSelectionScreen(
                                brandId = brandId,
                                onModelSelected = { model ->
                                    navController.navigate("diagnostic/$brandId/${model.id}?view=$view")
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("diagnostic/{brandId}/{modelId}?view={view}") { backStack ->
                            val view = backStack.arguments?.getString("view")?.takeIf { it.isNotEmpty() }
                            val brandId = backStack.arguments?.getString("brandId") ?: "ford"
                            val modelId = backStack.arguments?.getString("modelId") ?: "ranger"
                            val diagSettings by settingsViewModel.diagnosticsSettings
                                .collectAsStateWithLifecycle()
                            DiagnosticScreen(
                                brandId      = brandId,
                                modelId      = modelId,
                                onBack       = { navController.popBackStack() },
                                application  = application,
                                isAdmin      = canViewRawFrame,
                                diagSettings = diagSettings,
                                initialView  = view,
                                directView   = view != null
                            )
                        }
                        // ── Lab v3: trạm thực hành ──────────────────────────────
                        composable("lab_home") {
                            LabHomeScreen(
                                isTeacher = isTeacher,
                                onBack = { navController.popBackStack() },
                                onOpenSession = { sid -> navController.navigate("lab_session/$sid") }
                            )
                        }
                        composable("lab_session/{sessionId}") { backStack ->
                            val sid = backStack.arguments?.getString("sessionId") ?: ""
                            LabSessionScreen(
                                sessionId = sid,
                                onBack = { navController.popBackStack() },
                                onQuiz = { phase -> navController.navigate("lab_quiz/$sid/$phase") },
                                onGroup = { g -> navController.navigate("lab_checkin/$sid/$g") },
                                onReport = { navController.navigate("lab_report") },
                                onClosed = { navController.popBackStack() }
                            )
                        }
                        composable("lab_quiz/{sessionId}/{phase}") { backStack ->
                            LabQuizScreen(
                                sessionId = backStack.arguments?.getString("sessionId") ?: "",
                                phase = backStack.arguments?.getString("phase") ?: "pre",
                                onExit = { navController.popBackStack() }
                            )
                        }
                        composable("lab_checkin/{sessionId}/{groupNo}") { backStack ->
                            LabCheckInScreen(
                                sessionId = backStack.arguments?.getString("sessionId") ?: "",
                                groupNo = backStack.arguments?.getString("groupNo")?.toIntOrNull() ?: 1,
                                onBack = { navController.popBackStack() },
                                onStarted = {
                                    navController.navigate("lab_tool/${LabToolNavigator.HUB}") {
                                        popUpTo("lab_checkin/{sessionId}/{groupNo}") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("lab_tool/{view}") { backStack ->
                            val diagSettings by settingsViewModel.diagnosticsSettings
                                .collectAsStateWithLifecycle()
                            DiagnosticScreen(
                                brandId      = LabToolNavigator.BRAND,
                                modelId      = LabToolNavigator.MODEL,
                                onBack       = { navController.popBackStack() },
                                application  = application,
                                isAdmin      = canViewRawFrame,
                                diagSettings = diagSettings,
                                initialView  = backStack.arguments?.getString("view")
                            )
                        }
                        composable("lab_report") {
                            LabReportScreen(
                                onBackToTools = { navController.popBackStack() },
                                onDone = { sid ->
                                    if (!navController.popBackStack("lab_session/{sessionId}", inclusive = false)) {
                                        navController.navigate("lab_session/$sid")
                                    }
                                }
                            )
                        }
                    }
                }
                // Lab v3: panel bước nổi khi có lượt nhóm đang chạy
                LabStepPanelHost(navController)
                }  // end Box
                }  // end Surface
            }
        }
    }

    // onDestroy: Supabase SDK auto-persists the session. No sign-out on
    // Activity destroy so the user stays logged in across app restarts.
    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        KioskManager.onResume(this)   // chế độ trạm: chỉ khoá khi là device owner + đã bật
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleAuthDeeplink(intent)
    }

    private fun handleAuthDeeplink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme != "bkdiagnostic") return
        ActivityLogger.event("auth", "DEEP_LINK_OPENED", mapOf("host" to uri.host))

        lifecycleScope.launch {
            runCatching {
                when (uri.host) {
                    "auth" -> {
                        // Xác nhận đăng ký: PKCE flow dùng ?code=, SplashScreen sẽ phát hiện session
                        val code = uri.getQueryParameter("code")
                        if (!code.isNullOrBlank()) {
                            supabaseClient.auth.exchangeCodeForSession(code)
                        }
                    }
                    "reset" -> {
                        // Đặt lại mật khẩu: PKCE flow (?code=) hoặc implicit flow (#access_token=)
                        val code = uri.getQueryParameter("code")
                        if (!code.isNullOrBlank()) {
                            // PKCE flow (mặc định của Supabase)
                            supabaseClient.auth.exchangeCodeForSession(code)
                        }
                        // Dù dùng flow nào, điều hướng đến màn hình đặt lại mật khẩu
                        NavigationManager.navigate("reset_password")
                    }
                }
            }
        }
    }
}
