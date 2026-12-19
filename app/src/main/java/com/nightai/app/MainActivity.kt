package com.nightai.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var store: Store
    private var screen by mutableStateOf("home")
    private var current by mutableIntStateOf(-1)
    private var revision by mutableIntStateOf(0)
    private var draft by mutableStateOf("")
    private var busy by mutableStateOf(false)
    private var error by mutableStateOf("")
    private var menu by mutableStateOf(false)
    private var voice by mutableStateOf(false)

    private val speech = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { r ->
        voice = false

        if (r.resultCode == Activity.RESULT_OK) {
            val s = r.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()

            if (!s.isNullOrBlank()) {
                openNew()
                draft = s
                send()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        setContent { App() }
    }

    private fun openNew() {
        current = store.newChat()
        revision++
        draft = ""
        error = ""
        screen = "chat"
        menu = false
    }

    private fun openChat(i: Int) {
        current = i
        draft = ""
        error = ""
        screen = "chat"
        menu = false
    }

    private var scope: kotlinx.coroutines.CoroutineScope? = null

    private fun send() {
        val msg = draft.trim()

        if (msg.isEmpty() || busy || current < 0) return

        val id = current
        store.add(id, "user", msg)
        draft = ""
        revision++
        busy = true
        error = ""

        val history = store.messages(id)

        scope?.launch {
            try {
                val reply = OnlineApi.chat(
                    store.url,
                    store.token,
                    history
                )
                store.add(id, "assistant", reply)
            } catch (e: Exception) {
                error = e.message ?: "Connection failed"
            } finally {
                busy = false
                revision++
            }
        }
    }

    private fun listen() {
        try {
            voice = true

            speech.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        "hi-IN"
                    )
                }
            )
        } catch (_: Exception) {
            voice = false
            error = "Voice recognition उपलब्ध नहीं है।"
            screen = "chat"
            if (current < 0) openNew()
        }
    }

    @Composable
    private fun App() {
        scope = rememberCoroutineScope()

        val bg = Color(0xFF05070F)
        val cyan = Color(0xFF27E7FF)

        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = cyan,
                background = bg,
                surface = Color(0xFF151B2B)
            )
        ) {
            BackHandler(screen != "home" || menu) {
                if (menu) menu = false
                else screen = "home"
            }

            Box(
                Modifier.fillMaxSize().background(bg)
            ) {
                when (screen) {
                    "home" -> HomeScreen(cyan, bg)
                    "chats" -> ChatsScreen()
                    "chat" -> ChatScreen()
                    "settings" -> SettingsScreen()
                }
            }
        }
    }

    @Composable
    private fun HomeScreen(cyan: Color, bg: Color) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { listen() },
                        onDoubleTap = { menu = true }
                    )
                },
                contentAlignment = Alignment.Center
            ) {
                NightHomeOrb(
                    active = voice,
                    menuOpen = menu
                )
            }

            if (!menu) {
                Text(
                    "NIGHT AI",
                    Modifier.align(Alignment.TopCenter)
                        .statusBarsPadding().padding(24.dp),
                    color = cyan,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    "Tap: voice  •  Double tap: menu",
                    Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding().padding(24.dp),
                    color = Color.LightGray
                )
            }

            AnimatedVisibility(
                visible = menu,
                enter = fadeIn() + scaleIn(initialScale = .92f),
                exit = fadeOut() + scaleOut(targetScale = .92f)
            ) {
                Box(
                    Modifier.fillMaxSize()
                        .background(bg.copy(alpha = .96f))
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(20.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "NIGHT AI",
                                Modifier.weight(1f),
                                color = cyan,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            TextButton(onClick = { menu = false }) {
                                Text("Close")
                            }
                        }

                        NightHomeOrb(
                            active = false,
                            menuOpen = true,
                            modifier = Modifier.size(150.dp)
                        )

                        Text(
                            "Main menu",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Button(
                            onClick = { openNew() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("New chat")
                        }

                        OutlinedButton(
                            onClick = {
                                screen = "chats"
                                menu = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Chat history")
                        }

                        OutlinedButton(
                            onClick = {
                                menu = false
                                listen()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Voice chat")
                        }

                        OutlinedButton(
                            onClick = {
                                screen = "settings"
                                menu = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Settings")
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ChatsScreen() {
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Chats", style = MaterialTheme.typography.headlineMedium)

            Button(onClick = { openNew() }) {
                Text("New chat")
            }

            val chats = remember(revision) { store.chats() }

            Column(
                Modifier.weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                for (i in chats.length() - 1 downTo 0) {
                    TextButton(onClick = { openChat(i) }) {
                        Text(
                            chats.optJSONObject(i)
                                ?.optString("title") ?: "Chat"
                        )
                    }
                }
            }

            Button(onClick = { screen = "home" }) {
                Text("Home")
            }
        }
    }

    @Composable
    private fun ChatScreen() {
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row {
                TextButton(onClick = { screen = "chats" }) {
                    Text("History")
                }
                TextButton(onClick = { openNew() }) {
                    Text("New chat")
                }
                TextButton(onClick = { screen = "home" }) {
                    Text("Home")
                }
            }

            val msgs = remember(current, revision) {
                store.messages(current)
            }
            val scroll = rememberScrollState()

            LaunchedEffect(revision) {
                scroll.animateScrollTo(scroll.maxValue)
            }

            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (i in 0 until msgs.length()) {
                    val m = msgs.optJSONObject(i) ?: continue

                    Text(
                        (if (m.optString("role") == "user")
                            "You: " else "NIGHT: ") +
                            m.optString("content")
                    )
                }

                if (busy) Text("NIGHT is thinking…")

                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Message NIGHT") }
            )

            Row {
                Button(
                    onClick = { send() },
                    enabled = !busy && draft.isNotBlank()
                ) {
                    Text("Send")
                }

                TextButton(onClick = { listen() }) {
                    Text("Voice")
                }
            }
        }
    }

    @Composable
    private fun SettingsScreen() {
        var url by remember { mutableStateOf(store.url) }
        var token by remember { mutableStateOf(store.token) }
        var saved by remember { mutableStateOf(false) }

        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = url,
                onValueChange = {
                    url = it
                    saved = false
                },
                label = { Text("HTTPS server URL") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = token,
                onValueChange = {
                    token = it
                    saved = false
                },
                label = { Text("App token") },
                visualTransformation =
                    androidx.compose.ui.text.input.PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = {
                store.url = url
                store.token = token
                saved = true
            }) {
                Text("Save")
            }

            if (saved) Text("Saved")

            Button(onClick = { screen = "home" }) {
                Text("Home")
            }
        }
    }
}
