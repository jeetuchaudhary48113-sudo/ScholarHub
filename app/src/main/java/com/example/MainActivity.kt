package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.repository.ScholarHubRepository
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.screens.MainAppView
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    
    // Initialize standard singletons
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "scholarhub_db"
        )
        .fallbackToDestructiveMigration() // Reset schemas securely if edited majorly
        .build()
    }
    
    private val repository: ScholarHubRepository by lazy {
        ScholarHubRepository(database)
    }

    // Instantiate State-Based Core ViewModel using Custom Companion Factories
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MainAppView(viewModel = viewModel)
                }
            }
        }
    }
}
