package com.example.domain

data class FontStyleItem(
    val id: String,
    val name: String,
    val styledText: String,
)

object UnicodeFontConverter {

    private val scriptUpperExceptions = mapOf(
        'B' to 0x212C,
        'E' to 0x2130,
        'F' to 0x2131,
        'H' to 0x210B,
        'I' to 0x2110,
        'L' to 0x2112,
        'M' to 0x2133,
        'R' to 0x211B,
    )

    private val scriptLowerExceptions = mapOf(
        'e' to 0x212F,
        'g' to 0x210A,
        'o' to 0x2134,
    )

    private val frakturUpperExceptions = mapOf(
        'C' to 0x212D,
        'H' to 0x210C,
        'I' to 0x2111,
        'R' to 0x211C,
        'Z' to 0x2128,
    )

    private val doubleStruckUpperExceptions = mapOf(
        'C' to 0x2102,
        'H' to 0x210D,
        'N' to 0x2115,
        'P' to 0x2119,
        'Q' to 0x211A,
        'R' to 0x211D,
        'Z' to 0x2124,
    )

    private val smallCapsMap = mapOf(
        'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ',
        'f' to 'ꜰ', 'g' to 'ɢ', 'h' to 'ʜ', 'i' to 'ɪ', 'j' to 'ᴊ',
        'k' to 'ᴋ', 'l' to 'ʟ', 'm' to 'ᴍ', 'n' to 'ɴ', 'o' to 'ᴏ',
        'p' to 'ᴘ', 'q' to 'ǫ', 'r' to 'ʀ', 's' to 's', 't' to 'ᴛ',
        'u' to 'ᴜ', 'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x', 'y' to 'ʏ',
        'z' to 'ᴢ',
    )

    private val upsideDownMap: Map<Char, String> = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ",
        'f' to "ɟ", 'g' to "ƃ", 'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ",
        'k' to "ʞ", 'l' to "l", 'm' to "ɯ", 'n' to "u", 'o' to "o",
        'p' to "d", 'q' to "b", 'r' to "ɹ", 's' to "s", 't' to "ʇ",
        'u' to "n", 'v' to "ʌ", 'w' to "ʍ", 'x' to "x", 'y' to "ʎ",
        'z' to "z",
        'A' to "∀", 'B' to "q", 'C' to "Ɔ", 'D' to "ᗡ", 'E' to "Ǝ",
        'F' to "Ⅎ", 'G' to "פ", 'H' to "H", 'I' to "I", 'J' to "ſ",
        'K' to "ʞ", 'L' to "˥", 'M' to "W", 'N' to "N", 'O' to "O",
        'P' to "Ԁ", 'Q' to "Q", 'R' to "ᴚ", 'S' to "S", 'T' to "⊥",
        'U' to "∩", 'V' to "Λ", 'W' to "M", 'X' to "X", 'Y' to "⅄",
        'Z' to "Z",
        '1' to "Ɩ", '2' to "ᄅ", '3' to "Ɛ", '4' to "ㄣ", '5' to "ϛ",
        '6' to "9", '7' to "ㄥ", '8' to "8", '9' to "6", '0' to "0",
        '.' to "˙", ',' to "'", '?' to "¿", '!' to "¡", '(' to ")",
        ')' to "(", '[' to "]", ']' to "[", '{' to "}", '}' to "{",
        '<' to ">", '>' to "<", '&' to "⅋", '_' to "‾",
    )

    fun generateAllStyles(input: String): List<FontStyleItem> {
        val bold = toMathStyle(input, 0x1D400, 0x1D41A, 0x1D7CE)
        val boldSans = toMathStyle(input, 0x1D5D4, 0x1D5EE, 0x1D7EC)
        val italic = toItalic(input)
        val italicSans = toMathStyle(input, 0x1D608, 0x1D622, null)
        val boldItalic = toMathStyle(input, 0x1D468, 0x1D482, null)
        val boldItalicSans = toMathStyle(input, 0x1D63C, 0x1D656, null)
        val monospace = toMathStyle(input, 0x1D670, 0x1D68A, 0x1D7F6)
        val script = toScript(input)
        val boldScript = toMathStyle(input, 0x1D4D0, 0x1D4EA, null)
        val gothic = toFraktur(input)
        val boldGothic = toMathStyle(input, 0x1D56C, 0x1D586, null)
        val doubleStruck = toDoubleStruck(input)
        val bubble = toBubble(input)
        val parenthesized = toParenthesized(input)
        val smallCaps = toSmallCaps(input)
        val fullwidth = toFullwidth(input)

        return listOf(
            // Core Unicode Fonts
            FontStyleItem("bold", "Bold", bold),
            FontStyleItem("bold_sans", "Bold Sans", boldSans),
            FontStyleItem("italic", "Italic", italic),
            FontStyleItem("italic_sans", "Italic Sans", italicSans),
            FontStyleItem("bold_italic", "Bold Italic", boldItalic),
            FontStyleItem("bold_italic_sans", "Bold Italic Sans", boldItalicSans),
            FontStyleItem("monospace", "Monospace", monospace),
            FontStyleItem("script", "Script", script),
            FontStyleItem("bold_script", "Bold Script", boldScript),
            FontStyleItem("gothic", "Gothic", gothic),
            FontStyleItem("bold_gothic", "Bold Gothic", boldGothic),
            FontStyleItem("double_struck", "Double-Struck", doubleStruck),
            FontStyleItem("bubble", "Bubble", bubble),
            FontStyleItem("parenthesized", "Kurung", parenthesized),
            FontStyleItem("small_caps", "Small Caps", smallCaps),
            FontStyleItem("fullwidth", "Fullwidth", fullwidth),

            // Line & Combining Styles
            FontStyleItem("strikethrough", "Coret", toCombining(input, "\u0336")),
            FontStyleItem("underline", "Garis Bawah", toCombining(input, "\u0332")),
            FontStyleItem("overline", "Garis Atas", toCombining(input, "\u0305")),
            FontStyleItem("double_line", "Garis Atas Bawah", toCombining(input, "\u0305\u0332")),
            FontStyleItem("slash_strike", "Coret Miring", toCombining(input, "\u0338")),
            FontStyleItem("upside_down", "Terbalik", toUpsideDown(input)),
            FontStyleItem("alternating_caps", "Mix Huruf", toAlternatingCaps(input)),

            // Spaced & Inter-Character Styles
            FontStyleItem("spaced", "Spasi Lebar", joinChars(input, " ")),
            FontStyleItem("spaced_bold", "Spasi Bold", joinChars(bold, " ")),
            FontStyleItem("spaced_italic", "Spasi Italic", joinChars(italicSans, " ")),
            FontStyleItem("spaced_bubble", "Spasi Bubble", joinChars(bubble, " ")),
            FontStyleItem("spaced_small_caps", "Spasi Small Caps", joinChars(smallCaps, " ")),
            FontStyleItem("spaced_script", "Spasi Script", joinChars(boldScript, " ")),
            FontStyleItem("spaced_gothic", "Spasi Gothic", joinChars(boldGothic, " ")),
            FontStyleItem("dot_spaced", "Titik Antara", joinChars(input, "•")),
            FontStyleItem("dot_spaced_bold", "Titik Bold", joinChars(boldSans, "•")),
            FontStyleItem("star_spaced", "Bintang Antara", joinChars(input, "★")),
            FontStyleItem("sparkle_spaced", "Kilau Antara", joinChars(input, "✦")),
            FontStyleItem("heart_spaced", "Hati Antara", joinChars(input, "♡")),
            FontStyleItem("wave_spaced", "Gelombang", joinChars(input, "~")),

            // Safe Box & Bracket Per-Character Styles
            FontStyleItem("box_bracket", "Box Siku", wrapChars(input, "[", "]")),
            FontStyleItem("box_thick", "Box Tebal", wrapChars(input, "【", "】")),
            FontStyleItem("box_corner", "Box Sudut", wrapChars(input, "『", "』")),
            FontStyleItem("box_round", "Box Bulat", wrapChars(boldSans, "(", ")")),
            FontStyleItem("box_angle", "Box Panah", wrapChars(smallCaps, "‹", "›")),

            // Royal ꧁ ꧂ Styles
            FontStyleItem("king_gothic", "Raja Gothic", "꧁$boldGothic꧂"),
            FontStyleItem("king_bold", "Raja Bold", "꧁$bold꧂"),
            FontStyleItem("king_bold_sans", "Raja Sans", "꧁$boldSans꧂"),
            FontStyleItem("king_script", "Raja Script", "꧁$boldScript꧂"),
            FontStyleItem("king_small_caps", "Raja Small Caps", "꧁$smallCaps꧂"),
            FontStyleItem("king_italic", "Raja Italic", "꧁$boldItalic꧂"),
            FontStyleItem("king_double", "Raja Double", "꧁$doubleStruck꧂"),
            FontStyleItem("royal_star_gothic", "Bangsawan Bintang", "꧁★ $boldGothic ★꧂"),
            FontStyleItem("royal_crown_bold", "Sultan Mahkota", "꧁👑 $bold 👑꧂"),
            FontStyleItem("royal_thunder_bold", "Petir Raja", "꧁⚡ $boldSans ⚡꧂"),
            FontStyleItem("royal_heart_script", "Cinta Raja", "꧁♡ $boldScript ♡꧂"),
            FontStyleItem("aura_king", "Aura Raja", "꧁彡 $boldSans 彡꧂"),

            // Crown 👑 & Thunder ⚡ & Fire 🔥 & Diamond 💎
            FontStyleItem("crown_bold", "Mahkota Bold", "👑 $bold 👑"),
            FontStyleItem("crown_gothic", "Mahkota Gothic", "👑 $boldGothic 👑"),
            FontStyleItem("crown_script", "Mahkota Script", "👑 $boldScript 👑"),
            FontStyleItem("crown_caps", "Mahkota Caps", "👑 $smallCaps 👑"),
            FontStyleItem("thunder_bold", "Petir Bold", "⚡ $boldSans ⚡"),
            FontStyleItem("thunder_gothic", "Petir Gothic", "⚡ $boldGothic ⚡"),
            FontStyleItem("thunder_italic", "Petir Italic", "⚡ $boldItalicSans ⚡"),
            FontStyleItem("fire_bold", "Api Bold", "🔥 $boldSans 🔥"),
            FontStyleItem("fire_gothic", "Api Gothic", "🔥 $boldGothic 🔥"),
            FontStyleItem("diamond_double", "Berlian", "💎 $doubleStruck 💎"),
            FontStyleItem("diamond_script", "Berlian Script", "💎 $boldScript 💎"),

            // Star ★ ☆ & Sparkle ✦ ✧ ✨
            FontStyleItem("star_frame_bold", "Bintang Bold", "★ $bold ★"),
            FontStyleItem("star_outline_bold", "Bintang Putih", "☆ $boldSans ☆"),
            FontStyleItem("star_double_bold", "Bintang Ganda", "★☆ $bold ☆★"),
            FontStyleItem("star_script", "Bintang Script", "★ $boldScript ★"),
            FontStyleItem("star_gothic", "Bintang Gothic", "★ $boldGothic ★"),
            FontStyleItem("star_caps", "Bintang Caps", "☆ $smallCaps ☆"),
            FontStyleItem("sparkle_bold", "Kilau Bold", "✦ $bold ✦"),
            FontStyleItem("sparkle_script", "Kilau Script", "✦ $boldScript ✦"),
            FontStyleItem("sparkle_small_caps", "Kilau Caps", "✧ $smallCaps ✧"),
            FontStyleItem("shimmer_italic", "Gemerlap Italic", "✨ $italic ✨"),
            FontStyleItem("shimmer_script", "Gemerlap Script", "✨ $boldScript ✨"),
            FontStyleItem("aesthetic_glow", "Estetik Kilau", "✧•° $boldScript °•✧"),

            // Heart ♡ ♥ & Flower ✿ ❀ & Music ♪ ♬
            FontStyleItem("heart_white_script", "Hati Putih", "♡ $boldScript ♡"),
            FontStyleItem("heart_black_bold", "Hati Hitam", "♥ $bold ♥"),
            FontStyleItem("heart_small_caps", "Hati Caps", "♡ $smallCaps ♡"),
            FontStyleItem("flower_script", "Bunga Script", "✿ $boldScript ✿"),
            FontStyleItem("flower_italic", "Bunga Italic", "❀ $italicSans ❀"),
            FontStyleItem("music_script", "Musik Script", "♪ $boldScript ♬"),

            // Aura 彡 & Clean Frames 【】 『』 「」 《》 ━ •°
            FontStyleItem("aura_shimmer", "Aura 彡", "彡 $bold 彡"),
            FontStyleItem("aura_gothic", "Aura Gothic", "彡 $boldGothic 彡"),
            FontStyleItem("aura_script", "Aura Script", "彡 $boldScript 彡"),
            FontStyleItem("bracket_thick_bold", "Bingkai Tebal", "【 $bold 】"),
            FontStyleItem("bracket_thick_script", "Bingkai Script", "【 $boldScript 】"),
            FontStyleItem("bracket_corner_bold", "Bingkai Sudut", "『 $boldSans 』"),
            FontStyleItem("bracket_corner_mono", "Bingkai Mono", "『 $monospace 』"),
            FontStyleItem("bracket_angle_caps", "Bingkai Panah", "《 $smallCaps 》"),
            FontStyleItem("bracket_jp_italic", "Bingkai Minimal", "「 $italic 」"),
            FontStyleItem("line_frame_bold", "Garis Tegas", "━ $bold ━"),
            FontStyleItem("dot_frame_caps", "Titik Elegan", "•° $smallCaps °•"),
        )
    }

    private fun toMathStyle(
        text: String,
        upperStart: Int,
        lowerStart: Int,
        digitStart: Int?,
    ): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            when (cp) {
                in 'A'.code..'Z'.code -> sb.appendCodePoint(upperStart + (cp - 'A'.code))
                in 'a'.code..'z'.code -> sb.appendCodePoint(lowerStart + (cp - 'a'.code))
                in '0'.code..'9'.code -> {
                    if (digitStart != null) {
                        sb.appendCodePoint(digitStart + (cp - '0'.code))
                    } else {
                        sb.appendCodePoint(cp)
                    }
                }
                else -> sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toItalic(text: String): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            when {
                cp in 'A'.code..'Z'.code -> sb.appendCodePoint(0x1D434 + (cp - 'A'.code))
                cp == 'h'.code -> sb.appendCodePoint(0x210E)
                cp in 'a'.code..'z'.code -> sb.appendCodePoint(0x1D44E + (cp - 'a'.code))
                else -> sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toScript(text: String): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                when (ch) {
                    in 'A'..'Z' -> sb.appendCodePoint(scriptUpperExceptions[ch] ?: (0x1D49C + (ch - 'A')))
                    in 'a'..'z' -> sb.appendCodePoint(scriptLowerExceptions[ch] ?: (0x1D4B6 + (ch - 'a')))
                    else -> sb.append(ch)
                }
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toFraktur(text: String): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                when (ch) {
                    in 'A'..'Z' -> sb.appendCodePoint(frakturUpperExceptions[ch] ?: (0x1D504 + (ch - 'A')))
                    in 'a'..'z' -> sb.appendCodePoint(0x1D51E + (ch - 'a'))
                    else -> sb.append(ch)
                }
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toDoubleStruck(text: String): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                when (ch) {
                    in 'A'..'Z' -> sb.appendCodePoint(doubleStruckUpperExceptions[ch] ?: (0x1D538 + (ch - 'A')))
                    in 'a'..'z' -> sb.appendCodePoint(0x1D552 + (ch - 'a'))
                    in '0'..'9' -> sb.appendCodePoint(0x1D7D8 + (ch - '0'))
                    else -> sb.append(ch)
                }
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toBubble(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                when {
                    ch in 'A'..'Z' -> sb.appendCodePoint(0x24B6 + (ch - 'A'))
                    ch in 'a'..'z' -> sb.appendCodePoint(0x24D0 + (ch - 'a'))
                    ch == '0' -> sb.appendCodePoint(0x24EA)
                    ch in '1'..'9' -> sb.appendCodePoint(0x2460 + (ch - '1'))
                    else -> sb.append(ch)
                }
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toParenthesized(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                when {
                    ch in 'a'..'z' -> sb.appendCodePoint(0x249C + (ch - 'a'))
                    ch in 'A'..'Z' -> sb.appendCodePoint(0x249C + (ch - 'A'))
                    ch in '1'..'9' -> sb.appendCodePoint(0x2474 + (ch - '1'))
                    else -> sb.append(ch)
                }
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toCombining(text: String, combiningMarks: String): String {
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            sb.appendCodePoint(cp)
            if (!Character.isWhitespace(cp) && charCount == 1) {
                sb.append(combiningMarks)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toSmallCaps(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1) {
                val ch = cp.toChar()
                sb.append(smallCapsMap[ch] ?: ch)
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toFullwidth(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            when {
                cp in '!'.code..'~'.code -> sb.appendCodePoint(0xFF01 + (cp - '!'.code))
                cp == ' '.code -> sb.append("  ")
                else -> sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun toUpsideDown(text: String): String {
        return text.split('\n').joinToString("\n") { line ->
            val codePoints = ArrayList<Int>(line.length)
            var i = 0
            while (i < line.length) {
                val cp = line.codePointAt(i)
                codePoints.add(cp)
                i += Character.charCount(cp)
            }
            val sb = StringBuilder(line.length)
            for (idx in codePoints.indices.reversed()) {
                val cp = codePoints[idx]
                if (Character.charCount(cp) == 1) {
                    val ch = cp.toChar()
                    sb.append(upsideDownMap[ch] ?: ch.toString())
                } else {
                    sb.appendCodePoint(cp)
                }
            }
            sb.toString()
        }
    }

    private fun toAlternatingCaps(text: String): String {
        val sb = StringBuilder(text.length)
        var upper = false
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (charCount == 1 && Character.isLetter(cp)) {
                val ch = cp.toChar()
                sb.append(if (upper) ch.uppercaseChar() else ch.lowercaseChar())
                upper = !upper
            } else {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun joinChars(text: String, separator: String): String {
        val codePoints = extractCodePoints(text)
        if (codePoints.isEmpty()) return text
        val sb = StringBuilder(text.length * 2)
        for (idx in codePoints.indices) {
            val cp = codePoints[idx]
            sb.appendCodePoint(cp)
            if (idx < codePoints.lastIndex && !Character.isWhitespace(cp) && !Character.isWhitespace(codePoints[idx + 1])) {
                sb.append(separator)
            }
        }
        return sb.toString()
    }

    private fun wrapChars(text: String, prefix: String, suffix: String): String {
        val sb = StringBuilder(text.length * 3)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            if (Character.isWhitespace(cp)) {
                sb.appendCodePoint(cp)
            } else {
                sb.append(prefix)
                sb.appendCodePoint(cp)
                sb.append(suffix)
            }
            i += charCount
        }
        return sb.toString()
    }

    private fun extractCodePoints(text: String): List<Int> {
        val list = ArrayList<Int>(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            list.add(cp)
            i += Character.charCount(cp)
        }
        return list
    }
}
