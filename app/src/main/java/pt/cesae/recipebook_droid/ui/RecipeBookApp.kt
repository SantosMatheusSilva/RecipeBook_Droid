package pt.cesae.recipebook_droid.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import pt.cesae.recipebook_droid.RecipeBookApplication
import pt.cesae.recipebook_droid.domain.Category
import pt.cesae.recipebook_droid.domain.FavoriteRecipe
import pt.cesae.recipebook_droid.domain.Ingredient
import pt.cesae.recipebook_droid.domain.MealDetail
import pt.cesae.recipebook_droid.domain.MealSummary

private sealed class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    data object Categories : TopLevelDestination(
        route = "categories",
        label = "Categories",
        icon = Icons.Default.RestaurantMenu
    )

    data object Favorites : TopLevelDestination(
        route = "favorites",
        label = "MyRecipes",
        icon = Icons.Default.Star
    )
}

private object Routes {
    const val CategoryMeals = "category_meals/{categoryName}"
    const val MealDetail = "meal_detail/{mealId}"

    fun categoryMeals(categoryName: String): String {
        return "category_meals/${Uri.encode(categoryName)}"
    }

    fun mealDetail(mealId: String): String = "meal_detail/$mealId"
}

@Composable
fun RecipeBookApp() {
    val context = LocalContext.current
    val app = context.applicationContext as RecipeBookApplication
    val factory = RecipeViewModelFactory(app.repository)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevelDestinations = listOf(
        TopLevelDestination.Categories,
        TopLevelDestination.Favorites
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.navigationBarsPadding()
            ) {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
                            unselectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                            unselectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                        ),
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Categories.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopLevelDestination.Categories.route) {
                val viewModel: CategoriesViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                CategoriesScreen(
                    uiState = uiState,
                    onRetry = viewModel::loadCategories,
                    onCategoryClick = { category ->
                        navController.navigate(Routes.categoryMeals(category.name))
                    }
                )
            }

            composable(TopLevelDestination.Favorites.route) {
                val viewModel: FavoritesViewModel = viewModel(factory = factory)
                val favorites by viewModel.favorites.collectAsStateWithLifecycle()
                FavoritesScreen(
                    favorites = favorites,
                    onRecipeClick = { recipe ->
                        navController.navigate(Routes.mealDetail(recipe.id))
                    }
                )
            }

            composable(
                route = Routes.CategoryMeals,
                arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
            ) { entry ->
                val categoryName = Uri.decode(entry.arguments?.getString("categoryName").orEmpty())
                val viewModel: CategoryMealsViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(categoryName) {
                    viewModel.loadMeals(categoryName)
                }

                CategoryMealsScreen(
                    categoryName = categoryName,
                    uiState = uiState,
                    onBack = { navController.navigateUp() },
                    onRetry = { viewModel.loadMeals(categoryName) },
                    onMealClick = { meal ->
                        navController.navigate(Routes.mealDetail(meal.id))
                    }
                )
            }

            composable(
                route = Routes.MealDetail,
                arguments = listOf(navArgument("mealId") { type = NavType.StringType })
            ) { entry ->
                val mealId = entry.arguments?.getString("mealId").orEmpty()
                val viewModel: MealDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(mealId) {
                    viewModel.observeMeal(mealId)
                    viewModel.loadMeal(mealId)
                }

                MealDetailScreen(
                    uiState = uiState,
                    onBack = { navController.navigateUp() },
                    onRetry = { viewModel.loadMeal(mealId) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onOpenYoutube = {
                        uiState.meal?.youtubeUrl?.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            ContextCompat.startActivity(context, intent, null)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesScreen(
    uiState: CategoriesUiState,
    onRetry: () -> Unit,
    onCategoryClick: (Category) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(),
                colors = recipeTopBarColors(),
                title = { Text("Recipe Book") },

            )
        }
    ) { innerPadding ->
        ScreenState(
            modifier = Modifier.padding(innerPadding),
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            emptyMessage = "No categories found.",
            isEmpty = uiState.categories.isEmpty(),
            onRetry = onRetry
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(uiState.categories, key = { it.id }) { category ->
                    CategoryCard(category = category, onClick = { onCategoryClick(category) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryMealsScreen(
    categoryName: String,
    uiState: CategoryMealsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMealClick: (MealSummary) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(),
                colors = recipeTopBarColors(),
                title = { Text(categoryName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        ScreenState(
            modifier = Modifier.padding(innerPadding),
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            emptyMessage = "No meals found for this category.",
            isEmpty = uiState.meals.isEmpty(),
            onRetry = onRetry
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.meals, key = { it.id }) { meal ->
                    MealCard(meal = meal, onClick = { onMealClick(meal) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealDetailScreen(
    uiState: MealDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenYoutube: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(),
                colors = recipeTopBarColors(),
                title = {
                    Text(
                        text = uiState.meal?.name ?: "Recipe details",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        enabled = uiState.meal != null,
                        onClick = onToggleFavorite
                    ) {
                        Icon(
                            imageVector = if (uiState.isFavorite) {
                                Icons.Default.Bookmark
                            } else {
                                Icons.Default.BookmarkBorder
                            },
                            contentDescription = "Favorite recipe"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        ScreenState(
            modifier = Modifier.padding(innerPadding),
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage,
            emptyMessage = "Recipe not found.",
            isEmpty = uiState.meal == null,
            onRetry = onRetry
        ) {
            val meal = uiState.meal ?: return@ScreenState
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AsyncImage(
                        model = meal.thumbnailUrl,
                        contentDescription = meal.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = meal.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (meal.category.isNotBlank()) {
                                FilterChip(
                                    selected = false,
                                    onClick = {},
                                    label = { Text(meal.category) }
                                )
                            }
                            if (meal.area.isNotBlank()) {
                                FilterChip(
                                    selected = false,
                                    onClick = {},
                                    label = { Text(meal.area) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = onToggleFavorite) {
                                Text(if (uiState.isFavorite) "Remove from My Recipes" else "Save to MyRecipes")
                            }
                            OutlinedButton(
                                onClick = onOpenYoutube,
                                enabled = !meal.youtubeUrl.isNullOrBlank()
                            ) {
                                Text("Watch video")
                            }
                        }
                    }
                }

                item {
                    DetailSection(title = "Ingredients") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            meal.ingredients.forEach { ingredient ->
                                IngredientRow(ingredient = ingredient)
                            }
                        }
                    }
                }

                item {
                    DetailSection(title = "Instructions") {
                        Text(
                            text = meal.instructions.ifBlank { "No instructions available." },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoritesScreen(
    favorites: List<FavoriteRecipe>,
    onRecipeClick: (FavoriteRecipe) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(),
                colors = recipeTopBarColors(),
                title = { Text("My Recipes") }
            )
        }
    ) { innerPadding ->
        ScreenState(
            modifier = Modifier.padding(innerPadding),
            isLoading = false,
            errorMessage = null,
            emptyMessage = "No recipes saved yet.",
            isEmpty = favorites.isEmpty(),
            onRetry = {}
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.id }) { recipe ->
                    FavoriteRecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe) })
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: Category,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            AsyncImage(
                model = category.thumbnailUrl,
                contentDescription = category.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = category.description,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Explore category")
                }
            }
        }
    }
}

@Composable
private fun MealCard(
    meal: MealSummary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = meal.thumbnailUrl,
            contentDescription = meal.name,
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = meal.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tap to view full recipe",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Check recipe")
            }
        }
    }
}

@Composable
private fun FavoriteRecipeCard(
    recipe: FavoriteRecipe,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = recipe.thumbnailUrl,
                contentDescription = recipe.name,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = listOf(recipe.category, recipe.area)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun IngredientRow(ingredient: Ingredient) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = ingredient.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = ingredient.measure,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ScreenState(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    errorMessage: String?,
    emptyMessage: String,
    isEmpty: Boolean,
    onRetry: () -> Unit,
    content: @Composable () -> Unit
) {
    when {
        isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        errorMessage != null && isEmpty -> {
            EmptyState(
                modifier = modifier,
                title = "Something went wrong",
                message = errorMessage,
                actionLabel = "Try again",
                onAction = onRetry
            )
        }

        isEmpty -> {
            EmptyState(
                modifier = modifier,
                title = "Nothing here yet",
                message = emptyMessage
            )
        }

        else -> content()
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun recipeTopBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
)
