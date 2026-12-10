package com.apextrade.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.apextrade.pro.ui.screens.ApexTradeProScreen
import com.apextrade.pro.ui.theme.ApexTradeProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ApexTradeProTheme {
                ApexTradeProScreen()
            }
        }
    }
}
