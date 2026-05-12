package com.banlang.petai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.banlang.petai.ui.PetAiApp
import com.banlang.petai.ui.theme.PetAiBanLangTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PetAiBanLangTheme {
                PetAiApp()
            }
        }
    }
}
