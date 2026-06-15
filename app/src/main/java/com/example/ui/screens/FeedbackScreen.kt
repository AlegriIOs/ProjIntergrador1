package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FeedbackPost
import com.example.ui.FeedbackViewModel
import com.example.ui.ViewMode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    viewModel: FeedbackViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    if (!isLoggedIn) {
        LoginScreen(viewModel = viewModel, modifier = modifier)
        return
    }

    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val selectedUniversity by viewModel.selectedUniversity.collectAsStateWithLifecycle()
    val selectedWorkspaceFilter by viewModel.selectedWorkspaceFilter.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val expandedPostId by viewModel.expandedCommentsPostId.collectAsStateWithLifecycle()
    val comments by viewModel.currentComments.collectAsStateWithLifecycle()

    var showCreateSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val universitiesList = listOf(
        "FAESA"
    )

    val workspaceFilters = listOf(
        "Todos os Espaços",
        "Biblioteca",
        "Salas/Laboratórios",
        "Refeitório/Cantina",
        "Administração",
        "Serviços"
    )

    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                title = {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🗣️",
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = "FaesaBack",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                letterSpacing = (-0.5).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ATIVO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Críticas de Espaços Identificadas & Soluções Práticas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Todas as conexões são seguras e de alta confiabilidade.")
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🔔", fontSize = 16.sp)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { 
                        selectedTab = 0 
                        viewModel.setViewMode(ViewMode.ALL_FEEDBACK)
                    },
                    icon = { Text(text = "🏠", fontSize = 20.sp) },
                    label = { Text("Mural", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { 
                        selectedTab = 1 
                        viewModel.setViewMode(ViewMode.SOLVED_FEEDBACK)
                    },
                    icon = { Text(text = "✅", fontSize = 20.sp) },
                    label = { Text("Solucionadas", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { 
                        selectedTab = 2 
                        viewModel.setViewMode(ViewMode.MY_CONTRIBUTIONS)
                    },
                    icon = { Text(text = "📝", fontSize = 20.sp) },
                    label = { Text("Atividade", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Text(text = "👤", fontSize = 20.sp) },
                    label = { Text("Perfil", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab != 3) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateSheet = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(6.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = "Publicar Crítica") },
                    text = { Text("Partilhar Crítica", fontWeight = FontWeight.ExtraBold) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0, 1, 2 -> {
                    if (selectedTab == 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = "🏫", fontSize = 24.sp)
                                Column {
                                    Text(
                                        text = "UNIVERSIDADE PARCEIRA (EXCLUSIVO)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "FAESA",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(workspaceFilters) { filter ->
                                val isSelected = selectedWorkspaceFilter == filter
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.selectWorkspaceFilter(filter) },
                                    label = { Text(filter, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    } else if (selectedTab == 1) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = "✅", fontSize = 28.sp)
                                Column {
                                    Text(
                                        text = "Pasta de Solucionadas",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Críticas que já foram resolvidas pela administração do campus.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(workspaceFilters) { filter ->
                                val isSelected = selectedWorkspaceFilter == filter
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.selectWorkspaceFilter(filter) },
                                    label = { Text(filter, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                              ) {
                                Text(text = "📝", fontSize = 28.sp)
                                Column {
                                    Text(
                                        text = "Painel de Atividade",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Suas críticas publicadas e soluções avaliadas pelo perfil de estudante.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (posts.isEmpty()) {
                        EmptyStateView(
                            viewMode = viewMode,
                            selectedUni = selectedUniversity,
                            selectedWorkspace = selectedWorkspaceFilter
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp, top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(posts, key = { it.id }) { post ->
                                CritiquePostCard(
                                    post = post,
                                    isCommentsExpanded = expandedPostId == post.id,
                                    comments = if (expandedPostId == post.id) comments else emptyList(),
                                    isAdmin = isAdmin,
                                    onToggleSolved = { viewModel.markPostSolved(post.id, !post.isSolved) },
                                    onDeletePost = {
                                        viewModel.deletePost(post.id)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Crítica excluída com sucesso.")
                                        }
                                    },
                                    onUpvote = { viewModel.upvotePost(post.id) },
                                    onDownvote = { viewModel.downvotePost(post.id) },
                                    onToggleComments = { viewModel.toggleComments(post.id) },
                                    onAddComment = { userComment ->
                                        viewModel.submitComment(post.id, userComment)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Comentário publicado!")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                3 -> {
                    SecurityProfileView(viewModel = viewModel)
                }
            }
        }
    }

    // Modal Create Post Dialog
    if (showCreateSheet) {
        CreateCritiqueDialog(
            universities = universitiesList,
            initialSelectedUni = "FAESA",
            viewModel = viewModel,
            onDismiss = { showCreateSheet = false },
            onSubmit = { uni, workspace, category, rating, title, critique, solution, userBadge ->
                viewModel.createPost(
                    university = uni,
                    workspace = workspace,
                    critiqueType = category,
                    rating = rating,
                    title = title,
                    content = critique
                )
                showCreateSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("Crítica partilhada com sucesso!")
                }
            }
        )
    }


}

@Composable
fun CritiquePostCard(
    post: FeedbackPost,
    isCommentsExpanded: Boolean,
    comments: List<com.example.data.FeedbackComment>,
    isAdmin: Boolean = false,
    onToggleSolved: (() -> Unit)? = null,
    onDeletePost: (() -> Unit)? = null,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    onToggleComments: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val sdf = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }
    val dateStr = remember(post.timestamp) { sdf.format(Date(post.timestamp)) }

    // Color code ratings based on severity/urgency
    val statusColor = when (post.rating) {
        5 -> Color(0xFFD32F2F) // Critical (Red)
        4 -> Color(0xFFF57C00) // High (Orange)
        3 -> Color(0xFFFBC02D) // Medium (Yellow)
        else -> Color(0xFF388E3C) // Informational / Low (Green)
    }

    val statusText = when (post.rating) {
        5 -> "Gravidade Crítica"
        4 -> "Prioridade Alta"
        3 -> "Prioridade Média"
        2 -> "Aviso / Atenção"
        else -> "Observações"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring()),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        border = BoxBorder(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Top author & meta-info header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Random anonymous avatar based on badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                post.authorBadge.contains("4º") -> "🎓"
                                post.authorBadge.contains("Pós") || post.authorBadge.contains("Mestrado") -> "🦉"
                                post.authorBadge.contains("2º") -> "🦊"
                                post.authorBadge.contains("1º") -> "🐣"
                                else -> "👤"
                            },
                            fontSize = 18.sp
                        )
                    }

                    Column {
                        Text(
                            text = post.authorBadge,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (post.isSolved) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            contentColor = Color(0xFF2E7D32),
                            shape = RoundedCornerShape(8.dp),
                            border = BoxBorder(1.dp, Color(0xFF81C784).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("✅", fontSize = 11.sp)
                                Text("Solucionada", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isAdmin) {
                        IconButton(
                            onClick = { onToggleSolved?.invoke() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text(
                                text = if (post.isSolved) "🔓" else "✅",
                                fontSize = 16.sp
                            )
                        }
                    }

                    val canDelete = isAdmin || post.authorBadge.startsWith("Você")
                    if (canDelete) {
                        IconButton(
                            onClick = { onDeletePost?.invoke() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text(
                                text = "🗑️",
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Workspace and Critique Type Tags Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Workspace location
                SuggestionChip(
                    onClick = {},
                    label = { Text("📍 ${post.workspace}", fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(8.dp)
                )

                // Category
                SuggestionChip(
                    onClick = {},
                    label = { Text(post.critiqueType) },
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Post content: Title and problem description
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)

            Spacer(modifier = Modifier.height(8.dp))

            // Actions & Likes Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Upvote Pill Button
                    Surface(
                        onClick = onUpvote,
                        shape = RoundedCornerShape(20.dp),
                        color = if (post.isUpvotedByUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = if (post.isUpvotedByUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BoxBorder(1.dp, if (post.isUpvotedByUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "👍",
                                fontSize = 14.sp
                            )
                            Text(
                                text = post.upvotes.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Downvote Pill Button
                    Surface(
                        onClick = onDownvote,
                        shape = RoundedCornerShape(20.dp),
                        color = if (post.isDownvotedByUser) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f) else Color.Transparent,
                        contentColor = if (post.isDownvotedByUser) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BoxBorder(1.dp, if (post.isDownvotedByUser) MaterialTheme.colorScheme.error.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "👎",
                                fontSize = 14.sp
                            )
                            Text(
                                text = post.downvotes.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Comment trigger pill button
                Surface(
                    onClick = onToggleComments,
                    shape = RoundedCornerShape(20.dp),
                    color = if (isCommentsExpanded) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isCommentsExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    border = BoxBorder(1.dp, if (isCommentsExpanded) Color.Transparent else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "💬", fontSize = 14.sp)
                        Text(
                            text = if (isCommentsExpanded) "Fechar" else "${comments.size} Respostas",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Expanded comments section
            AnimatedVisibility(
                visible = isCommentsExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Fila de Discussão",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (comments.isEmpty()) {
                        Text(
                            text = "Ainda não há debates de soluções. Seja o primeiro a partilhar uma ideia!",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            comments.forEach { comment ->
                                CommentItemRow(comment)
                            }
                        }
                    }

                    // Answer / Comment box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCommentText,
                            onValueChange = { newCommentText = it },
                            placeholder = { Text("Sugira uma melhoria ou solução identificada...", fontSize = 13.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )

                        IconButton(
                            onClick = {
                                if (newCommentText.isNotBlank()) {
                                    onAddComment(newCommentText)
                                    newCommentText = ""
                                    focusManager.clearFocus()
                                }
                            },
                            enabled = newCommentText.isNotBlank(),
                            modifier = Modifier
                                .background(
                                    if (newCommentText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape
                                )
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Publish comment",
                                tint = if (newCommentText.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommentItemRow(comment: com.example.data.FeedbackComment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🎓", fontSize = 12.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = comment.authorBadge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(comment.timestamp)),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = comment.content,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CreateCritiqueDialog(
    universities: List<String>,
    initialSelectedUni: String,
    viewModel: FeedbackViewModel,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Int, String, String, String, String) -> Unit
) {
    val studentName by viewModel.currentUserName.collectAsStateWithLifecycle()
    val studentCourse by viewModel.currentUserCourse.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    var selectedUni by remember { mutableStateOf(initialSelectedUni) }
    var workspaceName by remember { mutableStateOf("") }
    var categorySelected by remember { mutableStateOf("Infraestrutura") }
    var rating by remember { mutableStateOf(3) }
    var title by remember { mutableStateOf("") }
    var critiqueText by remember { mutableStateOf("") }

    val categories = listOf("Infraestrutura", "Qualidade de Curso", "Administração", "Serviços")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                topBar = {
                    OptInLargeTopAppBar(onClose = onDismiss)
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 24.dp)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Para garantir um engajamento construtivo, as críticas são publicadas em canais identificados e associadas ao seu perfil de acesso.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp)
                        )

                        // Identification Banner (Static read-only based on login context)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (isAdmin) "🛡️ Identificação de Administrador Geral" else "🎓 Identificação de Estudante Verificado",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Nome: $studentName", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "Curso/Departamento: $studentCourse", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        // Locked University Display
                        Column {
                            Text("Universidade da Crítica", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "🏫 FAESA",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        // Category choice
                        Column {
                            Text("Categoria da Crítica", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                categories.forEach { cat ->
                                    val isSelected = categorySelected == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { categorySelected = cat },
                                        label = { Text(cat) },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }

                        // Workspace name (Dropdown selectable)
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        val workspaceOptions = listOf(
                            "Biblioteca",
                            "Salas/Laboratórios",
                            "Refeitório/Cantina",
                            "Administração",
                            "Serviços",
                            "Outros"
                        )
                        var selectedWorkspaceOption by remember { mutableStateOf(workspaceOptions[0]) }
                        var customWorkspaceInput by remember { mutableStateOf("") }
                        
                        // Sync workspaceName with selected option or custom input
                        LaunchedEffect(selectedWorkspaceOption, customWorkspaceInput) {
                            workspaceName = if (selectedWorkspaceOption == "Outros") {
                                customWorkspaceInput
                            } else {
                                selectedWorkspaceOption
                            }
                        }

                        Column {
                            Text("Local da Crítica", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedCard(
                                    onClick = { dropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.outlinedCardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedWorkspaceOption,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(text = "▼", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                
                                DropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                ) {
                                    workspaceOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedWorkspaceOption = option
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            if (selectedWorkspaceOption == "Outros") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = customWorkspaceInput,
                                    onValueChange = { customWorkspaceInput = it },
                                    label = { Text("Especifique o Local (ex: Bloco C, Sala 102)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        // Title field
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Preocupação Central (Título da Crítica)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Critique field
                        OutlinedTextField(
                            value = critiqueText,
                            onValueChange = { critiqueText = it },
                            label = { Text("Crítica Construtiva (Descreva o problema de forma clara)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Submission actions footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp, top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Descartar", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (workspaceName.isNotBlank() && title.isNotBlank() && critiqueText.isNotBlank()) {
                                    onSubmit(
                                        selectedUni,
                                        workspaceName,
                                        categorySelected,
                                        rating,
                                        title,
                                        critiqueText,
                                        "", // Empty suggestions / solution text as requested
                                        ""  // Empty badge (determined in ViewModel)
                                    )
                                }
                            },
                            enabled = workspaceName.isNotBlank() && title.isNotBlank() && critiqueText.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Publicar Crítica", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptInLargeTopAppBar(onClose: () -> Unit = {}) {
    LargeTopAppBar(
        title = {
            Column {
                Text("Partilhar Crítica", fontWeight = FontWeight.Black)
                Text("Criação de soluções de espaços públicos", style = MaterialTheme.typography.bodySmall)
            }
        },
        actions = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close dialog")
            }
        }
    )
}

@Composable
fun EmptyStateView(
    viewMode: ViewMode,
    selectedUni: String,
    selectedWorkspace: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "🎉", fontSize = 48.sp)
            Text(
                text = "O espaço está excelente!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = when (viewMode) {
                    ViewMode.MY_CONTRIBUTIONS -> {
                        "Você ainda não realizou nenhuma participação identificada neste espaço. Escreva uma nova crítica ou apoie uma postagem de colega para ver sua lista!"
                    }
                    ViewMode.SOLVED_FEEDBACK -> {
                        "Nenhuma crítica solucionada encontrada para o espaço $selectedWorkspace na $selectedUni. Quando uma crítica é resolvida pela administração, ela é arquivada aqui!"
                    }
                    else -> {
                        "Nenhuma crítica de espaço encontrada para o espaço $selectedWorkspace na $selectedUni. Expresse a sua opinião e sugira melhorias construtivas!"
                    }
                },
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 280.dp)
            )
        }
    }
}

// Simple composable function for custom borders
@Composable
fun BoxBorder(width: androidx.compose.ui.unit.Dp, color: Color) = 
    androidx.compose.foundation.BorderStroke(width, color)

@Composable
fun CampusWorkspacesView(
    onSelectWorkspace: (String) -> Unit,
    onNavigateToFeed: () -> Unit
) {
    val campuses = listOf(
        CampusWorkspaceInfo("Biblioteca", "3 Críticas", "4 Soluções", "⭐⭐⭐", "Biblioteca Central, 4º andar"),
        CampusWorkspaceInfo("Salas/Laboratórios", "2 Críticas", "1 Resolvida", "⭐⭐⭐⭐", "Laboratório Aeroespacial, Sala 302"),
        CampusWorkspaceInfo("Refeitório/Cantina", "4 Críticas", "2 Resolvidas", "⭐⭐", "Cantina Central, Refeitório Leste"),
        CampusWorkspaceInfo("Administração", "1 Crítica", "Pendente", "⭐", "Secretaria de Bolsas e Auxílio"),
        CampusWorkspaceInfo("Serviços", "0 Críticas", "Concluído", "⭐⭐⭐⭐⭐", "Serviços Acadêmicos, Guichê B")
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ESTADO DOS CANAIS DE ESPAÇOS",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        campuses.forEach { campus ->
            Card(
                onClick = { 
                    onSelectWorkspace(campus.name)
                    onNavigateToFeed()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BoxBorder(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = when(campus.name) {
                                "Biblioteca" -> "📚"
                                "Salas/Laboratórios" -> "💻"
                                "Refeitório/Cantina" -> "🍔"
                                "Administração" -> "💼"
                                else -> "🛠️"
                            }, fontSize = 18.sp)
                            Text(text = campus.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(text = campus.details, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Box(modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text(text = campus.critiques, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text(text = "Avaliação: ${campus.rating}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

data class CampusWorkspaceInfo(val name: String, val critiques: String, val solved: String, val rating: String, val details: String)

@Composable
fun SecurityProfileView(viewModel: FeedbackViewModel) {
    val userName by viewModel.currentUserName.collectAsStateWithLifecycle()
    val userCourse by viewModel.currentUserCourse.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isAdmin) "PAINEL DE CONTROLE ADMINISTRATIVO" else "CARTÃO DE IDENTIFICAÇÃO DE ESTUDANTE",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(72.dp).background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = if (isAdmin) "🛡️" else "🎓", fontSize = 36.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = if (isAdmin) "Administrador Geral" else "Estudante Verificado", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text(text = userCourse, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(text = "STATUS DO PERFIL", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = if (isAdmin) "Painel Host Ativo" else "Ativo & Identificado", fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "NÍVEL ACESSO", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = if (isAdmin) "Superusuário FAESA" else "Colaborador FAESA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        
        Text(
            text = if (isAdmin) "Como administrador, seu papel é orientar o engajamento construtivo do campus, moderando e limpando o mural geral das postagens." 
                   else "O FaesaBack promove a colaboração transparente. Seus dados de estudante identificados ajudam a comunidade universitária a ver que as sugestões vêm de alunos reais e comprometidos com a melhoria contínua.",
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        if (isAdmin) {
            val registeredUsers by viewModel.registeredUsers.collectAsStateWithLifecycle()
            
            var newFullName by remember { mutableStateOf("") }
            var newUsername by remember { mutableStateOf("") }
            var newPassword by remember { mutableStateOf("") }
            var isNewAdmin by remember { mutableStateOf(false) }
            var newCourse by remember { mutableStateOf("") }
            
            var actionStatusMessage by remember { mutableStateOf<String?>(null) }
            var actionIsError by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "🛡️ CADASTRAR NOVO ACESSO",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    OutlinedTextField(
                        value = newFullName,
                        onValueChange = { newFullName = it },
                        label = { Text("Nome Completo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text("Matrícula / Usuário de Login") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Senha") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Perfil:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { isNewAdmin = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isNewAdmin) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (!isNewAdmin) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("🎓 Estudante", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { isNewAdmin = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isNewAdmin) MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (isNewAdmin) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("🛡️ Admin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    if (!isNewAdmin) {
                        OutlinedTextField(
                            value = newCourse,
                            onValueChange = { newCourse = it },
                            label = { Text("Curso Acadêmico (Ex: Direito, Engenharia)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    
                    actionStatusMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = if (actionIsError) MaterialTheme.colorScheme.error else Color(0xFF2E7D32),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Button(
                        onClick = {
                            if (newFullName.isBlank() || newUsername.isBlank() || newPassword.isBlank()) {
                                actionIsError = true
                                actionStatusMessage = "Preencha todos os campos obrigatórios!"
                            } else {
                                val success = viewModel.registerUser(
                                    com.example.ui.AppUser(
                                        username = newUsername.trim(),
                                        password = newPassword,
                                        fullName = newFullName.trim(),
                                        role = if (isNewAdmin) "Administrador" else "Estudante",
                                        course = if (isNewAdmin) "Administração" else newCourse.trim()
                                    )
                                )
                                if (success) {
                                    actionIsError = false
                                    actionStatusMessage = "Usuário cadastrado com sucesso!"
                                    newFullName = ""
                                    newUsername = ""
                                    newPassword = ""
                                    newCourse = ""
                                } else {
                                    actionIsError = true
                                    actionStatusMessage = "Erro: Usuário já cadastrado!"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Salvar Credenciais", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // List of registered accounts
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "👥 CONTAS REGISTRADAS (${registeredUsers.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    registeredUsers.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${if (user.role == "Administrador") "🛡️ Admin" else "🎓 Aluno"} | Usuário: ${user.username}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (user.course.isNotBlank() && user.role != "Administrador") {
                                    Text(
                                        text = "Curso: ${user.course}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            
                            // Prevent deletion of general fallback admin profile for stability
                            if (user.username != "123456") {
                                IconButton(
                                    onClick = { viewModel.deleteUser(user.username) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("❌", fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.logout() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Sair da Conta (Logout)", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

