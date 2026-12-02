package com.example.ui.admin

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.data.remote.AdminRepository
import com.example.domain.model.AccountStatus
import com.example.domain.model.AdminUserDetailBundle
import com.example.domain.model.NativeLanguage
import com.example.domain.model.UserProfileData
import com.example.domain.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdminUserFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    NEW_7D("New (7d)"),
    ADMINS("Admins"),
}

enum class AdminSortOrder(val label: String) {
    NEWEST_REGISTERED("Newest"),
    LAST_LOGIN("Last Login"),
    HIGHEST_XP("Top XP"),
    NAME_AZ("Name A–Z"),
}

data class AdminDashboardMetrics(
    val totalUsers: Int = 0,
    val activeAccounts: Int = 0,
    val deactivatedAccounts: Int = 0,
    val recentlyActiveUsers: Int = 0,
    val inactiveUsers: Int = 0,
    val newRegistrationsToday: Int = 0,
    val newRegistrations7d: Int = 0,
    val adminCount: Int = 0,
    val totalXpAcrossUsers: Long = 0L,
)

sealed interface AdminDashboardUiState {
    data object CheckingAccess : AdminDashboardUiState
    data class Unauthorized(val reason: String) : AdminDashboardUiState
    data class Error(val message: String) : AdminDashboardUiState
    data class Ready(val users: List<UserProfileData>) : AdminDashboardUiState
}

sealed interface AdminUserDetailState {
    data object Idle : AdminUserDetailState
    data object Loading : AdminUserDetailState
    data class Loaded(val bundle: AdminUserDetailBundle) : AdminUserDetailState
    data class Error(val message: String) : AdminUserDetailState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val currentAdminUid: String,
    private val adminRepository: AdminRepository,
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(AdminUserFilter.ALL)
    val selectedFilter: StateFlow<AdminUserFilter> = _selectedFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(AdminSortOrder.NEWEST_REGISTERED)
    val sortOrder: StateFlow<AdminSortOrder> = _sortOrder.asStateFlow()

    private val _selectedUserId = MutableStateFlow<String?>(null)
    val selectedUserId: StateFlow<String?> = _selectedUserId.asStateFlow()

    private val _userDetailState = MutableStateFlow<AdminUserDetailState>(AdminUserDetailState.Idle)
    val userDetailState: StateFlow<AdminUserDetailState> = _userDetailState.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val accessAuthorizedFlow: StateFlow<Boolean?> = refreshTrigger
        .flatMapLatest {
            flow {
                emit(null)
                emit(adminRepository.verifyAdminAccess(currentAdminUid))
            }.catch { error ->
                if (error is CancellationException) throw error
                emit(false)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null,
        )

    val uiState: StateFlow<AdminDashboardUiState> = accessAuthorizedFlow
        .flatMapLatest { authorized ->
            when (authorized) {
                null -> flowOf<AdminDashboardUiState>(AdminDashboardUiState.CheckingAccess)
                false -> flowOf<AdminDashboardUiState>(
                    AdminDashboardUiState.Unauthorized(
                        "Access denied. Administrator role verified via Cloud Firestore is required.",
                    ),
                )
                true -> adminRepository.observeAllUsers()
                    .flatMapLatest { list ->
                        flowOf<AdminDashboardUiState>(AdminDashboardUiState.Ready(list))
                    }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        emit(
                            AdminDashboardUiState.Error(
                                error.localizedMessage ?: "Failed to load user records from Cloud Firestore.",
                            ),
                        )
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AdminDashboardUiState.CheckingAccess,
        )

    val metrics: StateFlow<AdminDashboardMetrics> = uiState
        .flatMapLatest { state ->
            val users = (state as? AdminDashboardUiState.Ready)?.users.orEmpty()
            val nowMs = System.currentTimeMillis()
            val sevenDaysAgoMs = nowMs - 7L * 24L * 60L * 60L * 1000L
            val oneDayAgoMs = nowMs - 24L * 60L * 60L * 1000L

            flowOf(
                AdminDashboardMetrics(
                    totalUsers = users.size,
                    activeAccounts = users.count { it.accountStatus == AccountStatus.ACTIVE },
                    deactivatedAccounts = users.count { it.accountStatus == AccountStatus.DEACTIVATED },
                    recentlyActiveUsers = users.count {
                        it.accountStatus == AccountStatus.ACTIVE &&
                            maxOf(it.lastLoginEpochMs, it.lastActivityEpochMs) >= sevenDaysAgoMs
                    },
                    inactiveUsers = users.count {
                        it.accountStatus == AccountStatus.DEACTIVATED ||
                            maxOf(it.lastLoginEpochMs, it.lastActivityEpochMs) < sevenDaysAgoMs
                    },
                    newRegistrationsToday = users.count { it.registrationEpochMs >= oneDayAgoMs },
                    newRegistrations7d = users.count { it.registrationEpochMs >= sevenDaysAgoMs },
                    adminCount = users.count { it.role == UserRole.ADMIN },
                    totalXpAcrossUsers = users.sumOf { it.xpPoints.toLong() },
                ),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AdminDashboardMetrics(),
        )

    val filteredUsers: StateFlow<List<UserProfileData>> = combine(
        uiState,
        _searchQuery,
        _selectedFilter,
        _sortOrder,
    ) { state, query, filter, sort ->
        val users = (state as? AdminDashboardUiState.Ready)?.users.orEmpty()
        val nowMs = System.currentTimeMillis()
        val sevenDaysAgoMs = nowMs - 7L * 24L * 60L * 60L * 1000L
        val q = query.trim().lowercase()

        val filtered = users.filter { u ->
            val matchesQuery = q.isBlank() ||
                u.displayName.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.userId.lowercase().contains(q)

            val matchesFilter = when (filter) {
                AdminUserFilter.ALL -> true
                AdminUserFilter.ACTIVE -> u.accountStatus == AccountStatus.ACTIVE
                AdminUserFilter.INACTIVE ->
                    u.accountStatus == AccountStatus.DEACTIVATED ||
                        maxOf(u.lastLoginEpochMs, u.lastActivityEpochMs) < sevenDaysAgoMs
                AdminUserFilter.NEW_7D -> u.registrationEpochMs >= sevenDaysAgoMs
                AdminUserFilter.ADMINS -> u.role == UserRole.ADMIN
            }
            matchesQuery && matchesFilter
        }

        when (sort) {
            AdminSortOrder.NEWEST_REGISTERED -> filtered.sortedByDescending { it.registrationEpochMs }
            AdminSortOrder.LAST_LOGIN -> filtered.sortedByDescending { it.lastLoginEpochMs }
            AdminSortOrder.HIGHEST_XP -> filtered.sortedByDescending { it.xpPoints }
            AdminSortOrder.NAME_AZ -> filtered.sortedBy { it.displayName.lowercase() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: AdminUserFilter) {
        _selectedFilter.value = filter
    }

    fun cycleSortOrder() {
        val entries = AdminSortOrder.entries
        val nextIdx = (entries.indexOf(_sortOrder.value) + 1) % entries.size
        _sortOrder.value = entries[nextIdx]
    }

    fun selectUser(userId: String) {
        _selectedUserId.value = userId
        loadUserDetail(userId)
    }

    fun clearSelection() {
        _selectedUserId.value = null
        _userDetailState.value = AdminUserDetailState.Idle
    }

    fun refresh() {
        refreshTrigger.value += 1
        _selectedUserId.value?.let { loadUserDetail(it) }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private fun loadUserDetail(userId: String) {
        viewModelScope.launch {
            _userDetailState.value = AdminUserDetailState.Loading
            adminRepository.fetchUserActivityBundle(userId)
                .onSuccess { bundle ->
                    _userDetailState.value = AdminUserDetailState.Loaded(bundle)
                }
                .onFailure { err ->
                    _userDetailState.value = AdminUserDetailState.Error(
                        err.localizedMessage ?: "Failed to inspect user learning activity.",
                    )
                }
        }
    }

    fun updateUserAccount(
        targetUserId: String,
        displayName: String,
        nativeLanguage: NativeLanguage,
        dailyGoalXp: Int,
        xpPoints: Int,
        dnaScore: Int,
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            adminRepository.updateUserProfileByAdmin(
                targetUserId = targetUserId,
                displayName = displayName,
                nativeLanguage = nativeLanguage,
                dailyGoalXp = dailyGoalXp,
                xpPoints = xpPoints,
                dnaScore = dnaScore,
            ).onSuccess {
                _statusBanner.value = "Updated user profile in Cloud Firestore."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to update user profile."
            }
            _isMutating.value = false
        }
    }

    fun toggleUserAccountStatus(targetUser: UserProfileData) {
        val nextStatus = if (targetUser.accountStatus == AccountStatus.ACTIVE) {
            AccountStatus.DEACTIVATED
        } else {
            AccountStatus.ACTIVE
        }
        viewModelScope.launch {
            _isMutating.value = true
            adminRepository.setUserAccountStatus(targetUser.userId, nextStatus)
                .onSuccess {
                    _statusBanner.value = if (nextStatus == AccountStatus.DEACTIVATED) {
                        "${targetUser.displayName} account deactivated."
                    } else {
                        "${targetUser.displayName} account reactivated."
                    }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to change account status."
                }
            _isMutating.value = false
        }
    }

    fun toggleUserRole(targetUser: UserProfileData) {
        val nextRole = if (targetUser.role == UserRole.ADMIN) {
            UserRole.USER
        } else {
            UserRole.ADMIN
        }
        viewModelScope.launch {
            _isMutating.value = true
            adminRepository.setUserRole(targetUser, nextRole)
                .onSuccess {
                    _statusBanner.value = if (nextRole == UserRole.ADMIN) {
                        "Granted Administrator access to ${targetUser.displayName}."
                    } else {
                        "Revoked Administrator access from ${targetUser.displayName}."
                    }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to update user role."
                }
            _isMutating.value = false
        }
    }

    companion object {
        fun factory(
            context: Context,
            currentAdminUid: String,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                return AdminViewModel(
                    currentAdminUid = currentAdminUid,
                    adminRepository = AdminRepository(context.applicationContext),
                ) as T
            }
        }
    }
}
