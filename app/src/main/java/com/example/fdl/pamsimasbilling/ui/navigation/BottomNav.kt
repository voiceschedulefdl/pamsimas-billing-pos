package com.example.fdl.pamsimasbilling.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed class BottomNavScreen(
    val route: String,
    val titleId: String,
    val titleEn: String,
    val icon: ImageVector
) {
    object Meter : BottomNavScreen("meter", "Meter", "Meter", Icons.Default.Home)
    object Customers : BottomNavScreen("customers", "Pelanggan", "Customers", Icons.Default.Person)
    object Arrears : BottomNavScreen("arrears", "Hutang", "Debts", Icons.Default.List)
    object Reports : BottomNavScreen("reports", "Laporan", "Reports", Icons.Default.DateRange)
    object Settings : BottomNavScreen("settings", "Setelan", "Settings", Icons.Default.Settings)

    fun title(isEnglish: Boolean): String = if (isEnglish) titleEn else titleId
}

@Composable
fun AppBottomNavigation(
    currentScreen: BottomNavScreen,
    isEnglish: Boolean = false,
    onScreenSelected: (BottomNavScreen) -> Unit
) {
    val items = listOf(
        BottomNavScreen.Meter,
        BottomNavScreen.Customers,
        BottomNavScreen.Arrears,
        BottomNavScreen.Reports,
        BottomNavScreen.Settings
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        items.forEach { screen ->
            val labelText = screen.title(isEnglish)
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = labelText) },
                label = {
                    Text(
                        text = labelText,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selected = currentScreen == screen,
                onClick = { onScreenSelected(screen) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF1B4F72),
                    selectedTextColor = Color(0xFF1B4F72),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFEBF5FB)
                )
            )
        }
    }
}