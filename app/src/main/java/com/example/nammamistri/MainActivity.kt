package com.example.nammamistri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nammamistri.data.AppDatabase
import com.example.nammamistri.ui.NammaMistriApp
import com.example.nammamistri.ui.theme.NammaMistriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val dao = AppDatabase.get(this).nammaMistriDao()
        setContent {
            NammaMistriTheme {
                NammaMistriApp(dao = dao)
            }
        }
    }
}
