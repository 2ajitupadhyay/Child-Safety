package com.android.ajit.childsafety.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class BlockingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Disabled back press so user cannot bypass
            }
        })
        
        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "these apps"

        setContent {
            var timeLeft by remember { mutableStateOf(5) }
            
            LaunchedEffect(Unit) {
                while (timeLeft > 0) {
                    kotlinx.coroutines.delay(1000)
                    timeLeft--
                }
                // Simulate home button press when countdown finishes
                val startMain = android.content.Intent(android.content.Intent.ACTION_MAIN)
                startMain.addCategory(android.content.Intent.CATEGORY_HOME)
                startMain.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(startMain)
                finish()
            }

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Red.copy(alpha = 0.9f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color.White,
                            modifier = Modifier.size(100.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Time's Up!",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "You've reached your daily screen time limit for $categoryName.",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Returning to Home in $timeLeft seconds...",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                // Simulate home button press to minimize the blocked app and this activity
                                val startMain = android.content.Intent(android.content.Intent.ACTION_MAIN)
                                startMain.addCategory(android.content.Intent.CATEGORY_HOME)
                                startMain.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                startActivity(startMain)
                                finish()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Red)
                        ) {
                            Text("Go to Home", modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
    }
}
