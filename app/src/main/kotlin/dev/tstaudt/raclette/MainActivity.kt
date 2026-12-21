package dev.tstaudt.raclette

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.tstaudt.raclette.ui.PlannerApp
import dev.tstaudt.raclette.ui.RacletteTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: PlannerViewModel = viewModel()
            val plan by viewModel.plan.collectAsStateWithLifecycle()
            val dark = isSystemInDarkTheme()
            // again on every theme change, so the status bar icons stay readable
            LaunchedEffect(dark) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(style, style)
            }
            RacletteTheme { PlannerApp(plan, viewModel::update, viewModel.welcomed, viewModel::onWelcomed) }
        }
    }
}
