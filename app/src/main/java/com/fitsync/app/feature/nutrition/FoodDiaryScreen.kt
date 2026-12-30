package com.fitsync.app.feature.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitsync.app.R
import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FoodLog
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FoodDiaryScreen(
    uid: String,
    dailyProteinTargetGrams: Int,
    viewModel: FoodDiaryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uid, dailyProteinTargetGrams) {
        viewModel.load(uid, dailyProteinTargetGrams)
    }
    FoodDiaryContent(
        state = state,
        onPreviousDay = viewModel::showPreviousDay,
        onNextDay = viewModel::showNextDay,
        onFoodNameChanged = viewModel::onFoodNameChanged,
        onQuantityChanged = viewModel::onQuantityChanged,
        onServingUnitChanged = viewModel::onServingUnitChanged,
        onProteinPerServingChanged = viewModel::onProteinPerServingChanged,
        onSaveEntry = viewModel::saveEntry,
        onCancelEditing = viewModel::cancelEditing,
        onEditEntry = viewModel::editEntry,
        onRequestDelete = viewModel::requestDelete,
        onCancelDelete = viewModel::cancelDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onRetry = viewModel::retryLoad,
        onNewFavourite = viewModel::showNewFavouriteEditor,
        onEditFavourite = viewModel::editFavourite,
        onCancelFavouriteEditor = viewModel::cancelFavouriteEditor,
        onFavouriteNameChanged = viewModel::onFavouriteNameChanged,
        onFavouriteDefaultQuantityChanged = viewModel::onFavouriteDefaultQuantityChanged,
        onFavouriteServingUnitChanged = viewModel::onFavouriteServingUnitChanged,
        onFavouriteProteinChanged = viewModel::onFavouriteProteinChanged,
        onFavouritePresetQuantityChanged = viewModel::onFavouritePresetQuantityChanged,
        onAddFavouritePreset = viewModel::addFavouritePreset,
        onRemoveFavouritePreset = viewModel::removeFavouritePreset,
        onSaveFavourite = viewModel::saveFavourite,
        onRequestDeleteFavourite = viewModel::requestDeleteFavourite,
        onCancelDeleteFavourite = viewModel::cancelDeleteFavourite,
        onConfirmDeleteFavourite = viewModel::confirmDeleteFavourite,
        onQuickAddFavourite = viewModel::quickAddFavourite,
        onAdjustFavourite = viewModel::adjustFavourite,
    )
}

@Composable
internal fun FoodDiaryContent(
    state: FoodDiaryUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onFoodNameChanged: (String) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onServingUnitChanged: (String) -> Unit,
    onProteinPerServingChanged: (String) -> Unit,
    onSaveEntry: () -> Unit,
    onCancelEditing: () -> Unit,
    onEditEntry: (FoodLog) -> Unit,
    onRequestDelete: (String) -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onRetry: () -> Unit,
    onNewFavourite: () -> Unit = {},
    onEditFavourite: (FavouriteFood) -> Unit = {},
    onCancelFavouriteEditor: () -> Unit = {},
    onFavouriteNameChanged: (String) -> Unit = {},
    onFavouriteDefaultQuantityChanged: (String) -> Unit = {},
    onFavouriteServingUnitChanged: (String) -> Unit = {},
    onFavouriteProteinChanged: (String) -> Unit = {},
    onFavouritePresetQuantityChanged: (String) -> Unit = {},
    onAddFavouritePreset: () -> Unit = {},
    onRemoveFavouritePreset: (String) -> Unit = {},
    onSaveFavourite: () -> Unit = {},
    onRequestDeleteFavourite: (String) -> Unit = {},
    onCancelDeleteFavourite: () -> Unit = {},
    onConfirmDeleteFavourite: () -> Unit = {},
    onQuickAddFavourite: (FavouriteFood, Double) -> Unit = { _, _ -> },
    onAdjustFavourite: (FavouriteFood, Double) -> Unit = { _, _ -> },
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.nutrition_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        ProteinSummaryCard(state = state)
        DateSelector(
            date = state.selectedDate,
            canGoForward = state.selectedDate.isBefore(LocalDate.now()),
            onPreviousDay = onPreviousDay,
            onNextDay = onNextDay,
        )
        FavouriteFoodSection(
            state = state,
            onNewFavourite = onNewFavourite,
            onEditFavourite = onEditFavourite,
            onCancelEditor = onCancelFavouriteEditor,
            onNameChanged = onFavouriteNameChanged,
            onDefaultQuantityChanged = onFavouriteDefaultQuantityChanged,
            onServingUnitChanged = onFavouriteServingUnitChanged,
            onProteinChanged = onFavouriteProteinChanged,
            onPresetQuantityChanged = onFavouritePresetQuantityChanged,
            onAddPreset = onAddFavouritePreset,
            onRemovePreset = onRemoveFavouritePreset,
            onSave = onSaveFavourite,
            onRequestDelete = onRequestDeleteFavourite,
            onRetry = onRetry,
            onQuickAdd = onQuickAddFavourite,
            onAdjust = onAdjustFavourite,
        )
        state.loadError?.let { error ->
            ErrorPanel(error = error, onRetry = onRetry)
        }
        if (state.isLoading && state.entries.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (state.loadError == null) {
            FoodLogList(
                state = state,
                onEditEntry = onEditEntry,
                onRequestDelete = onRequestDelete,
            )
        }
        FoodLogEditor(
            state = state,
            onFoodNameChanged = onFoodNameChanged,
            onQuantityChanged = onQuantityChanged,
            onServingUnitChanged = onServingUnitChanged,
            onProteinPerServingChanged = onProteinPerServingChanged,
            onSaveEntry = onSaveEntry,
            onCancelEditing = onCancelEditing,
        )
    }

    state.pendingDeleteLogId?.let {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = { Text(stringResource(R.string.nutrition_delete_title)) },
            text = { Text(stringResource(R.string.nutrition_delete_confirmation)) },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text(stringResource(R.string.nutrition_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDelete) {
                    Text(stringResource(R.string.nutrition_cancel))
                }
            },
        )
    }
    state.pendingDeleteFavouriteId?.let { favouriteId ->
        val favouriteName = state.favouriteFoods.firstOrNull { it.id == favouriteId }?.name.orEmpty()
        AlertDialog(
            onDismissRequest = onCancelDeleteFavourite,
            title = { Text(stringResource(R.string.nutrition_favourite_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.nutrition_favourite_delete_confirmation,
                        favouriteName,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteFavourite) {
                    Text(stringResource(R.string.nutrition_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDeleteFavourite) {
                    Text(stringResource(R.string.nutrition_cancel))
                }
            },
        )
    }
}

@Composable
private fun FavouriteFoodSection(
    state: FoodDiaryUiState,
    onNewFavourite: () -> Unit,
    onEditFavourite: (FavouriteFood) -> Unit,
    onCancelEditor: () -> Unit,
    onNameChanged: (String) -> Unit,
    onDefaultQuantityChanged: (String) -> Unit,
    onServingUnitChanged: (String) -> Unit,
    onProteinChanged: (String) -> Unit,
    onPresetQuantityChanged: (String) -> Unit,
    onAddPreset: () -> Unit,
    onRemovePreset: (String) -> Unit,
    onSave: () -> Unit,
    onRequestDelete: (String) -> Unit,
    onRetry: () -> Unit,
    onQuickAdd: (FavouriteFood, Double) -> Unit,
    onAdjust: (FavouriteFood, Double) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(R.string.nutrition_favourites_title),
                style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = onNewFavourite, enabled = !state.isSavingFavourite) {
                Text(stringResource(R.string.nutrition_favourite_add))
            }
        }
        Text(
            stringResource(R.string.nutrition_favourites_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.favouriteLoadError?.let { error ->
            ErrorText(stringResource(error.toStringResource()))
            OutlinedButton(onClick = onRetry) {
                Text(stringResource(R.string.nutrition_retry))
            }
        }
        if (state.isFavouriteEditorVisible) {
            FavouriteFoodEditor(
                state = state,
                onNameChanged = onNameChanged,
                onDefaultQuantityChanged = onDefaultQuantityChanged,
                onServingUnitChanged = onServingUnitChanged,
                onProteinChanged = onProteinChanged,
                onPresetQuantityChanged = onPresetQuantityChanged,
                onAddPreset = onAddPreset,
                onRemovePreset = onRemovePreset,
                onSave = onSave,
                onCancel = onCancelEditor,
            )
        }
        if (state.isLoadingFavourites && state.favouriteFoods.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        if (state.favouriteFoods.isEmpty() && !state.isLoadingFavourites &&
            state.favouriteLoadError == null
        ) {
            Text(
                stringResource(R.string.nutrition_favourites_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        state.favouriteFoods.forEach { favourite ->
            FavouriteFoodCard(
                favourite = favourite,
                isBusy = state.isSaving || state.deletingFavouriteId == favourite.id,
                onQuickAdd = onQuickAdd,
                onAdjust = onAdjust,
                onEdit = { onEditFavourite(favourite) },
                onDelete = { onRequestDelete(favourite.id) },
            )
        }
        state.favouriteActionError?.let {
            ErrorText(stringResource(it.toStringResource()))
        }
        state.favouriteStatusMessage?.let { message ->
            Text(
                stringResource(
                    when (message) {
                        FoodDiaryFavouriteStatusMessage.SAVED ->
                            R.string.nutrition_favourite_saved
                        FoodDiaryFavouriteStatusMessage.DELETED ->
                            R.string.nutrition_favourite_deleted
                        FoodDiaryFavouriteStatusMessage.ADDED_TO_DIARY ->
                            R.string.nutrition_favourite_quick_added
                    },
                ),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun FavouriteFoodCard(
    favourite: FavouriteFood,
    isBusy: Boolean,
    onQuickAdd: (FavouriteFood, Double) -> Unit,
    onAdjust: (FavouriteFood, Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(favourite.name, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    R.string.nutrition_favourite_serving_summary,
                    formatQuantity(favourite.defaultQuantity, locale),
                    favourite.servingUnit,
                    formatGrams(favourite.proteinPerServingGrams, locale),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onQuickAdd(favourite, favourite.defaultQuantity) },
                    enabled = !isBusy,
                ) {
                    Text(stringResource(R.string.nutrition_favourite_quick_add))
                }
                OutlinedButton(
                    onClick = { onAdjust(favourite, favourite.defaultQuantity) },
                    enabled = !isBusy,
                ) {
                    Text(stringResource(R.string.nutrition_favourite_adjust))
                }
            }
            favourite.servingPresets.forEach { preset ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(
                            R.string.nutrition_favourite_preset_label,
                            preset.label,
                            favourite.servingUnit,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = { onQuickAdd(favourite, preset.quantity) },
                            enabled = !isBusy,
                        ) {
                            Text(stringResource(R.string.nutrition_favourite_quick_add))
                        }
                        TextButton(
                            onClick = { onAdjust(favourite, preset.quantity) },
                            enabled = !isBusy,
                        ) {
                            Text(stringResource(R.string.nutrition_favourite_adjust))
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit, enabled = !isBusy) {
                    Text(stringResource(R.string.nutrition_edit))
                }
                TextButton(onClick = onDelete, enabled = !isBusy) {
                    Text(stringResource(R.string.nutrition_delete))
                }
            }
        }
    }
}

@Composable
private fun FavouriteFoodEditor(
    state: FoodDiaryUiState,
    onNameChanged: (String) -> Unit,
    onDefaultQuantityChanged: (String) -> Unit,
    onServingUnitChanged: (String) -> Unit,
    onProteinChanged: (String) -> Unit,
    onPresetQuantityChanged: (String) -> Unit,
    onAddPreset: () -> Unit,
    onRemovePreset: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(
                    if (state.editingFavouriteId == null) R.string.nutrition_favourite_new_title
                    else R.string.nutrition_favourite_edit_title,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = state.favouriteName,
                onValueChange = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_food_name)) },
                singleLine = true,
                enabled = !state.isSavingFavourite,
            )
            OutlinedTextField(
                value = state.favouriteDefaultQuantity,
                onValueChange = onDefaultQuantityChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_favourite_default_quantity)) },
                singleLine = true,
                enabled = !state.isSavingFavourite,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                value = state.favouriteServingUnit,
                onValueChange = onServingUnitChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_serving_unit)) },
                singleLine = true,
                enabled = !state.isSavingFavourite,
            )
            OutlinedTextField(
                value = state.favouriteProteinPerServing,
                onValueChange = onProteinChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_protein_per_serving)) },
                singleLine = true,
                enabled = !state.isSavingFavourite,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            Text(
                stringResource(R.string.nutrition_favourite_presets_title),
                style = MaterialTheme.typography.titleMedium,
            )
            if (state.favouritePresets.isEmpty()) {
                Text(
                    stringResource(R.string.nutrition_favourite_presets_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.favouritePresets.forEach { preset ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(
                            R.string.nutrition_favourite_preset_label,
                            preset.label,
                            state.favouriteServingUnit,
                        ),
                    )
                    TextButton(
                        onClick = { onRemovePreset(preset.id) },
                        enabled = !state.isSavingFavourite,
                    ) {
                        Text(stringResource(R.string.nutrition_favourite_remove_preset))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.favouritePresetQuantity,
                    onValueChange = onPresetQuantityChanged,
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.nutrition_favourite_preset_quantity)) },
                    singleLine = true,
                    enabled = !state.isSavingFavourite,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedButton(onClick = onAddPreset, enabled = !state.isSavingFavourite) {
                    Text(stringResource(R.string.nutrition_favourite_add_preset))
                }
            }
            Text(
                stringResource(R.string.nutrition_favourite_preset_help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.favouriteInputError?.let {
                ErrorText(stringResource(it.toStringResource()))
            }
            state.favouriteActionError?.let {
                ErrorText(stringResource(it.toStringResource()))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onSave,
                    enabled = !state.isSavingFavourite,
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isSavingFavourite) CircularProgressIndicator()
                    else Text(
                        stringResource(
                            if (state.editingFavouriteId == null) {
                                R.string.nutrition_favourite_save
                            } else {
                                R.string.nutrition_save_changes
                            },
                        ),
                    )
                }
                OutlinedButton(onClick = onCancel, enabled = !state.isSavingFavourite) {
                    Text(stringResource(R.string.nutrition_cancel))
                }
            }
        }
    }
}

@Composable
private fun ProteinSummaryCard(state: FoodDiaryUiState) {
    val locale = LocalConfiguration.current.locales[0]
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(
                    R.string.nutrition_logged_summary,
                    formatGrams(state.proteinSummary.loggedGrams, locale),
                    state.targetGrams,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            LinearProgressIndicator(
                progress = { state.proteinSummary.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(
                    R.string.nutrition_remaining_summary,
                    formatGrams(state.proteinSummary.remainingGrams, locale),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.nutrition_estimate_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DateSelector(
    date: LocalDate,
    canGoForward: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onPreviousDay) {
            Text(stringResource(R.string.nutrition_previous_day))
        }
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale)),
            style = MaterialTheme.typography.titleMedium,
        )
        TextButton(onClick = onNextDay, enabled = canGoForward) {
            Text(stringResource(R.string.nutrition_next_day))
        }
    }
}

@Composable
private fun FoodLogList(
    state: FoodDiaryUiState,
    onEditEntry: (FoodLog) -> Unit,
    onRequestDelete: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.nutrition_entries_title),
            style = MaterialTheme.typography.titleLarge,
        )
        if (state.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.nutrition_empty_day),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        state.entries.forEach { entry ->
            FoodLogCard(
                entry = entry,
                isDeleting = state.deletingLogId == entry.id,
                onEdit = { onEditEntry(entry) },
                onDelete = { onRequestDelete(entry.id) },
            )
        }
    }
}

@Composable
private fun FoodLogCard(
    entry: FoodLog,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(entry.foodNameSnapshot, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    R.string.nutrition_entry_detail,
                    formatQuantity(entry.quantity, locale),
                    entry.servingUnitSnapshot,
                    formatGrams(entry.proteinGramsSnapshot, locale),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit, enabled = !isDeleting) {
                    Text(stringResource(R.string.nutrition_edit))
                }
                TextButton(onClick = onDelete, enabled = !isDeleting) {
                    Text(
                        stringResource(
                            if (isDeleting) R.string.nutrition_deleting
                            else R.string.nutrition_delete,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodLogEditor(
    state: FoodDiaryUiState,
    onFoodNameChanged: (String) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onServingUnitChanged: (String) -> Unit,
    onProteinPerServingChanged: (String) -> Unit,
    onSaveEntry: () -> Unit,
    onCancelEditing: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(
                    if (state.editingLogId == null) R.string.nutrition_add_title
                    else R.string.nutrition_edit_title,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = state.foodName,
                onValueChange = onFoodNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_food_name)) },
                singleLine = true,
                enabled = !state.isSaving,
                isError = state.inputError == FoodDiaryInputError.NAME_REQUIRED ||
                    state.inputError == FoodDiaryInputError.NAME_TOO_LONG,
            )
            OutlinedTextField(
                value = state.quantity,
                onValueChange = onQuantityChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_quantity)) },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = state.inputError == FoodDiaryInputError.INVALID_QUANTITY,
            )
            OutlinedTextField(
                value = state.servingUnit,
                onValueChange = onServingUnitChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_serving_unit)) },
                singleLine = true,
                enabled = !state.isSaving,
                isError = state.inputError == FoodDiaryInputError.UNIT_REQUIRED ||
                    state.inputError == FoodDiaryInputError.UNIT_TOO_LONG,
            )
            OutlinedTextField(
                value = state.proteinPerServing,
                onValueChange = onProteinPerServingChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nutrition_protein_per_serving)) },
                singleLine = true,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = state.inputError == FoodDiaryInputError.INVALID_PROTEIN,
            )
            Text(
                text = stringResource(R.string.nutrition_protein_help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.inputError?.let {
                ErrorText(stringResource(it.toStringResource()))
            }
            state.actionError?.let {
                ErrorText(stringResource(it.toStringResource()))
            }
            state.statusMessage?.let { message ->
                Text(
                    text = stringResource(
                        if (message == FoodDiaryStatusMessage.SAVED) {
                            R.string.nutrition_saved
                        } else {
                            R.string.nutrition_deleted
                        },
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onSaveEntry,
                    enabled = !state.isSaving && state.deletingLogId == null,
                    modifier = Modifier.weight(1f),
                ) {
                    if (state.isSaving) CircularProgressIndicator()
                    else Text(
                        stringResource(
                            if (state.editingLogId == null) R.string.nutrition_add
                            else R.string.nutrition_save_changes,
                        ),
                    )
                }
                if (state.editingLogId != null) {
                    OutlinedButton(
                        onClick = onCancelEditing,
                        enabled = !state.isSaving,
                    ) {
                        Text(stringResource(R.string.nutrition_cancel))
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorPanel(
    error: FoodDiaryError,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ErrorText(stringResource(error.toStringResource()))
        OutlinedButton(onClick = onRetry) {
            Text(stringResource(R.string.nutrition_retry))
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(
        text = message,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}

private fun formatGrams(value: Double, locale: Locale): String = "%.1f".format(locale, value)

private fun formatQuantity(value: Double, locale: Locale): String =
    if (value % 1.0 == 0.0) value.toLong().toString()
    else "%.2f".format(locale, value)
        .trimEnd('0')
        .trimEnd(DecimalFormatSymbols.getInstance(locale).decimalSeparator)
