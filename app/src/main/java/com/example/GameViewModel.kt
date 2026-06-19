package com.example

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class ScreenState {
    SETUP,            // Welcoming and player setup screen
    REVEAL_ROLES,     // Pass the phone to reveal roles
    QUESTION_PHASE,   // Phase where players question each other
    DISCUSSION,       // Debating and timer phase
    VOTING,           // Voted who is suspects
    RESULT,            // Result verification (laugh sound, fart sound, kiss sound, word guessing)
    
    // New Online states
    ONLINE_CHOICE,    // Main screen to select Offline or Online
    ONLINE_LOBBY,     // Lobby for online mode
    ONLINE_REVEAL,    // Screen where current online player views their role
    ONLINE_SELECT_TARGETS, // Screen where player chooses who they want to ask
    ONLINE_QUESTION_ROUND, // Sequential questioning rounds (text, voice, or free)
    ONLINE_VOTING,         // Voting screen for online mode
    ONLINE_RESULT_SCREEN  // Showing the winner and potential guessing stage
}

class GameViewModel : ViewModel() {

    // --- Offline Properties ---
    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    val categories = GameData.categories

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _isAIGeneratedMode = MutableStateFlow(false)
    val isAIGeneratedMode: StateFlow<Boolean> = _isAIGeneratedMode.asStateFlow()

    private val _screenState = MutableStateFlow(ScreenState.ONLINE_CHOICE) // default start at ONLINE_CHOICE so they can choose
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    private val _votes = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val votes: StateFlow<Map<Int, Int>> = _votes.asStateFlow()

    private val _currentVoterIndex = MutableStateFlow(0)
    val currentVoterIndex: StateFlow<Int> = _currentVoterIndex.asStateFlow()

    private val _isBraAlsalfaRevealed = MutableStateFlow(false)
    val isBraAlsalfaRevealed: StateFlow<Boolean> = _isBraAlsalfaRevealed.asStateFlow()

    private val _secretWord = MutableStateFlow("")
    val secretWord: StateFlow<String> = _secretWord.asStateFlow()

    private val _relatedWords = MutableStateFlow<List<String>>(emptyList())
    val relatedWords: StateFlow<List<String>> = _relatedWords.asStateFlow()

    private val _braAlsalfaPlayer = MutableStateFlow<Player?>(null)
    val braAlsalfaPlayer: StateFlow<Player?> = _braAlsalfaPlayer.asStateFlow()

    private val _revealIndex = MutableStateFlow(0)
    val revealIndex: StateFlow<Int> = _revealIndex.asStateFlow()

    private val _isRoleRevealed = MutableStateFlow(false)
    val isRoleRevealed: StateFlow<Boolean> = _isRoleRevealed.asStateFlow()

    private val _questionTurns = MutableStateFlow<List<QuestionTurn>>(emptyList())
    val questionTurns: StateFlow<List<QuestionTurn>> = _questionTurns.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _votedPlayer = MutableStateFlow<Player?>(null)
    val votedPlayer: StateFlow<Player?> = _votedPlayer.asStateFlow()

    private val _wordsForGuessing = MutableStateFlow<List<String>>(emptyList())
    val wordsForGuessing: StateFlow<List<String>> = _wordsForGuessing.asStateFlow()

    private val _guessResult = MutableStateFlow<Boolean?>(null)
    val guessResult: StateFlow<Boolean?> = _guessResult.asStateFlow()

    private val _isGeneratingWithAI = MutableStateFlow(false)
    val isGeneratingWithAI: StateFlow<Boolean> = _isGeneratingWithAI.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _customAIPrompt = MutableStateFlow("")
    val customAIPrompt: StateFlow<String> = _customAIPrompt.asStateFlow()


    // --- Online Properties ---
    private val _isOnlineMode = MutableStateFlow(false)
    val isOnlineMode: StateFlow<Boolean> = _isOnlineMode.asStateFlow()

    private val _myOnlinePlayerId = MutableStateFlow("")
    val myOnlinePlayerId: StateFlow<String> = _myOnlinePlayerId.asStateFlow()

    private val _myOnlinePlayerName = MutableStateFlow("")
    val myOnlinePlayerName: StateFlow<String> = _myOnlinePlayerName.asStateFlow()

    private val _onlineRoomState = MutableStateFlow<OnlineRoomState?>(null)
    val onlineRoomState: StateFlow<OnlineRoomState?> = _onlineRoomState.asStateFlow()

    private val _onlineError = MutableStateFlow<String?>(null)
    val onlineError: StateFlow<String?> = _onlineError.asStateFlow()

    private val _isOnlineRevealOpened = MutableStateFlow(false)
    val isOnlineRevealOpened: StateFlow<Boolean> = _isOnlineRevealOpened.asStateFlow()

    private val _onlineRoomCodeInput = MutableStateFlow("")
    val onlineRoomCodeInput: StateFlow<String> = _onlineRoomCodeInput.asStateFlow()

    private val _onlinePlayerNameInput = MutableStateFlow("")
    val onlinePlayerNameInput: StateFlow<String> = _onlinePlayerNameInput.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _onlineChatText = MutableStateFlow("")
    val onlineChatText: StateFlow<String> = _onlineChatText.asStateFlow()

    private var pollingJob: Job? = null
    private val playedSnippetTimestampMap = mutableSetOf<Long>() // avoids repeating audio clips


    // --- Core Offline Logic ---
    fun updateCustomAIPrompt(prompt: String) {
        _customAIPrompt.value = prompt
    }

    fun updateOnlineRoomCodeInput(code: String) {
        _onlineRoomCodeInput.value = code
    }

    fun updateOnlinePlayerNameInput(name: String) {
        _onlinePlayerNameInput.value = name
    }

    fun updateOnlineChatText(text: String) {
        _onlineChatText.value = text
    }

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
        _isAIGeneratedMode.value = false
        _aiError.value = null
    }

    fun setAIGeneratedMode(active: Boolean) {
        _isAIGeneratedMode.value = active
        if (active) {
            _selectedCategory.value = null
        }
    }

    fun addPlayer(name: String) {
        if (name.isBlank()) return
        val current = _players.value
        val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
        _players.value = current + Player(nextId, name.trim())
    }

    fun removePlayer(id: Int) {
        val current = _players.value
        if (current.size > 3) {
            _players.value = current.filterNot { it.id == id }
        }
    }

    /**
     * Start the round and transition to Reveal Roles (Offline)
     */
    fun startRound() {
        val currentPlayers = _players.value
        if (currentPlayers.size < 3) {
            _aiError.value = "يجب إضافة 3 لاعبين على الأقل للعب!"
            return
        }

        _isOnlineMode.value = false
        _aiError.value = null
        _guessResult.value = null
        _votedPlayer.value = null
        _revealIndex.value = 0
        _isRoleRevealed.value = false
        _currentQuestionIndex.value = 0
        _votes.value = emptyMap()
        _currentVoterIndex.value = 0
        _isBraAlsalfaRevealed.value = false

        if (_isAIGeneratedMode.value) {
            _isGeneratingWithAI.value = true
            viewModelScope.launch {
                try {
                    when (val result = GeminiService.generateCustomTopic(_customAIPrompt.value)) {
                        is GeminiResult.Success -> {
                            setupRoundWithTopic(result.topic, currentPlayers)
                            _screenState.value = ScreenState.REVEAL_ROLES
                        }
                        is GeminiResult.Error -> {
                            _aiError.value = "خطأ في الاتصال بالذكاء الاصطناعي: ${result.message}\n(يمكنك تغيير الفئة إلى فئة محلية للعب بدون إنترنت)"
                        }
                    }
                } catch (e: Exception) {
                    _aiError.value = "حدث خطأ غير متوقع: ${e.localizedMessage}"
                } finally {
                    _isGeneratingWithAI.value = false
                }
            }
        } else {
            fallbackToOfflineTopic(currentPlayers)
            _screenState.value = ScreenState.REVEAL_ROLES
        }
    }

    private fun fallbackToOfflineTopic(currentPlayers: List<Player>) {
        val cat = _selectedCategory.value ?: categories.random()
        val topic = cat.topics.random()
        setupRoundWithTopic(topic, currentPlayers)
    }

    private fun setupRoundWithTopic(topic: Topic, currentPlayers: List<Player>) {
        _secretWord.value = topic.word
        _relatedWords.value = topic.relatedWords

        val braPlayer = currentPlayers.random()
        _braAlsalfaPlayer.value = braPlayer

        val list = mutableListOf<String>()
        list.add(topic.word)
        list.addAll(topic.relatedWords.take(9))
        _wordsForGuessing.value = list.shuffled()

        _questionTurns.value = generateQuestionTurns(currentPlayers)
    }

    private fun generateQuestionTurns(currentPlayers: List<Player>): List<QuestionTurn> {
        val shuffled = currentPlayers.shuffled()
        val turns = mutableListOf<QuestionTurn>()
        for (i in shuffled.indices) {
            val asker = shuffled[i]
            val answerer = shuffled[(i + 1) % shuffled.size]
            turns.add(QuestionTurn(asker.name, answerer.name))
        }
        return turns
    }

    fun nextReveal() {
        val nextIdx = _revealIndex.value + 1
        if (nextIdx < _players.value.size) {
            _revealIndex.value = nextIdx
            _isRoleRevealed.value = false
        } else {
            _screenState.value = ScreenState.QUESTION_PHASE
        }
    }

    fun toggleReveal() {
        _isRoleRevealed.value = !_isRoleRevealed.value
    }

    fun nextQuestionTurn() {
        val nextIdx = _currentQuestionIndex.value + 1
        if (nextIdx < _questionTurns.value.size) {
            _currentQuestionIndex.value = nextIdx
        } else {
            _screenState.value = ScreenState.DISCUSSION
        }
    }

    fun skipToDiscussion() {
        _screenState.value = ScreenState.DISCUSSION
    }

    fun startVoting() {
        _screenState.value = ScreenState.VOTING
    }

    fun submitIndividualVote(voterId: Int, suspectId: Int) {
        val currentVotes = _votes.value.toMutableMap()
        currentVotes[voterId] = suspectId
        _votes.value = currentVotes

        val nextIndex = _currentVoterIndex.value + 1
        if (nextIndex < _players.value.size) {
            _currentVoterIndex.value = nextIndex
        } else {
            val counts = currentVotes.values.groupingBy { it }.eachCount()
            val maxVotesId = counts.maxByOrNull { it.value }?.key
            val suspectedPlayer = _players.value.firstOrNull { it.id == maxVotesId }
            _votedPlayer.value = suspectedPlayer ?: _players.value.firstOrNull()

            _isBraAlsalfaRevealed.value = false
            _screenState.value = ScreenState.RESULT
        }
    }

    fun revealBraAlsalfa() {
        _isBraAlsalfaRevealed.value = true
        val correctAccusation = _votedPlayer.value?.id == _braAlsalfaPlayer.value?.id
        viewModelScope.launch {
            if (!correctAccusation) {
                SoundSynthesizer.playLaugh()
            }
        }
    }

    fun guessWord(chosenWord: String) {
        val correct = chosenWord == _secretWord.value
        _guessResult.value = correct

        viewModelScope.launch {
            if (correct) {
                SoundSynthesizer.playKiss()
            } else {
                SoundSynthesizer.playFart()
            }
        }
    }

    // Custom helper to get half obscured word (half visible, half hidden) for Arab theme
    fun getHalfObscuredWord(word: String): String {
        if (word.isBlank()) return ""
        val mid = (word.length + 1) / 2
        val visible = word.substring(0, mid)
        val hidden = "•".repeat(word.length - mid)
        return visible.toCharArray().joinToString("") + hidden
    }


    // --- Online Multiplayer Logic ---

    fun changeToOnlineScreen() {
        _screenState.value = ScreenState.ONLINE_CHOICE
        _isOnlineMode.value = true
        _onlineError.value = null
    }

    fun changeToOfflineScreen() {
        _screenState.value = ScreenState.SETUP
        _isOnlineMode.value = false
        _onlineError.value = null
        if (_players.value.isEmpty()) {
            addPlayer("فهد")
            addPlayer("سارة")
            addPlayer("خالد")
        }
    }

    fun createOnlineRoom(playerName: String, mode: String) {
        if (playerName.isBlank()) {
            _onlineError.value = "يرجى إدخال اسمك أولاً!"
            return
        }
        _onlineError.value = null
        _isGeneratingWithAI.value = true

        val randomCode = (1000..9999).random().toString()
        val pId = UUID.randomUUID().toString().take(6)
        _myOnlinePlayerId.value = pId
        _myOnlinePlayerName.value = playerName.trim()

        val newPlayer = OnlinePlayer(
            id = pId,
            name = playerName.trim(),
            isHost = true,
            isReady = true
        )

        val newRoom = OnlineRoomState(
            roomCode = randomCode,
            hostId = pId,
            status = "LOBBY",
            communicationMode = mode, // "TEXT", "VOICE", "FREE"
            selectedCategoryId = categories.first().id,
            players = listOf(newPlayer)
        )

        viewModelScope.launch {
            val s = OnlineService.updateRoomState(randomCode, newRoom)
            _isGeneratingWithAI.value = false
            if (s) {
                _onlineRoomState.value = newRoom
                _screenState.value = ScreenState.ONLINE_LOBBY
                startOnlinePolling(randomCode)
            } else {
                _onlineError.value = "فشل إنشاء الغرفة. يرجى التحقق من اتصالك بالإنترنت."
            }
        }
    }

    fun joinOnlineRoom(roomCode: String, playerName: String) {
        if (roomCode.isBlank() || playerName.isBlank()) {
            _onlineError.value = "يرجى تعبئة رمز الغرفة واسم اللاعب!"
            return
        }
        _onlineError.value = null
        _isGeneratingWithAI.value = true

        viewModelScope.launch {
            val room = OnlineService.getRoomState(roomCode.trim())
            _isGeneratingWithAI.value = false
            if (room != null) {
                if (room.status != "LOBBY") {
                    _onlineError.value = "هذه اللعبة قد بدأت بالفعل!"
                    return@launch
                }
                if (room.players.any { it.name.equals(playerName.trim(), ignoreCase = true) }) {
                    _onlineError.value = "هذا الاسم مستخدم بالفعل في الغرفة!"
                    return@launch
                }

                val pId = UUID.randomUUID().toString().take(6)
                _myOnlinePlayerId.value = pId
                _myOnlinePlayerName.value = playerName.trim()

                val newPlayer = OnlinePlayer(
                    id = pId,
                    name = playerName.trim(),
                    isHost = false,
                    isReady = false
                )

                val updatedRoom = room.copy(
                    players = room.players + newPlayer
                )

                val s = OnlineService.updateRoomState(roomCode.trim(), updatedRoom)
                if (s) {
                    _onlineRoomState.value = updatedRoom
                    _screenState.value = ScreenState.ONLINE_LOBBY
                    startOnlinePolling(roomCode.trim())
                } else {
                    _onlineError.value = "فشل الانضمام للغرفة. يرجى المحاولة مرة أخرى."
                }
            } else {
                _onlineError.value = "رمز الغرفة غير صحيح أو غير موجود!"
            }
        }
    }

    fun toggleOnlineReady() {
        val room = _onlineRoomState.value ?: return
        val myId = _myOnlinePlayerId.value
        val updatedPlayers = room.players.map {
            if (it.id == myId) it.copy(isReady = !it.isReady) else it
        }
        val updatedRoom = room.copy(players = updatedPlayers)
        updateRoomOnServer(updatedRoom)
    }

    fun updateOnlineCategoryAndMode(catId: String, isAI: Boolean) {
        val room = _onlineRoomState.value ?: return
        val updatedRoom = room.copy(
            selectedCategoryId = catId,
            isAIGenerated = isAI
        )
        updateRoomOnServer(updatedRoom)
    }

    fun startOnlineGame() {
        val room = _onlineRoomState.value ?: return
        if (room.players.size < 3) {
            _onlineError.value = "يجب وجود 3 لاعبين على الأقل للبدء!"
            return
        }

        _onlineError.value = null
        _isGeneratingWithAI.value = true

        val outsidePlayer = room.players.random()

        viewModelScope.launch {
            if (room.isAIGenerated) {
                // Fetch Gemini topic online!
                when (val result = GeminiService.generateCustomTopic(_customAIPrompt.value)) {
                    is GeminiResult.Success -> {
                        setupAndLaunchOnlineGame(room, result.topic, outsidePlayer)
                    }
                    is GeminiResult.Error -> {
                        _onlineError.value = "فشل التحميل من الذكاء الاصطناعي: ${result.message}"
                        _isGeneratingWithAI.value = false
                    }
                }
            } else {
                val cat = categories.firstOrNull { it.id == room.selectedCategoryId } ?: categories.random()
                val topic = cat.topics.random()
                setupAndLaunchOnlineGame(room, topic, outsidePlayer)
            }
        }
    }

    private fun setupAndLaunchOnlineGame(room: OnlineRoomState, topic: Topic, outsidePlayer: OnlinePlayer) {
        val updatedPlayers = room.players.map { p ->
            p.copy(
                role = if (p.id == outsidePlayer.id) "OUTSIDE" else "INSIDE",
                targetIdPhase1 = null,
                targetIdPhase2 = null,
                voteTargetId = null,
                hasVoted = false,
                finalGuess = null
            )
        }

        val wordBank = mutableListOf<String>()
        wordBank.add(topic.word)
        wordBank.addAll(topic.relatedWords.take(9))

        val updatedRoom = room.copy(
            status = "ONLINE_REVEAL",
            secretWord = topic.word,
            relatedWords = wordBank.shuffled(),
            players = updatedPlayers,
            currentTurnIndex = 0,
            turnsList = emptyList(),
            winnerSide = ""
        )

        updateRoomOnServer(updatedRoom)
        _isOnlineRevealOpened.value = false
        _isGeneratingWithAI.value = false
    }

    fun markOnlineRevealDone() {
        _isOnlineRevealOpened.value = true
        // If everyone goes to reveal screen, we'll wait for the Host to transition or let players transition naturally.
        // Actually, we transition our own local screen state to ONLINE_SELECT_TARGETS if we have marked ourselves as ready,
        // or let the host advance. Let's make a beautiful "جاهز للانتقال للأسئلة" (Ready to ask) button which updates status.
        val room = _onlineRoomState.value ?: return
        val currentPlayersReady = room.players.map {
            if (it.id == _myOnlinePlayerId.value) it.copy(isReady = true) else it
        }
        val allReadyForQuestions = currentPlayersReady.all { it.isReady }

        val updatedRoom = room.copy(
            players = currentPlayersReady,
            status = if (allReadyForQuestions) "ONLINE_SELECT_TARGETS" else room.status
        )
        // Reset player readiness for the target selection phase
        val nextRoom = if (allReadyForQuestions) {
            updatedRoom.copy(
                players = currentPlayersReady.map { it.copy(isReady = false) }
            )
        } else {
            updatedRoom
        }
        updateRoomOnServer(nextRoom)
    }

    fun submitOnlineTargetSelection(targetId: String) {
        val room = _onlineRoomState.value ?: return
        val myId = _myOnlinePlayerId.value
        val isPhase1 = room.status == "ONLINE_SELECT_TARGETS"

        val updatedPlayers = room.players.map { p ->
            if (p.id == myId) {
                if (isPhase1) p.copy(targetIdPhase1 = targetId, isReady = true)
                else p.copy(targetIdPhase2 = targetId, isReady = true)
            } else {
                p
            }
        }

        val allSelected = updatedPlayers.all { it.isReady }
        var nextStatus = room.status
        var newTurns = room.turnsList
        var turnIndex = room.currentTurnIndex

        if (allSelected) {
            // Generate the sequential list of turns!
            val generatedTurns = mutableListOf<OnlineTurn>()
            updatedPlayers.forEach { p ->
                val chosenTargetId = if (isPhase1) p.targetIdPhase1 else p.targetIdPhase2
                if (chosenTargetId != null) {
                    generatedTurns.add(
                        OnlineTurn(
                            phase = if (isPhase1) 1 else 2,
                            askerId = p.id,
                            targetId = chosenTargetId
                        )
                    )
                }
            }
            newTurns = generatedTurns.shuffled() // Shuffle turns for game balance!
            nextStatus = if (isPhase1) "ONLINE_QUESTION_ROUND_P1" else "ONLINE_QUESTION_ROUND_P2"
            turnIndex = 0
        }

        val nextRoom = room.copy(
            status = nextStatus,
            players = if (allSelected) updatedPlayers.map { it.copy(isReady = false) } else updatedPlayers,
            turnsList = if (allSelected) newTurns else room.turnsList,
            currentTurnIndex = turnIndex
        )
        updateRoomOnServer(nextRoom)
    }

    fun sendOnlineTextMessage(text: String) {
        if (text.isBlank()) return
        val room = _onlineRoomState.value ?: return
        val turnIdx = room.currentTurnIndex
        val turn = room.turnsList.getOrNull(turnIdx) ?: return
        val myId = _myOnlinePlayerId.value
        val myName = _myOnlinePlayerName.value

        // Validate message count: 2 messages limit!
        val sentByMe = turn.textMessages.count { it.senderId == myId }
        if (sentByMe >= 2 && room.communicationMode == "TEXT") return

        val newMsg = TextMessage(senderId = myId, senderName = myName, text = text.trim())
        val updatedTurns = room.turnsList.mapIndexed { idx, t ->
            if (idx == turnIdx) {
                t.copy(textMessages = t.textMessages + newMsg)
            } else {
                t
            }
        }

        val updatedRoom = room.copy(
            turnsList = updatedTurns
        )
        updateRoomOnServer(updatedRoom)
        _onlineChatText.value = ""
    }

    fun startOnlineVoiceRecording(context: Context) {
        _isRecordingVoice.value = true
        AudioMessageHelper.startRecording(context)
    }

    fun stopAndSendOnlineVoiceRecording(context: Context) {
        _isRecordingVoice.value = false
        val base64 = AudioMessageHelper.stopRecordingAndGetBase64() ?: return
        val room = _onlineRoomState.value ?: return
        val turnIdx = room.currentTurnIndex
        val myId = _myOnlinePlayerId.value
        val myName = _myOnlinePlayerName.value

        val newSnippet = VoiceSnippet(
            senderId = myId,
            senderName = myName,
            audioBase64 = base64,
            timestamp = System.currentTimeMillis()
        )

        // Append to current turn
        val updatedTurns = room.turnsList.mapIndexed { idx, t ->
            if (idx == turnIdx) {
                t.copy(voiceSnippets = t.voiceSnippets + newSnippet)
            } else {
                t
            }
        }

        val updatedRoom = room.copy(turnsList = updatedTurns)
        updateRoomOnServer(updatedRoom)
    }

    fun playTurnAudio(context: Context, base64: String) {
        AudioMessageHelper.playAudioFromBase64(context, base64)
    }

    fun advanceOnlineTurn() {
        val room = _onlineRoomState.value ?: return
        val nextIdx = room.currentTurnIndex + 1
        val isP1 = room.status == "ONLINE_QUESTION_ROUND_P1"

        var nextStatus = room.status
        var turnIndex = nextIdx

        if (nextIdx >= room.turnsList.size) {
            // End of current phase turns!
            if (isP1) {
                nextStatus = "ONLINE_SELECT_TARGETS_P2"
                turnIndex = 0
            } else {
                nextStatus = "ONLINE_VOTING"
                turnIndex = 0
            }
        }

        val updatedRoom = room.copy(
            status = nextStatus,
            currentTurnIndex = turnIndex
        )
        updateRoomOnServer(updatedRoom)
    }

    fun submitOnlineVote(suspectId: String) {
        val room = _onlineRoomState.value ?: return
        val myId = _myOnlinePlayerId.value

        val updatedPlayers = room.players.map { p ->
            if (p.id == myId) p.copy(voteTargetId = suspectId, hasVoted = true) else p
        }

        val allVoted = updatedPlayers.all { it.hasVoted }
        var nextStatus = room.status
        var winner = room.winnerSide

        if (allVoted) {
            // Calculate votes!
            val voteCounts = updatedPlayers.groupingBy { it.voteTargetId }.eachCount()
            val maxVotedId = voteCounts.maxByOrNull { it.value }?.key

            val outsidePlayer = updatedPlayers.firstOrNull { it.role == "OUTSIDE" }
            val isOutsideCaught = outsidePlayer?.id == maxVotedId

            if (isOutsideCaught) {
                // Outsider caught! Go to word guessing screen
                nextStatus = "ONLINE_RESULT_GUESS"
            } else {
                // Outsider won! (not caught!)
                nextStatus = "ONLINE_RESULT_SCREEN"
                winner = "OUTSIDER"
            }
        }

        val updatedRoom = room.copy(
            status = nextStatus,
            players = updatedPlayers,
            winnerSide = winner
        )
        updateRoomOnServer(updatedRoom)
    }

    fun submitOnlineGuessWord(guessedWord: String) {
        val room = _onlineRoomState.value ?: return
        val correct = guessedWord == room.secretWord

        val winner = if (correct) "OUTSIDER" else "INSIDERS"

        val updatedRoom = room.copy(
            status = "ONLINE_RESULT_SCREEN",
            winnerSide = winner
        )
        updateRoomOnServer(updatedRoom)

        viewModelScope.launch {
            if (correct) {
                SoundSynthesizer.playKiss()
            } else {
                SoundSynthesizer.playFart()
            }
        }
    }

    fun clearOnlineError() {
        _onlineError.value = null
    }

    fun resetToSetup() {
        _screenState.value = ScreenState.ONLINE_CHOICE
        _guessResult.value = null
        _votedPlayer.value = null
        _aiError.value = null
        _votes.value = emptyMap()
        _currentVoterIndex.value = 0
        _isBraAlsalfaRevealed.value = false
    }

    fun leaveRoom() {
        stopOnlinePolling()
        resetToSetup()
        _isOnlineMode.value = false
        _onlineRoomState.value = null
        _screenState.value = ScreenState.ONLINE_CHOICE
    }

    private fun updateRoomOnServer(state: OnlineRoomState) {
        _onlineRoomState.value = state
        viewModelScope.launch {
            OnlineService.updateRoomState(state.roomCode, state)
        }
    }


    // --- Polling Routine ---
    fun startOnlinePolling(roomCode: String) {
        playedSnippetTimestampMap.clear()
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(1200)
                val latest = OnlineService.getRoomState(roomCode)
                if (latest != null) {
                    _onlineRoomState.value = latest

                    // Sync Screen navigation with Online Server status!
                    syncScreenStateWithOnlineRoom(latest)
                }
            }
        }
    }

    fun stopOnlinePolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun syncScreenStateWithOnlineRoom(room: OnlineRoomState) {
        when (room.status) {
            "LOBBY" -> _screenState.value = ScreenState.ONLINE_LOBBY
            "ONLINE_REVEAL" -> _screenState.value = ScreenState.ONLINE_REVEAL
            "ONLINE_SELECT_TARGETS", "ONLINE_SELECT_TARGETS_P2" -> _screenState.value = ScreenState.ONLINE_SELECT_TARGETS
            "ONLINE_QUESTION_ROUND_P1", "ONLINE_QUESTION_ROUND_P2" -> {
                _screenState.value = ScreenState.ONLINE_QUESTION_ROUND
            }
            "ONLINE_VOTING" -> _screenState.value = ScreenState.ONLINE_VOTING
            "ONLINE_RESULT_GUESS" -> _screenState.value = ScreenState.ONLINE_QUESTION_ROUND // keeps guessing context inside questioning layouts, or we handle it under RESULT
            "ONLINE_RESULT_SCREEN" -> _screenState.value = ScreenState.ONLINE_RESULT_SCREEN
        }
    }

    fun triggerLocalVoicePlaybackIfNew(context: Context, snippet: VoiceSnippet) {
        if (!playedSnippetTimestampMap.contains(snippet.timestamp)) {
            playedSnippetTimestampMap.add(snippet.timestamp)
            AudioMessageHelper.playAudioFromBase64(context, snippet.audioBase64)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopOnlinePolling()
        AudioMessageHelper.stopPlaying()
        AudioMessageHelper.stopRecording()
    }
}
