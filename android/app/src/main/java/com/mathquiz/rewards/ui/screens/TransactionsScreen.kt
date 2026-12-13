package com.mathquiz.rewards.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.data.model.TransactionDto
import com.mathquiz.rewards.ui.components.VectorIcons
import com.mathquiz.rewards.ui.theme.*
import com.mathquiz.rewards.ui.viewmodel.AppUiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    uiState: AppUiState,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction History", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(VectorIcons.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        },
        containerColor = BrandSurface
    ) { padding ->
        if (uiState.isLoading && uiState.transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandIndigo)
            }
        } else if (uiState.transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No transactions yet. Play a quiz to earn coins!", color = SlateMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(uiState.transactions, key = { it.id }) { tx ->
                    TransactionRow(tx)
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: TransactionDto) {
    val isCredit = tx.amount >= 0
    val amountText = if (isCredit) "+${tx.amount}" else "${tx.amount}"
    val amountColor = if (isCredit) EmeraldGreen else RoseRed

    val (badgeBg, badgeText) = when (tx.status) {
        "Completed", "Approved" -> EmeraldLight to Color(0xFF065F46)
        "Pending" -> CoinGoldLight to Color(0xFF92400E)
        "Rejected" -> RoseLight to Color(0xFF991B1B)
        else -> Color(0xFFE2E8F0) to SlateText
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = SlateText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(tx.createdAt),
                    fontSize = 11.sp,
                    color = SlateMuted
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tx.status,
                        color = badgeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = "$amountText Coins",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = amountColor
            )
        }
    }
}

fun formatTimestamp(isoString: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(isoString) ?: return isoString
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date)
    } catch (_: Exception) {
        isoString
    }
}
