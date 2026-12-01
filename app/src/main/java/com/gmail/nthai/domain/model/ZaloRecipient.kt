package com.gmail.nthai.domain.model

import androidx.compose.runtime.Immutable
import com.gmail.nthai.util.formatCustomFieldValue
import org.json.JSONObject

@Immutable
data class ZaloRecipient(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val isZaloFriend: Boolean = false,
    val status: LogStatus = LogStatus.PENDING,
    val isSelected: Boolean = true,
    val note: String = "",
    val lastSentTime: Long = 0,
    val customFieldsJson: String = "{}"
) {
    val customFields: Map<String, String>
        get() {
            val map = if (customFieldsJson.isNotBlank() && customFieldsJson != "{}") {
                try {
                    val json = JSONObject(customFieldsJson)
                    buildMap {
                        val keys = json.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, formatCustomFieldValue(json.optString(key)))
                        }
                    }.toMutableMap()
                } catch (_: Exception) {
                    mutableMapOf()
                }
            } else {
                mutableMapOf()
            }
            if (!map.keys.any { it.equals("tên", ignoreCase = true) || it.equals("ten", ignoreCase = true) } && name.isNotBlank()) {
                map["tên"] = name
            }
            return map
        }
}

