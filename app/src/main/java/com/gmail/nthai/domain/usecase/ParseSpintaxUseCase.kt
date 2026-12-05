package com.gmail.nthai.domain.usecase

import com.gmail.nthai.domain.model.Customer
import com.gmail.nthai.util.formatCustomFieldValue
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.random.Random

class ParseSpintaxUseCase {

    operator fun invoke(
        template: String,
        customer: Customer,
        random: Random = Random.Default
    ): String {
        var result = COLUMN_VARIABLE_REGEX.replace(template) { match ->
            val colName = match.groupValues[1].trim()
            val rawVal = customer.customFields.entries.find { (key, _) ->
                key.trim().equals(colName, ignoreCase = true)
            }?.value
            rawVal?.let { formatCustomFieldValue(it) } ?: match.value
        }

        val name = customer.customFields.entries.find { (k, _) ->
            val key = k.lowercase(Locale.ROOT)
            key.contains("tên") || key.contains("ten") || key.contains("khách")
        }?.value ?: "Khách hàng"

        val rawAmount = customer.customFields.entries.find { (k, _) ->
            val key = k.lowercase(Locale.ROOT)
            key.contains("tiền") || key.contains("nợ") || key.contains("amount")
        }?.value ?: "0"

        val formattedAmount = try {
            val trimmed = rawAmount.trim()
            val directBd = trimmed.toBigDecimalOrNull()
            val amountNum = if (directBd != null) {
                directBd.toDouble()
            } else {
                val cleaned = NON_NUMERIC_REGEX.replace(trimmed, "")
                cleaned.toDoubleOrNull() ?: 0.0
            }
            DECIMAL_FORMAT_THREAD_LOCAL.get()?.format(amountNum) ?: rawAmount
        } catch (_: Exception) {
            rawAmount
        }

        val contractId = customer.customFields.entries.find { (k, _) ->
            val key = k.lowercase(Locale.ROOT)
            key.contains("mã") || key.contains("hợp đồng") || key.contains("hd")
        }?.value ?: ""

        val dueDate = customer.customFields.entries.find { (k, _) ->
            val key = k.lowercase(Locale.ROOT)
            key.contains("hạn") || key.contains("ngày")
        }?.value ?: ""

        val namePlaceholders = listOf("{Ten_KH}", "{ten_khach}", "{Ten_Khach}", "{TEN_KHACH}", "{ten}", "{tên}", "{Name}", "{name}")
        for (ph in namePlaceholders) {
            result = result.replace(ph, name, ignoreCase = true)
        }

        val phonePlaceholders = listOf("{SDT}", "{sdt}", "{SĐT}", "{sđt}", "{Phone}", "{phone}")
        for (ph in phonePlaceholders) {
            result = result.replace(ph, customer.phone, ignoreCase = true)
        }

        val amountPlaceholders = listOf("{So_Tien}", "{so_tien}", "{So_tien}", "{SO_TIEN}", "{sotien}", "{Amount}", "{amount}")
        for (ph in amountPlaceholders) {
            result = result.replace(ph, formattedAmount, ignoreCase = true)
        }

        val contractPlaceholders = listOf("{Ma_HD}", "{ma_hd}", "{mahd}", "{Contract_Id}", "{contract_id}")
        for (ph in contractPlaceholders) {
            result = result.replace(ph, contractId, ignoreCase = true)
        }

        val dueDatePlaceholders = listOf("{Ngay_Han}", "{ngay_han}", "{ngayhan}", "{Due_Date}", "{due_date}")
        for (ph in dueDatePlaceholders) {
            result = result.replace(ph, dueDate, ignoreCase = true)
        }

        while (SPINTAX_REGEX.containsMatchIn(result)) {
            result = SPINTAX_REGEX.replace(result) { matchResult ->
                val options = matchResult.groupValues[1].split("|")
                options[random.nextInt(options.size)]
            }
        }

        return result
    }

    companion object {
        private val SPINTAX_REGEX = Regex("\\{([^{}]*\\|[^{}]*)\\}")
        private val COLUMN_VARIABLE_REGEX = Regex("\\{\\{?([^{}|]+)\\}\\}?")
        private val NON_NUMERIC_REGEX = Regex("[^0-9.]")

        private val DECIMAL_FORMAT_THREAD_LOCAL = ThreadLocal.withInitial {
            val symbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
                groupingSeparator = '.'
                decimalSeparator = ','
            }
            DecimalFormat("#,##0.##", symbols)
        }
    }
}
