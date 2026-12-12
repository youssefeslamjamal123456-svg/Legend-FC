package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.CareerDilemma
import com.example.data.ManagerPlayer
import com.example.data.PersonalityType
import com.example.data.PlayerTemplate
import com.example.data.YouthProspect
import com.example.ui.GameDashboardData
import com.example.ui.NegotiationState
import com.example.ui.SquadRole
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.StadiumSurface

@Composable
fun CareerModeScreen(
    data: GameDashboardData,
    dilemma: CareerDilemma,
    negotiation: NegotiationState?,
    onPlayProMatch: () -> Unit,
    onMakeChoice: (PersonalityType) -> Unit,
    onUpdatePro: (String, String, Int, String) -> Unit,
    onAcceptPlayerTransfer: (String) -> Unit,
    onSelectClub: (String) -> Unit,
    onAdvanceMonth: () -> Unit,
    onStartNegotiation: (PlayerTemplate) -> Unit,
    onToggleSellOnClause: () -> Unit,
    onAdjustOffer: (Long) -> Unit,
    onUpdateContractTerms: (SquadRole?, Int?, Long, Long) -> Unit,
    onSubmitOffer: () -> Unit,
    onDismissNegotiation: () -> Unit,
    onTrainManagerPlayer: (ManagerPlayer) -> Unit,
    onRetireManagerPlayer: (ManagerPlayer) -> Unit,
    onSellManagerPlayer: (ManagerPlayer) -> Unit,
    onScoutYouth: (String) -> Unit,
    onTrainYouth: (YouthProspect) -> Unit,
    onPromoteYouth: (YouthProspect) -> Unit,
    onSelectAgentClient: (String, String, Int, Long) -> Unit,
    onSignSponsorDeal: (String, Long, Long) -> Unit,
    onBookAgentCamp: () -> Unit,
    onBrokerAgentTransfer: (String, Long) -> Unit
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Player, 1 = Manager, 2 = Agent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight)
    ) {
        TabRow(
            selectedTabIndex = selectedMode,
            containerColor = StadiumSurface,
            contentColor = ChampionshipGold,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedMode]),
                    color = ChampionshipGold
                )
            }
        ) {
            Tab(
                selected = selectedMode == 0,
                onClick = { selectedMode = 0 },
                text = { Text("كارير اللاعب", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                modifier = Modifier.testTag("career_tab_player")
            )
            Tab(
                selected = selectedMode == 1,
                onClick = { selectedMode = 1 },
                text = { Text("المدرب والشباب", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                modifier = Modifier.testTag("career_tab_manager")
            )
            Tab(
                selected = selectedMode == 2,
                onClick = { selectedMode = 2 },
                text = { Text("مدير أعمال لاعب", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                modifier = Modifier.testTag("career_tab_agent")
            )
        }

        when (selectedMode) {
            0 -> PlayerCareerTab(
                career = data.career,
                dilemma = dilemma,
                onPlayProMatch = onPlayProMatch,
                onMakeChoice = onMakeChoice,
                onUpdatePro = onUpdatePro,
                onAcceptTransfer = onAcceptPlayerTransfer
            )
            1 -> ManagerCareerTab(
                career = data.career,
                managerSquad = data.managerSquad,
                youthProspects = data.youthProspects,
                retiredPlayers = data.retiredPlayers,
                negotiation = negotiation,
                onSelectClub = onSelectClub,
                onAdvanceMonth = onAdvanceMonth,
                onStartNegotiation = onStartNegotiation,
                onToggleSellOnClause = onToggleSellOnClause,
                onAdjustOffer = onAdjustOffer,
                onUpdateContractTerms = onUpdateContractTerms,
                onSubmitOffer = onSubmitOffer,
                onDismissNegotiation = onDismissNegotiation,
                onTrainManagerPlayer = onTrainManagerPlayer,
                onRetireManagerPlayer = onRetireManagerPlayer,
                onSellManagerPlayer = onSellManagerPlayer,
                onScoutYouth = onScoutYouth,
                onTrainYouth = onTrainYouth,
                onPromoteYouth = onPromoteYouth
            )
            else -> AgentCareerTab(
                career = data.career,
                onSelectClientStar = onSelectAgentClient,
                onSignSponsorDeal = onSignSponsorDeal,
                onBookPrivateCamp = onBookAgentCamp,
                onBrokerTransfer = onBrokerAgentTransfer,
                onPlayClientMatch = onPlayProMatch
            )
        }
    }
}
