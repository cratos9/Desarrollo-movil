
package com.example.redsocial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.redsocial.data.local.AppDatabase
import com.example.redsocial.data.repository.PublicacionRepository
import com.example.redsocial.ui.screens.InicioScreen
import com.example.redsocial.ui.theme.RedSocialTheme
import com.example.redsocial.viewmodel.PublicacionViewModel
import com.example.redsocial.viewmodel.PublicacionViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PublicacionRepository(database.publicacionDao())
        val factory = PublicacionViewModelFactory(repository)
        setContent {
            RedSocialTheme {
                val publicacionViewModel: PublicacionViewModel = viewModel(factory = factory)
                InicioScreen(viewModel = publicacionViewModel)
            }
        }
    }
}
