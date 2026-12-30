package com.example.jejaksehat

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jejaksehat.ui.screens.DocumentDetailScreen
import com.example.jejaksehat.ui.screens.DocumentFormScreen
import com.example.jejaksehat.ui.screens.FacilityDetailScreen
import com.example.jejaksehat.ui.screens.FacilityFormScreen
import com.example.jejaksehat.ui.screens.FacilityListScreen
import com.example.jejaksehat.ui.screens.HomeScreen
import com.example.jejaksehat.ui.screens.LoginScreen
import com.example.jejaksehat.ui.screens.MemberDetailScreen
import com.example.jejaksehat.ui.screens.MemberFormScreen
import com.example.jejaksehat.ui.screens.MemberListScreen
import com.example.jejaksehat.ui.screens.ProfileScreen
import com.example.jejaksehat.ui.screens.RecordFormScreen
import com.example.jejaksehat.ui.screens.RegisterScreen
import com.example.jejaksehat.ui.screens.SplashScreen
import com.example.jejaksehat.ui.screens.VisitDetailScreen
import com.example.jejaksehat.ui.screens.VisitFormScreen
import com.example.jejaksehat.ui.screens.VisitListScreen
import com.example.jejaksehat.ui.theme.CardBorder
import com.example.jejaksehat.ui.theme.Emerald
import com.example.jejaksehat.ui.theme.EmeraldBright
import com.example.jejaksehat.ui.theme.EmeraldDark
import com.example.jejaksehat.ui.theme.Mint
import com.example.jejaksehat.ui.theme.Muted
import com.example.jejaksehat.ui.theme.PageBackground
import com.example.jejaksehat.ui.theme.Teal

private object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val MEMBERS = "anggota"
    const val MEMBER_FORM = "anggota/form?id={id}"
    const val MEMBER_DETAIL = "anggota/{id}"

    const val RECORD_FORM = "riwayat/form?anggotaId={anggotaId}&id={id}"

    const val VISITS = "kunjungan"
    const val VISIT_FORM = "kunjungan/form?id={id}&anggotaId={anggotaId}"
    const val VISIT_DETAIL = "kunjungan/{id}"

    const val DOCUMENT_FORM = "dokumen/form?kunjunganId={kunjunganId}&id={id}"
    const val DOCUMENT_DETAIL = "dokumen/{id}"

    const val FACILITIES = "faskes"
    const val FACILITY_FORM = "faskes/form?id={id}"
    const val FACILITY_DETAIL = "faskes/detail/{id}"

    const val PROFILE = "profil"

    fun memberForm(id: Int = 0) = "anggota/form?id=$id"
    fun memberDetail(id: Int) = "anggota/$id"
    fun recordForm(anggotaId: Int = 0, id: Int = 0) = "riwayat/form?anggotaId=$anggotaId&id=$id"
    fun visitForm(id: Int = 0, anggotaId: Int = 0) = "kunjungan/form?id=$id&anggotaId=$anggotaId"
    fun visitDetail(id: Int) = "kunjungan/$id"
    fun documentForm(kunjunganId: Int = 0, id: Int = 0) =
        "dokumen/form?kunjunganId=$kunjunganId&id=$id"
    fun documentDetail(id: Int) = "dokumen/$id"
    fun facilityForm(id: Int = 0) = "faskes/form?id=$id"
    fun facilityDetail(id: Int) = "faskes/detail/$id"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val patientTabs = listOf(
    TabItem(Routes.HOME, "Beranda", Icons.Outlined.Home),
    TabItem(Routes.MEMBERS, "Anggota", Icons.Outlined.People),
    TabItem(Routes.VISITS, "Kunjungan", Icons.AutoMirrored.Outlined.EventNote),
    TabItem(Routes.FACILITIES, "Faskes", Icons.Outlined.LocalHospital)
)

@Composable
fun JejakSehatApp(vm: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val session by vm.session.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val user = session.user

    val showBottomBar = user?.role == "PASIEN" && patientTabs.any { it.route == currentRoute }

    // Snackbar global: error jaringan/server selalu punya aksi "Coba lagi".
    LaunchedEffect(Unit) {
        vm.messages.collect { message ->
            val result = snackbarHostState.showSnackbar(
                message = message.text,
                actionLabel = if (message.retry != null) "Coba lagi" else null,
                withDismissAction = message.retry == null,
                duration = if (message.retry != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) message.retry?.invoke()
        }
    }

    // Refresh token gagal -> bersihkan sesi dan kembali ke login.
    LaunchedEffect(Unit) {
        vm.sessionExpired.collect {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
            snackbarHostState.showSnackbar("Sesi berakhir. Silakan masuk kembali.")
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = PageBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                PatientBottomBar(currentRoute, ::navigateTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(250)
                ) + fadeIn(tween(250))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(250)
                ) + fadeOut(tween(250))
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(250)
                ) + fadeIn(tween(250))
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(250)
                ) + fadeOut(tween(250))
            }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(ready = !session.checking) {
                    val destination = if (session.user != null) Routes.HOME else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    vm = vm,
                    onLoggedIn = {
                        vm.refreshAll()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onGoRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    vm = vm,
                    onRegistered = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onGoLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    vm = vm,
                    onOpenProfile = { navController.navigate(Routes.PROFILE) },
                    onOpenMembers = { navigateTab(Routes.MEMBERS) },
                    onAddMember = { navController.navigate(Routes.memberForm()) },
                    onOpenMember = { navController.navigate(Routes.memberDetail(it)) },
                    onOpenVisits = { navigateTab(Routes.VISITS) },
                    onOpenVisit = { navController.navigate(Routes.visitDetail(it)) },
                    onEditRecord = { navController.navigate(Routes.recordForm(id = it)) },
                    onOpenFacilities = { navigateTab(Routes.FACILITIES) },
                    onAddFacility = { navController.navigate(Routes.facilityForm()) }
                )
            }

            composable(Routes.MEMBERS) {
                PatientOnlyRoute(user?.role, navController) {
                    MemberListScreen(
                        vm = vm,
                        onAdd = { navController.navigate(Routes.memberForm()) },
                        onOpen = { navController.navigate(Routes.memberDetail(it)) }
                    )
                }
            }

            composable(
                route = Routes.MEMBER_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = 0 })
            ) { entry ->
                PatientOnlyRoute(user?.role, navController) {
                    MemberFormScreen(
                        vm = vm,
                        memberId = entry.arguments?.getInt("id") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.MEMBER_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val memberId = entry.arguments?.getInt("id") ?: 0
                PatientOnlyRoute(user?.role, navController) {
                    MemberDetailScreen(
                        vm = vm,
                        memberId = memberId,
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(Routes.memberForm(memberId)) },
                        onAddRecord = { navController.navigate(Routes.recordForm(anggotaId = memberId)) },
                        onEditRecord = { navController.navigate(Routes.recordForm(id = it)) },
                        onAddVisit = { navController.navigate(Routes.visitForm(anggotaId = memberId)) },
                        onOpenVisit = { navController.navigate(Routes.visitDetail(it)) }
                    )
                }
            }

            composable(
                route = Routes.RECORD_FORM,
                arguments = listOf(
                    navArgument("anggotaId") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("id") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                PatientOnlyRoute(user?.role, navController) {
                    RecordFormScreen(
                        vm = vm,
                        recordId = entry.arguments?.getInt("id") ?: 0,
                        anggotaId = entry.arguments?.getInt("anggotaId") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.VISITS) {
                PatientOnlyRoute(user?.role, navController) {
                    VisitListScreen(
                        vm = vm,
                        onAdd = { navController.navigate(Routes.visitForm()) },
                        onOpen = { navController.navigate(Routes.visitDetail(it)) }
                    )
                }
            }

            composable(
                route = Routes.VISIT_FORM,
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("anggotaId") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                PatientOnlyRoute(user?.role, navController) {
                    VisitFormScreen(
                        vm = vm,
                        visitId = entry.arguments?.getInt("id") ?: 0,
                        preselectMemberId = entry.arguments?.getInt("anggotaId") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.VISIT_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val visitId = entry.arguments?.getInt("id") ?: 0
                PatientOnlyRoute(user?.role, navController) {
                    VisitDetailScreen(
                        vm = vm,
                        visitId = visitId,
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(Routes.visitForm(id = visitId)) },
                        onAddDocument = {
                            navController.navigate(Routes.documentForm(kunjunganId = visitId))
                        },
                        onOpenDocument = { navController.navigate(Routes.documentDetail(it)) }
                    )
                }
            }

            composable(
                route = Routes.DOCUMENT_FORM,
                arguments = listOf(
                    navArgument("kunjunganId") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("id") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                PatientOnlyRoute(user?.role, navController) {
                    DocumentFormScreen(
                        vm = vm,
                        kunjunganId = entry.arguments?.getInt("kunjunganId") ?: 0,
                        documentId = entry.arguments?.getInt("id") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.DOCUMENT_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val documentId = entry.arguments?.getInt("id") ?: 0
                PatientOnlyRoute(user?.role, navController) {
                    DocumentDetailScreen(
                        vm = vm,
                        documentId = documentId,
                        onBack = { navController.popBackStack() },
                        onEdit = {
                            navController.navigate(Routes.documentForm(id = documentId))
                        }
                    )
                }
            }

            composable(Routes.FACILITIES) {
                val isAdmin = user?.role == "ADMIN"
                FacilityListScreen(
                    vm = vm,
                    isAdmin = isAdmin,
                    showBack = isAdmin,
                    onBack = { navController.popBackStack() },
                    onAdd = { navController.navigate(Routes.facilityForm()) },
                    onEdit = { navController.navigate(Routes.facilityForm(it)) },
                    onOpenDetail = { navController.navigate(Routes.facilityDetail(it)) }
                )
            }

            composable(
                route = Routes.FACILITY_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val facilityId = entry.arguments?.getInt("id") ?: 0
                FacilityDetailScreen(
                    vm = vm,
                    facilityId = facilityId,
                    onBack = { navController.popBackStack() },
                    onEdit = if (user?.role == "ADMIN") {
                        { navController.navigate(Routes.facilityForm(facilityId)) }
                    } else null
                )
            }

            composable(
                route = Routes.FACILITY_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = 0 })
            ) { entry ->
                if (user?.role == "ADMIN") {
                    FacilityFormScreen(
                        vm = vm,
                        facilityId = entry.arguments?.getInt("id") ?: 0,
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

/** Menolak akses ke layar data medis untuk akun selain PASIEN (mis. Admin). */
@Composable
private fun PatientOnlyRoute(
    role: String?,
    navController: NavController,
    content: @Composable () -> Unit
) {
    if (role == "PASIEN") {
        content()
    } else {
        LaunchedEffect(Unit) { navController.popBackStack() }
    }
}

@Composable
private fun PatientBottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val itemShape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder),
            shadowElevation = 18.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                patientTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val tint by animateColorAsState(
                        targetValue = if (selected) Color.White else Muted,
                        label = "navTint"
                    )
                    Column(
                        Modifier
                            .weight(1f)
                            .then(
                                if (selected) Modifier.shadow(
                                    elevation = 6.dp,
                                    shape = itemShape,
                                    ambientColor = Emerald.copy(alpha = 0.30f),
                                    spotColor = Emerald.copy(alpha = 0.36f)
                                ) else Modifier
                            )
                            .clip(itemShape)
                            .then(
                                if (selected) Modifier.background(
                                    Brush.linearGradient(listOf(EmeraldBright, Emerald, Teal)),
                                    itemShape
                                ) else Modifier
                            )
                            .clickable { onSelect(tab.route) }
                            .padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            modifier = Modifier.size(21.dp),
                            tint = tint
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
