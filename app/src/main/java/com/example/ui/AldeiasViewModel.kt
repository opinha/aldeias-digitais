package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AldeiasDatabase
import com.example.data.AldeiasRepository
import com.example.data.Member
import com.example.data.Village
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AldeiasViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AldeiasDatabase.getDatabase(application)
    private val repository = AldeiasRepository(database.dao)

    init {
        viewModelScope.launch {
            // Seed base values if room is empty
            repository.populateInitialDataIfEmpty()
        }
    }

    // Access Mode (Admin or Guest)
    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    fun setAccessMode(isGuest: Boolean) {
        _isGuestMode.value = isGuest
    }

    // Standard list of villages
    val villages: StateFlow<List<Village>> = repository.allVillages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected village ID for listing members
    private val _selectedVillageId = MutableStateFlow<Int?>(null)
    val selectedVillageId: StateFlow<Int?> = _selectedVillageId.asStateFlow()

    // Search query for members search
    private val _memberSearchQuery = MutableStateFlow("")
    val memberSearchQuery: StateFlow<String> = _memberSearchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _memberSearchQuery.value = query
    }

    // List of members filtered by selected village AND search query
    val filteredMembers: StateFlow<List<Member>> = combine(
        repository.allMembers,
        _selectedVillageId,
        _memberSearchQuery
    ) { allMembers, villageId, query ->
        var list = allMembers
        if (villageId != null) {
            list = list.filter { it.villageId == villageId }
        }
        if (query.isNotBlank()) {
            list = list.filter {
                it.ethnicName.contains(query, ignoreCase = true) ||
                it.socialName.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectVillage(villageId: Int?) {
        _selectedVillageId.value = villageId
    }

    // Load member detail by ID
    fun getMemberById(id: Int): Flow<Member?> = repository.getMemberById(id)

    // Register a new member securely
    fun registerNewMembro(
        ethnicName: String,
        socialName: String,
        address: String,
        villageId: Int,
        villageName: String,
        photoUrl: String?,
        onSuccess: () -> Unit
    ) {
        if (_isGuestMode.value) return // Block guest registration safeguard
        viewModelScope.launch {
            val newMember = Member(
                villageId = villageId,
                ethnicName = ethnicName,
                socialName = socialName,
                address = address,
                villageName = villageName,
                photoUrl = photoUrl
            )
            repository.insertMember(newMember)
            onSuccess()
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AldeiasViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AldeiasViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
