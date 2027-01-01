package app.fitness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.fitness.core.ui.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { AppNavigation(application as FitnessApp) } }
    }

    override fun onStart() {
        super.onStart()
        val app = application as FitnessApp
        app.lock.opened()
        app.updates.checkDaily()
    }

    override fun onStop() {
        super.onStop()
        // Turning the phone also stops the screen for a moment.
        if (!isChangingConfigurations) (application as FitnessApp).lock.left()
    }
}
