package com.gmail.nthai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gmail.nthai.domain.model.Customer
import com.gmail.nthai.domain.model.SmsTemplate
import com.gmail.nthai.domain.model.ZaloRecipient
import com.gmail.nthai.domain.repository.CustomerRepository
import com.gmail.nthai.domain.repository.TemplateRepository
import com.gmail.nthai.domain.repository.ZaloRepository
import com.gmail.nthai.domain.usecase.ParseSpintaxUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TemplateViewModel @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val parseSpintaxUseCase: ParseSpintaxUseCase,
    customerRepository: CustomerRepository,
    zaloRepository: ZaloRepository
) : ViewModel() {

    private val _allTemplates = MutableStateFlow<List<SmsTemplate>>(emptyList())

    val selectedType = MutableStateFlow("SMS")

    val filteredTemplates: StateFlow<List<SmsTemplate>> = combine(
        _allTemplates,
        selectedType
    ) { list, type ->
        list.filter { it.type.equals(type, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _template = MutableStateFlow(SmsTemplate())
    val template: StateFlow<SmsTemplate> = _template.asStateFlow()

    private val _preview = MutableStateFlow("")
    val preview: StateFlow<String> = _preview.asStateFlow()

    private val smsCustomers: StateFlow<List<Customer>> = customerRepository.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val zaloRecipients: StateFlow<List<ZaloRecipient>> = zaloRepository.observeRecipients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableFields: StateFlow<List<String>> = combine(
        smsCustomers,
        zaloRecipients,
        selectedType
    ) { smsList, zaloList, type ->
        if (type.equals("ZALO", ignoreCase = true)) {
            zaloList.flatMap { it.customFields.keys }
                .distinct()
                .filter { it.isNotBlank() }
        } else {
            smsList.flatMap { it.customFields.keys }
                .distinct()
                .filter { it.isNotBlank() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val sampleSmsCustomer = Customer(
        phone = "0987654321",
        customFields = mapOf(
            "Tên khách hàng" to "Nguyễn Văn A",
            "Mã hợp đồng" to "HD001",
            "Số tiền" to "1500000",
            "Ngày hạn" to "20/10/2025"
        )
    )

    private val sampleZaloCustomer = Customer(
        phone = "0912345678",
        customFields = mapOf(
            "ten_khach" to "Trần Thị Bình",
            "sdt" to "0912345678",
            "Mã đơn" to "MD99",
            "Số tiền" to "500000"
        )
    )

    private val previewCustomerState: StateFlow<Customer> = combine(
        smsCustomers,
        zaloRecipients,
        selectedType
    ) { smsList, zaloList, type ->
        if (type.equals("ZALO", ignoreCase = true)) {
            val zaloRecipient = zaloList.firstOrNull()
            if (zaloRecipient != null) {
                Customer(
                    id = zaloRecipient.id,
                    phone = zaloRecipient.phone,
                    customFields = zaloRecipient.customFields
                )
            } else {
                sampleZaloCustomer
            }
        } else {
            smsList.firstOrNull() ?: sampleSmsCustomer
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = sampleSmsCustomer
    )

    private var isInitialLoaded = false

    init {
        viewModelScope.launch {
            templateRepository.getAllTemplates().collectLatest { list ->
                var currentList = list

                if (currentList.none { it.type.equals("SMS", ignoreCase = true) }) {
                    val defaultSms = SmsTemplate(
                        id = 0,
                        title = "Mẫu tin SMS nhắc nợ",
                        content = "Kính gửi {Tên khách hàng}, hợp đồng {Mã hợp đồng} số tiền {Số tiền} đ hạn {Ngày hạn}. {Xin vui lòng thanh toán|Vui lòng thanh toán sớm}.",
                        isSelected = true,
                        type = "SMS",
                        updatedAt = System.currentTimeMillis()
                    )
                    val newId = templateRepository.saveTemplate(defaultSms)
                    templateRepository.setSelectedTemplateForType(newId, "SMS")
                }

                if (currentList.none { it.type.equals("ZALO", ignoreCase = true) }) {
                    val defaultZalo = SmsTemplate(
                        id = 0,
                        title = "Mẫu tin Zalo ưu đãi",
                        content = "{Xin chào|Chào} {ten_khach}, bên em đang có chương trình ưu đãi tri ân khách hàng. Vui lòng nhắn tin lại để nhận mã giảm giá nhé!",
                        isSelected = true,
                        type = "ZALO",
                        updatedAt = System.currentTimeMillis()
                    )
                    val newId = templateRepository.saveTemplate(defaultZalo)
                    templateRepository.setSelectedTemplateForType(newId, "ZALO")
                }

                _allTemplates.value = currentList

                val currentType = selectedType.value
                val typeTemplates = currentList.filter { it.type.equals(currentType, ignoreCase = true) }

                if (!isInitialLoaded) {
                    isInitialLoaded = true
                    val selected = typeTemplates.firstOrNull { it.isSelected }
                        ?: typeTemplates.firstOrNull()
                        ?: SmsTemplate(type = currentType)
                    _template.value = selected
                    generateRandomPreview()
                } else {
                    val updatedCurrent = typeTemplates.firstOrNull { it.id == _template.value.id }
                    if (updatedCurrent != null && updatedCurrent != _template.value) {
                        _template.value = updatedCurrent
                        generateRandomPreview()
                    }
                }
            }
        }

        viewModelScope.launch {
            combine(template, previewCustomerState) { tmpl, cust ->
                parseSpintaxUseCase(tmpl.content, cust)
            }.collectLatest { generated ->
                _preview.value = generated
            }
        }
    }

    fun selectTemplateType(type: String) {
        if (selectedType.value.equals(type, ignoreCase = true)) return
        selectedType.value = type
        val typeTemplates = _allTemplates.value.filter { it.type.equals(type, ignoreCase = true) }
        val selected = typeTemplates.firstOrNull { it.isSelected }
            ?: typeTemplates.firstOrNull()
            ?: SmsTemplate(title = if (type == "ZALO") "Mẫu tin Zalo mới" else "Mẫu tin SMS mới", type = type)
        _template.value = selected
        generateRandomPreview()
    }

    fun selectTemplateToEdit(selected: SmsTemplate) {
        _template.value = selected
        generateRandomPreview()
    }

    fun createNewTemplate() {
        val currentType = selectedType.value
        val newTemplate = SmsTemplate(
            id = 0,
            title = if (currentType == "ZALO") "Mẫu tin Zalo mới" else "Mẫu tin SMS mới",
            content = "",
            isSelected = false,
            type = currentType,
            updatedAt = System.currentTimeMillis()
        )
        _template.value = newTemplate
        generateRandomPreview()
    }

    fun updateTitle(title: String) {
        _template.value = _template.value.copy(title = title)
    }

    fun updateContent(content: String) {
        _template.value = _template.value.copy(content = content)
        generateRandomPreview()
    }

    fun generateRandomPreview() {
        _preview.value = parseSpintaxUseCase(_template.value.content, previewCustomerState.value)
    }

    fun saveTemplate(onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val isNew = _template.value.id == 0L
            val currentType = selectedType.value
            val toSave = _template.value.copy(
                type = currentType,
                updatedAt = System.currentTimeMillis()
            )
            val savedId = templateRepository.saveTemplate(toSave)

            val updatedTemplate = toSave.copy(id = savedId)
            _template.value = updatedTemplate

            val typeTemplates = _allTemplates.value.filter { it.type.equals(currentType, ignoreCase = true) }
            if (isNew || typeTemplates.none { it.isSelected }) {
                templateRepository.setSelectedTemplateForType(savedId, currentType)
            }

            onSaved(if (isNew) "Đã tạo và lưu mẫu tin mới!" else "Đã cập nhật mẫu tin nhắn!")
        }
    }

    fun saveAsNewTemplate(onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val currentType = selectedType.value
            val newTitle = if (_template.value.title.endsWith("(Bản sao)")) {
                _template.value.title
            } else {
                "${_template.value.title} (Bản sao)"
            }
            val newTemplate = _template.value.copy(
                id = 0,
                title = newTitle,
                isSelected = false,
                type = currentType,
                updatedAt = System.currentTimeMillis()
            )
            val newId = templateRepository.saveTemplate(newTemplate)
            _template.value = newTemplate.copy(id = newId)
            onSaved("Đã lưu thành mẫu tin mới!")
        }
    }

    fun setSelectedTemplate(id: Long, onSelected: () -> Unit = {}) {
        viewModelScope.launch {
            val currentType = selectedType.value
            templateRepository.setSelectedTemplateForType(id, currentType)
            _template.value = _template.value.copy(isSelected = true)
            onSelected()
        }
    }

    fun deleteTemplate(id: Long, onDelete: () -> Unit = {}) {
        viewModelScope.launch {
            val currentType = selectedType.value
            templateRepository.deleteTemplate(id)
            val remaining = _allTemplates.value.filter { it.id != id && it.type.equals(currentType, ignoreCase = true) }
            if (remaining.isNotEmpty()) {
                val nextSelected = remaining.firstOrNull { it.isSelected } ?: remaining.first()
                _template.value = nextSelected
                if (!remaining.any { it.isSelected }) {
                    templateRepository.setSelectedTemplateForType(nextSelected.id, currentType)
                }
            } else {
                createNewTemplate()
            }
            onDelete()
        }
    }
}
