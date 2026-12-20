package com.bukkubukku

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 라이트 테마만 있어서 기기 다크 모드에서도 투명 바에 어두운 아이콘
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            // API 26 미만은 네비게이션 바 아이콘이 항상 흰색이라 검은 배경
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
        )
        val appGraph = (application as BukkuApplication).appGraph
        setContent {
            App(appGraph)
        }
    }
}
