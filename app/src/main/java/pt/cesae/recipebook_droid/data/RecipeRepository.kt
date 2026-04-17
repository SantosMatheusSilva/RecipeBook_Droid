package pt.cesae.recipebook_droid.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import pt.cesae.recipebook_droid.data.remote.APIServices
import pt.cesae.recipebook_droid.data.remote.toDomain
import pt.cesae.recipebook_droid.domain.Category
import pt.cesae.recipebook_droid.domain.FavoriteRecipe
import pt.cesae.recipebook_droid.domain.MealDetail
import pt.cesae.recipebook_droid.domain.MealSummary

class RecipeRepository(
    private val api: APIServices
) {
    private val favoriteMeals = MutableStateFlow<List<MealDetail>>(emptyList())

    suspend fun getCategories(): List<Category> {
        return api.getCategories().categories.orEmpty().map { it.toDomain() }
    }

    suspend fun getMealsByCategory(category: String): List<MealSummary> {
        return api.getCategoryMeals(category).meals.orEmpty().map { it.toDomain() }
    }

    suspend fun getMealDetails(mealId: String): MealDetail {
        val remoteMeal = api.getMealDetails(mealId).meals.orEmpty().firstOrNull()
        if (remoteMeal != null) {
            return remoteMeal.toDomain()
        }

        return favoriteMeals.value.firstOrNull { it.id == mealId }
            ?: error("Meal not found")
    }

    fun observeFavorites(): Flow<List<FavoriteRecipe>> {
        return favoriteMeals.map { list ->
            list.map { it.toFavoriteRecipe() }
        }
    }

    fun observeFavorite(mealId: String): Flow<MealDetail?> {
        return favoriteMeals.map { meals ->
            meals.firstOrNull { it.id == mealId }
        }
    }

    suspend fun toggleFavorite(meal: MealDetail): Boolean {
        val exists = favoriteMeals.value.any { it.id == meal.id }
        favoriteMeals.update { meals ->
            if (exists) {
                meals.filterNot { it.id == meal.id }
            } else {
                meals + meal
            }
        }
        return !exists
    }
}

private fun MealDetail.toFavoriteRecipe() = FavoriteRecipe(
    id = id,
    name = name,
    category = category,
    area = area,
    thumbnailUrl = thumbnailUrl
)
