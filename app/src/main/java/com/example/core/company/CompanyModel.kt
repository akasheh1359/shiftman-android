package com.example.core.company

import androidx.annotation.DrawableRes
import com.example.R
import org.json.JSONArray
import org.json.JSONObject

/**
 * Data model for a workplace company / organization.
 */
data class CompanyItem(
    val id: String,
    val name: String,
    @DrawableRes val logoResId: Int? = null,
    val customLogoPath: String? = null,
    val isCustom: Boolean = false,
    val aliases: List<String> = emptyList()
) {
    /**
     * Checks if this company matches a user search query using normalized Persian text matching.
     */
    fun matchesQuery(query: String): Boolean {
        if (query.isBlank()) return true
        val normQuery = PredefinedCompanies.normalizePersian(query)
        val normName = PredefinedCompanies.normalizePersian(name)
        if (normName.contains(normQuery)) return true
        val queryParts = normQuery.split(" ").filter { it.isNotBlank() }
        if (queryParts.isNotEmpty() && queryParts.all { part -> normName.contains(part) }) {
            return true
        }
        return aliases.any { alias ->
            val normAlias = PredefinedCompanies.normalizePersian(alias)
            normAlias.contains(normQuery) || (queryParts.isNotEmpty() && queryParts.all { normAlias.contains(it) })
        }
    }
}

object PredefinedCompanies {
    /**
     * Normalizes Persian characters for resilient and typo-tolerant search.
     * Replaces Arabic yeh/kaf with Persian, standardizes Alef variants, strips half-spaces.
     */
    fun normalizePersian(text: String): String {
        return text.trim()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('آ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('ة', 'ه')
            .replace('\u200c', ' ') // Zero-width non-joiner to space
            .replace(Regex("\\s+"), " ")
            .lowercase()
    }

    val LIST: List<CompanyItem> = listOf(
        CompanyItem(
            id = "esco",
            name = "ذوب‌آهن اصفهان",
            logoResId = R.drawable.ic_company_esco,
            aliases = listOf("ذوب اهن", "ذوب‌آهن", "ذوب آهن", "ذوب آهن اصفهان", "ذوب", "اصفهان", "esco")
        ),
        CompanyItem(
            id = "msc",
            name = "فولاد مبارکه",
            logoResId = R.drawable.ic_company_msc,
            aliases = listOf("فولاد مبارکه", "مجتمع فولاد مبارکه", "مبارکه", "فولاد مبارکه اصفهان", "فولاد", "اصفهان", "msc")
        ),
        CompanyItem(
            id = "hosco",
            name = "فولاد هرمزگان",
            logoResId = R.drawable.ic_company_hosco,
            aliases = listOf("فولاد هرمزگان", "هرمزگان", "فولاد", "hosco")
        ),
        CompanyItem(
            id = "ksc",
            name = "فولاد خوزستان",
            logoResId = R.drawable.ic_company_ksc,
            aliases = listOf("فولاد خوزستان", "خوزستان", "فولاد", "اهواز", "ksc")
        ),
        CompanyItem(
            id = "nicico",
            name = "صنایع مس ایران / فملی",
            logoResId = R.drawable.ic_company_nicico,
            aliases = listOf("مس", "فملی", "فاملی", "صنایع مس", "صنایع مس ایران", "مس سرچشمه", "شرکت ملی صنایع مس ایران", "nicico")
        ),
        CompanyItem(
            id = "eorc",
            name = "پالایشگاه نفت اصفهان",
            logoResId = R.drawable.ic_company_eorc,
            aliases = listOf("پالایشگاه نفت اصفهان", "پالایشگاه اصفهان", "نفت اصفهان", "پالایشگاه", "اصفهان", "eorc")
        ),
        CompanyItem(
            id = "ipc",
            name = "پتروشیمی اصفهان",
            logoResId = R.drawable.ic_company_ipc,
            aliases = listOf("پتروشیمی اصفهان", "پتروشیمی", "اصفهان", "ipc")
        ),
        CompanyItem(
            id = "tbz_refinery",
            name = "پالایش نفت تبریز",
            logoResId = R.drawable.ic_company_tabriz_oil,
            aliases = listOf("پالایش نفت تبریز", "پالایشگاه تبریز", "نفت تبریز", "تبریز", "پالایشگاه", "پالایش نفت", "tbz", "torc")
        ),
        CompanyItem(
            id = "ikco",
            name = "ایران خودرو",
            logoResId = R.drawable.ic_company_ikco,
            aliases = listOf("ایران خودرو", "ایران‌خودرو", "ایرانخودرو", "خودرو", "ایران", "ikco")
        ),
        CompanyItem(
            id = "saipa",
            name = "سایپا",
            logoResId = R.drawable.ic_company_saipa,
            aliases = listOf("سایپا", "خودروسازی سایپا", "saipa")
        ),
        CompanyItem(
            id = "tci",
            name = "شرکت مخابرات ایران",
            logoResId = R.drawable.ic_company_tci,
            aliases = listOf("شرکت مخابرات ایران", "مخابرات", "مخابرات ایران", "ارتباطات", "تلفن", "tci")
        ),
        CompanyItem(
            id = "tavanir",
            name = "توانیر",
            logoResId = R.drawable.ic_company_tavanir,
            aliases = listOf("توانیر", "شرکت توانیر", "برق", "تولید انتقال نیرو", "tavanir")
        ),
        CompanyItem(
            id = "abfa",
            name = "شرکت آب و فاضلاب",
            logoResId = R.drawable.ic_company_abfa,
            aliases = listOf("شرکت آب و فاضلاب", "آب و فاضلاب", "اب و فاضلاب", "آبفا", "ابفا", "آب", "abfa")
        ),
        CompanyItem(
            id = "nigc",
            name = "شرکت ملی گاز ایران",
            logoResId = R.drawable.ic_company_nigc,
            aliases = listOf("شرکت ملی گاز ایران", "شرکت ملی گاز", "شرکت گاز", "گاز ایران", "گاز", "nigc")
        ),
        CompanyItem(
            id = "isfahan_municipality",
            name = "شهرداری اصفهان",
            logoResId = R.drawable.ic_company_isfahan_municipality,
            aliases = listOf("شهرداری اصفهان", "شهرداری", "اصفهان")
        ),
        CompanyItem(
            id = "tehran_municipality",
            name = "شهرداری تهران",
            logoResId = R.drawable.ic_company_tehran_municipality,
            aliases = listOf("شهرداری تهران", "شهرداری", "تهران")
        )
    )

    fun findById(id: String?): CompanyItem? {
        if (id.isNullOrBlank()) return null
        return LIST.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }

    fun findByName(name: String?): CompanyItem? {
        if (name.isNullOrBlank()) return null
        val clean = name.trim()
        val exact = LIST.firstOrNull { it.name.equals(clean, ignoreCase = true) }
        if (exact != null) return exact

        // Normalized matching
        val norm = normalizePersian(clean)
        return LIST.firstOrNull { item ->
            val itemNorm = normalizePersian(item.name)
            itemNorm == norm || itemNorm.contains(norm) || norm.contains(itemNorm) ||
                    item.aliases.any { normalizePersian(it) == norm }
        }
    }

    /**
     * Serializes custom companies into a JSON string.
     */
    fun customCompaniesToJson(list: List<CompanyItem>): String {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("name", item.name)
            obj.put("customLogoPath", item.customLogoPath ?: "")
            array.put(obj)
        }
        return array.toString()
    }

    /**
     * Parses custom companies from a JSON string.
     */
    fun customCompaniesFromJson(json: String?): List<CompanyItem> {
        if (json.isNullOrBlank()) return emptyList()
        val result = mutableListOf<CompanyItem>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "custom_$i")
                val name = obj.optString("name", "")
                val logoPath = obj.optString("customLogoPath", "").takeIf { it.isNotBlank() }
                if (name.isNotBlank()) {
                    result.add(
                        CompanyItem(
                            id = id,
                            name = name,
                            logoResId = null,
                            customLogoPath = logoPath,
                            isCustom = true
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // fallback gracefully
        }
        return result
    }
}
