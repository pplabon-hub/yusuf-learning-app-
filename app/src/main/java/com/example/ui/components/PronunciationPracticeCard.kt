package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.SpeechTalkBackManager
import com.example.audio.TalkBackListenState
import com.example.audio.VoiceAndMusicEngine
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet
import java.util.Locale
import kotlin.math.abs

/**
 * Pure, child-friendly fuzzy speech matcher for 5-year-old multilingual pronunciation practice
 * (English, Bangla, Arabic, Numbers, Colors).
 */
object PronunciationMatcher {

    private val arabicDiacriticsRegex = Regex("[\\u064B-\\u065F\\u0670]")
    private val punctuationRegex = Regex("[\\p{Punct}।,!؟?\"'()\\[\\]{}]")
    private val multiSpaceRegex = Regex("\\s+")

    private val englishLetterPhonetics: Map<String, Set<String>> = mapOf(
        "a" to setOf("a", "ay", "eh", "ei", "hey"),
        "b" to setOf("b", "be", "bee", "bi"),
        "c" to setOf("c", "see", "sea", "si"),
        "d" to setOf("d", "dee", "di"),
        "e" to setOf("e", "ee", "he"),
        "f" to setOf("f", "ef", "eff"),
        "g" to setOf("g", "gee", "ji"),
        "h" to setOf("h", "aitch", "age", "each"),
        "i" to setOf("i", "eye", "ai"),
        "j" to setOf("j", "jay", "je"),
        "k" to setOf("k", "kay", "ke", "ok"),
        "l" to setOf("l", "el", "ell"),
        "m" to setOf("m", "em", "am"),
        "n" to setOf("n", "en", "in"),
        "o" to setOf("o", "oh", "owe"),
        "p" to setOf("p", "pee", "pea", "pi"),
        "q" to setOf("q", "cue", "queue", "kyu"),
        "r" to setOf("r", "are", "ar"),
        "s" to setOf("s", "es", "ess"),
        "t" to setOf("t", "tea", "tee", "ti"),
        "u" to setOf("u", "you", "ewe", "yu"),
        "v" to setOf("v", "vee", "vi"),
        "w" to setOf("w", "double u", "double you"),
        "x" to setOf("x", "ex", "eggs"),
        "y" to setOf("y", "why", "wai"),
        "z" to setOf("z", "zee", "zed", "zi")
    )

    private val numberAliases: Map<String, Set<String>> = mapOf(
        "1" to setOf("1", "one", "won", "এক", "১", "١"),
        "2" to setOf("2", "two", "too", "to", "দুই", "২", "٢"),
        "3" to setOf("3", "three", "tree", "তিন", "৩", "٣"),
        "4" to setOf("4", "four", "for", "চার", "৪", "٤"),
        "5" to setOf("5", "five", "পাঁচ", "পাচ", "৫", "٥"),
        "6" to setOf("6", "six", "ছয়", "ছয়", "৬", "٦"),
        "7" to setOf("7", "seven", "সাত", "৭", "٧"),
        "8" to setOf("8", "eight", "ate", "আট", "৮", "٨"),
        "9" to setOf("9", "nine", "নয়", "নয়", "৯", "٩"),
        "10" to setOf("10", "ten", "দশ", "১০", "١٠")
    )

    fun normalize(raw: String): String {
        val noDiacritics = arabicDiacriticsRegex.replace(raw, "")
        val noPunct = punctuationRegex.replace(noDiacritics, " ")
        return multiSpaceRegex.replace(noPunct.trim(), " ").lowercase(Locale.ROOT)
    }

    fun isChildMatch(
        spoken: String,
        expectedSymbol: String,
        expectedWord: String,
        extraHints: List<String> = emptyList()
    ): Boolean {
        val normSpoken = normalize(spoken)
        if (normSpoken.isBlank()) return false

        val spokenTokens = normSpoken.split(" ").filter { it.isNotBlank() }
        val candidates = linkedSetOf<String>()

        fun addCandidate(raw: String) {
            val n = normalize(raw)
            if (n.isNotBlank()) {
                candidates.add(n)
                englishLetterPhonetics[n]?.let { candidates.addAll(it) }
                numberAliases[n]?.let { candidates.addAll(it) }
                n.split(" ").filter { it.length >= 2 }.forEach { candidates.add(it) }
            }
        }

        addCandidate(expectedSymbol)
        addCandidate(expectedWord)
        extraHints.forEach { addCandidate(it) }

        if (candidates.isEmpty()) return false

        // 1. Direct token or whole-phrase match
        if (normSpoken in candidates) return true
        if (spokenTokens.any { it in candidates }) return true

        // 2. Substring match for multi-char words or non-ASCII (Bangla / Arabic) letters
        for (cand in candidates) {
            val isNonAsciiSingle = cand.length == 1 && cand[0].code > 127
            if ((cand.length >= 2 || isNonAsciiSingle) && normSpoken.contains(cand)) {
                return true
            }
        }

        // 3. Gentle edit-distance tolerance (<= 1) for 5-year-old pronunciation variations
        for (token in spokenTokens) {
            for (cand in candidates) {
                if (cand.length >= 4 && abs(token.length - cand.length) <= 1) {
                    if (levenshtein(token, cand) <= 1) return true
                }
            }
        }

        return false
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + cost)
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}

private sealed interface PronunciationFeedback {
    data object Ready : PronunciationFeedback
    data class Matched(val heardText: String) : PronunciationFeedback
    data class TryAgain(val heardText: String) : PronunciationFeedback
}

@Composable
fun PronunciationPracticeCard(
    symbol: String,
    emoji: String,
    expectedWord: String,
    pronunciationHint: String,
    speechText: String,
    speechLocaleTag: String,
    accentColor: Color,
    childNameBn: String,
    voiceEngine: VoiceAndMusicEngine,
    speechManager: SpeechTalkBackManager,
    listenState: TalkBackListenState,
    onPronunciationMatched: () -> Unit,
    extraMatchHints: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var feedback by remember(symbol, expectedWord) { mutableStateOf<PronunciationFeedback>(PronunciationFeedback.Ready) }
    var bonusClaimedForItem by remember(symbol, expectedWord) { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }

    DisposableEffect(symbol, expectedWord) {
        onDispose {
            speechManager.stopListening()
        }
    }

    val startRecognition: () -> Unit = {
        permissionDeniedNote = null
        voiceEngine.stopSpeaking()
        voiceEngine.vibrateGentle()
        speechManager.clearError()
        speechManager.startListening(localeTag = speechLocaleTag) { transcript ->
            val matched = PronunciationMatcher.isChildMatch(
                spoken = transcript,
                expectedSymbol = symbol,
                expectedWord = expectedWord,
                extraHints = extraMatchHints
            )
            if (matched) {
                feedback = PronunciationFeedback.Matched(transcript)
                voiceEngine.vibrateGentle(strong = true)
                voiceEngine.playSuccessFanfare()
                voiceEngine.speak("সাবাশ $childNameBn! দারুণ বলেছো! $expectedWord!", "bn-BD")
                if (!bonusClaimedForItem) {
                    bonusClaimedForItem = true
                    onPronunciationMatched()
                }
            } else {
                feedback = PronunciationFeedback.TryAgain(transcript)
                voiceEngine.vibrateGentle()
                voiceEngine.playGentleTryAgain()
                voiceEngine.speak("খুব ভালো চেষ্টা $childNameBn! আরেকবার শোনো আর বলো!", "bn-BD")
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecognition()
        } else {
            permissionDeniedNote = "Microphone permission is needed to listen to your voice."
        }
    }

    val isListening = listenState is TalkBackListenState.Listening
    val rms = (listenState as? TalkBackListenState.Listening)?.rmsLevel ?: 0.15f
    val partial = (listenState as? TalkBackListenState.Listening)?.partialText.orEmpty()

    val pulseAnim = rememberInfiniteTransition(label = "mic_pulse")
    val micScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 480 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_btn_scale"
    )
    val wavePhase by pulseAnim.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart),
        label = "wave_phase"
    )

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("pronunciation_practice_card"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1A1432),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎤 Listen & Repeat",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PlasmaGold
                    )
                    Text(
                        text = "Say \"$symbol\" or \"$expectedWord\" for +10 Bonus Stars!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD9D4F0)
                    )
                }
                IconButton(
                    onClick = {
                        voiceEngine.vibrateGentle()
                        voiceEngine.speak(speechText, speechLocaleTag)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .testTag("pronunciation_listen_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Hear pronunciation example",
                        tint = Color.White
                    )
                }
            }

            // Center Target Card + Live Waveform
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = symbol,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                    Text(
                        text = emoji,
                        fontSize = 54.sp
                    )
                }
                Text(
                    text = expectedWord,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = pronunciationHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = PlasmaCyan,
                    textAlign = TextAlign.Center
                )

                // Live 7-bar rainbow voice visualizer
                val barColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold, PlasmaMint, PlasmaCyan, PlasmaViolet, PlasmaMagenta)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(42.dp)
                ) {
                    barColors.forEachIndexed { idx, col ->
                        val activeFraction = if (isListening) {
                            val wave = (kotlin.math.sin(wavePhase + idx * 0.85f) + 1f) * 0.5f
                            (0.25f + (rms * 0.55f) + (wave * 0.35f)).coerceIn(0.2f, 1f)
                        } else {
                            0.22f
                        }
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height((38f * activeFraction).dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (isListening) col else col.copy(alpha = 0.35f))
                        )
                    }
                }

                if (isListening && partial.isNotBlank()) {
                    Text(
                        text = "Hearing: \"$partial\"...",
                        style = MaterialTheme.typography.labelMedium,
                        color = PlasmaGold
                    )
                }
            }

            // Feedback Banner
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = feedback !is PronunciationFeedback.Ready || listenState is TalkBackListenState.Error || permissionDeniedNote != null,
                    enter = fadeIn() + scaleIn(initialScale = 0.92f)
                ) {
                    val (bg, borderCol, msg) = when {
                        permissionDeniedNote != null -> Triple(
                            Color(0xFF432034),
                            PlasmaPink,
                            permissionDeniedNote!!
                        )
                        listenState is TalkBackListenState.Error -> Triple(
                            Color(0xFF3E2448),
                            PlasmaOrange,
                            listenState.message
                        )
                        feedback is PronunciationFeedback.Matched -> Triple(
                            Color(0xFF103E36),
                            PlasmaMint,
                            "🌟 Yay! Heard \"${(feedback as PronunciationFeedback.Matched).heardText}\" — +10 Bonus Stars!"
                        )
                        feedback is PronunciationFeedback.TryAgain -> Triple(
                            Color(0xFF3B281A),
                            PlasmaGold,
                            "💛 Good try! Heard \"${(feedback as PronunciationFeedback.TryAgain).heardText}\". Tap 🔊 to hear & try again!"
                        )
                        else -> Triple(Color.Transparent, Color.Transparent, "")
                    }
                    if (msg.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(1.2.dp, borderCol),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (feedback is PronunciationFeedback.Matched) Icons.Default.CheckCircle else Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = borderCol,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Giant Squishy Mic CTA
                PlasmorphicBouncyButton(
                    onClick = {
                        if (isListening) {
                            speechManager.stopListening()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                startRecognition()
                            } else {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    gradientColors = if (isListening) {
                        listOf(PlasmaPink, PlasmaMagenta, PlasmaOrange)
                    } else {
                        listOf(PlasmaCyan, PlasmaViolet, PlasmaPink)
                    },
                    minHeight = 56.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(micScale)
                        .testTag("pronunciation_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Tap to say aloud",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) "Listening... Speak Now!" else "Tap Mic & Say \"$expectedWord\"!",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }
    }
}
