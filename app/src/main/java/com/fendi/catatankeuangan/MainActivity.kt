package com.fendi.catatankeuangan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fendi.catatankeuangan.ui.AppNav
import com.fendi.catatankeuangan.ui.theme.CatatanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatatanTheme {
                AppNav()
            }
        }
    }
}
