package com.brightcast.taskdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.brightcast.taskdiary.ui.DiaryRoot
import com.brightcast.taskdiary.ui.DiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repo = (application as DiaryApp).repository
        setContent {
            DiaryTheme {
                DiaryRoot(repo)
            }
        }
    }
}
