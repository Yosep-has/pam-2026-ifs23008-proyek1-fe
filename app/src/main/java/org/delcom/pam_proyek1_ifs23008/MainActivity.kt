package org.delcom.pam_proyek1_ifs23008

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_proyek1_ifs23008.prefs.ThemePref
import org.delcom.pam_proyek1_ifs23008.ui.UIApp
import org.delcom.pam_proyek1_ifs23008.ui.theme.DelcomTheme
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.AuthViewModel
import org.delcom.pam_proyek1_ifs23008.ui.viewmodels.FarmViewModel
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val farmViewModel: FarmViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var themePref: ThemePref

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by themePref.isDarkMode.collectAsState(initial = false)
            DelcomTheme(darkTheme = isDarkMode) {
                UIApp(
                    farmViewModel = farmViewModel,
                    authViewModel = authViewModel,
                    themePref = themePref
                )
            }
        }
    }
}