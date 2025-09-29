package self.interview.weatherforecast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import self.interview.weatherforecast.ui.WeatherApp
import self.interview.weatherforecast.ui.theme.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val colorScheme = mainDarkColorScheme()
            
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as ComponentActivity).window
                    window.statusBarColor = colorScheme.primary.toArgb()
                    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                }
            }
            
            MaterialTheme(
                colorScheme = colorScheme,
                typography = MaterialTheme.typography
            ) {
                WeatherApp()
            }
        }
    }
}

@Composable
private fun mainDarkColorScheme() = darkColorScheme(
    primary = MainPrimary,
    onPrimary = MainOnPrimary,
    primaryContainer = MainPrimaryContainer,
    onPrimaryContainer = MainOnPrimaryContainer,
    
    secondary = MainSecondary,
    onSecondary = MainOnSecondary,
    secondaryContainer = MainSecondaryContainer,
    onSecondaryContainer = MainOnSecondaryContainer,
    
    tertiary = MainTertiary,
    onTertiary = MainOnTertiary,
    tertiaryContainer = MainTertiaryContainer,
    onTertiaryContainer = MainOnTertiaryContainer,
    
    error = MainError,
    onError = MainOnError,
    errorContainer = MainErrorContainer,
    onErrorContainer = MainOnErrorContainer,
    
    background = MainBackground,
    onBackground = MainOnBackground,
    surface = MainSurface,
    onSurface = MainOnSurface,
    surfaceVariant = MainSurfaceVariant,
    onSurfaceVariant = MainOnSurfaceVariant,
    
    outline = MainOutline,
    outlineVariant = MainOutlineVariant,
    scrim = MainScrim,
    inverseSurface = MainInverseSurface,
    inverseOnSurface = MainInverseOnSurface,
    inversePrimary = MainInversePrimary
)