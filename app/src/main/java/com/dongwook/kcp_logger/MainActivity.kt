package com.dongwook.kcp_logger

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.dongwook.kcp_logger.ui.theme.KcploggerTheme
import com.dongwook.debuglog.DebugLog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        testDebugLog()
        testDebugLog("Testing DebugLog Plugin", 100)
        testDebugLog(1, 10)
        runCatching { testDebugLog(0) }

        enableEdgeToEdge()
        setContent {
            KcploggerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Text(
                        text = "Hello DongWook!",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    @DebugLog
    private fun testDebugLog() {
    }

    @DebugLog
    private fun testDebugLog(message: String, count: Int): String {
        return "$message: $count"
    }

    @DebugLog
    private fun testDebugLog(a: Int, b: Int): Int {
        return a + b
    }

    @DebugLog
    private fun testDebugLog(a: Int): Int {
        return 100 / a
    }
}