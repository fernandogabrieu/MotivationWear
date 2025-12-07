package br.edu.utfpr.motivationwear.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.tooling.preview.devices.WearDevices
import br.edu.utfpr.motivationwear.presentation.theme.MotivationWearTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        setContent {
            WearApp()
        }
    }
}

@Composable
fun WearApp() {
    MotivationWearTheme {
        val scope = rememberCoroutineScope()

        var advice by remember {
            mutableStateOf("Touch \"Refresh\" to receive a advice 🙂")
        }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        Scaffold(
            timeText = { TimeText() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colors.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = "Daily Advice",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colors.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    when {
                        loading -> {
                            Text(
                                text = "Loading...",
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> {
                            Text(
                                text = advice,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    error?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = it,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.error
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                loading = true
                                error = null
                                try {
                                    advice = fetchAdvice()
                                } catch (e: Exception) {
                                    error = "Error getting advice 😕"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    ) {
                        Text(
                            text = "Refresh",
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

/*
Faz um GET em https://api.adviceslip.com/advice. Response vem em JSON no seguinte formato exemplo:
{
    "slip":
    {
        "slip_id": "...",
        "advice": "..."
    }
}
*/
suspend fun fetchAdvice(): String = withContext(Dispatchers.IO) {
    val url = URL("https://api.adviceslip.com/advice")
    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connect()

        val responseText = connection.inputStream
            .bufferedReader()
            .use { it.readText() }

        // Parse simples com JSONObject
        val json = JSONObject(responseText)
        val slip = json.getJSONObject("slip")
        slip.getString("advice")
    } finally {
        connection.disconnect()
    }
}

@Preview(device = WearDevices.SQUARE, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp()
}