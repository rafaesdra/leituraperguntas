package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "ReadingViewModel"

val VERIFIED_YOUTUBE_CLIPS = listOf(
    YouTubeClip(
        id = "yt_linear_transform",
        videoId = "kYB8IZa5AuE",
        title = "Linear transformations and matrices | Chapter 3, Essence of linear algebra",
        channel = "3Blue1Brown",
        startSec = 45,
        endSec = 165,
        keywords = listOf("transformação linear", "matriz", "base canônica", "origem", "espaços vetoriais", "isomorfismo")
    ),
    YouTubeClip(
        id = "yt_kernel_nullspace",
        videoId = "uQhTuRlWMxw",
        title = "Inverse matrices, column space and null space | Chapter 7",
        channel = "3Blue1Brown",
        startSec = 210,
        endSec = 325,
        keywords = listOf("núcleo", "kernel", "achata dimensões", "posto", "imagem", "spanning set")
    ),
    YouTubeClip(
        id = "yt_eigenvalues",
        videoId = "PFDu9oVAE-g",
        title = "Eigenvectors and eigenvalues | Chapter 14, Essence of linear algebra",
        channel = "3Blue1Brown",
        startSec = 30,
        endSec = 150,
        keywords = listOf("autovalores", "eigenvalues", "polinômio característico", "operadores lineares")
    ),
    YouTubeClip(
        id = "yt_series_integral",
        videoId = "kfF40MiS7zA",
        title = "Taylor series | Chapter 11, Essence of calculus",
        channel = "3Blue1Brown",
        startSec = 60,
        endSec = 175,
        keywords = listOf("série infinita", "converge", "série harmônica", "teste da integral", "assintótico")
    )
)

val SAMPLE_TEXTS = listOf(
    Pair(
        "1. Álgebra Linear: Núcleo (Kernel) e Autovalores",
        "Uma transformação linear T: U -> V entre espaços vetoriais preserva a adição vetorial e a multiplicação por escalar, garantindo que a origem permaneça fixa. Quando T é simultaneamente injetora e sobrejetora, dizemos que existe um isomorfismo entre U e V, preservando toda a estrutura algébrica do espaço.\n\nNa literatura em inglês, o conjunto de vetores anulados por T, definido como ker(T), é chamado de kernel (ou núcleo), enquanto o subespaço gerado pelas colunas da matriz associada forma o spanning set da imagem. Se o núcleo possui vetores não nulos, a transformação achata dimensões e reduz o posto da matriz."
    ),
    Pair(
        "2. Estruturas de Dados: Hash Collisions & Trade-offs",
        "Uma tabela hash associa chaves a valores permitindo operações de busca, inserção e remoção em tempo médio constante O(1). Para isso, uma função hash h(k) mapeia uma chave arbitrária k para um bucket específico dentro de um array de tamanho m.\n\nComo o espaço de chaves possíveis excede o número de posições disponíveis, ocorrem inevitavelmente hash collisions, situação em que duas chaves distintas geram o mesmo índice. O projeto da tabela envolve um trade-off clássico entre o load factor e o consumo de memória."
    )
)

class ReadingViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("lcp_android_vault", Context.MODE_PRIVATE)

    // UI Navigation & State
    private val _screen = MutableStateFlow("input")
    val screen: StateFlow<String> = _screen.asStateFlow()

    private val _inputTab = MutableStateFlow("text")
    val inputTab: StateFlow<String> = _inputTab.asStateFlow()

    private val _readingMode = MutableStateFlow("original")
    val readingMode: StateFlow<String> = _readingMode.asStateFlow()

    private val _mediaPreference = MutableStateFlow("both")
    val mediaPreference: StateFlow<String> = _mediaPreference.asStateFlow()

    private val _rawText = MutableStateFlow("")
    val rawText: StateFlow<String> = _rawText.asStateFlow()

    private val _sourceTitle = MutableStateFlow("")
    val sourceTitle: StateFlow<String> = _sourceTitle.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadingTitle = MutableStateFlow("")
    val loadingTitle: StateFlow<String> = _loadingTitle.asStateFlow()

    private val _loadingStep = MutableStateFlow("")
    val loadingStep: StateFlow<String> = _loadingStep.asStateFlow()

    // Font Scale & Theme
    private val _fontScale = MutableStateFlow("md")
    val fontScale: StateFlow<String> = _fontScale.asStateFlow()

    // Library & Vault Data
    private val _materials = MutableStateFlow<List<MaterialItem>>(emptyList())
    val materials: StateFlow<List<MaterialItem>> = _materials.asStateFlow()

    private val _sessionHistory = MutableStateFlow<List<SessionHistoryItem>>(emptyList())
    val sessionHistory: StateFlow<List<SessionHistoryItem>> = _sessionHistory.asStateFlow()

    private val _reviewBank = MutableStateFlow<List<ReviewBankItem>>(emptyList())
    val reviewBank: StateFlow<List<ReviewBankItem>> = _reviewBank.asStateFlow()

    private val _vocabularyList = MutableStateFlow<List<VocabularyItem>>(emptyList())
    val vocabularyList: StateFlow<List<VocabularyItem>> = _vocabularyList.asStateFlow()

    // Active Session State
    private val _sessionsChunks = MutableStateFlow<List<String>>(emptyList())
    val sessionsChunks: StateFlow<List<String>> = _sessionsChunks.asStateFlow()

    private val _activeSessionIdx = MutableStateFlow(0)
    val activeSessionIdx: StateFlow<Int> = _activeSessionIdx.asStateFlow()

    private val _completedSessionIndices = MutableStateFlow<Set<Int>>(emptySet())
    val completedSessionIndices: StateFlow<Set<Int>> = _completedSessionIndices.asStateFlow()

    private val _activeMaterialId = MutableStateFlow("")
    val activeMaterialId: StateFlow<String> = _activeMaterialId.asStateFlow()

    private val _sessionData = MutableStateFlow<SessionData?>(null)
    val sessionData: StateFlow<SessionData?> = _sessionData.asStateFlow()

    private val _feedItems = MutableStateFlow<List<FeedItem>>(emptyList())
    val feedItems: StateFlow<List<FeedItem>> = _feedItems.asStateFlow()

    private val _currentCardIndex = MutableStateFlow(0)
    val currentCardIndex: StateFlow<Int> = _currentCardIndex.asStateFlow()

    private val _answers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val answers: StateFlow<Map<Int, Int>> = _answers.asStateFlow()

    private val _unlockedCuriosities = MutableStateFlow<Set<Int>>(emptySet())
    val unlockedCuriosities: StateFlow<Set<Int>> = _unlockedCuriosities.asStateFlow()

    // Modals
    private val _activeGlossaryLookup = MutableStateFlow<GlossaryLookup?>(null)
    val activeGlossaryLookup: StateFlow<GlossaryLookup?> = _activeGlossaryLookup.asStateFlow()

    private val _showVocabModal = MutableStateFlow(false)
    val showVocabModal: StateFlow<Boolean> = _showVocabModal.asStateFlow()

    private val _vocabFilter = MutableStateFlow("all")
    val vocabFilter: StateFlow<String> = _vocabFilter.asStateFlow()

    private val _showStatsModal = MutableStateFlow(false)
    val showStatsModal: StateFlow<Boolean> = _showStatsModal.asStateFlow()

    private val _showBetaModal = MutableStateFlow(false)
    val showBetaModal: StateFlow<Boolean> = _showBetaModal.asStateFlow()

    private val _showCuriositiesModal = MutableStateFlow(false)
    val showCuriositiesModal: StateFlow<Boolean> = _showCuriositiesModal.asStateFlow()

    private val _betaFeedbackList = MutableStateFlow<List<BetaFeedbackItem>>(emptyList())
    val betaFeedbackList: StateFlow<List<BetaFeedbackItem>> = _betaFeedbackList.asStateFlow()

    private val _stage7Checklist = MutableStateFlow(mapOf("b1" to false, "b2" to true, "b3" to false, "b4" to true, "b5" to true, "b6" to true))
    val stage7Checklist: StateFlow<Map<String, Boolean>> = _stage7Checklist.asStateFlow()

    private val _transversalChecklist = MutableStateFlow(mapOf("t1" to true, "t2" to true, "t3" to true, "t4" to true, "t5" to true, "t6" to true, "t7" to true, "t8" to true, "t9" to false))
    val transversalChecklist: StateFlow<Map<String, Boolean>> = _transversalChecklist.asStateFlow()

    private val _userDoubt = MutableStateFlow("")
    val userDoubt: StateFlow<String> = _userDoubt.asStateFlow()

    private val _lastGenDurationSec = MutableStateFlow<Float?>(null)
    val lastGenDurationSec: StateFlow<Float?> = _lastGenDurationSec.asStateFlow()

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    init {
        loadVault()
    }

    private fun loadVault() {
        try {
            val jsonStr = prefs.getString("vault_json", null) ?: return
            val obj = JSONObject(jsonStr)
            _fontScale.value = obj.optString("fontScale", "md")
        } catch (e: Exception) {
            Log.w(TAG, "Error loading vault", e)
        }
    }

    fun persistVault() {
        try {
            val obj = JSONObject().apply {
                put("fontScale", _fontScale.value)
                put("updatedAt", System.currentTimeMillis())
            }
            prefs.edit().putString("vault_json", obj.toString()).apply()
        } catch (e: Exception) {
            Log.w(TAG, "Error saving vault", e)
        }
    }

    fun setScreen(newScreen: String) {
        _screen.value = newScreen
    }

    fun setInputTab(tab: String) {
        _inputTab.value = tab
        _errorMessage.value = ""
    }

    fun setReadingMode(mode: String) {
        _readingMode.value = mode
    }

    fun setMediaPreference(pref: String) {
        _mediaPreference.value = pref
    }

    fun updateRawText(text: String) {
        _rawText.value = text
        _errorMessage.value = ""
    }

    fun loadSample(content: String, title: String) {
        _rawText.value = content
        _sourceTitle.value = title
        _errorMessage.value = ""
    }

    fun cycleFontScale() {
        val next = when (_fontScale.value) {
            "sm" -> "md"
            "md" -> "lg"
            else -> "sm"
        }
        _fontScale.value = next
        persistVault()
    }

    fun prepareSessionsAndStart(overrideMode: String? = null) {
        if (overrideMode != null) _readingMode.value = overrideMode
        val text = _rawText.value.trim()
        if (text.length < 30) {
            _errorMessage.value = "Cole um texto com pelo menos 30 caracteres para iniciar."
            return
        }

        val title = if (_sourceTitle.value.isNotBlank()) _sourceTitle.value else text.take(48) + "..."
        _sourceTitle.value = title

        val chunks = splitTextIntoSessions(text)
        _sessionsChunks.value = chunks
        _activeSessionIdx.value = 0
        _completedSessionIndices.value = emptySet()

        val matId = "mat_${System.currentTimeMillis()}"
        _activeMaterialId.value = matId

        val newMat = MaterialItem(
            id = matId,
            title = title,
            mode = _readingMode.value,
            rawText = text,
            totalSessions = chunks.size,
            completedSessions = emptyList(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _materials.value = listOf(newMat) + _materials.value
        persistVault()

        runSessionGeneration(0)
    }

    private fun splitTextIntoSessions(fullText: String): List<String> {
        val paras = fullText.split(Regex("\\n{2,}")).map { it.trim() }.filter { it.isNotEmpty() }
        if (paras.size <= 2 && fullText.length <= 1200) return listOf(fullText)
        val chunks = mutableListOf<String>()
        val current = mutableListOf<String>()
        var len = 0
        for (p in paras) {
            if (len > 0 && len + p.length > 1100) {
                chunks.add(current.joinToString("\n\n"))
                current.clear()
                current.add(p)
                len = p.length
            } else {
                current.add(p)
                len += p.length
            }
        }
        if (current.isNotEmpty()) chunks.add(current.joinToString("\n\n"))
        return if (chunks.isNotEmpty()) chunks else listOf(fullText)
    }

    fun runSessionGeneration(sessionIdx: Int) {
        _activeSessionIdx.value = sessionIdx
        val chunks = _sessionsChunks.value
        val chunkText = if (chunks.isNotEmpty() && sessionIdx < chunks.size) chunks[sessionIdx] else _rawText.value
        val isExplanatory = _readingMode.value == "explanatory"

        viewModelScope.launch {
            _isLoading.value = true
            _loadingTitle.value = if (isExplanatory) "Gerando Sessão ${sessionIdx + 1} (Explicativo)..." else "Gerando Sessão ${sessionIdx + 1} (Original)..."
            _loadingStep.value = "Fatiando texto, analisando termos e preparando feed misto."
            val startTime = System.currentTimeMillis()

            try {
                val session = generateSessionWithGemini(chunkText, _readingMode.value)
                _lastGenDurationSec.value = (System.currentTimeMillis() - startTime) / 1000f

                _sessionData.value = session
                _feedItems.value = buildMixedFeed(session.cards, _mediaPreference.value)
                _currentCardIndex.value = 0
                _answers.value = emptyMap()
                _unlockedCuriosities.value = emptySet()

                _screen.value = "intro"
            } catch (e: Exception) {
                Log.w(TAG, "AI generation failed, using robust offline fallback", e)
                val fallbackSession = createFallbackSession(chunkText, _readingMode.value, _sourceTitle.value)
                _sessionData.value = fallbackSession
                _feedItems.value = buildMixedFeed(fallbackSession.cards, _mediaPreference.value)
                _currentCardIndex.value = 0
                _answers.value = emptyMap()
                _unlockedCuriosities.value = emptySet()
                _screen.value = "intro"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun generateSessionWithGemini(chunkText: String, mode: String): SessionData {
        val prompt = "Fatie este texto didático em 3 cartões de leitura com 1 pergunta de 3 opções cada e 2 curiosidades. Retorne APENAS um JSON válido:\n\n\"\"\"\n$chunkText\n\"\"\""
        val response = primaryModel.generateContent(prompt)
        val text = response.text ?: throw Error("Resposta vazia da IA.")
        return parseSessionJson(text, mode, _sourceTitle.value, chunkText)
    }

    private fun parseSessionJson(rawJson: String, mode: String, defaultTitle: String, fallbackText: String): SessionData {
        try {
            val clean = rawJson.trim().removePrefix("```json").removeSuffix("```").trim()
            val obj = JSONObject(clean)
            val title = obj.optString("title", defaultTitle)
            val topic = obj.optString("topic", "Estudo Ativo")
            
            val curArr = obj.optJSONArray("curiosities") ?: JSONArray()
            val curiosities = mutableListOf<Curiosity>()
            for (i in 0 until curArr.length()) {
                val c = curArr.getJSONObject(i)
                curiosities.add(Curiosity(i, c.optString("question", "Curiosidade"), c.optInt("cardIndex", 0)))
            }

            val cardArr = obj.optJSONArray("cards") ?: JSONArray()
            val cards = mutableListOf<ReadingCard>()
            for (i in 0 until cardArr.length()) {
                val c = cardArr.getJSONObject(i)
                val optsArr = c.optJSONArray("options") ?: JSONArray(arrayOf("A", "B", "C"))
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }

                cards.add(
                    ReadingCard(
                        number = i + 1,
                        text = c.optString("text", fallbackText.take(300)),
                        highlights = emptyList(),
                        glossaryTerms = emptyList(),
                        audioConceptTitle = c.optString("audioConceptTitle", "Conceito ${i + 1}"),
                        audioExplanation = c.optString("audioExplanation", "Explicação detalhada do conceito."),
                        videoMatch = VERIFIED_YOUTUBE_CLIPS.firstOrNull(),
                        curiosityIndex = null,
                        question = c.optString("question", "Qual é a ideia central?"),
                        options = if (opts.size >= 3) opts else listOf("Alternativa correta", "Alternativa incorreta 1", "Alternativa incorreta 2"),
                        correctIndex = c.optInt("correctIndex", 0),
                        explanation = c.optString("explanation", "Releia o trecho acima para confirmar.")
                    )
                )
            }

            return SessionData(title, topic, mode, curiosities, cards.ifEmpty { listOf(createFallbackCard(fallbackText)) })
        } catch (e: Exception) {
            return createFallbackSession(fallbackText, mode, defaultTitle)
        }
    }

    private fun createFallbackSession(chunkText: String, mode: String, title: String): SessionData {
        return SessionData(
            title = title,
            topic = "Estudo Ativo",
            mode = mode,
            curiosities = listOf(Curiosity(0, "Qual é o objetivo principal deste trecho?", 0)),
            cards = listOf(createFallbackCard(chunkText))
        )
    }

    private fun createFallbackCard(chunkText: String): ReadingCard {
        return ReadingCard(
            number = 1,
            text = chunkText.take(450),
            highlights = listOf("conceito"),
            glossaryTerms = listOf("termo"),
            audioConceptTitle = "Conceito Principal",
            audioExplanation = "Explicação detalhada do conceito apresentado no texto.",
            videoMatch = VERIFIED_YOUTUBE_CLIPS.firstOrNull(),
            curiosityIndex = 0,
            question = "Qual é a conclusão principal do trecho?",
            options = listOf("Apresenta os fundamentos e propriedades centrais.", "Descreve um método secundário.", "Não possui relevância."),
            correctIndex = 0,
            explanation = "O texto destaca os fundamentos essenciais do tema."
        )
    }

    private fun buildMixedFeed(cards: List<ReadingCard>, mediaPref: String): List<FeedItem> {
        val feed = mutableListOf<FeedItem>()
        val includeAudio = mediaPref == "audio" || mediaPref == "both"
        val includeVideo = mediaPref == "video" || mediaPref == "both"

        cards.forEachIndexed { idx, card ->
            feed.add(FeedItem.Reading(card, idx))
            if (includeAudio && card.audioExplanation.isNotBlank() && (idx == 0 || idx == 2)) {
                feed.add(FeedItem.Audio(card.audioConceptTitle, card.audioExplanation, 25))
            }
            if (includeVideo && card.videoMatch != null && (idx == 1 || idx == 3)) {
                feed.add(FeedItem.Video(card.videoMatch))
            }
        }
        return feed
    }

    fun lookupWord(word: String, sentence: String) {
        val key = word.lowercase().trim()
        if (key.length < 2) return

        _activeGlossaryLookup.value = GlossaryLookup(
            key = key,
            word = word,
            sentence = sentence,
            loading = true,
            error = null,
            data = null
        )

        viewModelScope.launch {
            try {
                val prompt = "Defina e traduza o termo \"$word\" no contexto da frase: \"$sentence\". Responda em JSON com chaves: displayWord, category, language, meaning."
                val res = primaryModel.generateContent(prompt)
                val jsonStr = res.text?.trim()?.removePrefix("```json")?.removeSuffix("```")?.trim() ?: "{\"displayWord\":\"$word\",\"category\":\"Vocabulário\",\"language\":\"PT\",\"meaning\":\"Significado contextual.\"}"
                val obj = JSONObject(jsonStr)

                val data = GlossaryData(
                    displayWord = obj.optString("displayWord", word),
                    category = obj.optString("category", "Termo Técnico"),
                    language = obj.optString("language", "PT"),
                    meaning = obj.optString("meaning", "Definição indisponível.")
                )

                _activeGlossaryLookup.value = _activeGlossaryLookup.value?.copy(
                    loading = false,
                    data = data
                )
            } catch (e: Exception) {
                _activeGlossaryLookup.value = _activeGlossaryLookup.value?.copy(
                    loading = false,
                    data = GlossaryData(word, "Termo", "PT", "Definição contextual.")
                )
            }
        }
    }

    fun closeGlossary() {
        _activeGlossaryLookup.value = null
    }

    fun answerTermFamiliarity(isKnown: Boolean) {
        val lookup = _activeGlossaryLookup.value ?: return
        val data = lookup.data ?: return
        val isNew = !isKnown

        val existing = _vocabularyList.value.find { it.key == lookup.key }
        if (existing != null) {
            val updated = existing.copy(isNew = isNew, updatedAt = System.currentTimeMillis())
            _vocabularyList.value = _vocabularyList.value.map { if (it.key == lookup.key) updated else it }
        } else {
            val newItem = VocabularyItem(
                key = lookup.key,
                displayWord = data.displayWord,
                category = data.category,
                language = data.language,
                meaning = data.meaning,
                sentence = lookup.sentence,
                materialId = _activeMaterialId.value,
                isNew = isNew,
                learnedAt = if (isNew) System.currentTimeMillis() else null,
                updatedAt = System.currentTimeMillis()
            )
            _vocabularyList.value = listOf(newItem) + _vocabularyList.value
        }
        closeGlossary()
    }

    fun selectCardOption(cardIdx: Int, optionIdx: Int) {
        val currentAnswers = _answers.value.toMutableMap()
        if (currentAnswers.containsKey(cardIdx)) return
        currentAnswers[cardIdx] = optionIdx
        _answers.value = currentAnswers
    }

    fun nextCard() {
        if (_currentCardIndex.value < _feedItems.value.size - 1) {
            _currentCardIndex.value += 1
        } else {
            _screen.value = "closing_1"
        }
    }

    fun submitExplanation(explanation: String) {
        _screen.value = "closing_2"
    }

    fun selectApplicationOption(optionIdx: Int) {}

    fun goToClosing3() {
        _screen.value = "closing_3"
    }

    fun submitDoubt(doubtText: String) {
        _userDoubt.value = doubtText
        val currentCompleted = _completedSessionIndices.value.toMutableSet()
        currentCompleted.add(_activeSessionIdx.value)
        _completedSessionIndices.value = currentCompleted

        val data = _sessionData.value
        val historyItem = SessionHistoryItem(
            id = "hist_${System.currentTimeMillis()}",
            materialId = _activeMaterialId.value,
            materialTitle = data?.title ?: _sourceTitle.value,
            sessionNumber = _activeSessionIdx.value + 1,
            mode = _readingMode.value,
            correctCount = _answers.value.count { (k, v) ->
                val item = _feedItems.value.getOrNull(k)
                if (item is FeedItem.Reading) v == item.card.correctIndex else false
            },
            totalCount = data?.cards?.size ?: 1,
            doubtText = doubtText,
            completedAt = System.currentTimeMillis()
        )
        _sessionHistory.value = listOf(historyItem) + _sessionHistory.value

        _screen.value = "summary"
    }

    fun toggleVocabModal(show: Boolean) { _showVocabModal.value = show }
    fun setVocabFilter(filter: String) { _vocabFilter.value = filter }
    fun toggleStatsModal(show: Boolean) { _showStatsModal.value = show }
    fun toggleBetaModal(show: Boolean) { _showBetaModal.value = show }
    fun toggleCuriositiesModal(show: Boolean) { _showCuriositiesModal.value = show }

    fun addBetaFeedback(category: String, desc: String) {
        val item = BetaFeedbackItem(
            id = "fb_${System.currentTimeMillis()}",
            category = category,
            description = desc,
            status = "Registrado",
            deviceInfo = "Android",
            createdAt = System.currentTimeMillis()
        )
        _betaFeedbackList.value = listOf(item) + _betaFeedbackList.value
    }

    fun toggleStage7Check(key: String) {
        val map = _stage7Checklist.value.toMutableMap()
        map[key] = !(map[key] ?: false)
        _stage7Checklist.value = map
    }

    fun toggleTransversalCheck(key: String) {
        val map = _transversalChecklist.value.toMutableMap()
        map[key] = !(map[key] ?: false)
        _transversalChecklist.value = map
    }
}
