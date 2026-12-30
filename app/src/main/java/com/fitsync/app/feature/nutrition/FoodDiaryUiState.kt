package com.fitsync.app.feature.nutrition

import com.fitsync.app.R
import com.fitsync.app.domain.model.FavouriteFood
import com.fitsync.app.domain.model.FavouriteFoodResult
import com.fitsync.app.domain.model.FoodServingPreset
import com.fitsync.app.domain.model.FoodLog
import com.fitsync.app.domain.model.FoodLogResult
import com.fitsync.app.domain.model.ProteinSummary
import java.time.LocalDate

data class FoodDiaryUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val deletingLogId: String? = null,
    val isLoadingFavourites: Boolean = false,
    val isSavingFavourite: Boolean = false,
    val deletingFavouriteId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val targetGrams: Int = 120,
    val entries: List<FoodLog> = emptyList(),
    val favouriteFoods: List<FavouriteFood> = emptyList(),
    val foodName: String = "",
    val quantity: String = "1",
    val servingUnit: String = "serving",
    val proteinPerServing: String = "",
    val selectedFavouriteId: String? = null,
    val editingLogId: String? = null,
    val isFavouriteEditorVisible: Boolean = false,
    val favouriteName: String = "",
    val favouriteDefaultQuantity: String = "1",
    val favouriteServingUnit: String = "serving",
    val favouriteProteinPerServing: String = "",
    val favouritePresetQuantity: String = "",
    val favouritePresets: List<FoodServingPreset> = emptyList(),
    val editingFavouriteId: String? = null,
    val pendingDeleteFavouriteId: String? = null,
    val pendingDeleteLogId: String? = null,
    val inputError: FoodDiaryInputError? = null,
    val favouriteInputError: FavouriteFoodInputError? = null,
    val loadError: FoodDiaryError? = null,
    val favouriteLoadError: FoodDiaryError? = null,
    val actionError: FoodDiaryError? = null,
    val favouriteActionError: FoodDiaryError? = null,
    val statusMessage: FoodDiaryStatusMessage? = null,
    val favouriteStatusMessage: FoodDiaryFavouriteStatusMessage? = null,
) {
    val proteinSummary: ProteinSummary
        get() = ProteinSummary.calculate(entries, targetGrams)
}

enum class FoodDiaryInputError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    INVALID_QUANTITY,
    UNIT_REQUIRED,
    UNIT_TOO_LONG,
    INVALID_PROTEIN,
}

enum class FavouriteFoodInputError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    INVALID_QUANTITY,
    UNIT_REQUIRED,
    UNIT_TOO_LONG,
    INVALID_PROTEIN,
    INVALID_PRESET,
    TOO_MANY_PRESETS,
}

enum class FoodDiaryError {
    NETWORK,
    PERMISSION_DENIED,
    INVALID_DATA,
    UNKNOWN,
}

enum class FoodDiaryStatusMessage {
    SAVED,
    DELETED,
}

enum class FoodDiaryFavouriteStatusMessage {
    SAVED,
    DELETED,
    ADDED_TO_DIARY,
}

internal fun FavouriteFoodResult.Failure.toFoodDiaryError(): FoodDiaryError =
    when (reason) {
        com.fitsync.app.domain.model.FavouriteFoodFailure.NETWORK -> FoodDiaryError.NETWORK
        com.fitsync.app.domain.model.FavouriteFoodFailure.PERMISSION_DENIED ->
            FoodDiaryError.PERMISSION_DENIED
        com.fitsync.app.domain.model.FavouriteFoodFailure.INVALID_DATA ->
            FoodDiaryError.INVALID_DATA
        com.fitsync.app.domain.model.FavouriteFoodFailure.UNKNOWN -> FoodDiaryError.UNKNOWN
    }

internal fun FoodLogResult.Failure.toFoodDiaryError(): FoodDiaryError =
    when (reason) {
        com.fitsync.app.domain.model.FoodLogFailure.NETWORK -> FoodDiaryError.NETWORK
        com.fitsync.app.domain.model.FoodLogFailure.PERMISSION_DENIED ->
            FoodDiaryError.PERMISSION_DENIED
        com.fitsync.app.domain.model.FoodLogFailure.INVALID_DATA ->
            FoodDiaryError.INVALID_DATA
        com.fitsync.app.domain.model.FoodLogFailure.UNKNOWN -> FoodDiaryError.UNKNOWN
    }

internal fun FoodDiaryError.toStringResource(): Int =
    when (this) {
        FoodDiaryError.NETWORK -> R.string.nutrition_error_network
        FoodDiaryError.PERMISSION_DENIED -> R.string.nutrition_error_permission
        FoodDiaryError.INVALID_DATA -> R.string.nutrition_error_invalid_data
        FoodDiaryError.UNKNOWN -> R.string.nutrition_error_unknown
    }

internal fun FavouriteFoodInputError.toStringResource(): Int =
    when (this) {
        FavouriteFoodInputError.NAME_REQUIRED -> R.string.nutrition_favourite_error_name_required
        FavouriteFoodInputError.NAME_TOO_LONG -> R.string.nutrition_favourite_error_name_too_long
        FavouriteFoodInputError.INVALID_QUANTITY -> R.string.nutrition_favourite_error_quantity
        FavouriteFoodInputError.UNIT_REQUIRED -> R.string.nutrition_favourite_error_unit_required
        FavouriteFoodInputError.UNIT_TOO_LONG -> R.string.nutrition_favourite_error_unit_too_long
        FavouriteFoodInputError.INVALID_PROTEIN -> R.string.nutrition_favourite_error_protein
        FavouriteFoodInputError.INVALID_PRESET -> R.string.nutrition_favourite_error_preset
        FavouriteFoodInputError.TOO_MANY_PRESETS -> R.string.nutrition_favourite_error_too_many_presets
    }

internal fun FoodDiaryInputError.toStringResource(): Int =
    when (this) {
        FoodDiaryInputError.NAME_REQUIRED -> R.string.nutrition_error_name_required
        FoodDiaryInputError.NAME_TOO_LONG -> R.string.nutrition_error_name_too_long
        FoodDiaryInputError.INVALID_QUANTITY -> R.string.nutrition_error_quantity
        FoodDiaryInputError.UNIT_REQUIRED -> R.string.nutrition_error_unit_required
        FoodDiaryInputError.UNIT_TOO_LONG -> R.string.nutrition_error_unit_too_long
        FoodDiaryInputError.INVALID_PROTEIN -> R.string.nutrition_error_protein
    }
