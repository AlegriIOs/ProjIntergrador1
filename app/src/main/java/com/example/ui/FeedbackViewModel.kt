package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FeedbackComment
import com.example.data.FeedbackDatabase
import com.example.data.FeedbackPost
import com.example.data.FeedbackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedbackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FeedbackRepository
    
    // UI selections and interactive state
    private val _selectedUniversity = MutableStateFlow("FAESA")
    val selectedUniversity: StateFlow<String> = _selectedUniversity.asStateFlow()

    private val _selectedWorkspaceFilter = MutableStateFlow("Todos os Espaços")
    val selectedWorkspaceFilter: StateFlow<String> = _selectedWorkspaceFilter.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.ALL_FEEDBACK) // ALL_FEEDBACK or MY_CONTRIBUTIONS
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _expandedCommentsPostId = MutableStateFlow<Int?>(null)
    val expandedCommentsPostId: StateFlow<Int?> = _expandedCommentsPostId.asStateFlow()

    // Authentication & Profile State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _currentUserName = MutableStateFlow("")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    private val _currentUserCourse = MutableStateFlow("")
    val currentUserCourse: StateFlow<String> = _currentUserCourse.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registeredUsers = MutableStateFlow<List<AppUser>>(emptyList())
    val registeredUsers: StateFlow<List<AppUser>> = _registeredUsers.asStateFlow()

    init {
        val database = FeedbackDatabase.getDatabase(application)
        repository = FeedbackRepository(database.feedbackDao())
        loadUsers()
        
        // Seed initial data if database is empty
        viewModelScope.launch {
            seedInitialDataIfNeeded()
        }
    }

    // Combine all filters and outputs to present a clean flow of posts
    val posts: StateFlow<List<FeedbackPost>> = combine(
        repository.getAllPosts(),
        _selectedUniversity,
        _selectedWorkspaceFilter,
        _viewMode
    ) { allPosts, uni, workspace, mode ->
        var filtered = allPosts

        // Filter by University
        if (uni != "FAESA") {
            filtered = filtered.filter { it.university.lowercase() == uni.lowercase() }
        }

        // Filter by Workspace
        if (workspace != "Todos os Espaços") {
            filtered = filtered.filter { it.workspace.lowercase() == workspace.lowercase() }
        }

        // Filter by ViewMode
        filtered = when (mode) {
            ViewMode.ALL_FEEDBACK -> filtered.filter { !it.isSolved }
            ViewMode.SOLVED_FEEDBACK -> filtered.filter { it.isSolved }
            ViewMode.MY_CONTRIBUTIONS -> filtered.filter { it.isUpvotedByUser || it.isDownvotedByUser || it.authorBadge.startsWith("Você") }
        }

        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Flow of comments for the currently expanded post
    val currentComments: StateFlow<List<FeedbackComment>> = combine(
        _expandedCommentsPostId,
        _selectedUniversity // Just to trigger recomposition if post shifts
    ) { postId, _ ->
        if (postId != null) {
            repository.getCommentsForPost(postId).first()
        } else {
            emptyList()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectUniversity(uni: String) {
        _selectedUniversity.value = uni
    }

    fun selectWorkspaceFilter(workspace: String) {
        _selectedWorkspaceFilter.value = workspace
    }

    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }

    fun toggleComments(postId: Int) {
        if (_expandedCommentsPostId.value == postId) {
            _expandedCommentsPostId.value = null
        } else {
            _expandedCommentsPostId.value = postId
        }
    }

    fun upvotePost(postId: Int) = viewModelScope.launch {
        val post = repository.getPostById(postId) ?: return@launch
        val updatedPost = if (post.isUpvotedByUser) {
            post.copy(
                upvotes = (post.upvotes - 1).coerceAtLeast(0),
                isUpvotedByUser = false
            )
        } else {
            // Cancel downvote if active
            val downvotesAdjusted = if (post.isDownvotedByUser) (post.downvotes - 1).coerceAtLeast(0) else post.downvotes
            post.copy(
                upvotes = post.upvotes + 1,
                isUpvotedByUser = true,
                downvotes = downvotesAdjusted,
                isDownvotedByUser = false
            )
        }
        repository.updatePost(updatedPost)
    }

    fun downvotePost(postId: Int) = viewModelScope.launch {
        val post = repository.getPostById(postId) ?: return@launch
        val updatedPost = if (post.isDownvotedByUser) {
            post.copy(
                downvotes = (post.downvotes - 1).coerceAtLeast(0),
                isDownvotedByUser = false
            )
        } else {
            // Cancel upvote if active
            val upvotesAdjusted = if (post.isUpvotedByUser) (post.upvotes - 1).coerceAtLeast(0) else post.upvotes
            post.copy(
                downvotes = post.downvotes + 1,
                isDownvotedByUser = true,
                upvotes = upvotesAdjusted,
                isUpvotedByUser = false
            )
        }
        repository.updatePost(updatedPost)
    }

    fun createPost(
        university: String,
        workspace: String,
        critiqueType: String,
        rating: Int,
        title: String,
        content: String,
        suggestions: String = ""
    ) = viewModelScope.launch {
        val badge = if (_isLoggedIn.value) {
            "Você (${_currentUserName.value}) (${_currentUserCourse.value})"
        } else {
            "Você (Pedro Silva) (Engenharia)"
        }
        val newPost = FeedbackPost(
            university = university,
            workspace = workspace,
            critiqueType = critiqueType,
            rating = rating,
            title = title,
            content = content,
            suggestions = suggestions,
            authorBadge = badge
        )
        repository.insertPost(newPost)
    }

    fun submitComment(postId: Int, content: String) = viewModelScope.launch {
        if (content.isNotBlank()) {
            val badge = if (_isLoggedIn.value) {
                "${_currentUserName.value} (${_currentUserCourse.value})"
            } else {
                "Pedro Silva (Engenharia)"
            }
            val newComment = FeedbackComment(
                postId = postId,
                content = content,
                authorBadge = badge
            )
            repository.insertComment(newComment)
            
            // Force reload comment list if expanded
            if (_expandedCommentsPostId.value == postId) {
                _expandedCommentsPostId.value = null
                _expandedCommentsPostId.value = postId
            }
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val sharedPrefs = getApplication<Application>().getSharedPreferences("univoice_prefs", Context.MODE_PRIVATE)
        val hasSeeded = sharedPrefs.getBoolean("has_seeded", false)
        if (!hasSeeded) {
            val allPosts = repository.getAllPosts().first()
            if (allPosts.isEmpty()) {
                // Seed sample posts
                val prepopulatedPosts = listOf(
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Biblioteca",
                        critiqueType = "Infraestrutura",
                        rating = 2,
                        title = "Superaquecimento e Falta de Tomadas",
                        content = "A área de estudos do segundo andar está sempre abafada e apenas 1 in cada 4 mesas de estudo tem uma tomada funcionando. Fica muito difícil estudar durante as semanas de exames.",
                        suggestions = "Consertar a unidade de ar-condicionado 3A no lado leste e instalar filtros de energia para alta densidade ao longo da mesa principal.",
                        authorBadge = "Pedro Santos (4º ano)",
                        upvotes = 24,
                        downvotes = 1,
                        timestamp = System.currentTimeMillis() - 86400000 * 2 // 2 days ago
                    ),
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Salas/Laboratórios",
                        critiqueType = "Qualidade de Curso",
                        rating = 3,
                        title = "Congestionamento de Equipamento de Laboratório",
                        content = "As impressoras 3D de alta precisão têm uma lista de espera de superior a 6 horas porque qualquer pessoa pode ocupá-las sem um sistema de fila digital. Os alunos estão perdendo os prazos de entrega.",
                        suggestions = "Implementar um bot simples no Slack ou usar um calendário digital compartilhado com limite de no máximo 2 horas por estudante em semanas de pico.",
                        authorBadge = "Sofia Martins (Pós-graduação)",
                        upvotes = 42,
                        downvotes = 2,
                        timestamp = System.currentTimeMillis() - 86400000 * 3
                    ),
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Refeitório/Cantina",
                        critiqueType = "Serviços",
                        rating = 2,
                        title = "Falta de Opções Veganas e Alertas de Alergénicos",
                        content = "A linha principal de almoço raramente indica a presença de ovos, soja ou glúten. As opções vegetarianas geralmente limitam-se a arroz branco e vegetais cozidos a vapor sem sal.",
                        suggestions = "Criar uma estação dedicada a refeições livres de alergênicos e usar ícones ou emojis dietéticos simples no menu impresso diário.",
                        authorBadge = "Mariana Costa (2º ano)",
                        upvotes = 35,
                        downvotes = 4,
                        timestamp = System.currentTimeMillis() - 86400000
                    ),
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Administração",
                        critiqueType = "Administração",
                        rating = 1,
                        title = "Fluxo Caótico de Entrega de Documentos",
                        content = "A entrega física de formulários de bolsas de estudo exige que entremos na mesma fila de dúvidas gerais, gerando atrasos de mais de 1 hora e meia.",
                        suggestions = "Criar um portal digital de envio rápido seguro para documentos aprovados ou instalar uma caixa de coleta dedicada no corredor.",
                        authorBadge = "Lucas Abreu (1º ano)",
                        upvotes = 56,
                        downvotes = 0,
                        timestamp = System.currentTimeMillis() - 3600000 * 4 // 4 hours ago
                    ),
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Serviços",
                        critiqueType = "Serviços",
                        rating = 2,
                        title = "Sinalização e Acesso a Bicicletários Cobertos",
                        content = "O campus principal carece de bicicletários cobertos e com iluminação adequada para o período noturno próximo ao bloco de Geografia. Vários alunos têm receio de deixar as bicicletas expostas.",
                        suggestions = "Instalar coberturas metálicas simples com painel solar para iluminação automática de LED nos bicicletários existentes.",
                        authorBadge = "Carlos Eduardo (Geografia - 3º ano)",
                        upvotes = 18,
                        downvotes = 0,
                        timestamp = System.currentTimeMillis() - 86400000 * 5
                    ),
                    FeedbackPost(
                        university = "FAESA",
                        workspace = "Serviços",
                        critiqueType = "Infraestrutura",
                        rating = 1,
                        title = "Sinal de Wi-Fi Fraco no Prédio Central",
                        content = "A rede sem fio eduroam no bloco B cai constantemente, impossibilitando que os alunos consigam realizar solicitações de matrícula ou consultar materiais acadêmicos sem usar dados móveis.",
                        suggestions = "Substituir os canais saturados e instalar novos pontos de acesso modernos de alto suporte de usuários no corredor central.",
                        authorBadge = "Juliana Souza (Administração - 2º ano)",
                        upvotes = 29,
                        downvotes = 1,
                        timestamp = System.currentTimeMillis() - 3600000 * 12
                    )
                )

                // Insert posts and add default comments to them
                for (post in prepopulatedPosts) {
                    val postId = repository.insertPost(post).toInt()
                    
                    // Add some default feedback discussion comments
                    when (post.workspace) {
                        "Biblioteca" -> {
                            repository.insertComment(FeedbackComment(
                                postId = postId,
                                content = "Concordo totalmente. Tive de ir ao subsolo da engenharia só para carregar o meu portátil.",
                                authorBadge = "Ricardo Sousa (3º ano)"
                            ))
                            repository.insertComment(FeedbackComment(
                                postId = postId,
                                content = "Falei com o apoio ao estudante e disseram que vão colocar novas mesas no próximo mês, mas o conserto do AC ainda aguarda aprovação de orçamento.",
                                authorBadge = "Inês Ramos (Mestrado)"
                            ))
                        }
                        "Administração" -> {
                            repository.insertComment(FeedbackComment(
                                postId = postId,
                                content = "COM CERTEZA, SIM. Foi um pesadelo total na última terça-feira. Os documentos enviados por e-mail parecem perder-se instantaneamente.",
                                authorBadge = "Rodrigo Dias (2º ano)"
                            ))
                        }
                        "Salas/Laboratórios" -> {
                            repository.insertComment(FeedbackComment(
                                postId = postId,
                                content = "Há uma ferramenta de agendamento de código aberto chamada Booked Scheduler. Conseguiríamos hospedar isso em 20 minutos.",
                                authorBadge = "Miguel Ferreira (Informática)"
                            ))
                        }
                        "Refeitório/Cantina" -> {
                            repository.insertComment(FeedbackComment(
                                postId = postId,
                                content = "Adicionar marcadores de dieta simples no menu é uma solução tão simples. Espero que o gerente do refeitório veja isto.",
                                authorBadge = "Beatriz Lima (Nutrição)"
                            ))
                        }
                        "Serviços" -> {
                            if (post.title.contains("Bicicletários")) {
                                repository.insertComment(FeedbackComment(
                                    postId = postId,
                                    content = "Deixo minha bike lá todo dia e concordo muito. Uma simples cobertura já evitaria estragar o banco nos dias frios e chuvosos.",
                                    authorBadge = "Felipe Antunes (Engenharia - 1º ano)"
                                ))
                            } else {
                                repository.insertComment(FeedbackComment(
                                    postId = postId,
                                    content = "É insustentável tentar estudar no corredor com essa oscilação de sinal. Apoiado!",
                                    authorBadge = "Amanda Melo (Letras - 4º ano)"
                                ))
                            }
                        }
                    }
                }
            }
            sharedPrefs.edit().putBoolean("has_seeded", true).apply()
        }
    }

    fun clearAllPosts() {
        viewModelScope.launch {
            repository.deleteAllPosts()
            repository.deleteAllComments()
            val sharedPrefs = getApplication<Application>().getSharedPreferences("univoice_prefs", Context.MODE_PRIVATE)
            sharedPrefs.edit().putBoolean("has_seeded", true).apply()
        }
    }

    fun deletePost(postId: Int) = viewModelScope.launch {
        repository.deletePost(postId)
    }

    fun markPostSolved(postId: Int, solved: Boolean) = viewModelScope.launch {
        val post = repository.getPostById(postId) ?: return@launch
        val updatedPost = post.copy(isSolved = solved)
        repository.updatePost(updatedPost)
    }

    fun login(usernameInput: String, passwordInput: String, studentName: String, studentCourse: String, isLoggingAsAdmin: Boolean): Boolean {
        val trimmedUser = usernameInput.trim()
        val trimmedPass = passwordInput

        if (isLoggingAsAdmin) {
            val matched = _registeredUsers.value.firstOrNull { it.username == trimmedUser && it.role == "Administrador" }
            if (matched != null && matched.password == trimmedPass) {
                _currentUserName.value = matched.fullName
                _currentUserCourse.value = matched.course
                _isAdmin.value = true
                _isLoggedIn.value = true
                _loginError.value = null
                return true
            } else if (trimmedUser == "123456" && trimmedPass == "admin") {
                _currentUserName.value = "Administrador Geral"
                _currentUserCourse.value = "Administração"
                _isAdmin.value = true
                _isLoggedIn.value = true
                _loginError.value = null
                return true
            } else {
                _loginError.value = "Credenciais de Administrador inválidas."
                return false
            }
        } else {
            val matched = _registeredUsers.value.firstOrNull { it.username == trimmedUser && it.role == "Estudante" }
            if (matched != null && matched.password == trimmedPass) {
                _currentUserName.value = matched.fullName
                _currentUserCourse.value = matched.course
                _isAdmin.value = false
                _isLoggedIn.value = true
                _loginError.value = null
                return true
            } else if (trimmedUser.isNotEmpty() || trimmedPass.isNotEmpty()) {
                _loginError.value = "Matrícula ou senha de estudante incorreta."
                return false
            } else {
                val name = studentName.trim()
                if (name.isBlank()) {
                    _loginError.value = "Preencha a Matrícula & Senha cadastrados OU seu Nome abaixo."
                    return false
                }
                val course = if (studentCourse.trim().isBlank()) "Geral" else studentCourse.trim()
                _currentUserName.value = name
                _currentUserCourse.value = course
                _isAdmin.value = false
                _isLoggedIn.value = true
                _loginError.value = null
                return true
            }
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _isAdmin.value = false
        _currentUserName.value = ""
        _currentUserCourse.value = ""
        _loginError.value = null
    }

    fun clearErrors() {
        _loginError.value = null
    }

    fun registerUser(user: AppUser): Boolean {
        val current = _registeredUsers.value.toMutableList()
        if (current.any { it.username.lowercase() == user.username.lowercase() }) {
            _loginError.value = "Este usuário já está cadastrado!"
            return false
        }
        current.add(user)
        saveUsers(current)
        return true
    }

    fun deleteUser(username: String) {
        val current = _registeredUsers.value.filterNot { it.username == username }
        saveUsers(current)
    }

    private fun saveUsers(users: List<AppUser>) {
        val prefs = getApplication<Application>().getSharedPreferences("univoice_prefs", Context.MODE_PRIVATE)
        val rawString = users.joinToString(";") { "${it.username}|${it.password}|${it.fullName}|${it.role}|${it.course}" }
        prefs.edit().putString("registered_users", rawString).apply()
        _registeredUsers.value = users
    }

    private fun loadUsers() {
        val prefs = getApplication<Application>().getSharedPreferences("univoice_prefs", Context.MODE_PRIVATE)
        val rawString = prefs.getString("registered_users", "") ?: ""
        if (rawString.isBlank()) {
            val initialList = listOf(
                AppUser("123456", "admin", "Administrador Geral", "Administrador", "Administração"),
                AppUser("aluno123", "senha123", "João da Silva", "Estudante", "Ciência da Computação"),
                AppUser("ana456", "senha456", "Ana Costa", "Estudante", "Direito")
            )
            saveUsers(initialList)
        } else {
            val list = rawString.split(";").mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size >= 4) {
                    AppUser(
                        username = parts[0],
                        password = parts[1],
                        fullName = parts[2],
                        role = parts[3],
                        course = parts.getOrNull(4) ?: ""
                    )
                } else null
            }
            _registeredUsers.value = list
        }
    }
}

data class AppUser(
    val username: String,
    val password: String,
    val fullName: String,
    val role: String, // "Estudante" or "Administrador"
    val course: String = ""
)

enum class ViewMode {
    ALL_FEEDBACK,
    SOLVED_FEEDBACK,
    MY_CONTRIBUTIONS
}
