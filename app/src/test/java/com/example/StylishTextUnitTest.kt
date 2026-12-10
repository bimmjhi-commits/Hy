package com.example

import com.example.domain.RepeatSeparator
import com.example.domain.RepeatShape
import com.example.domain.UnicodeFontConverter
import com.example.domain.WordRepeaterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StylishTextUnitTest {

    @Test
    fun `unicode converter generates more than 75 unique safe styles`() {
        val styles = UnicodeFontConverter.generateAllStyles("Halo Dunia 123")
        assertTrue(styles.size >= 75)
        assertEquals(styles.size, styles.map { it.id }.toSet().size)
        val bold = styles.first { it.id == "bold" }.styledText
        assertTrue(bold != "Halo Dunia 123")
        val smallCaps = styles.first { it.id == "small_caps" }.styledText
        assertEquals("Hᴀʟᴏ Dᴜɴɪᴀ 123", smallCaps)
        styles.forEach { item ->
            assertTrue(!item.styledText.contains("\uD801\uDC12")) // No Deseret U+10412
        }
    }

    @Test
    fun `unicode converter maps BMP exceptions properly`() {
        val styles = UnicodeFontConverter.generateAllStyles("BEFHILMRZeh")
        val script = styles.first { it.id == "script" }.styledText
        assertTrue(script.contains('\u212C')) // Script B
        assertTrue(script.contains('\u212F')) // Script e
        val italic = styles.first { it.id == "italic" }.styledText
        assertTrue(italic.contains('\u210E')) // Planck constant / Italic h
    }

    @Test
    fun `word repeater handles separators and numbering`() {
        val enterResult = WordRepeaterEngine.repeat(
            word = "Hai",
            count = 3,
            separator = RepeatSeparator.ENTER,
            useNumbering = true,
        )
        assertEquals("1. Hai\n2. Hai\n3. Hai", enterResult.output)
        assertEquals(3, enterResult.actualCount)

        val spaceResult = WordRepeaterEngine.repeat(
            word = "Yo",
            count = 3,
            separator = RepeatSeparator.SPACE,
            useNumbering = false,
        )
        assertEquals("Yo Yo Yo", spaceResult.output)

        val dotResult = WordRepeaterEngine.repeat(
            word = "Tes",
            count = 2,
            separator = RepeatSeparator.DOT,
            useNumbering = false,
        )
        assertEquals("Tes. Tes", dotResult.output)
    }

    @Test
    fun `word repeater clamps excessive repeat counts`() {
        val clamped = WordRepeaterEngine.repeat(
            word = "A",
            count = 99_999,
            separator = RepeatSeparator.SPACE,
            useNumbering = false,
        )
        assertEquals(WordRepeaterEngine.MAX_REPEAT_COUNT, clamped.actualCount)
    }

    @Test
    fun `word repeater generates all 7 shapes and respects newLine`() {
        RepeatShape.entries.forEach { shape ->
            val multiLine = WordRepeaterEngine.repeatWithShape(
                text = "Halo",
                limit = 10,
                shape = shape,
                newLine = true,
            )
            assertEquals(10, multiLine.actualCount)
            assertTrue(multiLine.output.contains('\n'))
            assertTrue(multiLine.byteSize > 0)

            val singleLine = WordRepeaterEngine.repeatWithShape(
                text = "Halo",
                limit = 10,
                shape = shape,
                newLine = false,
            )
            assertEquals(10, singleLine.actualCount)
            assertTrue(!singleLine.output.contains('\n'))
        }

        val alternate = WordRepeaterEngine.repeatWithShape(
            text = "Halo",
            limit = 4,
            shape = RepeatShape.ALTERNATE,
            newLine = true,
        )
        assertEquals("HALO\nhalo\nHALO\nhalo", alternate.output)
    }

    @Test
    fun `formatByteSize formats kilobytes with Indonesian decimal comma`() {
        assertEquals("0,00KB", WordRepeaterEngine.formatByteSize(0))
        assertEquals("0,49KB", WordRepeaterEngine.formatByteSize(500))
        assertEquals("1,00KB", WordRepeaterEngine.formatByteSize(1024))
    }

    @Test
    fun `text divider catalog has unique ids and non-empty patterns`() {
        val dividers = com.example.domain.TextDividerCatalog.dividers
        assertTrue(dividers.size >= 20)
        assertEquals(dividers.size, dividers.map { it.id }.toSet().size)
        dividers.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.pattern.isNotBlank())
        }
    }

    @Test
    fun `local reminder alternates strictly between the two messages`() {
        val m0 = com.example.notifications.LocalReminderScheduler.resolveMessage(0)
        val m1 = com.example.notifications.LocalReminderScheduler.resolveMessage(1)
        val m2 = com.example.notifications.LocalReminderScheduler.resolveMessage(2)
        val m3 = com.example.notifications.LocalReminderScheduler.resolveMessage(3)

        assertEquals("Eh, udah lama gak ganti bio. Ganti yuk, ada style baru nih! ✨", m0)
        assertEquals("Ada style aesthetic baru nih. Yuk cobain!", m1)
        assertEquals(m0, m2)
        assertEquals(m1, m3)
    }

    @Test
    fun `local reminder schedules 3 days ahead at 19_00 WIB`() {
        val wib = java.util.TimeZone.getTimeZone("Asia/Jakarta")
        val nowCal = java.util.Calendar.getInstance(wib).apply {
            set(2026, java.util.Calendar.DECEMBER, 6, 10, 15, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val nextMillis = com.example.notifications.LocalReminderScheduler.calculateNextTriggerMillis(
            nowMillis = nowCal.timeInMillis,
        )
        val nextCal = java.util.Calendar.getInstance(wib).apply { timeInMillis = nextMillis }
        assertEquals(2026, nextCal.get(java.util.Calendar.YEAR))
        assertEquals(java.util.Calendar.DECEMBER, nextCal.get(java.util.Calendar.MONTH))
        assertEquals(9, nextCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(19, nextCal.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(0, nextCal.get(java.util.Calendar.MINUTE))
        assertEquals(0, nextCal.get(java.util.Calendar.SECOND))
    }

    @Test
    fun `unicode converter preserves emojis and surrogate pairs`() {
        val input = "Hi \uD83D\uDD25"
        val styles = UnicodeFontConverter.generateAllStyles(input)
        val strike = styles.first { it.id == "strikethrough" }.styledText
        val upsideDown = styles.first { it.id == "upside_down" }.styledText
        assertTrue(strike.contains("\uD83D\uDD25"))
        assertTrue(upsideDown.startsWith("\uD83D\uDD25"))
    }

    @Test
    fun `app update checker compares semantic versions accurately`() {
        assertTrue(com.example.update.AppUpdateChecker.isNewerVersion("2.0", "1.0"))
        assertTrue(com.example.update.AppUpdateChecker.isNewerVersion("v1.10", "1.2"))
        assertTrue(com.example.update.AppUpdateChecker.isNewerVersion("1.0.1", "1.0"))
        assertTrue(!com.example.update.AppUpdateChecker.isNewerVersion("1.0", "1.0"))
        assertTrue(!com.example.update.AppUpdateChecker.isNewerVersion("1.0", "2.0"))
    }

    @Test
    fun `app update checker parses version json payload`() {
        val raw = """
            {
              "latest_version": "2.0",
              "apk_size": "12,4 MB",
              "changelog": "• Pindah halaman super cepat\n• Perbaikan bug crash",
              "apk_url": "https://github.com/bimmjhi-commits/Hy/releases/download/v2.0/stylishkit-v2.apk",
              "force_update": false
            }
        """.trimIndent()
        val parsed = com.example.update.AppUpdateChecker.parseVersionJson(raw)
        assertTrue(parsed != null)
        assertEquals("2.0", parsed?.latestVersion)
        assertEquals("12,4 MB", parsed?.apkSize)
        assertEquals(2, parsed?.changelogLines?.size)
        assertEquals("Pindah halaman super cepat", parsed?.changelogLines?.get(0))
        assertEquals("Perbaikan bug crash", parsed?.changelogLines?.get(1))
        assertEquals(false, parsed?.forceUpdate)
    }

    @Test
    fun `aesthetic symbol catalog has at least 60 unique symbols across 4 categories`() {
        val all = com.example.domain.AestheticSymbolCatalog.symbols
        assertTrue(all.size >= 60)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.symbol }.toSet().size)

        val love = com.example.domain.AestheticSymbolCatalog.filterByCategory(com.example.domain.SymbolCategory.LOVE)
        val star = com.example.domain.AestheticSymbolCatalog.filterByCategory(com.example.domain.SymbolCategory.STAR)
        val divider = com.example.domain.AestheticSymbolCatalog.filterByCategory(com.example.domain.SymbolCategory.DIVIDER)
        val other = com.example.domain.AestheticSymbolCatalog.filterByCategory(com.example.domain.SymbolCategory.OTHER)

        assertTrue(love.isNotEmpty())
        assertTrue(star.isNotEmpty())
        assertTrue(divider.isNotEmpty())
        assertTrue(other.isNotEmpty())
        assertEquals(all.size, love.size + star.size + divider.size + other.size)

        val copiedLove = com.example.domain.AestheticSymbolCatalog.joinSymbolsForCopy(love, com.example.domain.SymbolCategory.LOVE)
        assertTrue(copiedLove.contains("♡"))
        val copiedDivider = com.example.domain.AestheticSymbolCatalog.joinSymbolsForCopy(divider, com.example.domain.SymbolCategory.DIVIDER)
        assertTrue(copiedDivider.contains('\n'))
    }
}
