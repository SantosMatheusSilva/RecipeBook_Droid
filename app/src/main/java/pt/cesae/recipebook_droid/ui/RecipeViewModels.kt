package pt.cesae.recipebook_droid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pt.cesae.recipebook_droid.data.RecipeRepository
import pt.cesae.recipebook_droid.domain.Category
import pt.cesae.recipebook_droid.domain.FavoriteRecipe
import pt.cesae.recipebook_droid.domain.MealDetail
import pt.cesae.recipebook_droid.domain.MealSummary

data class CategoriesUiState(
    val isLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null
)

data class CategoryMealsUiState(
    val isLoading: Boolean = true,
    val meals: List<MealSummary> = emptyList(),
    val errorMessage: String? = null
)

data class MealDetailUiState(
    val isLoading: Boolean = true,
    val meal: MealDetail? = null,
    val isFavorite: Boolean = false,
    val errorMessage: String? = null
)

class CategoriesViewModel(
    private val repository: RecipeRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = CategoriesUiState(isLoading = true)
            _uiState.value = runCatching {
                CategoriesUiState(
                    isLoading = false,
                    categories = repository.getCategories()
                )
            }.getOrElse { throwable ->
                CategoriesUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Could not load categories."
                )
            }
        }
    }
}

class CategoryMealsViewModel(
    private val repository: RecipeRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoryMealsUiState())
    val uiState: StateFlow<CategoryMealsUiState> = _uiState.asStateFlow()

    fun loadMeals(category: String) {
        viewModelScope.launch {
            _uiState.value = CategoryMealsUiState(isLoading = true)
            _uiState.value = runCatching {
                CategoryMealsUiState(
                    isLoading = false,
                    meals = repository.getMealsByCategory(category)
                )
            }.getOrElse { throwable ->
                CategoryMealsUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Could not load meals."
                )
            }
        }
    }
}

class MealDetailViewModel(
    private val repository: RecipeRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MealDetailUiState())
    val uiState: StateFlow<MealDetailUiState> = _uiState.asStateFlow()

    fun observeMeal(mealId: String) {
        viewModelScope.launch {
            repository.observeFavorite(mealId).collect { favoriteMeal ->
                val currentState = _uiState.value
                _uiState.value = currentState.copy(
                    meal = currentState.meal ?: favoriteMeal,
                    isFavorite = favoriteMeal != null
                )
            }
        }
    }

    fun loadMeal(mealId: String) {
        viewModelScope.launch {
            val currentFavoriteState = _uiState.value.isFavorite
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            _uiState.value = runCatching {
                val meal = repository.getMealDetails(mealId)
                MealDetailUiState(
                    isLoading = false,
                    meal = meal,
                    isFavorite = currentFavoriteState
                )
            }.getOrElse { throwable ->
                _uiState.value.copy(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Could not load recipe."
                )
            }
        }
    }

    fun toggleFavorite() {
        val meal = _uiState.value.meal ?: return
        viewModelScope.launch {
            val isFavorite = repository.toggleFavorite(meal)
            _uiState.value = _uiState.value.copy(isFavorite = isFavorite)
        }
    }
}

class FavoritesViewModel(
    repository: RecipeRepository
) : ViewModel() {
    val favorites: StateFlow<List<FavoriteRecipe>> = repository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}

class RecipeViewModelFactory(
    private val repository: RecipeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(CategoriesViewModel::class.java) ->
                CategoriesViewModel(repository) as T
            modelClass.isAssignableFrom(CategoryMealsViewModel::class.java) ->
                CategoryMealsViewModel(repository) as T
            modelClass.isAssignableFrom(MealDetailViewModel::class.java) ->
                MealDetailViewModel(repository) as T
            modelClass.isAssignableFrom(FavoritesViewModel::class.java) ->
                FavoritesViewModel(repository) as T
            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
