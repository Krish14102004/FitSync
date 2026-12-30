package com.fitsync.app.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FavouriteFoodResult
import com.fitsync.app.domain.model.FoodServingPreset
import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.FoodLogResult
import com.fitsync.app.domain.model.ProteinSummary
import com.fitsync.app.domain.usecase.DeleteFavouriteFood
import com.fitsync.app.domain.usecase.DeleteFoodLog
import com.fitsync.app.domain.usecase.GetFavouriteFoods
import com.fitsync.app.domain.usecase.GetFoodLogsForDate
import com.fitsync.app.domain.usecase.SaveFavouriteFood
import com.fitsync.app.domain.usecase.SaveFoodLog
import com.fitsync.app.domain.validation.FavouriteFoodValidator
import com.fitsync.app.domain.validation.FoodLogValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class FoodDiaryViewModel @Inject constructor(
    private val getFoodLogsForDate: GetFoodLogsForDate,
    private val saveFoodLog: SaveFoodLog,
    private val deleteFoodLog: DeleteFoodLog,
    private val getFavouriteFoods: GetFavouriteFoods,
    private val saveFavouriteFood: SaveFavouriteFood,
    private val deleteFavouriteFood: DeleteFavouriteFood,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(FoodDiaryUiState())
    val uiState = mutableUiState.asStateFlow()
    private var currentUid: String? = null

    fun load(uid: String, targetGrams: Int, forceRefresh: Boolean = false) {
        if (uid.isBlank()) return
        val state = mutableUiState.value
        val sameUser = currentUid == uid
        if (!forceRefresh && sameUser && state.targetGrams == targetGrams &&
            !state.isLoading && state.loadError == null
        ) {
            return
        }
        val selectedDate = if (sameUser) state.selectedDate else LocalDate.now()
        currentUid = uid
        mutableUiState.value = FoodDiaryUiState(
            isLoading = true,
            isLoadingFavourites = true,
            selectedDate = selectedDate,
            targetGrams = targetGrams,
        )
        loadEntries(uid, selectedDate)
        loadFavouriteFoods(uid)
    }

    fun retryLoad() {
        val uid = currentUid ?: return
        val state = mutableUiState.value
        mutableUiState.update { it.copy(loadError = null, isLoading = true) }
        loadEntries(uid, state.selectedDate)
        loadFavouriteFoods(uid)
    }

    fun showPreviousDay() {
        changeDate(mutableUiState.value.selectedDate.minusDays(1))
    }

    fun showNextDay() {
        val nextDate = mutableUiState.value.selectedDate.plusDays(1)
        if (!nextDate.isAfter(LocalDate.now())) changeDate(nextDate)
    }

    fun onFoodNameChanged(value: String) {
        mutableUiState.update {
            it.copy(foodName = value, inputError = null, actionError = null, statusMessage = null)
        }
    }

    fun onQuantityChanged(value: String) {
        if (isDecimalInput(value)) {
            mutableUiState.update {
                it.copy(quantity = value, inputError = null, actionError = null, statusMessage = null)
            }
        }
    }

    fun onServingUnitChanged(value: String) {
        mutableUiState.update {
            it.copy(
                servingUnit = value,
                inputError = null,
                actionError = null,
                statusMessage = null,
            )
        }
    }

    fun onProteinPerServingChanged(value: String) {
        if (isDecimalInput(value)) {
            mutableUiState.update {
                it.copy(
                    proteinPerServing = value,
                    inputError = null,
                    actionError = null,
                    statusMessage = null,
                )
            }
        }
    }

    fun showNewFavouriteEditor() {
        mutableUiState.update {
            it.copy(
                isFavouriteEditorVisible = true,
                favouriteName = "",
                favouriteDefaultQuantity = "1",
                favouriteServingUnit = "serving",
                favouriteProteinPerServing = "",
                favouritePresetQuantity = "",
                favouritePresets = emptyList(),
                editingFavouriteId = null,
                favouriteInputError = null,
                favouriteActionError = null,
                favouriteStatusMessage = null,
            )
        }
    }

    fun editFavourite(favouriteFood: FavouriteFood) {
        mutableUiState.update {
            it.copy(
                isFavouriteEditorVisible = true,
                favouriteName = favouriteFood.name,
                favouriteDefaultQuantity = favouriteFood.defaultQuantity.toString(),
                favouriteServingUnit = favouriteFood.servingUnit,
                favouriteProteinPerServing = favouriteFood.proteinPerServingGrams.toString(),
                favouritePresetQuantity = "",
                favouritePresets = favouriteFood.servingPresets,
                editingFavouriteId = favouriteFood.id,
                favouriteInputError = null,
                favouriteActionError = null,
                favouriteStatusMessage = null,
            )
        }
    }

    fun cancelFavouriteEditor() {
        mutableUiState.update { clearFavouriteEditorState(it) }
    }

    fun onFavouriteNameChanged(value: String) {
        mutableUiState.update {
            it.copy(favouriteName = value, favouriteInputError = null, favouriteActionError = null)
        }
    }

    fun onFavouriteDefaultQuantityChanged(value: String) {
        if (isDecimalInput(value)) {
            mutableUiState.update {
                it.copy(
                    favouriteDefaultQuantity = value,
                    favouriteInputError = null,
                    favouriteActionError = null,
                )
            }
        }
    }

    fun onFavouriteServingUnitChanged(value: String) {
        mutableUiState.update {
            it.copy(favouriteServingUnit = value, favouriteInputError = null, favouriteActionError = null)
        }
    }

    fun onFavouriteProteinChanged(value: String) {
        if (isDecimalInput(value)) {
            mutableUiState.update {
                it.copy(
                    favouriteProteinPerServing = value,
                    favouriteInputError = null,
                    favouriteActionError = null,
                )
            }
        }
    }

    fun onFavouritePresetQuantityChanged(value: String) {
        if (isDecimalInput(value)) {
            mutableUiState.update {
                it.copy(
                    favouritePresetQuantity = value,
                    favouriteInputError = null,
                    favouriteActionError = null,
                )
            }
        }
    }

    fun addFavouritePreset() {
        val state = mutableUiState.value
        val quantity = state.favouritePresetQuantity.toDoubleOrNull()
        if (quantity == null || !quantity.isFinite() || quantity !in MIN_QUANTITY..MAX_QUANTITY) {
            mutableUiState.update { it.copy(favouriteInputError = FavouriteFoodInputError.INVALID_PRESET) }
            return
        }
        if (state.favouritePresets.size >= MAX_FAVOURITE_PRESETS) {
            mutableUiState.update {
                it.copy(favouriteInputError = FavouriteFoodInputError.TOO_MANY_PRESETS)
            }
            return
        }
        if (state.favouritePresets.any { it.quantity == quantity }) {
            mutableUiState.update { it.copy(favouriteInputError = FavouriteFoodInputError.INVALID_PRESET) }
            return
        }
        mutableUiState.update {
            it.copy(
                favouritePresets = it.favouritePresets + FoodServingPreset(
                    id = UUID.randomUUID().toString(),
                    label = BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString(),
                    quantity = quantity,
                ),
                favouritePresetQuantity = "",
                favouriteInputError = null,
            )
        }
    }

    fun removeFavouritePreset(presetId: String) {
        mutableUiState.update {
            it.copy(
                favouritePresets = it.favouritePresets.filterNot { preset -> preset.id == presetId },
                favouriteInputError = null,
            )
        }
    }

    fun saveFavourite() {
        val state = mutableUiState.value
        val uid = currentUid ?: return
        if (state.isSavingFavourite) return

        val quantity = state.favouriteDefaultQuantity.toDoubleOrNull()
        val proteinPerServing = state.favouriteProteinPerServing.toDoubleOrNull()
        val validationError = when {
            state.favouriteName.isBlank() -> FavouriteFoodInputError.NAME_REQUIRED
            state.favouriteName.trim().length > MAX_NAME_LENGTH ->
                FavouriteFoodInputError.NAME_TOO_LONG
            quantity == null || !quantity.isFinite() || quantity !in MIN_QUANTITY..MAX_QUANTITY ->
                FavouriteFoodInputError.INVALID_QUANTITY
            state.favouriteServingUnit.isBlank() ->
                FavouriteFoodInputError.UNIT_REQUIRED
            state.favouriteServingUnit.trim().length > MAX_UNIT_LENGTH ->
                FavouriteFoodInputError.UNIT_TOO_LONG
            proteinPerServing == null || !proteinPerServing.isFinite() ||
                proteinPerServing !in 0.0..MAX_PROTEIN_PER_SERVING_GRAMS ->
                FavouriteFoodInputError.INVALID_PROTEIN
            else -> null
        }
        if (validationError != null) {
            mutableUiState.update { it.copy(favouriteInputError = validationError) }
            return
        }

        val existing = state.favouriteFoods.firstOrNull { it.id == state.editingFavouriteId }
        val favourite = FavouriteFood(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = state.favouriteName.trim(),
            defaultQuantity = requireNotNull(quantity),
            servingUnit = state.favouriteServingUnit.trim(),
            proteinPerServingGrams = requireNotNull(proteinPerServing),
            servingPresets = state.favouritePresets,
            createdAt = existing?.createdAt,
        )
        if (FavouriteFoodValidator.validate(favourite) != null) {
            mutableUiState.update {
                it.copy(favouriteInputError = FavouriteFoodInputError.INVALID_PRESET)
            }
            return
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isSavingFavourite = true,
                    favouriteActionError = null,
                    favouriteStatusMessage = null,
                )
            }
            when (val result = saveFavouriteFood(uid, favourite)) {
                is FavouriteFoodResult.Success -> mutableUiState.update { current ->
                    val updated = if (existing == null) {
                        current.favouriteFoods + favourite
                    } else {
                        current.favouriteFoods.map { if (it.id == favourite.id) favourite else it }
                    }
                    clearFavouriteEditorState(
                        current.copy(
                            favouriteFoods = updated.sortedBy { it.name.lowercase() },
                            isSavingFavourite = false,
                            favouriteStatusMessage = FoodDiaryFavouriteStatusMessage.SAVED,
                        ),
                    )
                }
                is FavouriteFoodResult.Failure -> mutableUiState.update {
                    it.copy(
                        isSavingFavourite = false,
                        favouriteActionError = result.toFoodDiaryError(),
                    )
                }
            }
        }
    }

    fun requestDeleteFavourite(favouriteFoodId: String) {
        if (mutableUiState.value.isSavingFavourite ||
            mutableUiState.value.deletingFavouriteId != null
        ) {
            return
        }
        mutableUiState.update { it.copy(pendingDeleteFavouriteId = favouriteFoodId) }
    }

    fun cancelDeleteFavourite() {
        mutableUiState.update { it.copy(pendingDeleteFavouriteId = null) }
    }

    fun confirmDeleteFavourite() {
        val uid = currentUid ?: return
        val favouriteId = mutableUiState.value.pendingDeleteFavouriteId ?: return
        if (mutableUiState.value.deletingFavouriteId != null) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    deletingFavouriteId = favouriteId,
                    pendingDeleteFavouriteId = null,
                    favouriteActionError = null,
                    favouriteStatusMessage = null,
                )
            }
            when (val result = deleteFavouriteFood(uid, favouriteId)) {
                is FavouriteFoodResult.Success -> mutableUiState.update { current ->
                    val wasEditing = current.editingFavouriteId == favouriteId
                    val next = current.copy(
                        favouriteFoods = current.favouriteFoods.filterNot { it.id == favouriteId },
                        deletingFavouriteId = null,
                        favouriteStatusMessage = FoodDiaryFavouriteStatusMessage.DELETED,
                    )
                    if (wasEditing) clearFavouriteEditorState(next) else next
                }
                is FavouriteFoodResult.Failure -> mutableUiState.update {
                    it.copy(
                        deletingFavouriteId = null,
                        favouriteActionError = result.toFoodDiaryError(),
                    )
                }
            }
        }
    }

    fun quickAddFavourite(favouriteFood: FavouriteFood, quantity: Double) {
        val uid = currentUid ?: return
        val state = mutableUiState.value
        if (state.isSaving || state.deletingLogId != null) return
        val entry = FoodLog(
            id = UUID.randomUUID().toString(),
            consumedDate = state.selectedDate,
            foodNameSnapshot = favouriteFood.name,
            quantity = quantity,
            servingUnitSnapshot = favouriteFood.servingUnit,
            proteinPerServingGramsSnapshot = favouriteFood.proteinPerServingGrams,
            proteinGramsSnapshot = ProteinSummary.proteinFor(
                quantity,
                favouriteFood.proteinPerServingGrams,
            ),
            sourceFavouriteId = favouriteFood.id,
        )
        if (FoodLogValidator.validate(entry) != null) {
            mutableUiState.update { it.copy(favouriteActionError = FoodDiaryError.INVALID_DATA) }
            return
        }
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isSaving = true,
                    favouriteActionError = null,
                    favouriteStatusMessage = null,
                )
            }
            when (val result = saveFoodLog(uid, entry)) {
                is FoodLogResult.Success -> mutableUiState.update { current ->
                    current.copy(
                        entries = if (current.selectedDate == entry.consumedDate) {
                            listOf(entry) + current.entries
                        } else {
                            current.entries
                        },
                        isSaving = false,
                        favouriteStatusMessage = FoodDiaryFavouriteStatusMessage.ADDED_TO_DIARY,
                    )
                }
                is FoodLogResult.Failure -> mutableUiState.update {
                    it.copy(isSaving = false, favouriteActionError = result.toFoodDiaryError())
                }
            }
        }
    }

    fun adjustFavourite(favouriteFood: FavouriteFood, quantity: Double) {
        mutableUiState.update {
            it.copy(
                foodName = favouriteFood.name,
                quantity = quantity.toString(),
                servingUnit = favouriteFood.servingUnit,
                proteinPerServing = favouriteFood.proteinPerServingGrams.toString(),
                selectedFavouriteId = favouriteFood.id,
                editingLogId = null,
                inputError = null,
                actionError = null,
                statusMessage = null,
            )
        }
    }

    fun editEntry(entry: FoodLog) {
        mutableUiState.update {
            it.copy(
                foodName = entry.foodNameSnapshot,
                quantity = entry.quantity.toString(),
                servingUnit = entry.servingUnitSnapshot,
                proteinPerServing = entry.proteinPerServingGramsSnapshot.toString(),
                selectedFavouriteId = entry.sourceFavouriteId,
                editingLogId = entry.id,
                inputError = null,
                actionError = null,
                statusMessage = null,
            )
        }
    }

    fun cancelEditing() {
        clearEditor()
    }

    fun saveEntry() {
        val state = mutableUiState.value
        val uid = currentUid ?: return
        if (state.isSaving) return

        val quantity = state.quantity.toDoubleOrNull()
        val proteinPerServing = state.proteinPerServing.toDoubleOrNull()
        val inputError = validateInput(state, quantity, proteinPerServing)
        if (inputError != null) {
            mutableUiState.update { it.copy(inputError = inputError) }
            return
        }

        val existing = state.entries.firstOrNull { it.id == state.editingLogId }
        val validQuantity = requireNotNull(quantity)
        val validProteinPerServing = requireNotNull(proteinPerServing)
        val entry = FoodLog(
            id = existing?.id ?: UUID.randomUUID().toString(),
            consumedDate = state.selectedDate,
            foodNameSnapshot = state.foodName.trim(),
            quantity = validQuantity,
            servingUnitSnapshot = state.servingUnit.trim(),
            proteinPerServingGramsSnapshot = validProteinPerServing,
            proteinGramsSnapshot = ProteinSummary.proteinFor(
                validQuantity,
                validProteinPerServing,
            ),
            sourceFavouriteId = state.selectedFavouriteId ?: existing?.sourceFavouriteId,
            createdAt = existing?.createdAt,
        )
        if (FoodLogValidator.validate(entry) != null) {
            mutableUiState.update {
                it.copy(actionError = FoodDiaryError.INVALID_DATA)
            }
            return
        }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isSaving = true, actionError = null, statusMessage = null)
            }
            when (val result = saveFoodLog(uid, entry)) {
                is FoodLogResult.Success -> mutableUiState.update { current ->
                    val updatedEntries = if (existing == null) {
                        listOf(entry) + current.entries
                    } else {
                        current.entries.map { if (it.id == entry.id) entry else it }
                    }
                    clearEditorState(
                        current.copy(
                            entries = updatedEntries,
                            isSaving = false,
                            statusMessage = FoodDiaryStatusMessage.SAVED,
                        ),
                    )
                }
                is FoodLogResult.Failure -> mutableUiState.update {
                    it.copy(isSaving = false, actionError = result.toFoodDiaryError())
                }
            }
        }
    }

    fun requestDelete(entryId: String) {
        if (mutableUiState.value.isSaving || mutableUiState.value.deletingLogId != null) return
        mutableUiState.update { it.copy(pendingDeleteLogId = entryId) }
    }

    fun cancelDelete() {
        mutableUiState.update { it.copy(pendingDeleteLogId = null) }
    }

    fun confirmDelete() {
        val state = mutableUiState.value
        val uid = currentUid ?: return
        val entryId = state.pendingDeleteLogId ?: return
        if (state.deletingLogId != null) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(deletingLogId = entryId, pendingDeleteLogId = null, actionError = null)
            }
            when (val result = deleteFoodLog(uid, entryId)) {
                is FoodLogResult.Success -> mutableUiState.update { current ->
                    val wasEditing = current.editingLogId == entryId
                    val afterDelete = current.copy(
                        entries = current.entries.filterNot { it.id == entryId },
                        deletingLogId = null,
                        statusMessage = FoodDiaryStatusMessage.DELETED,
                    )
                    if (wasEditing) clearEditorState(afterDelete) else afterDelete
                }
                is FoodLogResult.Failure -> mutableUiState.update {
                    it.copy(deletingLogId = null, actionError = result.toFoodDiaryError())
                }
            }
        }
    }

    private fun changeDate(date: LocalDate) {
        val uid = currentUid ?: return
        if (date == mutableUiState.value.selectedDate) return
        mutableUiState.value = mutableUiState.value.copy(
            isLoading = true,
            selectedDate = date,
            entries = emptyList(),
            inputError = null,
            loadError = null,
            actionError = null,
            statusMessage = null,
        )
        clearEditor()
        loadEntries(uid, date)
    }

    private fun loadEntries(uid: String, date: LocalDate) {
        viewModelScope.launch {
            when (val result = getFoodLogsForDate(uid, date)) {
                is FoodLogResult.Success -> mutableUiState.update {
                    it.copy(isLoading = false, entries = result.value, loadError = null)
                }
                is FoodLogResult.Failure -> mutableUiState.update {
                    it.copy(isLoading = false, loadError = result.toFoodDiaryError())
                }
            }
        }
    }

    private fun loadFavouriteFoods(uid: String) {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoadingFavourites = true, favouriteLoadError = null) }
            when (val result = getFavouriteFoods(uid)) {
                is FavouriteFoodResult.Success -> mutableUiState.update {
                    it.copy(
                        isLoadingFavourites = false,
                        favouriteFoods = result.value,
                        favouriteLoadError = null,
                    )
                }
                is FavouriteFoodResult.Failure -> mutableUiState.update {
                    it.copy(
                        isLoadingFavourites = false,
                        favouriteLoadError = result.toFoodDiaryError(),
                    )
                }
            }
        }
    }

    private fun validateInput(
        state: FoodDiaryUiState,
        quantity: Double?,
        proteinPerServing: Double?,
    ): FoodDiaryInputError? = when {
        state.foodName.isBlank() -> FoodDiaryInputError.NAME_REQUIRED
        state.foodName.trim().length > MAX_NAME_LENGTH -> FoodDiaryInputError.NAME_TOO_LONG
        quantity == null || !quantity.isFinite() || quantity < MIN_QUANTITY ||
            quantity > MAX_QUANTITY -> FoodDiaryInputError.INVALID_QUANTITY
        state.servingUnit.isBlank() -> FoodDiaryInputError.UNIT_REQUIRED
        state.servingUnit.trim().length > MAX_UNIT_LENGTH -> FoodDiaryInputError.UNIT_TOO_LONG
        proteinPerServing == null || !proteinPerServing.isFinite() ||
            proteinPerServing < 0.0 ||
            proteinPerServing > MAX_PROTEIN_PER_SERVING_GRAMS -> FoodDiaryInputError.INVALID_PROTEIN
        ProteinSummary.proteinFor(quantity, proteinPerServing) > MAX_PROTEIN_PER_ENTRY_GRAMS ->
            FoodDiaryInputError.INVALID_PROTEIN
        else -> null
    }

    private fun clearEditor() {
        mutableUiState.update { clearEditorState(it) }
    }

    private fun clearEditorState(state: FoodDiaryUiState): FoodDiaryUiState = state.copy(
        foodName = "",
        quantity = "1",
        servingUnit = "serving",
        proteinPerServing = "",
        selectedFavouriteId = null,
        editingLogId = null,
        inputError = null,
    )

    private fun clearFavouriteEditorState(state: FoodDiaryUiState): FoodDiaryUiState = state.copy(
        isFavouriteEditorVisible = false,
        favouriteName = "",
        favouriteDefaultQuantity = "1",
        favouriteServingUnit = "serving",
        favouriteProteinPerServing = "",
        favouritePresetQuantity = "",
        favouritePresets = emptyList(),
        editingFavouriteId = null,
        favouriteInputError = null,
    )

    private fun isDecimalInput(value: String): Boolean =
        value.length <= DECIMAL_INPUT_LIMIT &&
            value.all { it.isDigit() || it == '.' } &&
            value.count { it == '.' } <= 1

    private companion object {
        const val DECIMAL_INPUT_LIMIT = 8
        const val MAX_NAME_LENGTH = 80
        const val MAX_UNIT_LENGTH = 32
        const val MIN_QUANTITY = 0.01
        const val MAX_QUANTITY = 100.0
        const val MAX_PROTEIN_PER_SERVING_GRAMS = 500.0
        const val MAX_PROTEIN_PER_ENTRY_GRAMS = 1_000.0
        const val MAX_FAVOURITE_PRESETS = 6
    }
}
