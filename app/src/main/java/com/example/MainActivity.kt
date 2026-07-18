package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.*
import com.example.ui.theme.ExpenseFlowTheme
import com.example.ui.viewmodel.ExpenseViewModel
import com.example.ui.viewmodel.ExpenseViewModelFactory
import com.example.ui.viewmodel.GroupViewModel
import com.example.ui.viewmodel.GroupViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ExpenseFlowApplication
        
        // Instantiate our ViewModels with their standard Factories
        val expenseViewModel = ViewModelProvider(
            this,
            ExpenseViewModelFactory(app.expenseRepository, app.settingsRepository)
        )[ExpenseViewModel::class.java]

        val groupViewModel = ViewModelProvider(
            this,
            GroupViewModelFactory(app.groupRepository)
        )[GroupViewModel::class.java]

        setContent {
            val themeMode by expenseViewModel.themeMode.collectAsState()
            val themeAccent by expenseViewModel.themeAccent.collectAsState()
            val amoledBlack by expenseViewModel.amoledBlack.collectAsState()
            val onboardingCompleted by expenseViewModel.onboardingCompleted.collectAsState()
            val appLockEnabled by expenseViewModel.appLockEnabled.collectAsState()

            var isUnlocked by remember { mutableStateOf(!appLockEnabled) }
            var activeTab by remember { mutableStateOf("DASHBOARD") } // "DASHBOARD", "TRANSACTIONS", "SPLITS", "SETTINGS"

            ExpenseFlowTheme(themeMode = themeMode, themeAccent = themeAccent, amoledBlack = amoledBlack) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        // 1. Show Onboarding if not completed
                        !onboardingCompleted -> {
                            OnboardingScreen(
                                viewModel = expenseViewModel,
                                onComplete = { /* Navigation state is updated via Flow */ }
                            )
                        }

                        // 2. Show themed Passcode Lock screen if enabled and not yet unlocked
                        appLockEnabled && !isUnlocked -> {
                            PasscodeLockScreen(
                                onCorrectPin = { isUnlocked = true },
                                checkPin = { expenseViewModel.checkPin(it) }
                            )
                        }

                        // 3. Show main Multi-Tab Application layout
                        else -> {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                bottomBar = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .widthIn(max = 440.dp)
                                                .height(68.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                                            tonalElevation = 6.dp,
                                            shadowElevation = 8.dp,
                                            border = androidx.compose.foundation.BorderStroke(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceAround,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val navItems = listOf(
                                                    Triple("DASHBOARD", Icons.Default.Dashboard, "Dashboard"),
                                                    Triple("TRANSACTIONS", Icons.Default.ReceiptLong, "Ledger"),
                                                    Triple("SPLITS", Icons.Default.Groups, "Splits"),
                                                    Triple("SETTINGS", Icons.Default.Settings, "Settings")
                                                )
                                                
                                                navItems.forEach { (code, icon, label) ->
                                                    val isSelected = activeTab == code
                                                    val scale by animateFloatAsState(
                                                        targetValue = if (isSelected) 1.15f else 1.0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessLow
                                                        ),
                                                        label = "scale"
                                                    )
                                                    val color by animateColorAsState(
                                                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                        label = "color"
                                                    )
                                                    val bgAlpha by animateFloatAsState(
                                                        targetValue = if (isSelected) 0.15f else 0.0f,
                                                        animationSpec = tween(200),
                                                        label = "bgAlpha"
                                                    )

                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight()
                                                            .clickable(
                                                                interactionSource = remember { MutableInteractionSource() },
                                                                indication = null
                                                            ) { activeTab = code },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                                            modifier = Modifier
                                                                .graphicsLayer(scaleX = scale, scaleY = scale)
                                                                .clip(RoundedCornerShape(16.dp))
                                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = bgAlpha))
                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = icon,
                                                                contentDescription = label,
                                                                tint = color,
                                                                modifier = Modifier.size(22.dp)
                                                            )
                                                            AnimatedVisibility(
                                                                visible = isSelected,
                                                                enter = expandVertically(animationSpec = tween(200)) + fadeIn(),
                                                                exit = shrinkVertically(animationSpec = tween(150)) + fadeOut()
                                                            ) {
                                                                Text(
                                                                    text = label,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = color
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.96f, animationSpec = tween(300)) togetherWith
                                        fadeOut(animationSpec = tween(200))
                                    },
                                    label = "tabTransition"
                                ) { targetTab ->
                                    when (targetTab) {
                                        "DASHBOARD" -> DashboardScreen(
                                            viewModel = expenseViewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                        "TRANSACTIONS" -> TransactionsScreen(
                                            viewModel = expenseViewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                        "SPLITS" -> GroupSplitScreen(
                                            viewModel = groupViewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                        "SETTINGS" -> SettingsScreen(
                                            viewModel = expenseViewModel,
                                            modifier = Modifier.padding(innerPadding)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PasscodeLockScreen(
    onCorrectPin: () -> Unit,
    checkPin: (String) -> Boolean
) {
    var pinText by remember { mutableStateOf("") }
    val maxPinLength = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "ExpenseFlow Locked",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Enter your 4-digit PIN to continue",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Filled indicators row
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until maxPinLength) {
                val isActive = i < pinText.length
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Custom Numeric Keypad Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("Delete", "0", "")
            )

            for (row in keys) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (key in row) {
                        if (key.isEmpty()) {
                            // Blank filler space
                            Spacer(modifier = Modifier.size(64.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = if (key == "Delete") Color.Transparent else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        if (key == "Delete") {
                                            if (pinText.isNotEmpty()) {
                                                pinText = pinText.dropLast(1)
                                            }
                                        } else {
                                            if (pinText.length < maxPinLength) {
                                                pinText += key
                                                if (pinText.length == maxPinLength) {
                                                    if (checkPin(pinText)) {
                                                        onCorrectPin()
                                                    } else {
                                                        // Incorrect PIN
                                                        pinText = ""
                                                    }
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "Delete") {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Backspace",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
