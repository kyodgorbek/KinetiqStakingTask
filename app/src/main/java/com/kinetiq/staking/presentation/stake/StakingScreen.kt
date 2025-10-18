package com.kinetiq.staking.presentation.stake

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kinetiq.staking.domain.model.StakingEffect
import com.kinetiq.staking.domain.model.StakingEvent
import com.kinetiq.staking.presentation.components.*
import com.kinetiq.staking.util.Constants
import com.kinetiq.staking.util.formatForDisplay
import com.kinetiq.staking.util.shortenAddress
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StakingScreen(
    viewModel: StakingViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    var showResultDialog by remember { mutableStateOf(false) }
    var resultDialogSuccess by remember { mutableStateOf(false) }
    var resultDialogMessage by remember { mutableStateOf("") }
    var resultDialogTxHash by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is StakingEffect.ShowError -> {
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is StakingEffect.ShowSuccess -> {
                    resultDialogSuccess = true
                    resultDialogMessage = effect.message
                    resultDialogTxHash = effect.txHash
                    showResultDialog = true
                }
                is StakingEffect.NavigateToExplorer -> {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("${Constants.EXPLORER_BASE_URL}/tx/${effect.txHash}")
                    )
                    context.startActivity(intent)
                }
            }
        }
    }
    
    if (showResultDialog) {
        TransactionResultDialog(
            isSuccess = resultDialogSuccess,
            message = resultDialogMessage,
            txHash = resultDialogTxHash,
            onDismiss = { showResultDialog = false },
            onViewExplorer = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("${Constants.EXPLORER_BASE_URL}/tx/$resultDialogTxHash")
                )
                context.startActivity(intent)
                showResultDialog = false
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kinetiq Staking",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.walletAddress.isNotEmpty()) {
                            Text(
                                text = state.walletAddress.shortenAddress(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.handleEvent(StakingEvent.RefreshBalances) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            StakingContent(
                state = state,
                onEvent = viewModel::handleEvent
            )
            
            LoadingOverlay(
                isLoading = state.isLoading,
                message = "Processing transaction..."
            )
        }
    }
}

@Composable
private fun StakingContent(
    state: com.kinetiq.staking.domain.model.StakingState,
    onEvent: (StakingEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnimatedVisibility(visible = state.error != null) {
            StatusMessageCard(
                message = state.error ?: "",
                type = MessageType.ERROR,
                onDismiss = { onEvent(StakingEvent.DismissError) }
            )
        }
        
        AnimatedVisibility(visible = state.validationError != null) {
            StatusMessageCard(
                message = state.validationError?.message ?: "",
                type = MessageType.WARNING,
                onDismiss = { onEvent(StakingEvent.DismissError) }
            )
        }
        
        AnimatedVisibility(visible = state.transactionHash != null) {
            StatusMessageCard(
                message = "Transaction confirmed!\nHash: ${state.transactionHash?.take(10)}...${state.transactionHash?.takeLast(8)}",
                type = MessageType.SUCCESS,
                onDismiss = { /* Keep visible */ }
            )
        }
        
        Text(
            text = "Your Balances",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BalanceCard(
                title = "HYPE Balance",
                amount = state.hypeBalance.formatForDisplay(),
                symbol = "HYPE",
                icon = Icons.Default.AccountBalance,
                modifier = Modifier.weight(1f)
            )
            
            BalanceCard(
                title = "kHYPE Balance",
                amount = state.khypeBalance.formatForDisplay(),
                symbol = "kHYPE",
                icon = Icons.Default.Lock,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Stake HYPE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                AmountInputField(
                    value = state.stakeAmount,
                    onValueChange = { onEvent(StakingEvent.AmountChanged(it)) },
                    label = "Amount to Stake",
                    maxAmount = state.hypeBalance.formatForDisplay(),
                    error = state.validationError?.message
                )
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InfoRow(
                            label = "Expected kHYPE",
                            value = state.expectedKhype.formatForDisplay(),
                            icon = Icons.Default.TrendingUp
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        
                        InfoRow(
                            label = "Conversion Rate",
                            value = "1 HYPE = ${state.conversionRate.formatForDisplay(4)} kHYPE",
                            icon = Icons.Default.SwapHoriz
                        )
                        
                        InfoRow(
                            label = "Minimum Stake",
                            value = "${state.minStake.formatForDisplay(2)} HYPE",
                            icon = Icons.Default.Info
                        )
                        
                        InfoRow(
                            label = "Maximum Stake",
                            value = "${state.maxStake.formatForDisplay(2)} HYPE",
                            icon = Icons.Default.Info
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEvent(StakingEvent.PreviewClicked) },
                        enabled = state.stakeAmount.isNotEmpty() && !state.isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Preview,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Preview")
                    }
                    
                    ActionButton(
                        text = "Stake",
                        onClick = { onEvent(StakingEvent.StakeClicked) },
                        enabled = state.stakeAmount.isNotEmpty() && 
                                 state.validationError == null && 
                                 !state.isLoading,
                        isLoading = state.isLoading,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "About Liquid Staking",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Text(
                    text = "Stake your HYPE to receive kHYPE, a liquid staking token that accrues staking rewards. " +
                          "You can use kHYPE in DeFi applications while earning staking yield.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Text(
            text = "Network: Hyperliquid Mainnet (HyperEVM)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
