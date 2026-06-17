package com.example.ui.subviews

import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.viewmodel.PlusGramViewModel

@Composable
fun SettingsView(viewModel: PlusGramViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val selectedFont by viewModel.selectedFont.collectAsState()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsState()
    val selectedUserAgent by viewModel.selectedUserAgent.collectAsState()
    val isPasscodeConfigured by viewModel.isPasscodeConfigured.collectAsState()

    var showPasscodeResetDialog by remember { mutableStateOf(false) }
    var passcodeResetValue by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Segment 1: Typography and Theme Aesthetics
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
                    Icon(imageVector = Icons.Default.Palette, contentDescription = "Palette", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "جلوه ظاهری و شخصی‌سازی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Font family options
                Text(
                    text = "فونت برنامه (بدون نیاز به راه اندازی مجدد)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Vazirmatn", "Shabnam", "System").forEach { font ->
                        val isSelected = selectedFont == font
                        val containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = containerColor,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setSelectedFont(font) }
                        ) {
                            Text(
                                text = fontCodeToName(font),
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                // Font sizing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اندازه متون: ${(fontSizeMultiplier * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Slider(
                    value = fontSizeMultiplier,
                    onValueChange = { viewModel.setFontSizeMultiplier(it) },
                    valueRange = 0.8f..1.4f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // Segment 2: Webview Configuration Options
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
                    Icon(imageVector = Icons.Default.Language, contentDescription = "Language", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "تنظیمات هسته بارگذاری تلگرام",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "نوع شناسه مرورگر (User-Agent)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Mobile", "Desktop").forEach { ua ->
                        val isSelected = selectedUserAgent == ua
                        val containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = containerColor,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setUserAgent(ua) }
                        ) {
                            Text(
                                text = if (ua == "Mobile") "نسخه موبایل (Mobile)" else "نسخه دسکتاپ (Desktop)",
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }
                
                Text(
                    text = "نسخه دسکتاپ برای تبلت‌ها و تاشونده‌ها بسیار مناسب است، در حالی که نسخه موبایل بارگذاری فوق‌العاده سریعی دارد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        // Segment 3: Privacy & Security configuration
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
                    Icon(imageVector = Icons.Default.Security, contentDescription = "Security Settings", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "امنیت و قفل صندوقچه خصوصی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPasscodeConfigured) "صندوقچه پیوندها قفل است" else "صندوقچه بدون رمز عبور است",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    Button(
                        onClick = { showPasscodeResetDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPasscodeConfigured) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isPasscodeConfigured) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isPasscodeConfigured) "تغییر / حذف رمز" else "تنظیم رمز عبور")
                    }
                }
            }
        }

        // Segment 4: System maintenance, cache cleaner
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
                    Icon(imageVector = Icons.Default.CleaningServices, contentDescription = "Cleaning Service", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "تعمیر و بهینه‌سازی مرورگر داخله",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "اگر برنامه در بارگذاری تلگرام با کندی مواجه شده است، یکبار حافظه موقت را به طور کامل پاک کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Button(
                    onClick = {
                        try {
                            WebView(context).apply {
                                clearCache(true)
                                clearHistory()
                            }
                            // Clear cookies
                            val cookieManager = CookieManager.getInstance()
                            cookieManager.removeAllCookies(null)
                            cookieManager.flush()

                            Toast.makeText(context, "حافظه پنهان و کوکی‌های تلگرام با موفقیت پاک شدند!", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "خطا در پاک کردن حافظه موقت", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear Cache")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("پاک کردن کامل کوکی‌ها و حافظه پنهان")
                }
            }
        }

        // Segment 5: About Developer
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
                        imageVector = Icons.Default.Info,
                        contentDescription = "About Developer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "درباره سازنده",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "اپلیکیشن پیام‌رسان غیررسمی تله راه (TELE RAH) با هدف ارائه ارتباطی ایمن، ضد فیلتر و پرسرعت برای پارسی‌زبانان گرامی طراحی گردیده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Phone support
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Contact Phone",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "شماره تماس / تلگرام پشتیبان",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "+989056403228",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Email Support
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Contact Email",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "ایمیل مکاتبه",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "madanisina3@gmail.com",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Instagram Support
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Instagram link",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "صفحه اینستاگرام",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "sina.rahasli",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Dialog for setting passcode
        if (showPasscodeResetDialog) {
            AlertDialog(
                onDismissRequest = { showPasscodeResetDialog = false },
                title = { Text("تنظیم رمز عبور صندوقچه") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("رمز عبور جدید را عددی وارد کنید یا خالی بگذارید تا رمز عبور برداشته شود.")
                        OutlinedTextField(
                            value = passcodeResetValue,
                            onValueChange = { if (it.length <= 4) passcodeResetValue = it },
                            placeholder = { Text("مثال: 1234") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.setupPasscode(passcodeResetValue)
                            showPasscodeResetDialog = false
                            passcodeResetValue = ""
                            Toast.makeText(context, "تغییرات با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("ذخیره")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPasscodeResetDialog = false; passcodeResetValue = "" }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

fun fontCodeToName(code: String): String {
    return when (code) {
        "Vazirmatn" -> "وزیرمتن"
        "Shabnam" -> "شبنم"
        else -> "سیستم پیش‌فرض"
    }
}
