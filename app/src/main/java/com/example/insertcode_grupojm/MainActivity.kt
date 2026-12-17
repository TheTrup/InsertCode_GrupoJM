package com.example.insertcode_grupojm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.insertcode_grupojm.navigation.AppNavigation
import com.example.insertcode_grupojm.navigation.NavigationViewModel
import com.example.insertcode_grupojm.ui.theme.InsertCode_GrupoJMTheme
import com.example.insertcode_grupojm.viewmodel.Fabrica
import com.example.insertcode_grupojm.viewmodel.LoginViewModel

class MainActivity : ComponentActivity() {

    private val navigationViewModel: NavigationViewModel by viewModels()
    private val loginViewModel: LoginViewModel by viewModels { Fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Los repositorios deben existir antes de crear cualquier ViewModel.
        AppContainer.init(applicationContext)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var modoOscuro by rememberSaveable { mutableStateOf(false) }

            InsertCode_GrupoJMTheme(darkTheme = modoOscuro) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        navigationViewModel = navigationViewModel,
                        loginViewModel = loginViewModel,
                        isDarkMode = modoOscuro,
                        onToggleDarkMode = { modoOscuro = !modoOscuro }
                    )
                }
            }
        }
    }
}
