package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.Member
import com.example.data.Village
import com.example.ui.AldeiasViewModel
import com.example.ui.components.IndigenousZigZagPattern
import com.example.ui.components.MemberAvatar
import com.example.ui.components.QrCodeWidget
import com.example.ui.theme.*
import kotlinx.coroutines.launch

// -------------------------------------------------------------
// Core Navigation Entry point
// -------------------------------------------------------------
@Composable
fun AldeiasApp(viewModel: AldeiasViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onEnter = {
                    viewModel.setAccessMode(isGuest = false)
                    navController.navigate("dashboard") {
                        popUpTo("welcome") { inclusive = true }
                    }
                },
                onEnterAsGuest = {
                    viewModel.setAccessMode(isGuest = true)
                    navController.navigate("dashboard") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            val isGuest by viewModel.isGuestMode.collectAsStateWithLifecycle()
            val villages by viewModel.villages.collectAsStateWithLifecycle()

            DashboardScreen(
                villages = villages,
                isGuestMode = isGuest,
                onVillageClick = { village ->
                    viewModel.selectVillage(village.id)
                    navController.navigate("members/${village.id}/${village.name}")
                },
                onScannerClick = {
                    navController.navigate("scan")
                }
            )
        }

        composable(
            route = "members/{villageId}/{villageName}",
            arguments = listOf(
                navArgument("villageId") { type = NavType.IntType },
                navArgument("villageName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val villageId = backStackEntry.arguments?.getInt("villageId") ?: 0
            val villageName = backStackEntry.arguments?.getString("villageName") ?: ""
            val isGuest by viewModel.isGuestMode.collectAsStateWithLifecycle()
            val members by viewModel.filteredMembers.collectAsStateWithLifecycle()
            val searchQuery by viewModel.memberSearchQuery.collectAsStateWithLifecycle()

            // Synchronize ViewModel active village selection
            LaunchedEffect(villageId) {
                viewModel.selectVillage(villageId)
            }

            MembersScreen(
                villageId = villageId,
                villageName = villageName,
                members = members,
                isGuestMode = isGuest,
                searchQuery = searchQuery,
                onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                onBack = {
                    viewModel.selectVillage(null)
                    navController.popBackStack()
                },
                onSelectMember = { member ->
                    navController.navigate("card/${member.id}")
                },
                onRegisterNewMember = { ethnicName, socialName, address, avatarId ->
                    viewModel.registerNewMembro(
                        ethnicName = ethnicName,
                        socialName = socialName,
                        address = address,
                        villageId = villageId,
                        villageName = villageName,
                        photoUrl = avatarId,
                        onSuccess = {
                            // Reload handled reactively by Flow
                        }
                    )
                }
            )
        }

        composable(
            route = "card/{memberId}",
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: 0
            val member by viewModel.getMemberById(memberId).collectAsStateWithLifecycle(initialValue = null)

            CardScreen(
                member = member,
                onBack = { navController.popBackStack() }
            )
        }

        composable("scan") {
            val allMembers by viewModel.filteredMembers.collectAsStateWithLifecycle()
            
            // Temporary collection to make simulator work
            LaunchedEffect(Unit) {
                viewModel.selectVillage(null) // Enable scanning any member
            }

            ScanScreen(
                membersPool = allMembers,
                onBack = { navController.popBackStack() },
                onScanSuccess = { memberId ->
                    navController.navigate("card/$memberId") {
                        popUpTo("scan") { inclusive = true }
                    }
                }
            )
        }
    }
}

// -------------------------------------------------------------
// Componente Ilustrativo do Portal de Entrada
// -------------------------------------------------------------
@Composable
fun VillagePortalIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Deep blue sky to warm gradient
        val skyGradient = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E88E5), Color(0xFF64B5F6), Color(0xFFBBDEFB)),
            startY = 0f,
            endY = h
        )
        drawRect(brush = skyGradient)

        // Stylized vector clouds
        drawCircle(color = Color.White.copy(alpha = 0.6f), radius = w * 0.16f, center = Offset(w * 0.22f, h * 0.18f))
        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = w * 0.19f, center = Offset(w * 0.38f, h * 0.21f))
        drawCircle(color = Color.White.copy(alpha = 0.4f), radius = w * 0.14f, center = Offset(w * 0.78f, h * 0.24f))

        // Natural green hills / fields
        val groundPath1 = Path()
        groundPath1.moveTo(0f, h)
        groundPath1.quadraticTo(w * 0.35f, h * 0.7f, w * 0.65f, h * 0.81f)
        groundPath1.quadraticTo(w * 0.85f, h * 0.76f, w, h * 0.84f)
        groundPath1.lineTo(w, h)
        groundPath1.close()
        drawPath(path = groundPath1, color = Color(0xFF1B5E20)) // Dark Forest Green

        val groundPath2 = Path()
        groundPath2.moveTo(0f, h)
        groundPath2.quadraticTo(w * 0.22f, h * 0.81f, w * 0.52f, h * 0.84f)
        groundPath2.quadraticTo(w * 0.78f, h * 0.79f, w, h * 0.88f)
        groundPath2.lineTo(w, h)
        groundPath2.close()
        drawPath(path = groundPath2, color = Color(0xFF4CAF50)) // Lush Native Green

        // Dirt Entry path
        val entryPath = Path()
        entryPath.moveTo(w * 0.25f, h)
        entryPath.lineTo(w * 0.45f, h * 0.8f)
        entryPath.lineTo(w * 0.55f, h * 0.8f)
        entryPath.lineTo(w * 0.75f, h)
        entryPath.close()
        drawPath(path = entryPath, color = Color(0xFFD7CCC8)) // Earthy light clay path

        // Two solid brick columns foundation
        val leftColLeft = w * 0.11f
        val colWidth = w * 0.16f
        val colHeight = h * 0.38f
        val colTop = h * 0.53f
        val rightColLeft = w * 0.73f

        // Draw Left Brick Pillar
        drawRect(
            color = Color(0xFFA1887F), // Brick/Terracota
            topLeft = Offset(leftColLeft, colTop),
            size = Size(colWidth, colHeight)
        )
        // Draw Right Brick Pillar
        drawRect(
            color = Color(0xFFA1887F),
            topLeft = Offset(rightColLeft, colTop),
            size = Size(colWidth, colHeight)
        )

        // Draw brick row guides (structural look)
        val brickCount = 10
        val rowHeight = colHeight / brickCount
        for (i in 1 until brickCount) {
            val y = colTop + i * rowHeight
            drawLine(
                color = Color(0xFF4E342E).copy(alpha = 0.35f),
                start = Offset(leftColLeft, y),
                end = Offset(leftColLeft + colWidth, y),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0xFF4E342E).copy(alpha = 0.35f),
                start = Offset(rightColLeft, y),
                end = Offset(rightColLeft + colWidth, y),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Geometric Wooden Semicircular Arch joining pillars
        val woodArchOuter = Path()
        woodArchOuter.moveTo(leftColLeft, colTop)
        woodArchOuter.cubicTo(
            leftColLeft, colTop - h * 0.28f,
            rightColLeft + colWidth, colTop - h * 0.28f,
            rightColLeft + colWidth, colTop
        )
        woodArchOuter.lineTo(rightColLeft, colTop)
        woodArchOuter.cubicTo(
            rightColLeft, colTop - h * 0.19f,
            leftColLeft + colWidth, colTop - h * 0.19f,
            leftColLeft + colWidth, colTop
        )
        woodArchOuter.close()

        drawPath(path = woodArchOuter, color = DarkBrown) // Deep wooden arch

        // Radiating sun rays / spear decorations representing indigenous feathers along the arch
        val spikes = 11
        for (s in 0 until spikes) {
            val fraction = s.toFloat() / (spikes - 1)
            val angleRad = Math.PI * (1.0 - fraction)
            val cos = Math.cos(angleRad).toFloat()
            val sin = Math.sin(angleRad).toFloat()

            // Radial offsets matching outer curve
            val rx = w * 0.38f
            val ry = h * 0.22f
            val cx = w / 2
            val cy = colTop

            val startPoint = Offset(cx + cos * rx, cy - sin * ry)
            val endPoint = Offset(cx + cos * (rx + w * 0.08f), cy - sin * (ry + h * 0.045f))

            val featherColor = when (s % 3) {
                0 -> OrangeVibrant
                1 -> Color.White
                else -> DarkBrown
            }

            drawLine(
                color = featherColor,
                start = startPoint,
                end = endPoint,
                strokeWidth = 4.dp.toPx()
            )
        }
    }
}

// -------------------------------------------------------------
// Tela 1: Boas-Vindas (Splash / Welcome)
// -------------------------------------------------------------
@Composable
fun WelcomeScreen(
    onEnter: () -> Unit,
    onEnterAsGuest: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("welcome_screen_root")
    ) {
        // Full screen Portal vector background
        VillagePortalIllustration(modifier = Modifier.fillMaxSize())

        // Dark dim overlay for readable texts
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        // Central Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Stylized crown spacer
            Spacer(modifier = Modifier.height(16.dp))

            // Main Greeting typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset(y = (-40).dp)
            ) {
                Text(
                    text = "BEM-VINDO",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    letterSpacing = 2.sp,
                    style = MaterialTheme.typography.headlineLarge
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "ALDEIAS DIGITAIS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = OrangeVibrant,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.5.sp,
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Fine line separation
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(3.dp)
                        .background(OrangeVibrant)
                )
            }

            // Bottom Flow triggers
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Button(
                    onClick = onEnter,
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeVibrant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .testTag("welcome_entrar_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Entrar",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Entrar",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Entrar como Convidado (Guest)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = LightCream,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { onEnterAsGuest() }
                        .padding(8.dp)
                        .testTag("welcome_guest_button")
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Tela 2: Aldeias Cadastradas (Home / Dashboard)
// -------------------------------------------------------------
@Composable
fun DashboardScreen(
    villages: List<Village>,
    isGuestMode: Boolean,
    onVillageClick: (Village) -> Unit,
    onScannerClick: () -> Unit
) {
    val context = LocalContext.current
    
    // Camera permissions checker for the native platform click
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onScannerClick()
        } else {
            Toast.makeText(
                context, 
                "Permissão de câmera necessária para ler QR Codes. Você ainda pode usar o simulador!", 
                Toast.LENGTH_LONG
            ).show()
            // Provide fallback launch to Scanscreen anyway so user can experience simulated scanner in AI Studio!
            onScannerClick()
        }
    }

    Scaffold(
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBrown)
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "ALDEIAS CADASTRADAS",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("dashboard_header_title")
                    )

                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Nenhuma notificação nova no censo.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificações",
                            tint = Color.White
                        )
                    }
                }
                // Indigenous Zig Zag Pattern Borda Just Below Header
                IndigenousZigZagPattern(modifier = Modifier.fillMaxWidth())
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Customized Bottom Navigation Bar
                Surface(
                    tonalElevation = 8.dp,
                    color = OffWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .border(width = 1.dp, color = Color(0xFFF3F4F6), shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(start = 24.dp, end = 96.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Tab: "Aldeias" focused
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clickable { }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Tela Aldeias",
                                tint = OrangeVibrant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Aldeias",
                                fontSize = 10.sp,
                                color = OrangeVibrant,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Left Tab: "Membros" inactive
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clickable {
                                    Toast.makeText(context, "Selecione uma aldeia para ver os membros correspondentes.", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = "Membros",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Membros",
                                fontSize = 10.sp,
                                color = Color(0xFF9CA3AF),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Spacer/Indicator of user role
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isGuestMode) Color(0xFFEEEEEE) else SoftYellow
                            ),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = if (isGuestMode) "CONV." else "ADMIN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isGuestMode) DarkText.copy(alpha = 0.6f) else DarkBrown,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Raised / Offset Floating Camera Scanner FAB anchored to bottom menu
                FloatingActionButton(
                    onClick = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    containerColor = DarkBrown,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 24.dp)
                        .offset(y = (-16).dp)
                        .size(60.dp)
                        .testTag("camera_scan_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.CenterFocusStrong,
                        contentDescription = "Escanear QR Code",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        containerColor = LightCream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (villages.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Nenhuma aldeia",
                            tint = MutedGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Nenhuma aldeia cadastrada.",
                            color = DarkText,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TERRITÓRIOS REGISTRADOS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = DarkText.copy(alpha = 0.6f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(OrangeVibrant)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${villages.size} ATIVOS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    
                    itemsIndexed(villages) { index, village ->
                        Card(
                            onClick = { onVillageClick(village) },
                            colors = CardDefaults.cardColors(containerColor = OffWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(16.dp))
                                .drawBehind {
                                    val strokeWidth = 4.dp.toPx()
                                    val color = if (index % 2 == 0) OrangeVibrant else DarkBrown
                                    drawLine(
                                        color = color,
                                        start = Offset(strokeWidth / 2f, 0f),
                                        end = Offset(strokeWidth / 2f, size.height),
                                        strokeWidth = strokeWidth
                                    )
                                }
                                .testTag("village_card_${village.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Bullet ethnic circle indicator
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SoftYellow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MapsHomeWork,
                                            contentDescription = "Aldeia",
                                            tint = DarkBrown,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column {
                                        Text(
                                            text = village.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkBrown
                                        )
                                        if (village.description.isNotEmpty()) {
                                            Text(
                                                text = village.description,
                                                fontSize = 12.sp,
                                                color = DarkText.copy(alpha = 0.6f),
                                                maxLines = 1,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Acessar membros",
                                    tint = OrangeVibrant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Tela 3: Membros Registrados (Visão Interna da Aldeia)
// -------------------------------------------------------------
@Composable
fun MembersScreen(
    villageId: Int,
    villageName: String,
    members: List<Member>,
    isGuestMode: Boolean,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onBack: () -> Unit,
    onSelectMember: (Member) -> Unit,
    onRegisterNewMember: (ethnicName: String, socialName: String, address: String, avatarId: String) -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBrown)
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = villageName,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("village_members_header_title")
                    )
                }
                // ZigZag Border below header
                IndigenousZigZagPattern(modifier = Modifier.fillMaxWidth())
            }
        },
        containerColor = LightCream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            
            // Guest restricted area callout alert if Guest is viewing the lists
            if (isGuestMode) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Bloqueado",
                            tint = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Acesso limitado: Cadastro bloqueado no modo Convidado.",
                            fontSize = 13.sp,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Action: "Cadastrar Novo Membro" (Disabled for guests)
            Button(
                onClick = { if (!isGuestMode) showFormDialog = true },
                enabled = !isGuestMode,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeVibrant,
                    disabledContainerColor = MutedGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(if (isGuestMode) 0.dp else 2.dp, RoundedCornerShape(12.dp))
                    .testTag("cadastrar_membro_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (isGuestMode) Color.White.copy(alpha = 0.5f) else Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cadastrar Novo Membro",
                    color = if (isGuestMode) Color.White.copy(alpha = 0.5f) else Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = {
                    Text(
                        text = "Buscar por nome social ou étnico...",
                        fontSize = 13.sp,
                        color = DarkText.copy(alpha = 0.5f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = DarkBrown
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = OffWhite,
                    unfocusedContainerColor = OffWhite,
                    focusedBorderColor = OrangeVibrant,
                    unfocusedBorderColor = DarkBrown.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("members_search_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Discret Counter Info Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = "Membros registrados count",
                    tint = DarkBrown,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MEMBROS REGISTRADOS:  ${members.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBrown,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Members List
            if (members.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NoAccounts,
                            contentDescription = "Vazio",
                            tint = MutedGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Ninguém corresponde à pesquisa." else "Nenhum membro registrado.",
                            color = DarkText.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    itemsIndexed(members) { index, m ->
                        Card(
                            onClick = { onSelectMember(m) },
                            colors = CardDefaults.cardColors(containerColor = OffWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(1.dp, RoundedCornerShape(16.dp))
                                .drawBehind {
                                    val strokeWidth = 4.dp.toPx()
                                    val color = if (index % 2 == 0) OrangeVibrant else DarkBrown
                                    drawLine(
                                        color = color,
                                        start = Offset(strokeWidth / 2f, 0f),
                                        end = Offset(strokeWidth / 2f, size.height),
                                        strokeWidth = strokeWidth
                                    )
                                }
                                .testTag("member_card_${m.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Custom visual avatar drawn dynamically offline
                                    MemberAvatar(
                                        avatarId = m.photoUrl,
                                        modifier = Modifier.size(48.dp)
                                    )

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column {
                                        Text(
                                            text = m.ethnicName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkBrown
                                        )
                                        Text(
                                            text = m.socialName,
                                            fontSize = 13.sp,
                                            color = DarkText.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Ver Cartão",
                                    tint = OrangeVibrant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------
    // Diálogo de Cadastro de Novo Membro
    // -------------------------------------------------------------
    if (showFormDialog) {
        var formEthnicName by remember { mutableStateOf("") }
        var formSocialName by remember { mutableStateOf("") }
        var formAddress by remember { mutableStateOf("") }
        var formSelectedAvatar by remember { mutableStateOf("avatar_1") }

        Dialog(onDismissRequest = { showFormDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LightCream,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Novo Membro Aldeia",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                    Text(
                        text = "Cadastrar no censo de $villageName",
                        fontSize = 12.sp,
                        color = DarkText.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Form inputs
                    OutlinedTextField(
                        value = formEthnicName,
                        onValueChange = { formEthnicName = it },
                        label = { Text("Nome Étnico / Indígena") },
                        placeholder = { Text("Ex: Ixã") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeVibrant,
                            unfocusedBorderColor = DarkBrown.copy(alpha = 0.4f),
                            focusedContainerColor = OffWhite,
                            unfocusedContainerColor = OffWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_input_ethnic")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formSocialName,
                        onValueChange = { formSocialName = it },
                        label = { Text("Nome Civil / Social") },
                        placeholder = { Text("Ex: Dante de Souza") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeVibrant,
                            unfocusedBorderColor = DarkBrown.copy(alpha = 0.4f),
                            focusedContainerColor = OffWhite,
                            unfocusedContainerColor = OffWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_input_social")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formAddress,
                        onValueChange = { formAddress = it },
                        label = { Text("Endereço / Localização Oca") },
                        placeholder = { Text("Ex: Rua das Palmeiras, 123") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeVibrant,
                            unfocusedBorderColor = DarkBrown.copy(alpha = 0.4f),
                            focusedContainerColor = OffWhite,
                            unfocusedContainerColor = OffWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_input_address")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stylized Avatar picker
                    Text(
                        text = "Selecione Grafismo Representativo (Avatar)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown,
                        modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("avatar_1", "avatar_2", "avatar_3", "avatar_4").forEach { aId ->
                            val isSelected = formSelectedAvatar == aId
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) OrangeVibrant else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { formSelectedAvatar = aId }
                            ) {
                                MemberAvatar(
                                    avatarId = aId,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { showFormDialog = false }
                        ) {
                            Text(text = "Cancelar", color = MutedGray)
                        }

                        Button(
                            onClick = {
                                if (formEthnicName.isNotBlank() && formSocialName.isNotBlank() && formAddress.isNotBlank()) {
                                    onRegisterNewMember(formEthnicName, formSocialName, formAddress, formSelectedAvatar)
                                    showFormDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeVibrant),
                            enabled = formEthnicName.isNotBlank() && formSocialName.isNotBlank() && formAddress.isNotBlank()
                        ) {
                            Text(text = "Salvar Membro")
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Tela 4: Cartão de Identificação (Perfil do Membro)
// -------------------------------------------------------------
@Composable
fun CardScreen(
    member: Member?,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBrown)
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "CARTÃO DE IDENTIFICAÇÃO",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("card_header_title")
                    )
                }
                IndigenousZigZagPattern(modifier = Modifier.fillMaxWidth())
            }
        },
        containerColor = LightCream
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (member == null) {
                CircularProgressIndicator(color = OrangeVibrant)
            } else {
                // Physical Badge Document design simulation
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = OffWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .testTag("physical_member_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Badge Internal Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBrown)
                                .padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = "CARTEIRA DE IDENTIFICAÇÃO DIGITAL",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LightCream,
                                letterSpacing = 1.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        // Internal Geometric Pattern
                        IndigenousZigZagPattern(modifier = Modifier.fillMaxWidth())

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Squared Photo Rounded
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, OrangeVibrant, RoundedCornerShape(14.dp))
                                .background(LightCream),
                            contentAlignment = Alignment.Center
                        ) {
                            MemberAvatar(
                                avatarId = member.photoUrl,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Banner ethnic name
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(DarkBrown, RoundedCornerShape(8.dp))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.ethnicName.uppercase(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Structured fields panel
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            CardFieldLabelAndValue(label = "Nome Social / Civil", value = member.socialName)
                            Spacer(modifier = Modifier.height(8.dp))
                            CardFieldLabelAndValue(label = "Endereço / Localização Oca", value = member.address)
                            Spacer(modifier = Modifier.height(8.dp))
                            CardFieldLabelAndValue(label = "Aldeia de Registro", value = member.villageName)
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Internal separators and QR code
                        HorizontalDivider(
                            color = DarkBrown.copy(alpha = 0.15f),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Dynamic QR code drawn on canvas
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .shadow(2.dp, RoundedCornerShape(6.dp))
                                .border(1.dp, MutedGray.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .background(Color.White)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeWidget(
                                data = "MembroID: ${member.id} | Étnico: ${member.ethnicName} | Aldeia: ${member.villageName}",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CardFieldLabelAndValue(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MutedGray,
            letterSpacing = 0.5.sp
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
    }
}

// -------------------------------------------------------------
// Tela 5: Escanear QR (Simulação de Câmera)
// -------------------------------------------------------------
@Composable
fun ScanScreen(
    membersPool: List<Member>,
    onBack: () -> Unit,
    onScanSuccess: (memberId: Int) -> Unit
) {
    var showSimulatorDropdown by remember { mutableStateOf(false) }
    var selectedSimulatedTargetId by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    // Up-Down scanner laser continuous movement animation
    val infiniteTransition = rememberInfiniteTransition(label = "laser_anim")
    val laserYOffsetPercentage by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Scaffold(
        topBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBrown)
                        .statusBarsPadding()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "ESCANEAR QR",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("scan_header_title")
                    )
                }
                IndigenousZigZagPattern(modifier = Modifier.fillMaxWidth())
            }
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Simulated Camera dark background with overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF121212))
            ) {
                // Background futuristic pattern hints
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    // Draw random camera grid/telemetry details
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, h * 0.15f),
                        end = Offset(w, h * 0.15f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, h * 0.85f),
                        end = Offset(w, h * 0.85f)
                    )
                }
            }

            // Top Badge "Aponte para o código"
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Aponte para o código",
                    color = LightCream,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Focus area box centered
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.Center)
            ) {
                // Draw 4 Red camera focus corners
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val len = 24.dp.toPx()
                    val stroke = 4.dp.toPx()

                    // Top Left Corner
                    drawLine(color = BorderRed, start = Offset(0f, 0f), end = Offset(len, 0f), strokeWidth = stroke)
                    drawLine(color = BorderRed, start = Offset(0f, 0f), end = Offset(0f, len), strokeWidth = stroke)

                    // Top Right Corner
                    drawLine(color = BorderRed, start = Offset(w, 0f), end = Offset(w - len, 0f), strokeWidth = stroke)
                    drawLine(color = BorderRed, start = Offset(w, 0f), end = Offset(w, len), strokeWidth = stroke)

                    // Bottom Left Corner
                    drawLine(color = BorderRed, start = Offset(0f, h), end = Offset(len, h), strokeWidth = stroke)
                    drawLine(color = BorderRed, start = Offset(0f, h), end = Offset(0f, h - len), strokeWidth = stroke)

                    // Bottom Right Corner
                    drawLine(color = BorderRed, start = Offset(w, h), end = Offset(w - len, h), strokeWidth = stroke)
                    drawLine(color = BorderRed, start = Offset(w, h), end = Offset(w, h - len), strokeWidth = stroke)
                }

                // Laser scan red line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 240.dp * laserYOffsetPercentage)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color(0xFFFF1744), Color.Transparent)
                            )
                        )
                )
            }

            // Simulated interactive control panel (Bottom controls)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Para testar no AI Studio, selecione um perfil e simule a leitura:",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Select simulated profile dropdown trigger
                Button(
                    onClick = { showSimulatorDropdown = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBrown),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    val matching = membersPool.find { it.id == selectedSimulatedTargetId }
                    Text(
                        text = if (matching != null) "Mapear: ${matching.ethnicName} (${matching.socialName})" else "Selecionar Perfil de Teste",
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Simulated scanning action button
                Button(
                    onClick = {
                        val finalId = selectedSimulatedTargetId ?: membersPool.firstOrNull()?.id
                        if (finalId != null) {
                            onScanSuccess(finalId)
                        } else {
                            // Instant fallback to seed if somehow still empty
                            onScanSuccess(1)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeVibrant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("simulate_read_button")
                ) {
                    Icon(imageVector = Icons.Default.QrCode, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Simular Leitura",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Modal Sheet selection emulation (for seamless simulator interaction)
    if (showSimulatorDropdown) {
        Dialog(onDismissRequest = { showSimulatorDropdown = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LightCream,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Perfis no Censo Offline",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        items(membersPool) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSimulatedTargetId = item.id
                                        showSimulatorDropdown = false
                                    }
                                    .background(OffWhite, RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MemberAvatar(avatarId = item.photoUrl, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = item.ethnicName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkBrown
                                    )
                                    Text(
                                        text = "Social: ${item.socialName}",
                                        fontSize = 11.sp,
                                        color = DarkText.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = { showSimulatorDropdown = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Fechar")
                    }
                }
            }
        }
    }
}

