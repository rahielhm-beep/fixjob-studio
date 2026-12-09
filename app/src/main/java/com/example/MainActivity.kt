package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.native.*
import com.example.ui.theme.FixjobStudioTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.FixjobViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FixjobViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixjobStudioTheme {
                FixjobApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FixjobApp(viewModel: FixjobViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = state.currentScreen != AppScreen.EXPLORE) {
        viewModel.switchScreen(if (state.previousScreen != state.currentScreen) state.previousScreen else AppScreen.EXPLORE)
    }

    when (state.currentScreen) {
        AppScreen.EXPLORE -> ExploreNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.MATCHER -> ServiceMatcherNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.PROFILE -> ProProfileNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.CHECKOUT -> CheckoutNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.ORDERS -> OrdersNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.PRO_LEADS -> ProLeadsNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        AppScreen.ACCOUNT -> AccountNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
        else -> ExploreNativeScreen(viewModel = viewModel, state = state, modifier = Modifier.fillMaxSize())
    }
}
