package pt.cesae.recipebook_droid.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface APIServices {
    //GEt list all categories:
    //www.themealdb.com/api/json/v1/1/categories.php
   //Endpoint ex:
    @GET("categories.php")
    suspend fun getCategories(): CategoriesResponse

    //GET recipes for a specific category:
    //Endpoint ex:www.themealdb.com/api/json/v1/1/filter.php?c=Seafood
    @GET("filter.php")
    suspend fun getCategoryMeals(
        @Query("c") category: String
    ): MealsResponse

    //Get an meal recipes and details
    //Endpoint ex: www.themealdb.com/api/json/v1/1/lookup.php?i=52772
    @GET("lookup.php")
    suspend fun getMealDetails(
        @Query("i") mealId: String
    ): MealDetailsResponse
}
