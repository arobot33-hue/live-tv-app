package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChannelItem
import com.example.data.LiveTVDatabase
import com.example.data.PlaylistItem
import com.example.data.TVRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TVViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LiveTVDatabase.getDatabase(application)
    private val repository = TVRepository(db.playlistDao(), db.channelDao())

    val playlists: StateFlow<List<PlaylistItem>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<String>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<ChannelItem>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedPlaylistId = MutableStateFlow<Int?>(null)
    val selectedCategory = MutableStateFlow<String?>(null)
    val searchQuery = MutableStateFlow("")

    val isImporting = MutableStateFlow(false)
    val importError = MutableStateFlow<String?>(null)

    val activeChannel = MutableStateFlow<ChannelItem?>(null)

    val filteredChannels: StateFlow<List<ChannelItem>> = combine(
        repository.allChannels,
        selectedPlaylistId,
        selectedCategory,
        searchQuery
    ) { allChs, playlistId, category, query ->
        allChs.filter { channel ->
            val matchesPlaylist = playlistId == null || channel.playlistId == playlistId
            val matchesCategory = category == null || channel.category == category
            val matchesQuery = query.isEmpty() || channel.name.contains(query, ignoreCase = true)
            matchesPlaylist && matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Automatically initialize default curated channels if no playlists exist
        viewModelScope.launch {
            playlists.take(2).collect { list ->
                if (list.isEmpty()) {
                    loadDefaultCuratedPlaylist()
                }
            }
        }
    }

    private suspend fun loadDefaultCuratedPlaylist() {
        val defaultM3U = """
            #EXTM3U
            #EXTINF:-1 tvg-id="France24" tvg-logo="https://static.france24.com/meta_default_image.png" group-title="News",France 24 English
            https://fcc02.giga.re/france24/ch/eng/index.m3u8
            #EXTINF:-1 tvg-id="DW" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/4/4b/Deutsche_Welle_logo_2012.svg" group-title="News",DW English Live
            https://dwstream72.akamaized.net/hls/live/2014162/dwstream72/index.m3u8
            #EXTINF:-1 tvg-id="NASA" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/e/e5/NASA_logo.svg" group-title="Documentary",NASA TV Live
            https://ntv1.akamaized.net/hls/live/2014234/NASA-NTV1-HLS/master.m3u8
            #EXTINF:-1 tvg-id="NHK" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/e/e0/NHK_World-Japan_Logo.svg" group-title="News",NHK World Japan
            https://nhkwlive-ojp.akamaized.net/impl_live/nhkwlive_en.m3u8
            #EXTINF:-1 tvg-id="Euronews" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/3/3b/Euronews_logo_and_brandname.png" group-title="News",Euronews Live
            https://euronews-eng-hls-main.hexaglobe.net/playlist.m3u8
            #EXTINF:-1 tvg-id="AlJazeera" tvg-logo="https://upload.wikimedia.org/wikipedia/en/2/29/Al_Jazeera_English_logo.svg" group-title="News",Al Jazeera English
            https://live-amf.aje.akamaized.net/groupc/aje/eng/index.m3u8
        """.trimIndent()

        isImporting.value = true
        val result = repository.importM3UFromText("Curated Free Streams", defaultM3U)
        isImporting.value = false
        if (result.isSuccess) {
            val defaultChannels = filteredChannels.value
            if (defaultChannels.isNotEmpty()) {
                activeChannel.value = defaultChannels.first()
            }
        }
    }

    fun selectChannel(channel: ChannelItem?) {
        activeChannel.value = channel
    }

    fun selectPlaylist(playlistId: Int?) {
        selectedPlaylistId.value = playlistId
        // Reset category filter if it becomes empty in this playlist
        selectedCategory.value = null
    }

    fun selectCategory(category: String?) {
        selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(channel: ChannelItem) {
        viewModelScope.launch {
            repository.toggleFavorite(channel.id, !channel.isFavorite)
        }
    }

    fun importPlaylistFromUrl(name: String, url: String) {
        if (name.isBlank() || url.isBlank()) {
            importError.value = "Playlist name and URL are required."
            return
        }
        viewModelScope.launch {
            isImporting.value = true
            importError.value = null
            val result = repository.importM3UFromUrl(name, url)
            isImporting.value = false
            if (result.isSuccess) {
                importError.value = null
                // Select first channel of the new playlist
                val newPlaylist = result.getOrNull()
                if (newPlaylist != null) {
                    selectedPlaylistId.value = newPlaylist.id
                }
            } else {
                importError.value = result.exceptionOrNull()?.message ?: "Failed to import playlist."
            }
        }
    }

    fun importPlaylistFromText(name: String, text: String) {
        if (name.isBlank() || text.isBlank()) {
            importError.value = "Playlist name and content are required."
            return
        }
        viewModelScope.launch {
            isImporting.value = true
            importError.value = null
            val result = repository.importM3UFromText(name, text)
            isImporting.value = false
            if (result.isSuccess) {
                importError.value = null
                val newPlaylist = result.getOrNull()
                if (newPlaylist != null) {
                    selectedPlaylistId.value = newPlaylist.id
                }
            } else {
                importError.value = result.exceptionOrNull()?.message ?: "Failed to import playlist."
            }
        }
    }

    fun listOrImportErrorClear() {
        importError.value = null
    }

    fun deletePlaylist(playlistId: Int) {
        viewModelScope.launch {
            if (selectedPlaylistId.value == playlistId) {
                selectedPlaylistId.value = null
            }
            if (activeChannel.value?.playlistId == playlistId) {
                activeChannel.value = null
            }
            repository.deletePlaylist(playlistId)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAllData()
            activeChannel.value = null
            selectedPlaylistId.value = null
            selectedCategory.value = null
        }
    }
}
