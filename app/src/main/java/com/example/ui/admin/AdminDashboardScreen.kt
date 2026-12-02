package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.AccountStatus
import com.example.domain.model.AdminUserDetailBundle
import com.example.domain.model.NativeLanguage
import com.example.domain.model.UserProfileData
import com.example.domain.model.UserRole
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.EmeraldForest
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.WarmAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    currentAdminUid: String,
    currentAdminEmail: String?,
    onBackToLearnerApp: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: AdminViewModel = viewModel(
        key = "admin_$currentAdminUid",
        factory = AdminViewModel.factory(context, currentAdminUid),
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val filteredUsers by viewModel.filteredUsers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val selectedUserId by viewModel.selectedUserId.collectAsStateWithLifecycle()
    val userDetailState by viewModel.userDetailState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler {
        if (selectedUserId != null) {
            viewModel.clearSelection()
        } else {
            onBackToLearnerApp()
        }
    }

    val allReadyUsers = (uiState as? AdminDashboardUiState.Ready)?.users.orEmpty()
    val selectedUser = allReadyUsers.firstOrNull { it.userId == selectedUserId }
        ?: filteredUsers.firstOrNull { it.userId == selectedUserId }

    Scaffold(
        containerColor = PureWhite,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PureWhite,
                        titleContentColor = InkPrimary,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBackToLearnerApp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_exit_to_app_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Learner App",
                                tint = InkPrimary,
                            )
                        }
                    },
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = PrimaryBlueDeep,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Admin Console",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!currentAdminEmail.isNullOrBlank()) {
                                Text(
                                    text = currentAdminEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::refresh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Admin Data",
                                tint = PrimaryBlueDeep,
                            )
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("admin_sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign Out",
                                tint = CrimsonRose,
                            )
                        }
                    },
                )
                HorizontalDivider(color = BorderHairline)
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PureWhite),
        ) {
            val isWideScreen = maxWidth >= 720.dp

            when (val state = uiState) {
                is AdminDashboardUiState.CheckingAccess -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = PrimaryBlueDeep)
                            Text(
                                text = "Verifying administrator role in Cloud Firestore…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                    }
                }

                is AdminDashboardUiState.Unauthorized -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftRoseContainer),
                            modifier = Modifier.border(1.dp, CrimsonRose.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Unauthorized",
                                    tint = CrimsonRose,
                                    modifier = Modifier.size(40.dp),
                                )
                                Text(
                                    text = "Administrator Access Required",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = state.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                )
                                Button(onClick = onBackToLearnerApp) {
                                    Text("Return to App")
                                }
                            }
                        }
                    }
                }

                is AdminDashboardUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CrimsonRose,
                            )
                            Button(onClick = viewModel::refresh) {
                                Text("Retry")
                            }
                        }
                    }
                }

                is AdminDashboardUiState.Ready -> {
                    // Auto-select first user on desktop/tablet split layout if none selected
                    LaunchedEffect(isWideScreen, filteredUsers) {
                        if (isWideScreen && selectedUserId == null && filteredUsers.isNotEmpty()) {
                            viewModel.selectUser(filteredUsers.first().userId)
                        }
                    }

                    if (isWideScreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AdminMetricsSection(
                                metrics = metrics,
                                isWide = true,
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                // Left Master Directory Pane
                                Column(
                                    modifier = Modifier
                                        .weight(0.45f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(SurfacePorcelain)
                                        .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    AdminSearchAndFilterBar(
                                        searchQuery = searchQuery,
                                        selectedFilter = selectedFilter,
                                        sortOrder = sortOrder,
                                        resultCount = filteredUsers.size,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectFilter = viewModel::selectFilter,
                                        onCycleSort = viewModel::cycleSortOrder,
                                    )

                                    AdminUserList(
                                        users = filteredUsers,
                                        selectedUserId = selectedUserId,
                                        onSelectUser = viewModel::selectUser,
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                // Right Inspector & Management Pane
                                Box(
                                    modifier = Modifier
                                        .weight(0.55f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(PureWhite)
                                        .border(1.dp, BorderHairline, RoundedCornerShape(18.dp)),
                                ) {
                                    if (selectedUser != null) {
                                        AdminUserDetailContent(
                                            user = selectedUser,
                                            currentAdminUid = currentAdminUid,
                                            detailState = userDetailState,
                                            isMutating = isMutating,
                                            onSaveProfile = { name, lang, goal, xp, dna ->
                                                viewModel.updateUserAccount(
                                                    targetUserId = selectedUser.userId,
                                                    displayName = name,
                                                    nativeLanguage = lang,
                                                    dailyGoalXp = goal,
                                                    xpPoints = xp,
                                                    dnaScore = dna,
                                                )
                                            },
                                            onToggleStatus = { viewModel.toggleUserAccountStatus(selectedUser) },
                                            onToggleRole = { viewModel.toggleUserRole(selectedUser) },
                                            onClose = null,
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "Select any user to inspect activity and manage account",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Mobile Compact Single-Column Layout
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                AdminMetricsSection(
                                    metrics = metrics,
                                    isWide = false,
                                )
                            }

                            item {
                                AdminSearchAndFilterBar(
                                    searchQuery = searchQuery,
                                    selectedFilter = selectedFilter,
                                    sortOrder = sortOrder,
                                    resultCount = filteredUsers.size,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectFilter = viewModel::selectFilter,
                                    onCycleSort = viewModel::cycleSortOrder,
                                )
                            }

                            if (filteredUsers.isEmpty()) {
                                item {
                                    EmptyUsersCard()
                                }
                            } else {
                                items(filteredUsers, key = { it.userId }) { user ->
                                    AdminUserCard(
                                        user = user,
                                        isSelected = user.userId == selectedUserId,
                                        onClick = { viewModel.selectUser(user.userId) },
                                    )
                                }
                            }
                        }

                        if (selectedUser != null) {
                            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                            ModalBottomSheet(
                                onDismissRequest = viewModel::clearSelection,
                                sheetState = sheetState,
                                containerColor = PureWhite,
                            ) {
                                AdminUserDetailContent(
                                    user = selectedUser,
                                    currentAdminUid = currentAdminUid,
                                    detailState = userDetailState,
                                    isMutating = isMutating,
                                    onSaveProfile = { name, lang, goal, xp, dna ->
                                        viewModel.updateUserAccount(
                                            targetUserId = selectedUser.userId,
                                            displayName = name,
                                            nativeLanguage = lang,
                                            dailyGoalXp = goal,
                                            xpPoints = xp,
                                            dnaScore = dna,
                                        )
                                    },
                                    onToggleStatus = { viewModel.toggleUserAccountStatus(selectedUser) },
                                    onToggleRole = { viewModel.toggleUserRole(selectedUser) },
                                    onClose = viewModel::clearSelection,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricsSection(
    metrics: AdminDashboardMetrics,
    isWide: Boolean,
) {
    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricKpiCard(
                icon = Icons.Default.Group,
                title = "Total Registered",
                value = metrics.totalUsers.toString(),
                subtitle = "${metrics.adminCount} Admin(s)",
                accent = PrimaryBlueDeep,
                container = SoftSkyContainer,
                modifier = Modifier.weight(1f),
            )
            MetricKpiCard(
                icon = Icons.Default.CheckCircle,
                title = "Active vs Inactive",
                value = "${metrics.activeAccounts} / ${metrics.deactivatedAccounts}",
                subtitle = "${metrics.recentlyActiveUsers} active 7d • ${metrics.inactiveUsers} inactive",
                accent = EmeraldForest,
                container = SoftEmeraldContainer,
                modifier = Modifier.weight(1f),
            )
            MetricKpiCard(
                icon = Icons.Default.PersonAdd,
                title = "New Registrations",
                value = "+${metrics.newRegistrations7d} (7d)",
                subtitle = "+${metrics.newRegistrationsToday} in last 24h",
                accent = WarmAmber,
                container = SoftAmberContainer,
                modifier = Modifier.weight(1f),
            )
            MetricKpiCard(
                icon = Icons.Default.Bolt,
                title = "Learning Activity",
                value = "${metrics.totalXpAcrossUsers} XP",
                subtitle = "Cloud Firestore synced",
                accent = RoyalViolet,
                container = SoftVioletContainer,
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricKpiCard(
                    icon = Icons.Default.Group,
                    title = "Total Users",
                    value = metrics.totalUsers.toString(),
                    subtitle = "${metrics.adminCount} Admin(s)",
                    accent = PrimaryBlueDeep,
                    container = SoftSkyContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricKpiCard(
                    icon = Icons.Default.CheckCircle,
                    title = "Active / Inactive",
                    value = "${metrics.activeAccounts} / ${metrics.deactivatedAccounts}",
                    subtitle = "${metrics.inactiveUsers} total inactive",
                    accent = EmeraldForest,
                    container = SoftEmeraldContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricKpiCard(
                    icon = Icons.Default.PersonAdd,
                    title = "New (7d)",
                    value = "+${metrics.newRegistrations7d}",
                    subtitle = "+${metrics.newRegistrationsToday} today",
                    accent = WarmAmber,
                    container = SoftAmberContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricKpiCard(
                    icon = Icons.Default.Bolt,
                    title = "Total XP",
                    value = "${metrics.totalXpAcrossUsers}",
                    subtitle = "Cloud Firestore Live",
                    accent = RoyalViolet,
                    container = SoftVioletContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetricKpiCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminSearchAndFilterBar(
    searchQuery: String,
    selectedFilter: AdminUserFilter,
    sortOrder: AdminSortOrder,
    resultCount: Int,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (AdminUserFilter) -> Unit,
    onCycleSort: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search users") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            placeholder = { Text("Search by name, email, or UID…") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_search_input"),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdminUserFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier.testTag("admin_filter_${filter.name}"),
                )
            }
            FilterChip(
                selected = false,
                onClick = onCycleSort,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "Sort order",
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = { Text("Sort: ${sortOrder.label}") },
                modifier = Modifier.testTag("admin_sort_chip"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Registered Accounts ($resultCount)",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = EmeraldForest,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Firestore Live",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldForest,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun AdminUserList(
    users: List<UserProfileData>,
    selectedUserId: String?,
    onSelectUser: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (users.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            EmptyUsersCard()
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(users, key = { it.userId }) { user ->
                AdminUserCard(
                    user = user,
                    isSelected = user.userId == selectedUserId,
                    onClick = { onSelectUser(user.userId) },
                )
            }
        }
    }
}

@Composable
private fun EmptyUsersCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Default.Group, contentDescription = null, tint = InkMuted, modifier = Modifier.size(32.dp))
            Text("No matching user accounts", fontWeight = FontWeight.SemiBold, color = InkPrimary)
            Text("Try clearing search or switching filter.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
    }
}

@Composable
private fun AdminUserCard(
    user: UserProfileData,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val isActive = user.accountStatus == AccountStatus.ACTIVE
    val borderColor = if (isSelected) PrimaryBlue else BorderHairline
    val bgColor = if (isSelected) SoftSkyContainer.copy(alpha = 0.45f) else PureWhite

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("admin_user_card_${user.userId}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isActive) SoftSkyContainer else SoftRoseContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = user.displayName.take(1).uppercase().ifBlank { "U" },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isActive) PrimaryBlueDeep else CrimsonRose,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (user.role == UserRole.ADMIN) {
                                StatusPill(
                                    text = "ADMIN",
                                    bg = SoftVioletContainer,
                                    fg = RoyalViolet,
                                )
                            }
                        }
                        Text(
                            text = user.email.ifBlank { "No email recorded" },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                StatusPill(
                    text = user.accountStatus.label.uppercase(),
                    bg = if (isActive) SoftEmeraldContainer else SoftRoseContainer,
                    fg = if (isActive) EmeraldForest else CrimsonRose,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "UID: ${user.userId.take(12)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
                Text(
                    text = "Reg: ${formatShortDate(user.registrationEpochMs)} • Login: ${formatRelativeOrDate(user.lastLoginEpochMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatChip(icon = Icons.Default.Bolt, text = "${user.xpPoints} XP", tint = PrimaryBlueDeep)
                MiniStatChip(icon = Icons.Default.LocalFireDepartment, text = "${user.dailyStreak}d", tint = WarmAmber)
                MiniStatChip(icon = Icons.Default.Psychology, text = "${user.dnaScore}% DNA", tint = EmeraldForest)
                MiniStatChip(icon = Icons.Default.Explore, text = "${user.completedMissionsCount}M", tint = RoyalViolet)
            }
        }
    }
}

@Composable
private fun AdminUserDetailContent(
    user: UserProfileData,
    currentAdminUid: String,
    detailState: AdminUserDetailState,
    isMutating: Boolean,
    onSaveProfile: (String, NativeLanguage, Int, Int, Int) -> Unit,
    onToggleStatus: () -> Unit,
    onToggleRole: () -> Unit,
    onClose: (() -> Unit)?,
) {
    var editName by remember(user.userId, user.displayName) { mutableStateOf(user.displayName) }
    var editLang by remember(user.userId, user.nativeLanguage) { mutableStateOf(user.nativeLanguage) }
    var editGoalText by remember(user.userId, user.dailyGoalXp) { mutableStateOf(user.dailyGoalXp.toString()) }
    var editXpText by remember(user.userId, user.xpPoints) { mutableStateOf(user.xpPoints.toString()) }
    var editDnaText by remember(user.userId, user.dnaScore) { mutableStateOf(user.dnaScore.toString()) }

    var confirmStatusDialog by remember { mutableStateOf(false) }
    var confirmRoleDialog by remember { mutableStateOf(false) }

    val isSelf = user.userId == currentAdminUid
    val isActive = user.accountStatus == AccountStatus.ACTIVE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isMutating) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // User Profile Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isActive) SoftSkyContainer else SoftRoseContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = user.displayName.take(1).uppercase().ifBlank { "U" },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isActive) PrimaryBlueDeep else CrimsonRose,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        StatusPill(
                            text = user.role.label.uppercase(),
                            bg = if (user.role == UserRole.ADMIN) SoftVioletContainer else SurfaceSubtle,
                            fg = if (user.role == UserRole.ADMIN) RoyalViolet else InkSecondary,
                        )
                        StatusPill(
                            text = user.accountStatus.label.uppercase(),
                            bg = if (isActive) SoftEmeraldContainer else SoftRoseContainer,
                            fg = if (isActive) EmeraldForest else CrimsonRose,
                        )
                    }
                    Text(
                        text = user.email.ifBlank { "Email not available" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryBlueDeep,
                    )
                    Text(
                        text = "User ID: ${user.userId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
            }

            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close detail sheet")
                }
            }
        }

        // Dates & Login Metadata Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.History, contentDescription = null, tint = PrimaryBlueDeep, modifier = Modifier.size(16.dp))
                    Text("Account Timeline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                MetadataRow("Registration Date", formatFullDateTime(user.registrationEpochMs))
                MetadataRow("Last Login", formatFullDateTime(user.lastLoginEpochMs))
                MetadataRow("Last Activity", formatFullDateTime(user.lastActivityEpochMs))
                MetadataRow("Last Study Day (KST)", user.lastStudyDayKst.ifBlank { "—" })
            }
        }

        // Summary Progress Counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProgressBadgeCard("XP Points", "${user.xpPoints}", Icons.Default.Bolt, PrimaryBlueDeep, Modifier.weight(1f))
            ProgressBadgeCard("Streak", "${user.dailyStreak}d", Icons.Default.LocalFireDepartment, WarmAmber, Modifier.weight(1f))
            ProgressBadgeCard("DNA Score", "${user.dnaScore}%", Icons.Default.Psychology, EmeraldForest, Modifier.weight(1f))
        }

        // Account Management Form (Update User Fields)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Manage Account & Profile",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it.take(80) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_edit_name_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = editGoalText,
                        onValueChange = { v -> editGoalText = v.filter { it.isDigit() }.take(4) },
                        label = { Text("Daily Goal XP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = editXpText,
                        onValueChange = { v -> editXpText = v.filter { it.isDigit() }.take(7) },
                        label = { Text("XP Points") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = editDnaText,
                        onValueChange = { v -> editDnaText = v.filter { it.isDigit() }.take(3) },
                        label = { Text("DNA %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NativeLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = editLang == lang,
                            onClick = { editLang = lang },
                            label = { Text(lang.label) },
                        )
                    }
                }

                Button(
                    onClick = {
                        onSaveProfile(
                            editName,
                            editLang,
                            editGoalText.toIntOrNull() ?: user.dailyGoalXp,
                            editXpText.toIntOrNull() ?: user.xpPoints,
                            editDnaText.toIntOrNull() ?: user.dnaScore,
                        )
                    },
                    enabled = !isMutating && editName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_user_button"),
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Changes to Firestore", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { confirmStatusDialog = true },
                        enabled = !isMutating && !isSelf,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) CrimsonRose else EmeraldForest,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_toggle_status_button"),
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActive) "Deactivate" else "Activate",
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    OutlinedButton(
                        onClick = { confirmRoleDialog = true },
                        enabled = !isMutating && !isSelf,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_toggle_role_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (user.role == UserRole.ADMIN) "Revoke Admin" else "Make Admin",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (isSelf) {
                    Text(
                        text = "Self-protection active: You cannot deactivate or demote your own signed-in administrator account.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
            }
        }

        // Live Subcollection Learning Progress Inspector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Learning Progress & Activity (Cloud Firestore)",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )

                when (detailState) {
                    is AdminUserDetailState.Idle,
                    is AdminUserDetailState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Loading subcollections…", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }

                    is AdminUserDetailState.Error -> {
                        Text(detailState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonRose)
                    }

                    is AdminUserDetailState.Loaded -> {
                        UserActivityBundleSection(bundle = detailState.bundle)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (confirmStatusDialog) {
        val willDeactivate = user.accountStatus == AccountStatus.ACTIVE
        AlertDialog(
            onDismissRequest = { confirmStatusDialog = false },
            title = {
                Text(if (willDeactivate) "Deactivate Account?" else "Reactivate Account?")
            },
            text = {
                Text(
                    if (willDeactivate) {
                        "${user.displayName} (${user.email}) will be blocked from normal app access until reactivated."
                    } else {
                        "Restore full learner access for ${user.displayName}?"
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmStatusDialog = false
                        onToggleStatus()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (willDeactivate) CrimsonRose else EmeraldForest,
                    ),
                ) {
                    Text(if (willDeactivate) "Deactivate" else "Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmStatusDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (confirmRoleDialog) {
        val willPromote = user.role != UserRole.ADMIN
        AlertDialog(
            onDismissRequest = { confirmRoleDialog = false },
            title = {
                Text(if (willPromote) "Grant Administrator Access?" else "Revoke Administrator Access?")
            },
            text = {
                Text(
                    if (willPromote) {
                        "Allow ${user.displayName} to inspect all user records and manage accounts in the Admin Console?"
                    } else {
                        "Remove Administrator privileges from ${user.displayName}?"
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmRoleDialog = false
                        onToggleRole()
                    },
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRoleDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun UserActivityBundleSection(bundle: AdminUserDetailBundle) {
    val masteredCards = bundle.flashcards.count { it.mastered }
    val completedMissions = bundle.missions.count { it.completed }
    val unresolvedMistakes = bundle.mistakes.count { !it.resolved }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProgressBadgeCard(
            label = "Cards Mastered",
            value = "$masteredCards / ${bundle.flashcards.size}",
            icon = Icons.Default.Style,
            tint = PrimaryBlueDeep,
            modifier = Modifier.weight(1f),
        )
        ProgressBadgeCard(
            label = "Missions",
            value = "$completedMissions / ${bundle.missions.size}",
            icon = Icons.Default.Explore,
            tint = RoyalViolet,
            modifier = Modifier.weight(1f),
        )
        ProgressBadgeCard(
            label = "Quizzes",
            value = "${bundle.quizResults.size}",
            icon = Icons.Default.Quiz,
            tint = EmeraldForest,
            modifier = Modifier.weight(1f),
        )
    }

    Text(
        text = "Mistake DNA: $unresolvedMistakes active • ${bundle.mistakes.size - unresolvedMistakes} resolved • ${bundle.suggestedPhrases.size} custom phrases",
        style = MaterialTheme.typography.bodySmall,
        color = InkSecondary,
    )

    if (bundle.quizResults.isNotEmpty()) {
        Text(
            text = "Recent Quiz Sessions",
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        bundle.quizResults.take(5).forEach { quiz ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureWhite)
                    .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${quiz.quizType} (${quiz.correctCount}/${quiz.totalQuestions})",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "${quiz.scorePercent}% • +${quiz.xpEarned} XP",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldForest,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (bundle.missions.isNotEmpty()) {
        Text(
            text = "Mission Progress",
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        bundle.missions.forEach { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureWhite)
                    .border(1.dp, BorderHairline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = m.missionId,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                )
                Text(
                    text = "${m.completedSteps}/${m.totalSteps} steps" + if (m.completed) " ✓" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (m.completed) EmeraldForest else InkSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    bg: Color,
    fg: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MiniStatChip(
    icon: ImageVector,
    text: String,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfacePorcelain)
            .padding(horizontal = 6.dp, vertical = 3.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = InkPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = InkPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProgressBadgeCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PureWhite)
            .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1)
    }
}

private fun formatShortDate(epochMs: Long): String {
    if (epochMs <= 0L) return "—"
    return SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(epochMs))
}

private fun formatFullDateTime(epochMs: Long): String {
    if (epochMs <= 0L) return "Not recorded yet"
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(epochMs))
}

private fun formatRelativeOrDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Never"
    val diffHours = (System.currentTimeMillis() - epochMs) / (1000L * 60L * 60L)
    return when {
        diffHours < 1 -> "Just now"
        diffHours < 24 -> "${diffHours}h ago"
        diffHours < 24 * 7 -> "${diffHours / 24}d ago"
        else -> formatShortDate(epochMs)
    }
}
