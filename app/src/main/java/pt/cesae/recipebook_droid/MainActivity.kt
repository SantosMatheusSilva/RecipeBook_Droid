package pt.cesae.recipebook_droid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.cesae.recipebook_droid.ui.RecipeBookApp
import pt.cesae.recipebook_droid.ui.theme.RecipeBook_DroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipeBook_DroidTheme {
                RecipeBookApp()
            }
        }
    }
}
