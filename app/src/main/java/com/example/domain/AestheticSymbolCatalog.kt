package com.example.domain

enum class SymbolCategory {
    ALL,
    LOVE,
    STAR,
    DIVIDER,
    OTHER,
}

data class AestheticSymbolItem(
    val id: String,
    val symbol: String,
    val category: SymbolCategory,
)

object AestheticSymbolCatalog {
    val symbols: List<AestheticSymbolItem> = listOf(
        // Love (17)
        AestheticSymbolItem("sym_love_1", "♡", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_2", "♥", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_3", "❥", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_4", "𖹭", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_5", "ꨄ︎", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_6", "💌", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_7", "🫶", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_8", "❣", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_9", "ღ", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_10", "ᰔ", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_11", "ᰔᩚ", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_12", "♡︎", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_13", "♥︎", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_14", "❦", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_15", "❧", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_16", "🩷", SymbolCategory.LOVE),
        AestheticSymbolItem("sym_love_17", "🤍", SymbolCategory.LOVE),

        // Bintang (17)
        AestheticSymbolItem("sym_star_1", "✦", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_2", "✧", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_3", "⋆", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_4", "˚", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_5", "𖤐", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_6", "☆", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_7", "★", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_8", "✩", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_9", "✪", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_10", "✫", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_11", "✬", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_12", "✭", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_13", "✮", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_14", "✯", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_15", "✶", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_16", "✴", SymbolCategory.STAR),
        AestheticSymbolItem("sym_star_17", "⊹", SymbolCategory.STAR),

        // Divider (16)
        AestheticSymbolItem("sym_div_1", "─── ⋆⋅☆⋅⋆ ───", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_2", "࿐", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_3", "──୨ৎ──", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_4", "•───•", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_5", "✦・゜・✦", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_6", "─── ♡ ───", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_7", "⋆｡°✩", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_8", "·˚ ༘₊· ͟͟͞͞꒰➳", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_9", "︶꒦꒷♡꒷꒦︶", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_10", "━━━✦━━━", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_11", "── ⋆⋅♡⋅⋆ ──", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_12", "✿ ─── ✿", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_13", "✧･ﾟ: *✧･ﾟ:*", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_14", "‧₊˚✧ ─── ✧˚₊‧", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_15", "═══ ⋆★⋆ ═══", SymbolCategory.DIVIDER),
        AestheticSymbolItem("sym_div_16", "⋆ ˚｡⋆୨♡୧⋆ ˚｡⋆", SymbolCategory.DIVIDER),

        // Lainnya (18)
        AestheticSymbolItem("sym_other_1", "𓆩♡𓆪", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_2", "𓍢ִ໋", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_3", "𖦹", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_4", "𓂃", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_5", "𓈒", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_6", "˚₊·", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_7", "꒰", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_8", "꒱", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_9", "୨ৎ", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_10", "˖ ࣪⊹", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_11", "𓇼", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_12", "✿", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_13", "❀", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_14", "☁︎", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_15", "☾", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_16", "🦋", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_17", "𝜗𝜚", SymbolCategory.OTHER),
        AestheticSymbolItem("sym_other_18", "༊*·˚", SymbolCategory.OTHER),
    )

    fun filterByCategory(category: SymbolCategory): List<AestheticSymbolItem> {
        return if (category == SymbolCategory.ALL) {
            symbols
        } else {
            symbols.filter { it.category == category }
        }
    }

    fun joinSymbolsForCopy(items: List<AestheticSymbolItem>, category: SymbolCategory): String {
        val separator = if (category == SymbolCategory.DIVIDER) "\n" else " "
        return items.joinToString(separator) { it.symbol }
    }
}
