package com.example.domain

data class TextDividerItem(
    val id: String,
    val name: String,
    val pattern: String,
)

object TextDividerCatalog {
    val dividers: List<TextDividerItem> = listOf(
        TextDividerItem("div_bold_line", "Garis Tebal", "━━━━━━━━━━━━━━━"),
        TextDividerItem("div_thin_line", "Garis Tipis", "───────────────"),
        TextDividerItem("div_double_line", "Garis Ganda", "═══════════════"),
        TextDividerItem("div_dashed_line", "Garis Putus", "┄┄┄┄┄┄┄┄┄┄┄┄┄┄┄"),
        TextDividerItem("div_star_line", "Garis Bintang", "★━━━━━━━━━━━★"),
        TextDividerItem("div_star_center", "Bintang Tengah", "─── ⋆ ★ ⋆ ───"),
        TextDividerItem("div_heart_line", "Garis Hati", "♡━━━━━━━━━━━♡"),
        TextDividerItem("div_heart_split", "Pembatas Hati", "─── ♡ ─── ♡ ───"),
        TextDividerItem("div_sparkle_line", "Garis Berkilau", "✦ ─── ✦ ─── ✦"),
        TextDividerItem("div_flower", "Pembatas Kembang", "✿ ─────────── ✿"),
        TextDividerItem("div_dots", "Garis Titik", "• • • • • • • • • •"),
        TextDividerItem("div_diamond_ornament", "Pembatas Berlian", "❖ ── ✦ ── ❖"),
        TextDividerItem("div_arrow_frame", "Garis Panah", "► ─────────── ◄"),
        TextDividerItem("div_classic_double", "Pembatas Klasik", "═══ ✦ ═══ ✦ ═══"),
        TextDividerItem("div_wings", "Garis Sayap", "彡 ─────────── 彡"),
        TextDividerItem("div_royal", "Pembatas Kerajaan", "꧁ ── ★ ── ꧂"),
        TextDividerItem("div_crown", "Garis Mahkota", "👑 ━━━━━━━━━ 👑"),
        TextDividerItem("div_bolt", "Garis Petir", "⚡ ────────── ⚡"),
        TextDividerItem("div_twin_stars", "Bintang Kembar", "☆ • ✦ • ☆ • ✦ • ☆"),
        TextDividerItem("div_minimal_dot", "Pembatas Minimal", "── • ── • ── • ──"),
        TextDividerItem("div_sakura", "Pembatas Sakura", "🌸 ────────── 🌸"),
        TextDividerItem("div_twinkle", "Kilau Bintang", "✨ ━━━━━━━━━━ ✨"),
        TextDividerItem("div_diamond_line", "Garis Berlian", "◆ ─── ◇ ─── ◆"),
        TextDividerItem("div_triangle", "Pembatas Segitiga", "▲ ─── ▼ ─── ▲"),
        TextDividerItem("div_finale", "Penanda Akhir", "═══ • ★ • ═══"),
    )
}
