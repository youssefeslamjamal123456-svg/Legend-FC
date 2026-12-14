package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.GameRepository
import com.example.data.LocalGameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.ui.GameViewModel
import com.example.ui.UiState
import com.example.ui.components.TopClubBar
import com.example.ui.gameplay.PlayableMatchOverlay
import com.example.ui.screens.CareerModeScreen
import com.example.ui.screens.EventsAndLeaguesScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.PacksScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.StrikeFcTheme
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_SQUAD = "squad"
const val ROUTE_PACKS = "packs"
const val ROUTE_EVENTS = "events"
const val ROUTE_CAREER = "career"

data class BottomTab(
    val route: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(ROUTE_HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(ROUTE_SQUAD, "التشكيلة", Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomTab(ROUTE_PACKS, "السوق", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    BottomTab(ROUTE_EVENTS, "البطولات", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    BottomTab(ROUTE_CAREER, "الكارير", Icons.AutoMirrored.Filled.TrendingUp, Icons.AutoMirrored.Outlined.TrendingUp)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StrikeFcTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            Fc27Database.init(appContext)
        }
    }
    val firebaseReady = remember(appContext) {
        FirebaseApp.getApps(appContext).isNotEmpty() || runCatching {
            FirebaseApp.initializeApp(appContext) != null
        }.getOrDefault(false)
    }
    if (!firebaseReady) {
        MainGameShell(
            currentUserId = "local_manager",
            displayName = "المدرب",
            useLocalMode = true
        )
        return
    }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            MainGameShell(
                currentUserId = user.uid,
                displayName = user.displayName,
                useLocalMode = false
            )
        }
    }
}

@Composable
fun MainGameShell(
    currentUserId: String,
    displayName: String?,
    useLocalMode: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: GameViewModel = viewModel(
        key = "${currentUserId}_$useLocalMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dataSource = if (useLocalMode) {
                    LocalGameRepository(app)
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    GameRepository(db)
                }
                GameViewModel(
                    repository = dataSource,
                    currentUserId = currentUserId,
                    displayName = displayName
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val packReveal by viewModel.packReveal.collectAsStateWithLifecycle()
    val playableMatch by viewModel.playableMatch.collectAsStateWithLifecycle()
    val negotiation by viewModel.negotiation.collectAsStateWithLifecycle()
    val dilemma by viewModel.currentDilemma.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(banner) {
        val msg = banner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    when (val state = dashboardState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StadiumMidnight),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = PitchEmerald)
                    Text("جاري تجهيز ملعب Legend FC...", color = TextSecondary)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StadiumMidnight)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    color = ErrorCrimson,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        is UiState.Success -> {
            val data = state.data
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StadiumMidnight)
            ) {
                val useRail = maxWidth > maxHeight || maxWidth >= 560.dp
                Scaffold(
                    containerColor = StadiumMidnight,
                    contentWindowInsets = WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                    ),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        TopClubBar(
                            club = data.club,
                            clubOvr = data.clubOvr,
                            showSignOut = !useLocalMode,
                            onSignOutClick = {
                                if (!useLocalMode) {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = StadiumSurface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelAr
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.labelAr,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = StadiumMidnight,
                                            selectedTextColor = PitchEmerald,
                                            indicatorColor = PitchEmerald,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = StadiumSurface,
                                windowInsets = WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Start + WindowInsetsSides.Bottom
                                ),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelAr
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.labelAr,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = StadiumMidnight,
                                            selectedTextColor = PitchEmerald,
                                            indicatorColor = PitchEmerald,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                    composable(ROUTE_HOME) {
                        HomeHubScreen(
                            data = data,
                            onQuickMatch = {
                                val rival = FootballCatalog.leagueStandingsTemplate.random()
                                viewModel.startMatch(
                                    titleAr = "مباراة 3D سريعة",
                                    homeClub = data.club.clubName,
                                    awayClub = rival.name,
                                    homeOvr = data.clubOvr,
                                    awayOvr = rival.ovr
                                )
                            },
                            onKickOffCustomMatch = { homeTeam, awayTeam, homeOvr, awayOvr ->
                                viewModel.startMatch(
                                    titleAr = "Kick-Off 3D: $homeTeam × $awayTeam",
                                    homeClub = homeTeam,
                                    awayClub = awayTeam,
                                    homeOvr = homeOvr,
                                    awayOvr = awayOvr
                                )
                            },
                            onNavigateSquad = { navigateTab(ROUTE_SQUAD) },
                            onNavigatePacks = { navigateTab(ROUTE_PACKS) },
                            onNavigateEvents = { navigateTab(ROUTE_EVENTS) },
                            onNavigateCareer = { navigateTab(ROUTE_CAREER) }
                        )
                    }
                    composable(ROUTE_SQUAD) {
                        SquadScreen(
                            data = data,
                            onChangeFormation = viewModel::changeFormation,
                            onSwapStarter = { player, slot ->
                                viewModel.swapStarter(player, slot, data.starters)
                            },
                            onQuickSell = viewModel::quickSellPlayer,
                            onTrainPlayer = { player, focus ->
                                viewModel.trainSquadPlayer(player, focus, data.club)
                            }
                        )
                    }
                    composable(ROUTE_PACKS) {
                        PacksScreen(
                            club = data.club,
                            packReveal = packReveal,
                            onOpenPack = { pack, useGems ->
                                viewModel.openPack(pack, useGems, data.club)
                            },
                            onBuyMarketPlayer = { player ->
                                viewModel.buyMarketPlayer(player, data.club)
                            },
                            onSignNominating = { player, gemsCost ->
                                viewModel.signNominatingContract(player, gemsCost, data.club)
                            },
                            onDismissReveal = viewModel::dismissPackReveal
                        )
                    }
                    composable(ROUTE_EVENTS) {
                        EventsAndLeaguesScreen(
                            data = data,
                            onPlayRivalsMatch = { divDef, rivalClub ->
                                viewModel.startMatch(
                                    titleAr = "Division Rivals • ${divDef.titleAr}",
                                    homeClub = data.club.clubName,
                                    awayClub = rivalClub,
                                    homeOvr = data.clubOvr,
                                    awayOvr = divDef.opponentOvr,
                                    isRivalsMatch = true
                                )
                            },
                            onClaimRivalsReward = { divDef ->
                                val ptsProg = data.eventProgress.firstOrNull { it.eventKey == "rivals_points" }
                                viewModel.claimRivalsReward(divDef, data.club, ptsProg)
                            },
                            onPlayChampionsMatch = { roundNum, rivalClub ->
                                viewModel.startMatch(
                                    titleAr = "FUT Champions • مباراة $roundNum/15",
                                    homeClub = data.club.clubName,
                                    awayClub = rivalClub,
                                    homeOvr = data.clubOvr,
                                    awayOvr = (84 + (roundNum / 3)).coerceAtMost(92),
                                    isChampionsMatch = true
                                )
                            },
                            onClaimChampionsReward = { rankDef ->
                                val winsProg = data.eventProgress.firstOrNull { it.eventKey == "fut_champions" }
                                val playedProg = data.eventProgress.firstOrNull { it.eventKey == "fut_champions_played" }
                                viewModel.claimChampionsReward(rankDef, data.club, winsProg, playedProg)
                            },
                            onPlayEventMatch = { event, stage, homeOverride ->
                                val fcClubs = com.example.data.Fc27Database.clubs.value
                                val rivalName = if (event.key == "fifa_world_cup") {
                                    FootballCatalog.nationalTeams.filter { it.name != homeOverride }.random().name
                                } else if (fcClubs.isNotEmpty()) {
                                    val pool = when (event.key) {
                                        "el_clasico_clash" -> fcClubs.filter { it.league.contains("LALIGA", ignoreCase = true) }.take(6)
                                        "totw_weekly" -> fcClubs.filter { it.league == "Premier League" }.take(8)
                                        "arab_super_cup" -> fcClubs.filter { it.league.contains("ROSHN", ignoreCase = true) }.take(8)
                                        else -> fcClubs.take(24)
                                    }.ifEmpty { fcClubs.take(20) }
                                    pool[(stage * 2) % pool.size].name
                                } else {
                                    FootballCatalog.licensedClubs[(stage * 2) % FootballCatalog.licensedClubs.size]
                                }
                                viewModel.startMatch(
                                    titleAr = "${event.titleAr} • جولة $stage",
                                    homeClub = homeOverride ?: data.club.clubName,
                                    awayClub = rivalName,
                                    homeOvr = data.clubOvr,
                                    awayOvr = event.opponentBaseOvr + stage,
                                    eventDef = event
                                )
                            },
                            onPlayLeagueMatch = { opponent ->
                                viewModel.startMatch(
                                    titleAr = "الدوري الرسمي",
                                    homeClub = data.career.managedClub,
                                    awayClub = opponent.name,
                                    homeOvr = data.clubOvr,
                                    awayOvr = opponent.ovr,
                                    isManagerLeagueMatch = true
                                )
                            }
                        )
                    }
                    composable(ROUTE_CAREER) {
                        CareerModeScreen(
                            data = data,
                            dilemma = dilemma,
                            negotiation = negotiation,
                            onPlayProMatch = {
                                val fcClubs = com.example.data.Fc27Database.clubs.value
                                val rival = if (fcClubs.isNotEmpty()) {
                                    val c = fcClubs.filter { !it.name.equals(data.career.playerClub, ignoreCase = true) }
                                        .take(30)
                                        .random()
                                    com.example.data.LeagueClub(c.name, c.ovr, 0, 0)
                                } else {
                                    FootballCatalog.leagueStandingsTemplate.random()
                                }
                                viewModel.startMatch(
                                    titleAr = "مباراة ${data.career.playerName} (${data.career.playerClub})",
                                    homeClub = data.career.playerClub,
                                    awayClub = rival.name,
                                    homeOvr = data.career.playerOvr.coerceAtLeast(data.clubOvr),
                                    awayOvr = rival.ovr,
                                    isPlayerCareerMatch = true
                                )
                            },
                            onMakeChoice = { choice -> viewModel.makeCareerChoice(data.career, choice) },
                            onUpdatePro = viewModel::updateProPlayerInfo,
                            onAcceptPlayerTransfer = { targetClub ->
                                viewModel.acceptPlayerTransfer(data.career, targetClub)
                            },
                            onSelectClub = viewModel::selectLicensedClub,
                            onAdvanceMonth = { viewModel.advanceSeasonMonth(data.career, data.managerSquad) },
                            onStartNegotiation = { player ->
                                viewModel.startNegotiation(player, data.career)
                            },
                            onToggleSellOnClause = viewModel::toggleSellOnClause,
                            onAdjustOffer = viewModel::adjustOffer,
                            onUpdateContractTerms = viewModel::updateContractTerms,
                            onSubmitOffer = { viewModel.submitOffer(data.career) },
                            onDismissNegotiation = viewModel::dismissNegotiation,
                            onTrainManagerPlayer = { mp ->
                                viewModel.trainManagerPlayer(mp, data.career)
                            },
                            onRetireManagerPlayer = { mp ->
                                viewModel.retireManagerPlayer(mp, data.career)
                            },
                            onSellManagerPlayer = { mp ->
                                viewModel.sellManagerPlayer(mp, data.career)
                            },
                            onScoutYouth = { region ->
                                viewModel.scoutYouthPlayer(region, data.career)
                            },
                            onTrainYouth = viewModel::trainYouth,
                            onPromoteYouth = viewModel::promoteYouth,
                            onSelectAgentClient = viewModel::selectAgentClient,
                            onSignSponsorDeal = { brand, valBoost, comm ->
                                viewModel.signAgentSponsorship(brand, valBoost, comm, data.career, data.club)
                            },
                            onBookAgentCamp = {
                                viewModel.bookAgentTrainingCamp(data.career, data.club)
                            },
                            onBrokerAgentTransfer = { clubName, comm ->
                                viewModel.brokerAgentTransfer(clubName, comm, data.career, data.club)
                            }
                        )
                    }
                }
                }
            }
            }

            playableMatch?.let { session ->
                PlayableMatchOverlay(
                    match = session,
                    onJoystickInput = viewModel::updateJoystick,
                    onPass = viewModel::passBall,
                    onShoot = viewModel::shootBall,
                    onSkill = viewModel::triggerSkillMove,
                    onTackleOrSwitch = viewModel::tackleOrSwitch,
                    onResolvePenalty = viewModel::resolvePenalty,
                    onSetStance = viewModel::setMatchStance,
                    onCycleCamera = viewModel::cycleCameraMode,
                    onTogglePause = viewModel::toggleMatchPause,
                    onCloseMatch = viewModel::closeMatchModal
                )
            }
        }
    }
}
