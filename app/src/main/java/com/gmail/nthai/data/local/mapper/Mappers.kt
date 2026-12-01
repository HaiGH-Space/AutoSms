package com.gmail.nthai.data.local.mapper

import com.gmail.nthai.data.local.entity.CustomerEntity
import com.gmail.nthai.data.local.entity.SendingLogEntity
import com.gmail.nthai.data.local.entity.SendingRuleEntity
import com.gmail.nthai.data.local.entity.SimConfigEntity
import com.gmail.nthai.data.local.entity.SmsTemplateEntity
import com.gmail.nthai.domain.model.Customer
import com.gmail.nthai.domain.model.CustomerStatus
import com.gmail.nthai.domain.model.LogRecord
import com.gmail.nthai.domain.model.LogStatus
import com.gmail.nthai.domain.model.SendingRule
import com.gmail.nthai.domain.model.SimConfig
import com.gmail.nthai.domain.model.SmsTemplate
import com.gmail.nthai.util.formatCustomFieldValue
import org.json.JSONObject

// Customer Mappers
fun CustomerEntity.toDomain(): Customer = Customer(
    id = id,
    phone = phone,
    customFields = JSONObject(customFieldsJson).let { json ->
        buildMap {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                put(key, formatCustomFieldValue(json.optString(key)))
            }
        }
    },
    status = try {
        CustomerStatus.valueOf(status)
    } catch (_: Exception) {
        CustomerStatus.PENDING
    },
    isSelected = isSelected,
    sendSimSlot = sendSimSlot
)

fun Customer.toEntity(): CustomerEntity = CustomerEntity(
    id = id,
    phone = phone,
    customFieldsJson = JSONObject().apply {
        customFields.forEach { (key, value) -> put(key, value) }
    }.toString(),
    status = status.name,
    isSelected = isSelected,
    sendSimSlot = sendSimSlot
)

// SmsTemplate Mappers
fun SmsTemplateEntity.toDomain(): SmsTemplate = SmsTemplate(
    id = id,
    title = title,
    content = content,
    isSelected = isSelected,
    type = type,
    updatedAt = updatedAt
)

fun SmsTemplate.toEntity(): SmsTemplateEntity = SmsTemplateEntity(
    id = id,
    title = title,
    content = content,
    isSelected = isSelected,
    type = type,
    updatedAt = updatedAt
)

// SimConfig Mappers
fun SimConfigEntity.toDomain(): SimConfig = SimConfig(
    subscriptionId = subscriptionId,
    simSlot = simSlot,
    dailyLimit = dailyLimit,
    minDelaySec = minDelaySec,
    maxDelaySec = maxDelaySec,
    sentCountToday = sentCountToday,
    lastResetDate = lastResetDate,
    carrierName = carrierName
)

fun SimConfig.toEntity(): SimConfigEntity = SimConfigEntity(
    simSlot = simSlot,
    subscriptionId = subscriptionId,
    dailyLimit = dailyLimit,
    minDelaySec = minDelaySec,
    maxDelaySec = maxDelaySec,
    sentCountToday = sentCountToday,
    lastResetDate = lastResetDate,
    carrierName = carrierName
)

// SendingRule Mappers
fun SendingRuleEntity.toDomain(): SendingRule = SendingRule(
    minDelaySec = minDelaySec,
    maxDelaySec = maxDelaySec,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    phoneColumnName = phoneColumnName
)

fun SendingRule.toEntity(): SendingRuleEntity = SendingRuleEntity(
    id = 1,
    minDelaySec = minDelaySec,
    maxDelaySec = maxDelaySec,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    phoneColumnName = phoneColumnName
)

// LogRecord Mappers
fun SendingLogEntity.toDomain(): LogRecord = LogRecord(
    id = id,
    customerId = customerId,
    customerName = customerName,
    phone = phone,
    messageContent = messageContent,
    simSlot = simSlot,
    timestamp = timestamp,
    status = try {
        LogStatus.valueOf(status)
    } catch (_: Exception) {
        LogStatus.PENDING
    },
    errorMessage = errorMessage
)

fun LogRecord.toEntity(): SendingLogEntity = SendingLogEntity(
    id = id,
    customerId = customerId,
    customerName = customerName,
    phone = phone,
    messageContent = messageContent,
    simSlot = simSlot,
    timestamp = timestamp,
    status = status.name,
    errorMessage = errorMessage
)

// Zalo Mappers
fun com.gmail.nthai.data.local.entity.ZaloRecipientEntity.toDomain(): com.gmail.nthai.domain.model.ZaloRecipient =
    com.gmail.nthai.domain.model.ZaloRecipient(
        id = id,
        name = name,
        phone = phone,
        isZaloFriend = isZaloFriend,
        status = try {
            LogStatus.valueOf(status)
        } catch (_: Exception) {
            LogStatus.PENDING
        },
        isSelected = isSelected,
        note = note,
        lastSentTime = lastSentTime,
        customFieldsJson = customFieldsJson
    )

fun com.gmail.nthai.domain.model.ZaloRecipient.toEntity(): com.gmail.nthai.data.local.entity.ZaloRecipientEntity =
    com.gmail.nthai.data.local.entity.ZaloRecipientEntity(
        id = id,
        name = name,
        phone = phone,
        isZaloFriend = isZaloFriend,
        status = status.name,
        isSelected = isSelected,
        note = note,
        lastSentTime = lastSentTime,
        customFieldsJson = customFieldsJson
    )

fun com.gmail.nthai.data.local.entity.ZaloSendingLogEntity.toDomain(): LogRecord = LogRecord(
    id = id,
    customerId = recipientId,
    customerName = recipientName,
    phone = phone,
    messageContent = messageContent,
    simSlot = 0,
    timestamp = timestamp,
    status = try {
        LogStatus.valueOf(status)
    } catch (_: Exception) {
        LogStatus.PENDING
    },
    errorMessage = errorMessage
)

fun LogRecord.toZaloEntity(): com.gmail.nthai.data.local.entity.ZaloSendingLogEntity =
    com.gmail.nthai.data.local.entity.ZaloSendingLogEntity(
        id = id,
        recipientId = customerId,
        recipientName = customerName,
        phone = phone,
        messageContent = messageContent,
        timestamp = timestamp,
        status = status.name,
        errorMessage = errorMessage
    )

// Blacklist Mappers
fun com.gmail.nthai.data.local.entity.BlacklistEntity.toDomain(): com.gmail.nthai.domain.model.BlacklistItem =
    com.gmail.nthai.domain.model.BlacklistItem(
        id = id,
        phone = phone,
        rawPhone = rawPhone,
        reason = reason,
        createdAt = createdAt
    )

fun com.gmail.nthai.domain.model.BlacklistItem.toEntity(): com.gmail.nthai.data.local.entity.BlacklistEntity =
    com.gmail.nthai.data.local.entity.BlacklistEntity(
        id = id,
        phone = phone,
        rawPhone = rawPhone,
        reason = reason,
        createdAt = createdAt
    )

// CallRecipient Mappers
fun com.gmail.nthai.data.local.entity.CallRecipientEntity.toDomain(): com.gmail.nthai.domain.model.CallRecipient =
    com.gmail.nthai.domain.model.CallRecipient(
        id = id,
        name = name,
        phone = phone,
        status = try {
            LogStatus.valueOf(status)
        } catch (_: Exception) {
            LogStatus.PENDING
        },
        isSelected = isSelected,
        callDurationSeconds = callDurationSeconds,
        note = note,
        lastCallTime = lastCallTime,
        customFieldsJson = customFieldsJson
    )

fun com.gmail.nthai.domain.model.CallRecipient.toEntity(): com.gmail.nthai.data.local.entity.CallRecipientEntity =
    com.gmail.nthai.data.local.entity.CallRecipientEntity(
        id = id,
        name = name,
        phone = phone,
        status = status.name,
        isSelected = isSelected,
        callDurationSeconds = callDurationSeconds,
        note = note,
        lastCallTime = lastCallTime,
        customFieldsJson = customFieldsJson
    )

