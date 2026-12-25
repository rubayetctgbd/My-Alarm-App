package com.example

import com.example.data.AppLanguage
import com.example.data.CategoryCatalog
import com.example.data.FoodTiming
import com.example.data.LocalizationUtils
import com.example.data.RecurrenceCalculator
import com.example.data.RepeatType
import com.example.data.VoiceStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MyAlarmCoreTests {

    @Test
    fun catalogHasAll13CategoriesAndZeroExcludedCelebrations() {
        val allCats = CategoryCatalog.allCategories
        assertEquals(13, allCats.size)
        val totalTasks = CategoryCatalog.totalPredefinedTaskCount()
        assertTrue("Expected rich predefined task catalog, found $totalTasks", totalTasks >= 300)

        val forbidden = listOf(
            "birthday", "জন্মদিন", "anniversary", "বিবাহবার্ষিকী",
            "valentine", "ভ্যালেন্টাইন", "new year", "নববর্ষ",
        )
        for (cat in allCats) {
            for (sub in cat.subcategories) {
                for (task in sub.tasks) {
                    val combined = "${cat.nameBn} ${cat.nameEn} ${sub.nameBn} ${sub.nameEn} ${task.titleBn} ${task.titleEn}".lowercase()
                    for (word in forbidden) {
                        assertFalse("Forbidden word '$word' found in $combined", combined.contains(word))
                    }
                }
            }
        }
    }

    @Test
    fun searchFindsExpectedBengaliQueries() {
        val queries = listOf("কিস্তি", "ওষুধ", "বিদ্যুৎ বিল", "বাবা", "স্কুল", "ডাক্তার", "গাড়ির সার্ভিসিং")
        for (q in queries) {
            val results = CategoryCatalog.searchTasks(q)
            assertTrue("Expected search results for '$q'", results.isNotEmpty())
        }
    }

    @Test
    fun monthlyRecurrenceClampsFebruaryProperly() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 31, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val next = RecurrenceCalculator.computeNextTriggerMillis(
            dateMillis = cal.timeInMillis,
            hour = 9,
            minute = 0,
            repeatType = RepeatType.MONTHLY,
            monthlyDay = 31,
            referenceMillis = cal.timeInMillis + 60_000L,
            strictlyAfterNow = true,
        )
        val out = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(Calendar.FEBRUARY, out.get(Calendar.MONTH))
        assertEquals(28, out.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, out.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun voiceMessageBuildsPoliteBengaliAndRespectsGreeting() {
        val msgWithGreeting = LocalizationUtils.buildVoiceMessage(
            title = "ইন্টারনেট বিল দেওয়া",
            voiceStyle = VoiceStyle.DETAILED,
            greetingEnabled = true,
            customVoiceMessage = "",
            amount = 1000.0,
            recipient = "ISP",
            lang = AppLanguage.BN,
        )
        assertTrue(msgWithGreeting.startsWith("আসসালামু আলাইকুম।"))
        assertTrue(msgWithGreeting.contains("১,০০০ টাকা"))

        val medMsg = LocalizationUtils.buildVoiceMessage(
            title = "সকালের ওষুধ",
            voiceStyle = VoiceStyle.DETAILED,
            greetingEnabled = false,
            customVoiceMessage = "",
            medicineName = "প্যারাসিটামল",
            foodTiming = FoodTiming.AFTER_FOOD,
            lang = AppLanguage.BN,
        )
        assertFalse(medMsg.contains("আসসালামু আলাইকুম"))
        assertTrue(medMsg.contains("খাবারের পরে"))

        val advMsg = LocalizationUtils.buildVoiceMessage(
            title = "গাড়ির ইন্স্যুরেন্স নবায়ন",
            voiceStyle = VoiceStyle.DETAILED,
            greetingEnabled = true,
            customVoiceMessage = "",
            isAdvanceAlert = true,
            advanceDaysBefore = 7,
            lang = AppLanguage.BN,
        )
        assertTrue(advMsg.contains("৭ দিন পরে"))
    }
}
