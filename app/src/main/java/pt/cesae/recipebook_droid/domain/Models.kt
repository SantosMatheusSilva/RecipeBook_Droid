package pt.cesae.recipebook_droid.domain

data class Category(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val description: String
)

data class MealSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String
)

data class Ingredient(
    val name: String,
    val measure: String
)

data class MealDetail(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val instructions: String,
    val thumbnailUrl: String,
    val youtubeUrl: String?,
    val sourceUrl: String?,
    val ingredients: List<Ingredient>
)

data class FavoriteRecipe(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String
)
