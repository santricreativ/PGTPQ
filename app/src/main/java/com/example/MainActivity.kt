package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.local.PgtpqDatabase
import com.example.data.repository.PgtpqRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize local database and core repository
        val database = PgtpqDatabase.getDatabase(applicationContext)
        val repository = PgtpqRepository(database.pgtpqDao())
        
        setContent {
            MyApplicationTheme {
                // Initialize the unified ViewModel
                val viewModel: PgtpqViewModel = remember {
                    PgtpqViewModel(repository)
                }
                
                var hasEnteredPortal by remember { mutableStateOf(false) }
                val currentRole by viewModel.currentRole.collectAsState()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Crossfade(
                        targetState = hasEnteredPortal,
                        label = "screen_navigation_fade"
                    ) { entered ->
                        if (!entered) {
                            LoginScreen(
                                viewModel = viewModel,
                                onNavigateToMain = {
                                    hasEnteredPortal = true
                                }
                            )
                        } else {
                            when (currentRole) {
                                UserRole.ADMIN, UserRole.MAHASISWA, UserRole.ALUMNI, UserRole.TAMU, UserRole.DOSEN -> {
                                    AlumniTamuScreen(
                                        viewModel = viewModel,
                                        onLogout = {
                                            viewModel.logout()
                                            hasEnteredPortal = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
