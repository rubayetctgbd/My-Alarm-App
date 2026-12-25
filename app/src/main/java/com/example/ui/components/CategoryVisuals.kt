package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CatBiweeklyBg
import com.example.ui.theme.CatBiweeklyFg
import com.example.ui.theme.CatBusinessBg
import com.example.ui.theme.CatBusinessFg
import com.example.ui.theme.CatCustomBg
import com.example.ui.theme.CatCustomFg
import com.example.ui.theme.CatDailyBg
import com.example.ui.theme.CatDailyFg
import com.example.ui.theme.CatDateBg
import com.example.ui.theme.CatDateFg
import com.example.ui.theme.CatDigitalBg
import com.example.ui.theme.CatDigitalFg
import com.example.ui.theme.CatEducationBg
import com.example.ui.theme.CatEducationFg
import com.example.ui.theme.CatFaithBg
import com.example.ui.theme.CatFaithFg
import com.example.ui.theme.CatHealthBg
import com.example.ui.theme.CatHealthFg
import com.example.ui.theme.CatMonthlyBg
import com.example.ui.theme.CatMonthlyFg
import com.example.ui.theme.CatQuarterlyBg
import com.example.ui.theme.CatQuarterlyFg
import com.example.ui.theme.CatWeeklyBg
import com.example.ui.theme.CatWeeklyFg
import com.example.ui.theme.CatYearlyBg
import com.example.ui.theme.CatYearlyFg

data class CategoryVisual(
    val icon: ImageVector,
    val bgColor: Color,
    val fgColor: Color,
)

fun categoryVisualFor(categoryId: String): CategoryVisual {
    return when (categoryId) {
        "daily" -> CategoryVisual(Icons.Rounded.WbSunny, CatDailyBg, CatDailyFg)
        "weekly" -> CategoryVisual(Icons.Rounded.ViewWeek, CatWeeklyBg, CatWeeklyFg)
        "biweekly" -> CategoryVisual(Icons.Rounded.DateRange, CatBiweeklyBg, CatBiweeklyFg)
        "monthly" -> CategoryVisual(Icons.Rounded.AccountBalanceWallet, CatMonthlyBg, CatMonthlyFg)
        "quarterly" -> CategoryVisual(Icons.Rounded.BuildCircle, CatQuarterlyBg, CatQuarterlyFg)
        "yearly" -> CategoryVisual(Icons.Rounded.EventRepeat, CatYearlyBg, CatYearlyFg)
        "date_based" -> CategoryVisual(Icons.Rounded.Event, CatDateBg, CatDateFg)
        "business" -> CategoryVisual(Icons.Rounded.Storefront, CatBusinessBg, CatBusinessFg)
        "education" -> CategoryVisual(Icons.Rounded.School, CatEducationBg, CatEducationFg)
        "health" -> CategoryVisual(Icons.Rounded.MedicalServices, CatHealthBg, CatHealthFg)
        "digital" -> CategoryVisual(Icons.Rounded.Devices, CatDigitalBg, CatDigitalFg)
        "faith" -> CategoryVisual(Icons.Rounded.AutoStories, CatFaithBg, CatFaithFg)
        else -> CategoryVisual(Icons.Rounded.EditNote, CatCustomBg, CatCustomFg)
    }
}
