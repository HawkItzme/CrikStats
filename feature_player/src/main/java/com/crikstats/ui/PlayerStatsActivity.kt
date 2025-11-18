package com.crikstats.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crikstats.AppEntryPoint
import com.crikstats.data.PlayerRepository
import dagger.hilt.android.EntryPointAccessors


class PlayerStatsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Get PlayerRepository from Hilt component via EntryPoint
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            AppEntryPoint::class.java
        )
        val repository: PlayerRepository = entryPoint.playerRepository()

        //Create a ViewModel factory for the feature's ViewModel
        val factory = PlayerStatsViewModelFactory(repository)

        enableEdgeToEdge()
        setContent {
            PlayerStatsScreen(factory)
        }
    }
}

@Composable
fun PlayerStatsScreen(
    factory: ViewModelProvider.Factory? = null,
    playerStatsViewModel: PlayerStatsViewModel = viewModel(factory = factory)
) {
    val uiState by playerStatsViewModel.uiState.collectAsState()

    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Name: ${uiState.name ?: "Virat Kohli"}")
            Text(text = "Matches: ${uiState.matches ?: 253}")
            Text(text = "Average: ${uiState.average ?: 57.8}")
        }
    }
}