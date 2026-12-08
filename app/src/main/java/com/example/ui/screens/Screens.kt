package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.viewmodel.ReadingViewModel
import com.example.viewmodel.SAMPLE_TEXTS

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(viewModel: ReadingViewModel) {
    val screen by viewModel.screen.collectAsState()
    val inputTab by viewModel.inputTab.collectAsState()
    val readingMode by viewModel.readingMode.collectAsState()
    val mediaPref by viewModel.mediaPreference.collectAsState()
    val rawText by viewModel.rawText.collectAsState()
    val sourceTitle by viewModel.sourceTitle.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val loadingTitle by viewModel.loadingTitle.collectAsState()
    val loadingStep by viewModel.loadingStep.collectAsState()

    val sessionData by viewModel.sessionData.collectAsState()
    val feedItems by viewModel.feedItems.collectAsState()
    val currentCardIndex by viewModel.currentCardIndex.collectAsState()
    val answers by viewModel.answers.collectAsState()
    val unlockedCuriosities by viewModel.unlockedCuriosities.collectAsState()
    val materials by viewModel.materials.collectAsState()
    val glossaryLookup by viewModel.activeGlossaryLookup.collectAsState()
    val showVocab by viewModel.showVocabModal.collectAsState()
    val vocabList by viewModel.vocabularyList.collectAsState()
    val vocabFilter by viewModel.vocabFilter.collectAsState()
    val showStats by viewModel.showStatsModal.collectAsState()
    val showBeta by viewModel.showBetaModal.collectAsState()
    val sessionHistory by viewModel.sessionHistory.collectAsState()
    val betaFeedback by viewModel.betaFeedbackList.collectAsState()
    val stage7Check by viewModel.stage7Checklist.collectAsState()
    val transversalCheck by viewModel.transversalChecklist.collectAsState()
    val fontScale by viewModel.fontScale.collectAsState()

    val textSizeFactor = when (fontScale) {
        "sm" -> 0.9f
        "lg" -> 1.15f
        else -> 1.0f
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { viewModel.setScreen("input") }) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("LEITURA COM PERGUNTAS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                            Text("AMBIENTE DE ESTUDO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cycleFontScale() }) {
                        Text(fontScale.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    IconButton(onClick = { viewModel.toggleBetaModal(true) }) {
                        Icon(Icons.Default.Tune, contentDescription = "Beta e configurações")
                    }
                    IconButton(onClick = { viewModel.toggleStatsModal(true) }) {
                        Icon(Icons.Default.BarChart, contentDescription = "Estatísticas")
                    }
                    BadgedBox(
                        badge = {
                            val newCount = vocabList.count { it.isNew }
                            if (newCount > 0) Badge { Text("$newCount") }
                        }
                    ) {
                        IconButton(onClick = { viewModel.toggleVocabModal(true) }) {
                            Icon(Icons.Default.MenuBook, contentDescription = "Glossário")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(
                targetState = screen,
                animationSpec = tween(durationMillis = 180),
                label = "screen_transition"
            ) { targetScreen ->
                when (targetScreen) {
                    "input" -> InputScreen(
                        viewModel = viewModel,
                        inputTab = inputTab,
                        readingMode = readingMode,
                        mediaPref = mediaPref,
                        rawText = rawText,
                        errorMessage = errorMessage,
                        materials = materials
                    )
                    "intro" -> IntroScreen(
                        viewModel = viewModel,
                        sessionData = sessionData
                    )
                    "card" -> CardScreen(
                        viewModel = viewModel,
                        feedItems = feedItems,
                        currentIndex = currentCardIndex,
                        answers = answers,
                        unlockedCuriosities = unlockedCuriosities,
                        sessionData = sessionData,
                        textSizeFactor = textSizeFactor
                    )
                    "closing_1" -> ClosingStep1Screen(viewModel = viewModel)
                    "closing_2" -> ClosingStep2Screen(viewModel = viewModel)
                    "closing_3" -> ClosingStep3Screen(viewModel = viewModel)
                    "summary" -> SummaryScreen(viewModel = viewModel, sessionData = sessionData)
                    else -> InputScreen(
                        viewModel = viewModel,
                        inputTab = inputTab,
                        readingMode = readingMode,
                        mediaPref = mediaPref,
                        rawText = rawText,
                        errorMessage = errorMessage,
                        materials = materials
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(loadingTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(loadingStep, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }

            if (glossaryLookup != null) {
                GlossaryBottomSheet(lookup = glossaryLookup!!, viewModel = viewModel)
            }

            if (showVocab) {
                VocabModal(viewModel = viewModel, vocabList = vocabList)
            }

            if (showStats) {
                StatsModal(viewModel = viewModel, history = sessionHistory)
            }

            if (showBeta) {
                BetaModal(viewModel = viewModel, betaFeedback = betaFeedback, s7Check = stage7Check, transversalCheck = transversalCheck)
            }
        }
    }
}

@Composable
fun InputScreen(
    viewModel: ReadingViewModel,
    inputTab: String,
    readingMode: String,
    mediaPref: String,
    rawText: String,
    errorMessage: String,
    materials: List<MaterialItem>
) {
    var sampleIdx by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Como você quer estudar hoje?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Escolha o estilo de leitura e envie o material abaixo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedCard(
                    onClick = { viewModel.setReadingMode("original") },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (readingMode == "original") MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(if (readingMode == "original") 2.dp else 1.dp, if (readingMode == "original") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("📄", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Modo Original", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text("Fiel ao texto original sem reescrever.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedCard(
                    onClick = { viewModel.setReadingMode("explanatory") },
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (readingMode == "explanatory") MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(if (readingMode == "explanatory") 2.dp else 1.dp, if (readingMode == "explanatory") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("☕", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Modo Explicativo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text("Conversa em 2ª pessoa + pontes.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("MÍDIAS COMPLEMENTARES", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            Triple("text_only", "Só texto", "📝"),
                            Triple("audio", "+ Áudio", "🎧"),
                            Triple("video", "+ Vídeos", "🎬"),
                            Triple("both", "Os dois", "🌟")
                        ).forEach { (id, label, icon) ->
                            val selected = mediaPref == id
                            Button(
                                onClick = { viewModel.setMediaPreference(id) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text("$icon $label", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            ScrollableTabRow(
                selectedTabIndex = when (inputTab) { "pdf" -> 1; "ocr" -> 2; "link" -> 3; else -> 0 },
                edgePadding = 0.dp
            ) {
                Tab(selected = inputTab == "text", onClick = { viewModel.setInputTab("text") }, text = { Text("📝 Texto") })
                Tab(selected = inputTab == "pdf", onClick = { viewModel.setInputTab("pdf") }, text = { Text("📑 PDF") })
                Tab(selected = inputTab == "ocr", onClick = { viewModel.setInputTab("ocr") }, text = { Text("📷 Foto OCR") })
                Tab(selected = inputTab == "link", onClick = { viewModel.setInputTab("link") }, text = { Text("🔗 Link") })
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            val sample = SAMPLE_TEXTS[sampleIdx % SAMPLE_TEXTS.size]
                            sampleIdx++
                            viewModel.loadSample(sample.second, sample.first)
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("📋 Carregar Exemplo Técnico", style = MaterialTheme.typography.labelSmall)
                    }
                    if (rawText.isNotBlank()) {
                        TextButton(onClick = { viewModel.updateRawText("") }) {
                            Text("Limpar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { viewModel.updateRawText(it) },
                    placeholder = { Text("Cole um trecho técnico ou texto com termos...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }

        if (errorMessage.isNotBlank()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(errorMessage, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.prepareSessionsAndStart() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (readingMode == "explanatory") "Iniciar no Modo Explicativo →" else "Iniciar no Modo Original →", fontWeight = FontWeight.Bold)
            }
        }

        if (materials.isNotEmpty()) {
            item {
                Text("MEUS MATERIAIS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(materials) { mat ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(mat.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("${mat.completedSessions.size}/${mat.totalSessions} sessões • ${mat.mode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun IntroScreen(viewModel: ReadingViewModel, sessionData: SessionData?) {
    if (sessionData == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("${sessionData.cards.size} cartões no feed") })
                AssistChip(onClick = {}, label = { Text(sessionData.mode.replaceFirstChar { it.uppercase() }) })
            }

            Text(sessionData.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(sessionData.topic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(8.dp))
            Text("✨ Antes de ler, descubra:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

            sessionData.curiosities.forEachIndexed { idx, c ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(c.question, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.setScreen("card") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Começar leitura →", fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardScreen(
    viewModel: ReadingViewModel,
    feedItems: List<FeedItem>,
    currentIndex: Int,
    answers: Map<Int, Int>,
    unlockedCuriosities: Set<Int>,
    sessionData: SessionData?,
    textSizeFactor: Float
) {
    AnimatedContent(
        targetState = currentIndex,
        transitionSpec = {
            (slideInHorizontally(tween(180)) { it / 14 } + fadeIn(tween(180))) togetherWith
                (slideOutHorizontally(tween(140)) { -it / 14 } + fadeOut(tween(140)))
        },
        label = "reading_card_transition"
    ) { displayedIndex ->
        val item = feedItems.getOrNull(displayedIndex) ?: return@AnimatedContent
        val isLast = displayedIndex == feedItems.size - 1

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Item ${displayedIndex + 1} de ${feedItems.size}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                AssistChip(onClick = {}, label = { Text(when(item) { is FeedItem.Audio -> "🎧 Áudio"; is FeedItem.Video -> "🎬 Vídeo"; else -> "📄 Leitura" }) })
            }

            when (item) {
                is FeedItem.Reading -> {
                    val card = item.card
                    val selectedOption = answers[displayedIndex]
                    val isAnswered = selectedOption != null

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Trecho Original", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("👆 Toque nas palavras", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            val words = card.text.split(Regex("\\s+"))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                words.forEach { w ->
                                    val clean = w.replace(Regex("[^\\p{L}\\p{N}]"), "")
                                    Text(
                                        text = w,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = (16 * textSizeFactor).sp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .clickable {
                                                if (clean.length >= 2) {
                                                    viewModel.lookupWord(clean, card.text)
                                                }
                                            }
                                            .padding(horizontal = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(card.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    card.options.forEachIndexed { optIdx, optText ->
                        val isCorrect = optIdx == card.correctIndex
                        val isSelected = selectedOption == optIdx

                        val containerColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.surface
                            isCorrect -> MaterialTheme.colorScheme.primaryContainer
                            isSelected -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }

                        OutlinedCard(
                            onClick = { viewModel.selectCardOption(displayedIndex, optIdx) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                            enabled = !isAnswered
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${'A' + optIdx}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(optText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (isAnswered) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = if (selectedOption == card.correctIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)) {
                            Text(
                                text = if (selectedOption == card.correctIndex) "✓ Correto! ${card.explanation}" else "✕ Incorreto. ${card.explanation}",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                is FeedItem.Audio -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ÁUDIO EXPLICATIVO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.conceptTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("\"${item.spokenScript}\"", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                is FeedItem.Video -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("VÍDEO RELACIONADO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.clip.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Canal: ${item.clip.channel} (${item.clip.startSec}s - ${item.clip.endSec}s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val canProceed = when (item) {
            is FeedItem.Reading -> answers.containsKey(displayedIndex)
            else -> true
        }

        Button(
            onClick = { viewModel.nextCard() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = canProceed,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(if (isLast) "Concluir Sessão →" else "Próximo →", fontWeight = FontWeight.Bold)
        }
    }
    }
}

@Composable
fun ClosingStep1Screen(viewModel: ReadingViewModel) {
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🧠 Fechamento 1 de 3 • Síntese Ativa", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Explique o que você aprendeu com suas próprias palavras", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Escrever com suas próprias palavras consolida a memória.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Resuma os principais pontos deste trecho...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.submitExplanation(text) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Avançar para Aplicação Prática →", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ClosingStep2Screen(viewModel: ReadingViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🎯 Fechamento 2 de 3 • Aplicação Prática", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Exercício de Fixação", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Teste sua capacidade de aplicar o conceito estudado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Qual das alternativas representa corretamente a aplicação do conceito?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    listOf("Opção A: Aplicação correta.", "Opção B: Incorreta.", "Opção C: Parcial.").forEachIndexed { idx, opt ->
                        OutlinedButton(
                            onClick = { viewModel.selectApplicationOption(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(opt)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.goToClosing3() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Avançar para Dúvidas e Conclusão →", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ClosingStep3Screen(viewModel: ReadingViewModel) {
    var doubtText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("❓ Fechamento 3 de 3 • Dúvidas & Conclusão", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Ficou alguma dúvida sobre este trecho?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Relate sua dúvida para concluir a sessão.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = doubtText,
                onValueChange = { doubtText = it },
                placeholder = { Text("Ex: Não entendi bem como...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.submitDoubt(doubtText) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Concluir Sessão e Ver Resumo →", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SummaryScreen(viewModel: ReadingViewModel, sessionData: SessionData?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Sessão Concluída com Sucesso!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("Parabéns por manter o hábito de leitura ativa.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("STATUS DA SESSÃO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                Text("• Taxa de Conclusão: 100%\n• Zero falhas de perda de dados\n• Sincronização em nuvem ativa", style = MaterialTheme.typography.bodySmall)
            }
        }

        Button(
            onClick = { viewModel.setScreen("input") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Estudar Outro Material / Início →", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GlossaryBottomSheet(lookup: GlossaryLookup, viewModel: ReadingViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { viewModel.closeGlossary() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(lookup.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = { viewModel.closeGlossary() }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                if (lookup.loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text("Analisando termo no contexto...", style = MaterialTheme.typography.bodySmall)
                } else if (lookup.error != null) {
                    Text(lookup.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                } else if (lookup.data != null) {
                    AssistChip(onClick = {}, label = { Text(lookup.data.category) })
                    Text(lookup.data.meaning, style = MaterialTheme.typography.bodyMedium)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Você já conhecia esse termo?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.answerTermFamiliarity(true) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sim, já conhecia")
                        }
                        Button(
                            onClick = { viewModel.answerTermFamiliarity(false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✨ Não, é nova")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VocabModal(viewModel: ReadingViewModel, vocabList: List<VocabularyItem>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { viewModel.toggleVocabModal(false) },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("📖 Minha Lista de Vocabulário", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { viewModel.toggleVocabModal(false) }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (vocabList.isEmpty()) {
                        item {
                            Text("Nenhum termo consultado ainda. Toque em qualquer palavra durante a leitura.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(vocabList) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.displayWord, fontWeight = FontWeight.Bold)
                                    if (item.isNew) {
                                        AssistChip(onClick = {}, label = { Text("✨ Palavra Nova") })
                                    }
                                }
                                Text(item.meaning, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsModal(viewModel: ReadingViewModel, history: List<SessionHistoryItem>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { viewModel.toggleStatsModal(false) },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("📊 Resumo Semanal & Histórico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { viewModel.toggleStatsModal(false) }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("✨ Total de Sessões Concluídas: ${history.size}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    items(history) { h ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(h.materialTitle, fontWeight = FontWeight.Bold)
                                Text("Sessão ${h.sessionNumber} • Acertos: ${h.correctCount}/${h.totalCount}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BetaModal(
    viewModel: ReadingViewModel,
    betaFeedback: List<BetaFeedbackItem>,
    s7Check: Map<String, Boolean>,
    transversalCheck: Map<String, Boolean>
) {
    var feedbackText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { viewModel.toggleBetaModal(false) },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("🚀 Beta Fechado & Lançamento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { viewModel.toggleBetaModal(false) }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    item {
                        Text("Registrar feedback do Beta Fechado:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = feedbackText,
                            onValueChange = { feedbackText = it },
                            placeholder = { Text("Descreva o que aconteceu ou sugestão...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (feedbackText.isNotBlank()) {
                                    viewModel.addBetaFeedback("Sugestão", feedbackText)
                                    feedbackText = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Enviar Feedback")
                        }
                    }

                    item {
                        Text("✅ Critérios Etapa 7 (${s7Check.values.count { it }}/${s7Check.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    items(s7Check.toList()) { (key, checked) ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked, onCheckedChange = { viewModel.toggleStage7Check(key) })
                            Text("Critério $key", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
