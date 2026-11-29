package com.hussein.scicalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hussein.scicalc.core.ui.theme.SciCalcTheme
import com.hussein.scicalc.feature.calculator.presentation.CalculatorRoute
import com.hussein.scicalc.feature.calculator.presentation.CalculatorViewModel
import com.hussein.scicalc.feature.history.presentation.HistoryRoute
import com.hussein.scicalc.feature.history.presentation.HistoryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = (application as SciCalcApp).historyRepository
        val factory = viewModelFactory {
            initializer { CalculatorViewModel(repository) }
            initializer { HistoryViewModel(repository) }
        }
        setContent {
            SciCalcTheme {
                // The interface is Arabic, so it is laid out right-to-left whatever the phone language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val calculator: CalculatorViewModel = viewModel(factory = factory)
                    val history: HistoryViewModel = viewModel(factory = factory)
                    var showHistory by rememberSaveable { mutableStateOf(false) }

                    BackHandler(enabled = showHistory) { showHistory = false }

                    Crossfade(targetState = showHistory, label = "screen") { onHistory ->
                        if (onHistory) {
                            HistoryRoute(
                                viewModel = history,
                                onBack = { showHistory = false },
                                onPick = { entry ->
                                    calculator.loadFromHistory(entry)
                                    showHistory = false
                                },
                            )
                        } else {
                            CalculatorRoute(viewModel = calculator, onOpenHistory = { showHistory = true })
                        }
                    }
                }
            }
        }
    }
}
