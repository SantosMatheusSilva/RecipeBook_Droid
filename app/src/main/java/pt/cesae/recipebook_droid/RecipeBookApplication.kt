package pt.cesae.recipebook_droid

import android.app.Application
import pt.cesae.recipebook_droid.data.RecipeRepository
import pt.cesae.recipebook_droid.data.remote.RetrofitInstance

class RecipeBookApplication : Application() {
    val repository: RecipeRepository by lazy {
        RecipeRepository(api = RetrofitInstance.api)
    }
}
