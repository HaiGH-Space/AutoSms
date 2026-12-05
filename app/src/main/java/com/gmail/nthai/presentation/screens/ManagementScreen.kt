package com.gmail.nthai.presentation.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gmail.nthai.presentation.components.autocall.CallConfigTab
import com.gmail.nthai.presentation.components.zalo.ZaloConfigTab
import com.gmail.nthai.presentation.viewmodel.ZaloViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gmail.nthai.presentation.components.common.AutoSmsTopAppBar
import com.gmail.nthai.presentation.components.config.AppUpdateTab
import com.gmail.nthai.presentation.components.config.BlacklistTab
import com.gmail.nthai.presentation.components.config.RuleAndUpdateTab
import com.gmail.nthai.presentation.components.config.SimManagementTab
import com.gmail.nthai.presentation.viewmodel.ConfigViewModel
import com.gmail.nthai.presentation.viewmodel.UpdateViewModel

private enum class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    TEMPLATES("Mẫu tin nhắn & Spintax", "Soạn và quản lý mẫu tin nhắn tự động", Icons.Outlined.Sms),
    REPORTS("Báo cáo gửi & Xuất Excel", "Thống kê lịch sử gửi và xuất file", Icons.Outlined.Assessment),
    SIM_LIMITS("Hạn mức SIM", "Quản lý giới hạn gửi cho 2 khe SIM", Icons.Outlined.SimCard),
    RULES_UPDATE("Quy tắc gửi", "Khoảng nghỉ, khung giờ hoạt động & cột SĐT", Icons.Outlined.Settings),
    BLACKLIST("Danh sách đen & Chặn số", "Quản lý các số điện thoại bị chặn", Icons.Outlined.Block),
    ZALO_CONFIG("Cấu hình gửi Zalo", "Mẫu tin nhắn, thời gian nghỉ & quyền Trợ năng", Icons.AutoMirrored.Outlined.Chat),
    CALL_CONFIG("Cấu hình tự động gọi", "Chọn SIM, thời gian nghỉ & quyền gọi điện", Icons.Outlined.Phone),
    APP_UPDATE("Cập nhật ứng dụng", "Kiểm tra phiên bản mới & cập nhật", Icons.Outlined.SystemUpdate),
    ABOUT_APP("Thông tin ứng dụng", "Phiên bản và thông tin về AutoSms", Icons.Outlined.Info)
}

@Composable
fun ManagementScreen(
    initialTab: Int = -1,
    initialSection: String? = null,
    onNavigateToAutoZalo: () -> Unit = {},
    onNavigateToAutoCall: () -> Unit = {},
    onBack: () -> Unit = {},
    configViewModel: ConfigViewModel = hiltViewModel(),
    updateViewModel: UpdateViewModel = hiltViewModel(),
    zaloViewModel: ZaloViewModel = hiltViewModel(),
    autoCallViewModel: AutoCallViewModel = hiltViewModel()
) {
    var selectedSection by rememberSaveable {
        mutableStateOf(
            SettingsSection.entries.firstOrNull { it.name == initialSection }
                ?: if (initialTab in SettingsSection.entries.indices) {
                    SettingsSection.entries[initialTab]
                } else {
                    null
                }
        )
    }

    LaunchedEffect(initialSection) {
        selectedSection = SettingsSection.entries.firstOrNull { it.name == initialSection }
    }

    val handleBack = {
        if (initialSection != null) {
            onBack()
        } else if (selectedSection != null) {
            selectedSection = null
        } else {
            onBack()
        }
    }

    BackHandler(enabled = initialSection != null || selectedSection != null) {
        handleBack()
    }

    Scaffold(
        topBar = {
            if (selectedSection != null) {
                AutoSmsTopAppBar(
                    title = selectedSection!!.title,
                    navigationIcon = {
                        IconButton(onClick = handleBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = Color(0xFF171717)
                            )
                        }
                    }
                )
            } else {
                AutoSmsTopAppBar(
                    title = "Cài đặt"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFAFAFA))
        ) {
            when (selectedSection) {
                null -> SettingsMenuList(
                    onSelectSection = { selectedSection = it }
                )
                SettingsSection.TEMPLATES -> TemplateEditorScreen(showTopBar = false)
                SettingsSection.REPORTS -> ReportScreen(showTopBar = false)
                SettingsSection.SIM_LIMITS -> SimManagementTab(viewModel = configViewModel, showTopBar = false)
                SettingsSection.RULES_UPDATE -> RuleAndUpdateTab(
                    viewModel = configViewModel,
                    updateViewModel = updateViewModel,
                    showTopBar = false
                )
                SettingsSection.BLACKLIST -> BlacklistTab()
                SettingsSection.ZALO_CONFIG -> ZaloConfigSection(
                    viewModel = zaloViewModel,
                    onNavigateToAutoZalo = onNavigateToAutoZalo
                )
                SettingsSection.CALL_CONFIG -> CallConfigSection(
                    viewModel = autoCallViewModel,
                    onNavigateToAutoCall = onNavigateToAutoCall
                )
                SettingsSection.APP_UPDATE -> AppUpdateTab(updateViewModel = updateViewModel)
                SettingsSection.ABOUT_APP -> AboutAppTab(
                    versionName = updateViewModel.getCurrentVersionName(),
                    versionCode = updateViewModel.getCurrentVersionCode()
                )
            }
        }
    }
}

@Composable
private fun SettingsMenuList(
    onSelectSection: (SettingsSection) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SettingsGroup(
            title = "Nội dung & Báo cáo",
            items = listOf(SettingsSection.TEMPLATES, SettingsSection.REPORTS),
            onSelectSection = onSelectSection
        )
        SettingsGroup(
            title = "Hệ thống & An toàn",
            items = listOf(
                SettingsSection.SIM_LIMITS,
                SettingsSection.RULES_UPDATE,
                SettingsSection.BLACKLIST
            ),
            onSelectSection = onSelectSection
        )
        SettingsGroup(
            title = "Zalo & Tự động gọi",
            items = listOf(
                SettingsSection.ZALO_CONFIG,
                SettingsSection.CALL_CONFIG
            ),
            onSelectSection = onSelectSection
        )
        SettingsGroup(
            title = "Ứng dụng",
            items = listOf(
                SettingsSection.APP_UPDATE,
                SettingsSection.ABOUT_APP
            ),
            onSelectSection = onSelectSection
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    items: List<SettingsSection>,
    onSelectSection: (SettingsSection) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF666666),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(12.dp))
        ) {
            items.forEachIndexed { index, item ->
                SettingsMenuItem(
                    section = item,
                    onClick = { onSelectSection(item) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        color = Color(0xFFF0F0F0),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsMenuItem(
    section: SettingsSection,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = section.icon,
            contentDescription = null,
            tint = Color(0xFF171717),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF171717)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = section.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF888888)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFFAAAAAA),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun AboutAppTab(
    versionName: String,
    versionCode: Int
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFEBEBEB), RoundedCornerShape(16.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF2F2F2)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFF171717),
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = "AutoSms",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF171717)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .background(Color(0xFFF5F5F5))
                    .border(1.dp, Color(0xFFE5E5E5), RoundedCornerShape(9999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Phiên bản v$versionName (Build $versionCode)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF444444)
                )
            }

            Text(
                text = "Ứng dụng hỗ trợ gửi SMS, Zalo và gọi tự động theo danh sách khách hàng.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ZaloConfigSection(
    viewModel: ZaloViewModel,
    onNavigateToAutoZalo: () -> Unit
) {
    val context = LocalContext.current
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val selectedTemplateId by viewModel.selectedTemplateId.collectAsState()
    val templatePreview by viewModel.templatePreview.collectAsState()
    val delayRange by viewModel.delayRange.collectAsState()
    val autoAddFriend by viewModel.autoAddFriend.collectAsState()
    val sendOnlyIfUnsent by viewModel.sendOnlyIfUnsent.collectAsState()
    val isLowSpecDevice by viewModel.isLowSpecDevice.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.checkAccessibilityStatus(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkAccessibilityStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAccessibilitySettings = {
        try {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Không thể mở Cài đặt Trợ năng: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.prepareExcelImportWithUri(context, uri) { err ->
                Toast.makeText(context, "Lỗi đọc tiêu đề Excel Zalo: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    ZaloConfigTab(
        isAccessibilityEnabled = isAccessibilityEnabled,
        templates = templates,
        selectedTemplateId = selectedTemplateId,
        onSelectTemplate = { viewModel.selectTemplate(it) },
        templatePreview = templatePreview,
        onRefreshPreview = { viewModel.generateZaloPreview() },
        delayRange = delayRange,
        onDelayRangeChange = { viewModel.delayRange.value = it },
        autoAddFriend = autoAddFriend,
        onAutoAddFriendChange = { viewModel.autoAddFriend.value = it },
        sendOnlyIfUnsent = sendOnlyIfUnsent,
        onSendOnlyIfUnsentChange = { viewModel.sendOnlyIfUnsent.value = it },
        isLowSpecDevice = isLowSpecDevice,
        onIsLowSpecDeviceChange = { viewModel.isLowSpecDevice.value = it },
        onStartSending = {
            if (!isAccessibilityEnabled) {
                Toast.makeText(
                    context,
                    "Vui lòng cấp quyền Trợ năng Zalo trước khi bắt đầu gửi tin!",
                    Toast.LENGTH_LONG
                ).show()
                openAccessibilitySettings()
            } else {
                viewModel.startCampaign()
                Toast.makeText(
                    context,
                    "Đã khởi chạy chiến dịch gửi Zalo tự động!",
                    Toast.LENGTH_SHORT
                ).show()
                onNavigateToAutoZalo()
            }
        },
        onNextToRecipients = onNavigateToAutoZalo,
        onImportExcel = {
            filePickerLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        },
        onOpenAccessibilitySettings = openAccessibilitySettings
    )
}

@Composable
private fun CallConfigSection(
    viewModel: AutoCallViewModel,
    onNavigateToAutoCall: () -> Unit
) {
    val context = LocalContext.current
    val recipients by viewModel.recipients.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val delaySeconds by viewModel.delaySeconds.collectAsState()
    val simConfigs by viewModel.simConfigs.collectAsState()
    val selectedSimSlot by viewModel.selectedSimSlot.collectAsState()

    var hasCallPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasOverlayPermission by remember {
        mutableStateOf(Settings.canDrawOverlays(context))
    }

    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        hasCallPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        hasOverlayPermission = Settings.canDrawOverlays(context)
        onPauseOrDispose {}
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val callGranted = permissions[Manifest.permission.CALL_PHONE] ?: false
        val stateGranted = permissions[Manifest.permission.READ_PHONE_STATE] ?: false
        val logGranted = permissions[Manifest.permission.READ_CALL_LOG] ?: false
        hasCallPermission = callGranted && stateGranted && logGranted
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.prepareExcelImportWithUri(context, it) { err ->
                Toast.makeText(context, "Lỗi đọc tiêu đề Excel: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    CallConfigTab(
        hasCallPermission = hasCallPermission,
        onRequestPermission = {
            try {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.CALL_PHONE,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.READ_CALL_LOG
                    )
                )
            } catch (_: Exception) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
        },
        hasOverlayPermission = hasOverlayPermission,
        onRequestOverlayPermission = {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        },
        delaySeconds = delaySeconds,
        onDelayChange = viewModel::updateDelay,
        selectedSimSlot = selectedSimSlot,
        onSimSlotChange = viewModel::updateSimSlot,
        simConfigs = simConfigs,
        totalRecipientsCount = recipients.size,
        selectedRecipientsCount = stats.selectedCount,
        onNextToRecipients = onNavigateToAutoCall,
        onImportExcel = {
            filePickerLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        }
    )
}
