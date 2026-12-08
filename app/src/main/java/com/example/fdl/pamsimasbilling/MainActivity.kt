package com.example.fdl.pamsimasbilling

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.fdl.pamsimasbilling.data.DataManager
import com.example.fdl.pamsimasbilling.ui.AppBottomNavigation
import com.example.fdl.pamsimasbilling.ui.BottomNavScreen
import com.example.fdl.pamsimasbilling.ui.screens.CustomersScreen
import com.example.fdl.pamsimasbilling.ui.screens.HutangScreen
import com.example.fdl.pamsimasbilling.ui.screens.LaporanScreen
import com.example.fdl.pamsimasbilling.ui.screens.MeterScreen
import com.example.fdl.pamsimasbilling.ui.screens.SettingsScreen
import com.example.fdl.pamsimasbilling.ui.screens.WelcomeScreen
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cek keamanan dasar (jika ini yang bikin crash, kita bisa tahu nanti)
        if (!AppUtils.ok(this)) {
            finish()
            System.exit(0)
            return
        }

        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    val sharedPref = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)

    val pamsName = sharedPref.getString("PAMS_NAME", null)
    var showWelcome by remember { mutableStateOf(pamsName.isNullOrEmpty()) }

    if (showWelcome) {
        WelcomeScreen(
            onFinishedSetup = { name, phone ->
                if (name.isNotBlank()) {
                    sharedPref.edit().apply {
                        putString("PAMS_NAME", name)
                        putString("PAMS_PHONE", phone)
                        apply()
                    }
                    showWelcome = false
                }
            }
        )
    } else {
        MainScreen(
            dataManager = dataManager,
            showExpiryWarning = false,
            onDismissExpiryWarning = { },
            daysRemaining = 0
        )
    }
}

@Composable
fun MainScreen(
    dataManager: DataManager,
    showExpiryWarning: Boolean,
    onDismissExpiryWarning: () -> Unit,
    daysRemaining: Int
) {
    var currentScreen by remember { mutableStateOf<BottomNavScreen>(BottomNavScreen.Meter) }

    val isEnglish = remember {
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        lang != "in" && lang != "id"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AppBottomNavigation(
                currentScreen = currentScreen,
                isEnglish = isEnglish,
                onScreenSelected = { selected ->
                    currentScreen = selected
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                BottomNavScreen.Meter -> MeterScreen()
                BottomNavScreen.Customers -> CustomersScreen()
                BottomNavScreen.Arrears -> HutangScreen()
                BottomNavScreen.Reports -> LaporanScreen()
                BottomNavScreen.Settings -> SettingsScreen(onAdminUnlocked = {})
            }
        }
    }
}
