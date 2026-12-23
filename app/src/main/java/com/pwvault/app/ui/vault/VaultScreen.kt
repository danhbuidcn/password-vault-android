package com.pwvault.app.ui.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pwvault.app.R
import com.pwvault.app.domain.Tag
import com.pwvault.app.domain.VaultItem
import com.pwvault.app.domain.VaultItemType
import com.pwvault.app.ui.export.ExportScreen
import com.pwvault.app.ui.export.ExportUiState
import com.pwvault.app.ui.export.ExportViewModel
import com.pwvault.app.ui.settings.SettingsScreen
import com.pwvault.app.ui.settings.SettingsViewModel
import com.pwvault.app.ui.theme.PwVaultChrome
import com.pwvault.app.ui.theme.tagColor
import com.pwvault.app.ui.unlock.PinSetupDialog
import com.pwvault.app.ui.unlock.UnlockUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultScreen(
    state: UnlockUiState.Unlocked,
    canSetupBiometric: Boolean,
    onSetupPin: (pin: CharArray, confirm: CharArray) -> Unit,
    onSetupBiometric: () -> Unit,
    onDisableBiometric: () -> Unit,
    viewModel: VaultViewModel,
    tagViewModel: TagViewModel,
    exportViewModel: ExportViewModel,
    importViewModel: ImportViewModel,
    settingsViewModel: SettingsViewModel,
    onVerifyPin: suspend (CharArray) -> Boolean,
    onAuthenticateBiometricExport: () -> Unit,
    onPickExportDestination: (String) -> Unit,
    onPickImportSource: () -> Unit,
    onDownloadTemplateCsv: () -> Unit,
    onDownloadTemplateXlsx: () -> Unit,
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showTagManager by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Close the dialog only once setup actually succeeds, so validation errors stay visible
    // instead of the dialog closing itself away on every confirm tap. Busy is only ever set on the
    // valid path, so busy going true → false means the PIN was saved (set or changed).
    var wasPinSetupBusy by remember { mutableStateOf(false) }
    LaunchedEffect(state.pinSetupBusy) {
        if (wasPinSetupBusy && !state.pinSetupBusy) showPinDialog = false
        wasPinSetupBusy = state.pinSetupBusy
    }

    // Runs once per unlock session — VaultScreen only enters composition while Unlocked, and the
    // vault database is only open then (see VaultViewModel.startObservingItems doc).
    LaunchedEffect(Unit) {
        viewModel.startObservingItems()
    }

    val exportState = exportViewModel.state.collectAsState().value
    val importState = importViewModel.state.collectAsState().value

    // A plain if/else chain (not early `return`s) so the trailing PinSetupDialog check below is
    // always reached regardless of which branch renders — PIN setup can now be triggered from
    // SettingsScreen, not just the main list, so skipping past it would silently hide the dialog.
    when {
        showSettings ->
            SettingsScreen(
                unlockedState = state,
                canSetupBiometric = canSetupBiometric,
                onSetupPin = { showPinDialog = true },
                onSetupBiometric = onSetupBiometric,
                onDisableBiometric = onDisableBiometric,
                onManageTags = {
                    showSettings = false
                    showTagManager = true
                },
                onExport = {
                    showSettings = false
                    exportViewModel.open()
                },
                onImport = {
                    showSettings = false
                    onPickImportSource()
                },
                onDownloadTemplateCsv = onDownloadTemplateCsv,
                onDownloadTemplateXlsx = onDownloadTemplateXlsx,
                viewModel = settingsViewModel,
                onBack = { showSettings = false },
            )
        showTagManager -> TagManagerScreen(viewModel = tagViewModel, onBack = { showTagManager = false })
        exportState != ExportUiState.Closed ->
            ExportScreen(
                state = exportState,
                hasBiometric = state.hasBiometric,
                onAuthenticateBiometric = onAuthenticateBiometricExport,
                onSubmitPin = { pin -> exportViewModel.submitPin(pin, onVerifyPin) },
                onPickDestination = onPickExportDestination,
                onClose = exportViewModel::close,
            )
        importState != ImportUiState.Closed ->
            ImportScreen(
                state = importState,
                onToggleHeaderRow = importViewModel::toggleHeaderRow,
                onNameColumnChange = importViewModel::updateNameColumn,
                onUsernameColumnChange = importViewModel::updateUsernameColumn,
                onPasswordColumnChange = importViewModel::updatePasswordColumn,
                onUrlColumnChange = importViewModel::updateUrlColumn,
                onNoteColumnChange = importViewModel::updateNoteColumn,
                onContinueMapping = importViewModel::confirmMapping,
                onConfirmImport = importViewModel::confirmImport,
                onRetry = {
                    importViewModel.close()
                    onPickImportSource()
                },
                onClose = importViewModel::close,
            )
        else ->
            when (val vaultState = viewModel.state.collectAsState().value) {
                is VaultUiState.ItemList ->
                    VaultItemListScreen(
                        vaultItems = vaultState.items,
                        searchQuery = vaultState.searchQuery,
                        availableTags = vaultState.availableTags,
                        selectedTagFilterIds = vaultState.selectedTagFilterIds,
                        onAddItem = viewModel::openAddForm,
                        onOpenItem = viewModel::openDetail,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onToggleTagFilter = viewModel::toggleTagFilter,
                        onClearTagFilter = viewModel::clearTagFilter,
                        onOpenSettings = { showSettings = true },
                    )
                is VaultUiState.ItemDetail ->
                    VaultItemDetailScreen(
                        state = vaultState,
                        onBack = viewModel::backToList,
                        onEdit = { viewModel.openEditForm(vaultState.item) },
                        onDelete = { viewModel.openDeleteConfirm(vaultState.item) },
                        onTogglePasswordVisible = viewModel::togglePasswordVisible,
                        onCopyPassword = viewModel::copyPassword,
                    )
                is VaultUiState.ItemForm ->
                    VaultItemFormScreen(
                        state = vaultState,
                        onSave = viewModel::save,
                        onCancel = viewModel::backToList,
                        onToggleTag = viewModel::toggleTagSelected,
                    )
                is VaultUiState.DeleteConfirm ->
                    AlertDialog(
                        onDismissRequest = viewModel::cancelDeleteConfirm,
                        title = { Text(stringResource(R.string.vault_delete_confirm_title)) },
                        text = { Text(stringResource(R.string.vault_delete_confirm_message, vaultState.item.name)) },
                        confirmButton = {
                            TextButton(onClick = viewModel::confirmDelete) {
                                Text(stringResource(R.string.vault_delete_button))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = viewModel::cancelDeleteConfirm) {
                                Text(stringResource(R.string.vault_cancel_button))
                            }
                        },
                    )
            }
    }

    PinSetupDialogHost(
        state = state,
        requested = showPinDialog,
        onSetupPin = onSetupPin,
        onDismiss = { showPinDialog = false },
    )
}

/** No PIN yet = right after a legacy master-password unlock or "Forgot PIN" — PIN setup is then forced. */
@Composable
private fun PinSetupDialogHost(
    state: UnlockUiState.Unlocked,
    requested: Boolean,
    onSetupPin: (pin: CharArray, confirm: CharArray) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!requested && state.hasPin) return
    PinSetupDialog(
        error = state.pinSetupError,
        busy = state.pinSetupBusy,
        onConfirm = onSetupPin,
        onDismiss = onDismiss.takeIf { state.hasPin },
    )
}

private val listUpdatedFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultItemListScreen(
    vaultItems: List<VaultItem>,
    searchQuery: String,
    availableTags: List<Tag>,
    selectedTagFilterIds: Set<Long>,
    onAddItem: () -> Unit,
    onOpenItem: (VaultItem) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleTagFilter: (Long) -> Unit,
    onClearTagFilter: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings_cd),
                            tint = PwVaultChrome.Accent,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = PwVaultChrome.Background,
                        titleContentColor = PwVaultChrome.Content,
                    ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddItem, shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.vault_add_item_cd))
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(stringResource(R.string.search_placeholder)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.search_clear_cd))
                        }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (availableTags.isNotEmpty()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    FilterChip(
                        selected = selectedTagFilterIds.isEmpty(),
                        onClick = onClearTagFilter,
                        label = { Text(stringResource(R.string.vault_filter_all_label)) },
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    availableTags.forEach { tag ->
                        FilterChip(
                            selected = tag.id in selectedTagFilterIds,
                            onClick = { onToggleTagFilter(tag.id) },
                            label = { Text(tag.name) },
                            leadingIcon = { TagColorDot(tag.id) },
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                }
            }

            if (vaultItems.isEmpty()) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (searchQuery.isNotBlank()) {
                                        R.string.vault_no_results_state
                                    } else {
                                        R.string.vault_empty_state
                                    },
                                ),
                        )
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    items(vaultItems, key = { it.id }) { item ->
                        VaultItemCard(
                            item = item,
                            onClick = { onOpenItem(item) },
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

// Reserves room for the widest case (3 corner dots) so name/username always ellipsize before the
// dot cluster, regardless of how many tags this particular item has — no per-item layout shift.
private val CARD_TAG_DOT_NAME_RESERVE = 58.dp
private val CARD_TAG_DOT_INSET = 12.dp
private val CARD_TAG_DOT_GAP = 6.dp
private val CARD_TAG_DOT_SIZE = 14.dp
private val CARD_TAG_DOT_RING = 2.dp

/** Corner tag marker for the list card — a bigger dot than [TagColorDot] with a card-color ring so
 * it reads clearly against the card background instead of blending into it. */
@Composable
private fun CardTagDot(tagId: Long) {
    Box(
        modifier =
            Modifier
                .size(CARD_TAG_DOT_SIZE)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(CARD_TAG_DOT_RING)
                .clip(CircleShape)
                .background(tagColor(tagId)),
    )
}

@Composable
private fun VaultItemCard(
    item: VaultItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Box {
            if (item.tags.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(CARD_TAG_DOT_GAP),
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = CARD_TAG_DOT_INSET, end = CARD_TAG_DOT_INSET),
                ) {
                    item.tags.forEach { tag -> CardTagDot(tagId = tag.id) }
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    val isNote = item.type == VaultItemType.NOTE
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                    ) {
                        Icon(
                            imageVector = if (isNote) Icons.Filled.Description else Icons.Filled.Person,
                            contentDescription =
                                stringResource(if (isNote) R.string.item_type_note else R.string.item_type_login),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(9.dp).size(18.dp),
                        )
                    }
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .padding(
                                    start = 12.dp,
                                    end = if (item.tags.isNotEmpty()) CARD_TAG_DOT_NAME_RESERVE else 0.dp,
                                ),
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (item.username.isNotEmpty()) {
                            Text(
                                text = item.username,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            )
                        }
                    }
                }
                if (item.type == VaultItemType.LOGIN) {
                    var passwordVisible by remember { mutableStateOf(false) }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (passwordVisible) item.password else "•".repeat(item.password.length),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(20.dp)) {
                            Icon(
                                imageVector =
                                    if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription =
                                    stringResource(
                                        if (passwordVisible) R.string.password_hide_cd else R.string.password_show_cd,
                                    ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                val updatedText = listUpdatedFormat.format(Date(item.updatedAt))
                Text(
                    text = stringResource(R.string.vault_last_updated_label, updatedText),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}
