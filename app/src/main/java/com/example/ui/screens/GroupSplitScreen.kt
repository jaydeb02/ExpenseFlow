package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.Intent
import android.content.Context
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import android.graphics.Color as AndroidColor
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.layout
import com.example.data.database.*
import com.example.ui.viewmodel.GroupViewModel
import com.example.ui.theme.responsiveDimens
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GroupSplitScreen(
    viewModel: GroupViewModel,
    modifier: Modifier = Modifier
) {
    val dimens = MaterialTheme.responsiveDimens
    val context = LocalContext.current
    val groups by viewModel.allGroups.collectAsState()
    val activeGroupId by viewModel.activeGroupId.collectAsState()
    val activeGroup by viewModel.activeGroup.collectAsState()
    val activeMembers by viewModel.activeMembers.collectAsState()
    val activeParticulars by viewModel.activeParticulars.collectAsState()
    val activeSettlement by viewModel.activeSettlement.collectAsState()

    var showCreateGroupDialog by remember { mutableStateOf(false) }

    if (activeGroupId == null) {
        // ==================== SCREEN A: Group List ====================
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateGroupDialog = true },
                    modifier = Modifier.padding(bottom = 92.dp).testTag("create_group_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create Group")
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(dimens.paddingMedium),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingMedium)
                ) {
                Text(
                    text = "Group Splits",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Split expenses, trips, and bills offline with friends.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (groups.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Text(
                                text = "No active splitting groups",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 110.dp)
                    ) {
                        items(
                            items = groups,
                            key = { grp -> grp.id }
                        ) { grp ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .border(
                                        border = BorderStroke(1.2.dp, primaryColor.copy(alpha = 0.45f)),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { viewModel.selectGroup(grp.id) },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    primaryColor.copy(alpha = 0.15f),
                                                    primaryColor.copy(alpha = 0.02f)
                                                )
                                            )
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .background(primaryColor.copy(alpha = 0.12f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Terrain,
                                                contentDescription = null,
                                                tint = primaryColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = grp.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Created ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(grp.createdAt))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteGroup(grp.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete Group",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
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
    } else {
        // ==================== SCREEN B: Group Details (Tabs & Particulars) ====================
        var groupDetailTab by remember { mutableStateOf("PARTICULARS") } // "PARTICULARS", "LEDGER", "SETTLEMENT"
        var showAddParticularDialog by remember { mutableStateOf(false) }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = { viewModel.selectGroup(null) }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = activeGroup?.name ?: "Group Splits",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            floatingActionButton = {
                if (groupDetailTab == "PARTICULARS") {
                    FloatingActionButton(
                        onClick = { showAddParticularDialog = true },
                        modifier = Modifier.padding(bottom = 92.dp).testTag("add_particular_fab"),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Bill Split")
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = dimens.paddingMedium),
                    verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall)
                ) {
                // Tab Selection
                TabRow(
                    selectedTabIndex = when (groupDetailTab) {
                        "PARTICULARS" -> 0
                        "LEDGER" -> 1
                        else -> 2
                    },
                    containerColor = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isCompact = dimens.screenWidthDp < 380
                    val tabFontSize = if (isCompact) 11.sp else dimens.textBodyMedium
                    Tab(
                        selected = groupDetailTab == "PARTICULARS",
                        onClick = { groupDetailTab = "PARTICULARS" },
                        text = {
                            Text(
                                text = "Bills",
                                fontSize = tabFontSize,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = groupDetailTab == "LEDGER",
                        onClick = { groupDetailTab = "LEDGER" },
                        text = {
                            Text(
                                text = "Ledger",
                                fontSize = tabFontSize,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = groupDetailTab == "SETTLEMENT",
                        onClick = { groupDetailTab = "SETTLEMENT" },
                        text = {
                            Text(
                                text = "Settle Up",
                                fontSize = tabFontSize,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }

                when (groupDetailTab) {
                    "PARTICULARS" -> {
                        // Particulars List
                        if (activeParticulars.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        modifier = Modifier.size(54.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        text = "No bills added to this group yet",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 110.dp)
                            ) {
                                items(
                                    items = activeParticulars,
                                    key = { part -> part.particular.id }
                                ) { part ->
                                    val totalPaid = part.payments.sumOf { it.amountPaid }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = part.particular.name,
                                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (part.particular.description.isNotBlank()) {
                                                    Text(
                                                        text = part.particular.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "Spent on ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(part.particular.date))}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = "₹${String.format("%,.0f", totalPaid)}",
                                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                IconButton(onClick = { viewModel.deleteParticular(part.particular.id) }) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Delete Bill",
                                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "LEDGER" -> {
                        // Detailed itemized ledger list (Who owes Whom for WHAT)
                        val ledger = activeSettlement?.detailedLedger ?: emptyList()
                        if (ledger.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "All balances are perfectly settled!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 110.dp)
                            ) {
                                items(
                                    items = ledger,
                                    key = { entry -> "${entry.debtor.id}_${entry.creditor.id}_${entry.particularId}" }
                                ) { entry ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CompareArrows,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${entry.debtor.name} owes ${entry.creditor.name}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "For \"${entry.particularName}\"",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "₹${String.format("%.2f", entry.amount)}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // SETTLEMENT (Simplified debt settlement Splitwise greedy)
                        val settlementResult = activeSettlement
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Overall Spending Summary
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Total Group Spending",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "₹${String.format("%,.2f", settlementResult?.totalSpend ?: 0.0)}",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            // Member Balances
                            Text(
                                text = "Member Standings",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            settlementResult?.memberBalances?.forEach { bal ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                generateAndSharePdfReceipt(
                                                    context = context,
                                                    groupName = activeGroup?.name ?: "Split Group",
                                                    memberName = bal.member.name,
                                                    paid = bal.totalPaid,
                                                    benefit = bal.totalBenefit,
                                                    netBalance = bal.netBalance,
                                                    settlements = settlementResult?.simplifiedSettlement ?: emptyList()
                                                )
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PictureAsPdf,
                                                contentDescription = "PDF Receipt",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = bal.member.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = "Paid ₹${String.format("%.0f", bal.totalPaid)} | Share ₹${String.format("%.0f", bal.totalBenefit)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = when {
                                            bal.netBalance > 0.01 -> "Gets back ₹${String.format("%.2f", bal.netBalance)}"
                                            bal.netBalance < -0.01 -> "Owes ₹${String.format("%.2f", Math.abs(bal.netBalance))}"
                                            else -> "Settled Up"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = when {
                                            bal.netBalance > 0.01 -> MaterialTheme.colorScheme.primary
                                            bal.netBalance < -0.01 -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
                            }

                            // Simplified Payments list
                            Text(
                                text = "Simplified Debt Settlements",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            val simplified = settlementResult?.simplifiedSettlement ?: emptyList()
                            if (simplified.isEmpty()) {
                                Text(
                                    text = "No settlement payments required.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            } else {
                                simplified.forEach { entry ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowCircleRight,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Text(
                                                    text = "${entry.debtor.name} → ${entry.creditor.name}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                            Text(
                                                text = "₹${String.format("%.2f", entry.amount)}",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            // Share Report button
                            Button(
                                onClick = {
                                    val grpName = activeGroup?.name ?: "Split"
                                    val report = StringBuilder().apply {
                                        append("ExpenseFlow Split Report: $grpName\n")
                                        append("===============================\n")
                                        append("Total Group Spending: ₹${String.format("%.2f", settlementResult?.totalSpend ?: 0.0)}\n\n")
                                        append("Standings:\n")
                                        settlementResult?.memberBalances?.forEach { bal ->
                                            val position = when {
                                                bal.netBalance > 0.01 -> "Gets back ₹${String.format("%.2f", bal.netBalance)}"
                                                bal.netBalance < -0.01 -> "Owes ₹${String.format("%.2f", Math.abs(bal.netBalance))}"
                                                else -> "Settled Up"
                                            }
                                            append("- ${bal.member.name}: $position (Paid ₹${String.format("%.0f", bal.totalPaid)} / Share ₹${String.format("%.0f", bal.totalBenefit)})\n")
                                        }
                                        append("\nHow to Settle Up (Minimal Transactions):\n")
                                        if (simplified.isEmpty()) {
                                            append("- No payments needed. Everyone is perfectly settled!\n")
                                        } else {
                                            simplified.forEach { entry ->
                                                append("- ${entry.debtor.name} pays ${entry.creditor.name}: ₹${String.format("%.2f", entry.amount)}\n")
                                            }
                                        }
                                        append("\nReport compiled offline with ExpenseFlow.")
                                    }.toString()

                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, report)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Share Group Report")
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                                    Text("Share Settlement Report")
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(110.dp))
                        }
                    }
                }
            }
        }
    }

        // ==================== DIALOG D: Add Particular Bill Split Dialog ====================
        if (showAddParticularDialog) {
            var name by remember { mutableStateOf("") }
            var description by remember { mutableStateOf("") }
            var totalAmount by remember { mutableStateOf("") }
            var date by remember { mutableStateOf(activeGroup?.createdAt ?: System.currentTimeMillis()) }
            val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

            // Split states
            var splitEqually by remember { mutableStateOf(true) }
            
            // Payments Mapping: tracks paid amount per member ID
            val paymentsMap = remember { mutableStateMapOf<Long, String>() }
            // Beneficiaries Mapping: tracks if member is selected, and custom benefit values
            val benefitsSelection = remember { mutableStateMapOf<Long, Boolean>() }
            val benefitsMap = remember { mutableStateMapOf<Long, String>() }

            // Initialize splits
            LaunchedEffect(activeMembers) {
                activeMembers.forEach {
                    paymentsMap[it.id] = ""
                    benefitsSelection[it.id] = true
                    benefitsMap[it.id] = ""
                }
            }

            Dialog(
                onDismissRequest = { showAddParticularDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 480.dp)
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Add Bill Split",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        // Section 1: Bill Overview Card (Primary themed)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Bill Overview",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Bill Title") },
                                    placeholder = { Text("e.g., Cafe dinner, Taxi, Gas") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("bill_title_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = totalAmount,
                                    onValueChange = { totalAmount = it },
                                    label = { Text("Total Amount (₹)") },
                                    leadingIcon = { 
                                        Text(
                                            text = "₹", 
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        ) 
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("bill_amount_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text("Description / Notes (Optional)") },
                                    placeholder = { Text("e.g., split details or tags") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Notes, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = sdf.format(Date(date)),
                                    onValueChange = {},
                                    label = { Text("Date") },
                                    readOnly = true,
                                    leadingIcon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    trailingIcon = {
                                        IconButton(onClick = {
                                            val cal = Calendar.getInstance()
                                            cal.timeInMillis = date
                                            val picker = DatePickerDialog(
                                                context,
                                                { _, year, month, dayOfMonth ->
                                                    val selectedCal = Calendar.getInstance()
                                                    selectedCal.set(year, month, dayOfMonth)
                                                    date = selectedCal.timeInMillis
                                                },
                                                cal.get(Calendar.YEAR),
                                                cal.get(Calendar.MONTH),
                                                cal.get(Calendar.DAY_OF_MONTH)
                                            )
                                            picker.datePicker.maxDate = System.currentTimeMillis()
                                            picker.show()
                                        }) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Pick Date", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("bill_date_picker"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        // Section 2: Who Paid? (Secondary themed)
                        val secondaryColor = MaterialTheme.colorScheme.secondary
                        val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
                        val secondaryBorderColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, secondaryBorderColor, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = secondaryContainerColor),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Payment,
                                        contentDescription = null,
                                        tint = secondaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "1. Who Paid?",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = secondaryColor
                                    )
                                }

                                activeMembers.forEach { member ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1.5f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = secondaryColor.copy(alpha = 0.6f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = member.name, 
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                        OutlinedTextField(
                                            value = paymentsMap[member.id] ?: "",
                                            onValueChange = { paymentsMap[member.id] = it },
                                            placeholder = { Text("₹0") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f).height(56.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Section 3: Split Distributions (Tertiary themed)
                        val tertiaryColor = MaterialTheme.colorScheme.tertiary
                        val tertiaryContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.12f)
                        val tertiaryBorderColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, tertiaryBorderColor, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = tertiaryContainerColor),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = tertiaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "2. Split Benefit",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = tertiaryColor
                                        )
                                    }
                                    // Toggle Split equally vs custom
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("Equally", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        Switch(
                                            checked = splitEqually,
                                            onCheckedChange = { splitEqually = it },
                                            modifier = Modifier.scale(0.85f)
                                        )
                                    }
                                }

                                activeMembers.forEach { member ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1.5f)
                                        ) {
                                            Checkbox(
                                                checked = benefitsSelection[member.id] ?: false,
                                                onCheckedChange = { benefitsSelection[member.id] = it ?: false }
                                            )
                                            Text(
                                                text = member.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                        if (!splitEqually) {
                                            OutlinedTextField(
                                                value = benefitsMap[member.id] ?: "",
                                                onValueChange = { benefitsMap[member.id] = it },
                                                placeholder = { Text("₹0") },
                                                singleLine = true,
                                                enabled = benefitsSelection[member.id] == true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f).height(56.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Validation checks
                        val totalBill = totalAmount.toDoubleOrNull() ?: 0.0
                        val paidSum = paymentsMap.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                        val matchedPayerMath = Math.abs(totalBill - paidSum) < 0.05

                        val numSelectedBeneficiaries = benefitsSelection.values.count { it }
                        
                        val benefitSum = benefitsMap.filter { benefitsSelection[it.key] == true }.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                        val matchedBenefitMath = if (splitEqually) {
                            numSelectedBeneficiaries > 0
                        } else {
                            numSelectedBeneficiaries > 0 && benefitSum > 0
                        }

                        val isValid = name.isNotBlank() && totalBill > 0 && matchedPayerMath && matchedBenefitMath

                        if (totalBill > 0 && !matchedPayerMath) {
                            Text(
                                text = "Total paid (₹$paidSum) must equal Bill amount (₹$totalBill)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        if (!splitEqually && totalBill > 0 && Math.abs(totalBill - benefitSum) > 0.05) {
                            Text(
                                text = "Total benefit (₹$benefitSum) differs from Bill amount (₹$totalBill)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showAddParticularDialog = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                            Button(
                                onClick = {
                                    if (isValid) {
                                        // Package splits
                                        val finalPayments = activeMembers.map {
                                            ParticularPayment(
                                                particularId = 0, // Assigned by repository
                                                memberId = it.id,
                                                amountPaid = paymentsMap[it.id]?.toDoubleOrNull() ?: 0.0
                                            )
                                        }.filter { it.amountPaid > 0 }

                                        val finalBenefits = if (splitEqually) {
                                            val share = totalBill / numSelectedBeneficiaries
                                            activeMembers.filter { benefitsSelection[it.id] == true }.map {
                                                ParticularBenefit(
                                                    particularId = 0, // Assigned by repository
                                                    memberId = it.id,
                                                    amountBenefited = share
                                                )
                                            }
                                        } else {
                                            activeMembers.filter { benefitsSelection[it.id] == true }.map {
                                                ParticularBenefit(
                                                    particularId = 0, // Assigned by repository
                                                    memberId = it.id,
                                                    amountBenefited = benefitsMap[it.id]?.toDoubleOrNull() ?: 0.0
                                                )
                                            }
                                        }

                                        viewModel.addParticular(
                                            name = name.trim(),
                                            description = description.trim(),
                                            date = date,
                                            payments = finalPayments,
                                            benefits = finalBenefits
                                        )
                                        showAddParticularDialog = false
                                    }
                                },
                                enabled = isValid,
                                modifier = Modifier.weight(1f).testTag("save_particular_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Save Split", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================== DIALOG C: Create Group Dialog ====================
    if (showCreateGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        var currentMemberInput by remember { mutableStateOf("") }
        val memberNames = remember { mutableStateListOf<String>() }
        var groupDate by remember { mutableStateOf(System.currentTimeMillis()) }
        val sdfGroup = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

        Dialog(
            onDismissRequest = { showCreateGroupDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 480.dp)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Create Splitting Group",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Section 1: Group Basics Card (Primary themed)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Group Metadata",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Group Name text field
                            OutlinedTextField(
                                value = groupName,
                                onValueChange = { groupName = it },
                                label = { Text("Group Name") },
                                placeholder = { Text("e.g., Goa Trip, Roommates") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("group_name_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Group Date selector
                            OutlinedTextField(
                                value = sdfGroup.format(Date(groupDate)),
                                onValueChange = {},
                                label = { Text("Group Creation Date") },
                                readOnly = true,
                                leadingIcon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        val cal = Calendar.getInstance()
                                        cal.timeInMillis = groupDate
                                        val picker = DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                val selectedCal = Calendar.getInstance()
                                                selectedCal.set(year, month, dayOfMonth)
                                                groupDate = selectedCal.timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        )
                                        picker.datePicker.maxDate = System.currentTimeMillis()
                                        picker.show()
                                    }) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Pick Date", tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("group_date_picker"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Section 2: Member Addition Card (Secondary themed)
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
                    val secondaryBorderColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, secondaryBorderColor, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = secondaryContainerColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = secondaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Manage Members",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = secondaryColor
                                )
                            }

                            // Input row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = currentMemberInput,
                                    onValueChange = { currentMemberInput = it },
                                    placeholder = { Text("Name") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = secondaryColor) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("member_name_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Button(
                                    onClick = {
                                        if (currentMemberInput.isNotBlank()) {
                                            memberNames.add(currentMemberInput.trim())
                                            currentMemberInput = ""
                                        }
                                    },
                                    enabled = currentMemberInput.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
                                    modifier = Modifier.testTag("add_member_button")
                                ) {
                                    Text("Add", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }

                            // Display added members list with visual status rows
                            if (memberNames.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Current Members (${memberNames.size}):",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    memberNames.forEachIndexed { idx, name ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                                .border(1.dp, MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = name, 
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            IconButton(
                                                onClick = { memberNames.removeAt(idx) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close, 
                                                    contentDescription = "Remove", 
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons Layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCreateGroupDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        Button(
                            onClick = {
                                if (groupName.isNotBlank() && memberNames.isNotEmpty()) {
                                    viewModel.createGroup(groupName.trim(), memberNames.toList(), groupDate)
                                    showCreateGroupDialog = false
                                }
                            },
                            enabled = groupName.isNotBlank() && memberNames.isNotEmpty(),
                            modifier = Modifier.weight(1f).testTag("save_group_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Create", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

// Simple modifier helper to support scale
fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
            }
        }
    }
)

fun generateAndSharePdfReceipt(
    context: Context,
    groupName: String,
    memberName: String,
    paid: Double,
    benefit: Double,
    netBalance: Double,
    settlements: List<com.example.data.repository.SimplifiedSettlement>
) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(450, 720, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas
    val paint = Paint()

    // Background Color
    paint.color = AndroidColor.WHITE
    canvas.drawRect(0f, 0f, 450f, 720f, paint)

    // Main Header Accent Block
    paint.color = AndroidColor.parseColor("#006C4C") // Dark green/teal brand accent color
    canvas.drawRect(0f, 0f, 450f, 110f, paint)

    // Title text inside header
    paint.color = AndroidColor.WHITE
    paint.textSize = 20f
    paint.isFakeBoldText = true
    canvas.drawText("EXPENSEFLOW", 25f, 50f, paint)

    paint.textSize = 13f
    paint.isFakeBoldText = false
    canvas.drawText("MEMBER SETTLEMENT RECEIPT", 25f, 80f, paint)

    // Decorative line or box under header
    paint.color = AndroidColor.parseColor("#E0E0E0")
    canvas.drawRect(20f, 130f, 430f, 132f, paint)

    // Info Sections
    paint.color = AndroidColor.parseColor("#333333")
    paint.textSize = 14f
    paint.isFakeBoldText = true
    canvas.drawText("Group Name:", 25f, 170f, paint)
    paint.isFakeBoldText = false
    canvas.drawText(groupName, 170f, 170f, paint)

    paint.isFakeBoldText = true
    canvas.drawText("Member Name:", 25f, 210f, paint)
    paint.isFakeBoldText = false
    canvas.drawText(memberName, 170f, 210f, paint)

    // Subtle divider
    paint.color = AndroidColor.parseColor("#EEEEEE")
    canvas.drawRect(20f, 240f, 430f, 241f, paint)

    // Financial Standings Detail Box
    paint.color = AndroidColor.parseColor("#F7F9FA")
    canvas.drawRect(20f, 260f, 430f, 410f, paint)

    paint.color = AndroidColor.parseColor("#333333")
    paint.textSize = 14f
    paint.isFakeBoldText = false
    canvas.drawText("Total Amount Paid:", 40f, 295f, paint)
    paint.isFakeBoldText = true
    canvas.drawText("₹${String.format("%,.2f", paid)}", 280f, 295f, paint)

    paint.isFakeBoldText = false
    canvas.drawText("Your Expense Share:", 40f, 330f, paint)
    paint.isFakeBoldText = true
    canvas.drawText("₹${String.format("%,.2f", benefit)}", 280f, 330f, paint)

    // Internal divider
    paint.color = AndroidColor.parseColor("#E0E0E0")
    canvas.drawRect(35f, 355f, 415f, 356f, paint)

    // Net Standing
    paint.color = AndroidColor.parseColor("#333333")
    paint.textSize = 15f
    paint.isFakeBoldText = true
    canvas.drawText("Net Standing:", 40f, 385f, paint)

    val (standingText, colorHex) = when {
        netBalance > 0.01 -> "Gets back ₹${String.format("%,.2f", netBalance)}" to "#006C4C" // Primary color green
        netBalance < -0.01 -> "Owes ₹${String.format("%,.2f", Math.abs(netBalance))}" to "#B00020" // Error red
        else -> "Perfectly Settled" to "#4A4A4A" // Medium gray
    }
    paint.color = AndroidColor.parseColor(colorHex)
    canvas.drawText(standingText, 220f, 385f, paint)

    // Settlement Breakdown Section
    paint.color = AndroidColor.parseColor("#333333")
    paint.textSize = 13f
    paint.isFakeBoldText = true
    canvas.drawText("Settlement Breakdown:", 25f, 440f, paint)

    // soft background for settlements list
    paint.color = AndroidColor.parseColor("#F9FAFA")
    canvas.drawRect(20f, 455f, 430f, 575f, paint)

    paint.textSize = 11.5f
    paint.isFakeBoldText = false

    val memberSettlementList = settlements.filter {
        it.debtor.name == memberName || it.creditor.name == memberName
    }

    var currentY = 485f
    if (memberSettlementList.isEmpty()) {
        paint.color = AndroidColor.parseColor("#777777")
        canvas.drawText("• No pending payments. Fully settled up!", 40f, currentY, paint)
    } else {
        memberSettlementList.take(4).forEach { item ->
            if (item.debtor.name == memberName) {
                paint.color = AndroidColor.parseColor("#B00020") // red text for owing
                canvas.drawText("• Pay ₹${String.format("%,.2f", item.amount)} to ${item.creditor.name}", 40f, currentY, paint)
            } else {
                paint.color = AndroidColor.parseColor("#006C4C") // green text for getting
                canvas.drawText("• Receive ₹${String.format("%,.2f", item.amount)} from ${item.debtor.name}", 40f, currentY, paint)
            }
            currentY += 22f
        }
    }

    // Receipt Footer
    paint.color = AndroidColor.parseColor("#777777")
    paint.textSize = 11f
    paint.isFakeBoldText = false
    canvas.drawText("Generated on ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())}", 25f, 605f, paint)
    canvas.drawText("This is an automatically generated receipt from ExpenseFlow.", 25f, 625f, paint)

    // Subtle aesthetic barcode or bottom pattern to look professional
    paint.color = AndroidColor.parseColor("#CCCCCC")
    for (i in 0..12) {
        val barWidth = if (i % 3 == 0) 6f else if (i % 2 == 0) 3f else 2f
        val startX = 25f + (i * 12)
        canvas.drawRect(startX, 655f, startX + barWidth, 685f, paint)
    }
    paint.textSize = 9f
    canvas.drawText("*EF-${memberName.hashCode().let { Math.abs(it) }}*", 200f, 675f, paint)

    pdfDocument.finishPage(page)

    try {
        val cachePath = File(context.cacheDir, "receipts")
        cachePath.mkdirs()
        val file = File(cachePath, "${memberName.replace(" ", "_")}_Receipt.pdf")
        val fileOutputStream = FileOutputStream(file)
        pdfDocument.writeTo(fileOutputStream)
        pdfDocument.close()
        fileOutputStream.close()

        // Share PDF
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Member PDF Receipt"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
