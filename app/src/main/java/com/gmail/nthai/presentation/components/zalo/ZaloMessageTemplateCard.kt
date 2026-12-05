package com.gmail.nthai.presentation.components.zalo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gmail.nthai.domain.model.SmsTemplate
import com.gmail.nthai.presentation.components.common.AutoSmsCardContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZaloMessageTemplateCard(
    templates: List<SmsTemplate>,
    selectedTemplateId: Long?,
    onSelectTemplate: (SmsTemplate) -> Unit,
    templatePreview: String = "",
    onRefreshPreview: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedTemplate = templates.find { it.id == selectedTemplateId }
        ?: templates.firstOrNull { it.isSelected }
        ?: templates.firstOrNull()

    AutoSmsCardContainer(
        modifier = modifier,
        title = "Mẫu tin nhắn Zalo",
        titleAction = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = null,
                    tint = Color(0xFF0070F3)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Cài đặt -> Mẫu tin nhắn",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0070F3),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        Text(
            text = "Chọn mẫu tin nhắn Zalo cần gửi:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF171717)
        )
        Spacer(modifier = Modifier.height(4.dp))

        if (templates.isNotEmpty()) {
            var isDropdownExpanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = isDropdownExpanded,
                onExpandedChange = { isDropdownExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedTemplate?.title ?: "Chọn mẫu tin nhắn Zalo...",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF171717),
                        unfocusedBorderColor = Color(0xFFEBEBEB),
                        focusedContainerColor = Color(0xFFFFFFFF),
                        unfocusedContainerColor = Color(0xFFFFFFFF)
                    ),
                    shape = RoundedCornerShape(9999.dp),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false },
                    modifier = Modifier.background(Color(0xFFFFFFFF))
                ) {
                    templates.forEach { templateItem ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = templateItem.title,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF171717)
                                        )
                                        if (templateItem.isSelected) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(Mặc định)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF0070F3),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    if (templateItem.content.isNotBlank()) {
                                        Text(
                                            text = templateItem.content,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF666666)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelectTemplate(templateItem)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF5F5F5),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Chưa có mẫu tin Zalo. Vui lòng vào Cài đặt -> Mẫu tin nhắn -> Tab Zalo để tạo mới.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF666666),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AutoSmsCardContainer(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            title = "Xem thử nội dung gửi:",
            titleAction = {
                IconButton(onClick = onRefreshPreview) {
                    Icon(Icons.Default.Refresh, contentDescription = "Thử lại ngẫu nhiên")
                }
            }
        ) {
            Text(
                text = templatePreview.ifBlank { "(Chưa có nội dung mẫu tin để xem thử)" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
