package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DisplayStatus
import com.example.data.LocalizationUtils
import com.example.data.ReminderEntity
import com.example.data.ReminderHistoryEntity
import com.example.ui.DashboardStats
import com.example.ui.components.EmptyRemindersView
import com.example.ui.theme.LocalStatusColors

private data class QuickBillShortcut(
    val titleBn: String,
    val titleEn: String,
    val icon: ImageVector,
)

@Composable
fun FinanceDashboardScreen(
    lang: AppLanguage,
    stats: DashboardStats,
    reminders: List<ReminderEntity>,
    history: List<ReminderHistoryEntity>,
    onQuickAddBill: (titleBn: String, titleEn: String) -> Unit,
    onAddCustomFinancial: () -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onMarkPaid: (Long) -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val financialReminders = remember(reminders) {
        reminders.filter { it.isFinancial }
    }
    val unpaidBills = remember(financialReminders) {
        financialReminders.filter { it.effectiveDisplayStatus() != DisplayStatus.COMPLETED && !it.isPaid }
    }
    val paymentHistory = remember(history) {
        history.filter { it.actionType == "PAID" }
    }

    val shortcuts = remember {
        listOf(
            QuickBillShortcut("বাড়ি ভাড়া দেওয়া", "Pay house rent", Icons.Rounded.Home),
            QuickBillShortcut("বিদ্যুৎ বিল দেওয়া", "Pay electricity bill", Icons.Rounded.ElectricBolt),
            QuickBillShortcut("পানির বিল দেওয়া", "Pay water bill", Icons.Rounded.WaterDrop),
            QuickBillShortcut("ইন্টারনেট বিল দেওয়া", "Pay internet bill", Icons.Rounded.Wifi),
            QuickBillShortcut("স্কুলের মাসিক বেতন দেওয়া", "Pay school fee", Icons.Rounded.School),
            QuickBillShortcut("ব্যাংক লোনের কিস্তি দেওয়া", "Pay loan installment", Icons.Rounded.Payments),
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (lang == AppLanguage.BN) "টাকা-পয়সা ও বিল" else "Financial Reminders",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (lang == AppLanguage.BN) "বিল, কিস্তি ও পেমেন্টের হিসাব" else "Bills, installments & payment tracking",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = onAddCustomFinancial,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("finance_add_button"),
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (lang == AppLanguage.BN) "যোগ করুন" else "Add")
                }
            }
        }

        // Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary,
                                ),
                            ),
                        )
                        .padding(18.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.BN) "আসন্ন মোট পেমেন্ট" else "Total Upcoming Payments",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = LocalizationUtils.formatCurrency(stats.upcomingBillsTotal, lang),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (lang == AppLanguage.BN) "পরিশোধিত" else "Paid",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = LocalizationUtils.formatCurrency(stats.paidBillsTotal, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (lang == AppLanguage.BN) "অপরিশোধিত বিল" else "Unpaid Count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = LocalizationUtils.formatNumber(unpaidBills.size, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Add Shortcuts
        item {
            Text(
                text = if (lang == AppLanguage.BN) "দ্রুত বিল যোগ করুন" else "Quick Add Bill",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shortcuts.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { s ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onQuickAddBill(s.titleBn, s.titleEn) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(s.icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (lang == AppLanguage.BN) s.titleBn else s.titleEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Unpaid Bills & Installments
        item {
            Text(
                text = if (lang == AppLanguage.BN) "আসন্ন ও অপরিশোধিত বিল / কিস্তি" else "Upcoming & Unpaid Payments",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (unpaidBills.isEmpty()) {
            item {
                EmptyRemindersView(
                    title = if (lang == AppLanguage.BN) "কোনো অপরিশোধিত বিল নেই" else "No unpaid bills scheduled",
                    subtitle = if (lang == AppLanguage.BN) {
                        "উপরের যেকোনো বিল শর্টকাটে ট্যাপ করে ভাড়া, বিদ্যুৎ বিল বা কিস্তির রিমাইন্ডার যোগ করুন।"
                    } else {
                        "Tap any shortcut above to add rent, utility bills, or installments."
                    },
                )
            }
        } else {
            items(unpaidBills, key = { it.id }) { bill ->
                val status = bill.effectiveDisplayStatus()
                val dueDate = LocalizationUtils.formatShortDate(bill.nextTriggerMillis, lang)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onEditReminder(bill) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = if (status == DisplayStatus.OVERDUE) statusColors.overdue else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bill.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = buildString {
                                        append(if (lang == AppLanguage.BN) "শেষ তারিখ: $dueDate" else "Due: $dueDate")
                                        if (bill.recipient.isNotBlank()) append(" • ${bill.recipient}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (status == DisplayStatus.OVERDUE) statusColors.overdue else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (bill.amount != null && bill.amount > 0.0) {
                                Text(
                                    text = LocalizationUtils.formatCurrency(bill.amount, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Button(
                                onClick = { onMarkPaid(bill.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = statusColors.completed),
                                modifier = Modifier.testTag("finance_mark_paid_${bill.id}"),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (lang == AppLanguage.BN) "পরিশোধিত" else "Mark Paid")
                            }
                        }
                    }
                }
            }
        }

        // Payment History
        if (paymentHistory.isNotEmpty()) {
            item {
                Text(
                    text = if (lang == AppLanguage.BN) "পেমেন্ট ইতিহাস" else "Payment History",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(paymentHistory.take(15), key = { "pay_${it.id}" }) { h ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = statusColors.completed, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = LocalizationUtils.formatShortDate(h.occurredAtMillis, lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (h.amount != null && h.amount > 0.0) {
                            Text(
                                text = LocalizationUtils.formatCurrency(h.amount, lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColors.completed,
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (lang == AppLanguage.BN) {
                        "নিরাপত্তা নোট: My Alarm কেবল পেমেন্ট মনে করিয়ে দেয় ও হিসাব রাখে। এটি কোনো ব্যাংক পাসওয়ার্ড সংগ্রহ করে না বা আর্থিক লেনদেন করে না।"
                    } else {
                        "Privacy Note: My Alarm only reminds and tracks payments. It never collects banking passwords or executes transactions."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}
