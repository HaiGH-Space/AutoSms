package com.gmail.nthai.domain.repository

import com.gmail.nthai.domain.model.SmsTemplate
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {
    fun getAllTemplates(): Flow<List<SmsTemplate>>
    fun getTemplatesByType(type: String): Flow<List<SmsTemplate>>
    fun getSelectedTemplate(): Flow<SmsTemplate?>
    fun getSelectedTemplateByType(type: String): Flow<SmsTemplate?>
    fun getTemplateById(id: Long): Flow<SmsTemplate?>
    suspend fun saveTemplate(template: SmsTemplate): Long
    suspend fun deleteTemplate(id: Long)
    suspend fun setSelectedTemplate(id: Long)
    suspend fun setSelectedTemplateForType(id: Long, type: String)
}
