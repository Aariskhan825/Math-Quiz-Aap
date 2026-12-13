package com.mathquiz.rewards.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathquiz.rewards.data.model.AppSettingsDto
import com.mathquiz.rewards.ui.theme.BrandIndigo
import com.mathquiz.rewards.ui.theme.EmeraldGreen
import com.mathquiz.rewards.ui.theme.SlateMuted

@Composable
fun SupportDialog(
    settings: AppSettingsDto,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val whatsapp = settings.supportWhatsapp.trim()
    val email = settings.supportEmail.trim()
    val telegram = settings.supportTelegram.trim()
    val hasAny = whatsapp.isNotEmpty() || email.isNotEmpty() || telegram.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Customer Support", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!hasAny) {
                    Text(
                        text = "Support channels have not been configured by the administrator yet.",
                        color = SlateMuted,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "Reach out to our support team using any channel below:",
                        color = SlateMuted,
                        fontSize = 13.sp
                    )
                    if (whatsapp.isNotEmpty()) {
                        Button(
                            onClick = { openExternalLink(context, buildWhatsAppUrl(whatsapp)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                        ) {
                            Text("Chat on WhatsApp", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (email.isNotEmpty()) {
                        Button(
                            onClick = { openExternalLink(context, "mailto:$email") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                        ) {
                            Text("Email Support ($email)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (telegram.isNotEmpty()) {
                        Button(
                            onClick = { openExternalLink(context, buildTelegramUrl(telegram)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Join Telegram Support", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private fun buildWhatsAppUrl(raw: String): String {
    if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
    val digits = raw.filter { it.isDigit() }
    return "https://wa.me/$digits"
}

private fun buildTelegramUrl(raw: String): String {
    if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
    val handle = raw.removePrefix("@")
    return "https://t.me/$handle"
}

private fun openExternalLink(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No app found to open $url", Toast.LENGTH_SHORT).show()
    }
}
