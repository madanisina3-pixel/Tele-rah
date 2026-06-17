package com.example.ui.subviews

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun UtilitiesView() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // ID finder parameters
    var lookupQuery by remember { mutableStateOf("") }
    var resultType by remember { mutableStateOf<String?>(null) }
    var resultLink by remember { mutableStateOf<String?>(null) }

    // Text formatting parameters
    var inputText by remember { mutableStateOf("") }
    var boldText by remember { mutableStateOf("") }
    var italicText by remember { mutableStateOf("") }
    var monoText by remember { mutableStateOf("") }
    var spoilerText by remember { mutableStateOf("") }

    // React to text input
    LaunchedEffect(inputText) {
        if (inputText.isNotEmpty()) {
            boldText = "**$inputText**"
            italicText = "__${inputText}__"
            monoText = "`$inputText`"
            spoilerText = "||$inputText||"
        } else {
            boldText = ""
            italicText = ""
            monoText = ""
            spoilerText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Feature 1: ID Finder & Deep Links
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "شناسه یاب و سازنده لینک مستقیم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "آیدی عددی، لینک کانال یا نام کاربری را وارد کنید تا لینک مستقیماً ساخته شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                OutlinedTextField(
                    value = lookupQuery,
                    onValueChange = { lookupQuery = it },
                    placeholder = { Text("مثال: durov یا 1234567") },
                    leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = "Query") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Button(
                    onClick = {
                        val trimmed = lookupQuery.trim().replace("@", "")
                        if (trimmed.isEmpty()) {
                            Toast.makeText(context, "لطفاً مقداری را وارد کنید", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        
                        val isId = trimmed.all { it.isDigit() }
                        if (isId) {
                            resultType = "شناسه عددی (Numeric ID)"
                            resultLink = "https://t.me/c/$trimmed"
                        } else {
                            resultType = "نام کاربری (Username)"
                            resultLink = "https://t.me/$trimmed"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("یافتن و ساخت لینک")
                }

                if (resultType != null && resultLink != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = resultType!!,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "آماده اتصال",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF10B981)
                                )
                            }
                            Text(
                                text = resultLink!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Telegram Direct Link", resultLink)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "لینک با موفقیت کپی شد", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("کپی لینک")
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(resultLink))
                                            context.startActivity(webIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "مرورگر باز نشد!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "Open", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("باز کردن")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Feature 2: Text Formatter / Copywriter Helper
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = "Format icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "زیبانویس و قالب‌بندی هوشمند متون",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "متن خود را فارسی تایپ کنید تا ساختارهای استاندارد مارک‌داون تله راه فوراً ساخته شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("متن خود را اینجا وارد کنید...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                if (inputText.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FormatRow(title = "متن ضخیم (Bold)", formatted = boldText, context = context)
                        FormatRow(title = "متن کج (Italic)", formatted = italicText, context = context)
                        FormatRow(title = "تک‌فاصله (Code)", formatted = monoText, context = context)
                        FormatRow(title = "متن مخفی (Spoiler)", formatted = spoilerText, context = context)
                    }
                }
            }
        }
    }
}

@Composable
fun FormatRow(title: String, formatted: String, context: Context) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(text = formatted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            IconButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Telegram Formatting", formatted)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "کپی شد: $title", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
