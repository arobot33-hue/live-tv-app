package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.ChannelItem
import com.example.data.PlaylistItem
import com.example.ui.components.VideoPlayer
import kotlin.math.absoluteValue

// Elegant Dark Theme Color Tokens
private val ElegantBg = Color(0xFF1C1B1F)          // "#1C1B1F"
private val ElegantPlumBg = Color(0xFF332D41)      // "#332D41"
private val ElegantCardBg = Color(0xFF49454F)      // "#49454F"
private val ElegantAccent = Color(0xFFD0BCFF)      // "#D0BCFF" (Highlight / active lavender)
private val ElegantDarkPill = Color(0xFF381E72)    // "#381E72"
private val ElegantActiveSelection = Color(0xFFE8DEF8) // "#E8DEF8"
private val ElegantActiveSelectionText = Color(0xFF1D192B) // "#1D192B"
private val ElegantTextPrimary = Color(0xFFE6E1E5)  // "#E6E1E5"
private val ElegantTextSecondary = Color(0xFFCCC2DC) // "#CCC2DC"
private val ElegantTextTertiary = Color(0xFFCAC4D0)  // "#CAC4D0"

// Bind legacy color names to preserve existing references with new premium mapping values
private val CosmicNavy = ElegantBg
private val DeepSlate = ElegantPlumBg
private val CardNavy = ElegantCardBg
private val NeonCyan = ElegantAccent
private val ElectricPurple = ElegantActiveSelection
private val SlateText = ElegantTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTVApp(
    viewModel: TVViewModel,
    modifier: Modifier = Modifier
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val filteredChannels by viewModel.filteredChannels.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()

    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isImporting by viewModel.isImporting.collectAsStateWithLifecycle()
    val importError by viewModel.importError.collectAsStateWithLifecycle()

    var showImportDialog by remember { mutableStateOf(false) }
    var isFullscreenPlayer by remember { mutableStateOf(false) }

    // Screen responsive states
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CosmicNavy, DeepSlate)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (isFullscreenPlayer && activeChannel != null) {
            // Fullscreen active playback view
            Box(modifier = Modifier.fillMaxSize()) {
                VideoPlayer(
                    streamUrl = activeChannel!!.streamUrl,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Back overlay button
                IconButton(
                    onClick = { isFullscreenPlayer = false },
                    modifier = Modifier
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .align(Alignment.TopStart)
                        .testTag("exit_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Exit Fullscreen",
                        tint = Color.White
                    )
                }

                // Overlay Channel info briefly
                Card(
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 400.dp)
                        .align(Alignment.BottomStart),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChannelLogo(
                            logoUrl = activeChannel!!.logoUrl,
                            name = activeChannel!!.name,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activeChannel!!.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeChannel!!.category,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        }
                    }
                }
            }
        } else {
            // Dashboard Layout (Responsive Side-by-Side on Landscape, Split stacked on Portrait)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Header Row
                HeaderSection(
                    playlists = playlists,
                    selectedPlaylistId = selectedPlaylistId,
                    searchQuery = searchQuery,
                    onSearchChange = { viewModel.setSearchQuery(it) },
                    onImportClick = { showImportDialog = true },
                    onPlaylistSelect = { viewModel.selectPlaylist(it) },
                    onDeletePlaylist = { viewModel.deletePlaylist(it) },
                    onClearData = { viewModel.clearAll() }
                )

                // Category Row Selector
                CategoriesSection(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelect = { viewModel.selectCategory(it) },
                    hasFavorites = favorites.isNotEmpty()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Responsive Main Split (Grid & Live Player side-by-side)
                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Channels Grid Area (Left side, occupies remaining width)
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                        ) {
                            ChannelsGridView(
                                channels = filteredChannels,
                                activeChannel = activeChannel,
                                onChannelSelect = { viewModel.selectChannel(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) }
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Preview Side-Panel Player (Right side)
                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardNavy)
                                .onFocusChanged { }
                        ) {
                            if (activeChannel != null) {
                                ActivePlayerSection(
                                    channel = activeChannel!!,
                                    onFullscreenToggle = { isFullscreenPlayer = true }
                                )
                            } else {
                                WelcomeEmptyPlayerView(onQuickImport = { showImportDialog = true })
                            }
                        }
                    }
                } else {
                    // Portrait View layout (Vertical Stack of Player & Channels Grid)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Top Player Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardNavy)
                        ) {
                            if (activeChannel != null) {
                                ActivePlayerSection(
                                    channel = activeChannel!!,
                                    onFullscreenToggle = { isFullscreenPlayer = true }
                                )
                            } else {
                                WelcomeEmptyPlayerView(onQuickImport = { showImportDialog = true })
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Channels Grid on bottom
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            ChannelsGridView(
                                channels = filteredChannels,
                                activeChannel = activeChannel,
                                onChannelSelect = { viewModel.selectChannel(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) }
                            )
                        }
                    }
                }
            }
        }

        // Underway loading shade
        if (isImporting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = NeonCyan)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Parsing Live Channels... Please wait.", color = Color.White)
                }
            }
        }

        // Custom M3U Playlist Import Dialog
        if (showImportDialog) {
            ImportPlaylistDialog(
                onDismiss = {
                    showImportDialog = false
                    viewModel.listOrImportErrorClear()
                },
                onImportUrl = { name, url ->
                    viewModel.importPlaylistFromUrl(name, url)
                    showImportDialog = false
                },
                onImportRawText = { name, text ->
                    viewModel.importPlaylistFromText(name, text)
                    showImportDialog = false
                },
                importError = importError,
                onImportCuratedPreset = { name, m3uText ->
                    viewModel.importPlaylistFromText(name, m3uText)
                    showImportDialog = false
                }
            )
        }
    }
}

@Composable
fun HeaderSection(
    playlists: List<PlaylistItem>,
    selectedPlaylistId: Int?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onImportClick: () -> Unit,
    onPlaylistSelect: (Int?) -> Unit,
    onDeletePlaylist: (Int) -> Unit,
    onClearData: () -> Unit
) {
    var expandedDropdown by remember { mutableStateOf(false) }
    val activePlaylistName = playlists.find { it.id == selectedPlaylistId }?.name ?: "All Playlists"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // App Identity Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NeonCyan, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "L",
                    color = ElegantDarkPill,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Lumina TV",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "M3U Stream Player",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText
                )
            }
        }

        // Middle Search & Select Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Input Block
            TextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search channels...", color = SlateText.copy(alpha = 0.5f)) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = CardNavy,
                    unfocusedContainerColor = CardNavy,
                    focusedIndicatorColor = NeonCyan,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                leadingIcon = { Icon(Icons.Default.Search, "Search Icon", tint = NeonCyan) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .width(220.dp)
                    .height(48.dp)
                    .testTag("channel_search_bar")
            )

            // Playlist dropdown selector
            Box {
                TVFocusableButton(
                    onClick = { expandedDropdown = true },
                    modifier = Modifier.testTag("playlist_dropdown_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, "Playlists", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Text(activePlaylistName, color = Color.White)
                        Icon(Icons.Default.ArrowDropDown, "Open", tint = Color.White)
                    }
                }

                DropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                    modifier = Modifier.background(DeepSlate)
                ) {
                    DropdownMenuItem(
                        text = { Text("All Channels", color = Color.White) },
                        onClick = {
                            onPlaylistSelect(null)
                            expandedDropdown = false
                        }
                    )
                    playlists.forEach { playlist ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${playlist.name} (${playlist.channelCount})",
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            onDeletePlaylist(playlist.id)
                                            expandedDropdown = false
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, "Delete playlist", tint = Color.Red.copy(alpha = 0.8f))
                                    }
                                }
                            },
                            onClick = {
                                onPlaylistSelect(playlist.id)
                                expandedDropdown = false
                            }
                        )
                    }
                    if (playlists.isNotEmpty()) {
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Reset / Clear All", color = Color.Red) },
                            onClick = {
                                onClearData()
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            // Quick Import Trigger
            TVFocusableButton(
                onClick = onImportClick,
                modifier = Modifier.testTag("import_playlist_action")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Add, "Import M3U", tint = NeonCyan)
                    Text("Import M3U", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CategoriesSection(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    hasFavorites: Boolean
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // "All" filter chip
        item {
            CategoryChip(
                label = "All Channels",
                isSelected = selectedCategory == null,
                onClick = { onCategorySelect(null) }
            )
        }

        // "Favorites" item if it exists
        if (hasFavorites) {
            item {
                CategoryChip(
                    label = "⭐ Favorites",
                    isSelected = selectedCategory == "Favorites",
                    onClick = { onCategorySelect("Favorites") }
                )
            }
        }

        // Distinct parsed M3U categories
        items(categories) { category ->
            // Skip empty/all categories
            if (category.isNotBlank() && category != "Favorites") {
                CategoryChip(
                    label = category,
                    isSelected = selectedCategory == category,
                    onClick = { onCategorySelect(category) }
                )
            }
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.08f else 1f)

    Card(
        modifier = Modifier
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onClick() }
            .focusable(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ElectricPurple else if (isFocused) CardNavy else DeepSlate
        ),
        border = if (isFocused) BorderStroke(2.dp, NeonCyan) else null
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) ElegantActiveSelectionText else if (isFocused) Color.White else SlateText
        )
    }
}

@Composable
fun ChannelsGridView(
    channels: List<ChannelItem>,
    activeChannel: ChannelItem?,
    onChannelSelect: (ChannelItem) -> Unit,
    onFavoriteToggle: (ChannelItem) -> Unit
) {
    if (channels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Empty Screen",
                    tint = SlateText.copy(alpha = 0.5f),
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "No Channels Found",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Verify filters or click 'Import M3U' to add a live list.",
                    color = SlateText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(channels, key = { it.id }) { channel ->
                ChannelGridCard(
                    channel = channel,
                    isPlaying = activeChannel?.id == channel.id,
                    onClick = { onChannelSelect(channel) },
                    onFavoriteToggle = { onFavoriteToggle(channel) }
                )
            }
        }
    }
}

@Composable
fun ChannelGridCard(
    channel: ChannelItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.05f else 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onClick() }
            .focusable()
            .testTag("channel_card_${channel.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) ElectricPurple.copy(alpha = 0.4f) else CardNavy
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            2.dp,
            if (isFocused) NeonCyan else if (isPlaying) NeonCyan.copy(alpha = 0.6f) else Color.Transparent
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ChannelLogo(
                    logoUrl = channel.logoUrl,
                    name = channel.name,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channel.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Mini top overlays
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pulse state indicator
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                    )
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                // Favorite Star Accent
                IconButton(
                    onClick = { onFavoriteToggle() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (channel.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite Channel",
                        tint = if (channel.isFavorite) Color.Red else SlateText.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelLogo(
    logoUrl: String,
    name: String,
    modifier: Modifier = Modifier
) {
    var isLogoError by remember { mutableStateOf(false) }

    if (logoUrl.isNotBlank() && !isLogoError && (logoUrl.startsWith("http://") || logoUrl.startsWith("https://"))) {
        AsyncImage(
            model = logoUrl,
            contentDescription = "$name Stream Logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .background(Color.White.copy(alpha = 0.05f)),
            onError = { isLogoError = true }
        )
    } else {
        ChannelFallbackAvatar(name = name, modifier = modifier)
    }
}

@Composable
fun ChannelFallbackAvatar(
    name: String,
    modifier: Modifier = Modifier
) {
    val char = name.firstOrNull()?.uppercase() ?: "?"
    val hash = name.hashCode().absoluteValue
    val colors = listOf(
        Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF673AB7),
        Color(0xFF3F51B5), Color(0xFF2196F3), Color(0xFF00BCD4),
        Color(0xFF009688), Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFFFF5722)
    )
    val bgColor = colors[hash % colors.size]
    Box(
        modifier = modifier
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ActivePlayerSection(
    channel: ChannelItem,
    onFullscreenToggle: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Interactive live Player Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            VideoPlayer(
                streamUrl = channel.streamUrl,
                modifier = Modifier.fillMaxSize()
            )

            // Direct Fullscreen Action floating overlay
            IconButton(
                onClick = onFullscreenToggle,
                modifier = Modifier
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .align(Alignment.TopEnd)
                    .testTag("enter_fullscreen_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Expand Fullscreen",
                    tint = Color.White
                )
            }
        }

        // Stream detail row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlate)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(
                logoUrl = channel.logoUrl,
                name = channel.name,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(ElectricPurple, shape = RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantActiveSelectionText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = channel.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WelcomeEmptyPlayerView(
    onQuickImport: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            colors = CardDefaults.cardColors(containerColor = DeepSlate),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CardNavy)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Import M3U Playlist",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFEADDFF),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sync your favorite provider with Lumina Live",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(NeonCyan, shape = RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Import link icon",
                            tint = ElegantDarkPill,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onQuickImport,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = ElegantDarkPill
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Import Now",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun TVFocusableButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.05f else 1f)

    Button(
        onClick = onClick,
        modifier = modifier
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = 2.dp,
                color = if (isFocused) NeonCyan else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFocused) CardNavy else DeepSlate
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportPlaylistDialog(
    onDismiss: () -> Unit,
    onImportUrl: (String, String) -> Unit,
    onImportRawText: (String, String) -> Unit,
    importError: String?,
    onImportCuratedPreset: (String, String) -> Unit
) {
    var pName by remember { mutableStateOf("") }
    var pUrl by remember { mutableStateOf("") }
    var rawTextM3u by remember { mutableStateOf("") }
    var useRawTextTab by remember { mutableStateOf(false) }

    val presetNewsM3U = """
        #EXTM3U
        #EXTINF:-1 tvg-id="France24" tvg-logo="https://static.france24.com/meta_default_image.png" group-title="News",France 24 Global
        https://fcc02.giga.re/france24/ch/eng/index.m3u8
        #EXTINF:-1 tvg-id="DW" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/4/4b/Deutsche_Welle_logo_2012.svg" group-title="News",DW Info Eng
        https://dwstream72.akamaized.net/hls/live/2014162/dwstream72/index.m3u8
        #EXTINF:-1 tvg-id="NASA" tvg-logo="https://upload.wikimedia.org/wikipedia/commons/e/e5/NASA_logo.svg" group-title="Space",NASA Live HD
        https://ntv1.akamaized.net/hls/live/2014234/NASA-NTV1-HLS/master.m3u8
    """.trimIndent()

    val presetMusicM3U = """
        #EXTM3U
        #EXTINF:-1 tvg-logo="https://upload.wikimedia.org/wikipedia/commons/a/af/Red_Bull_dynamic_logo.svg" group-title="Sports",Red Bull TV Live
        https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8
        #EXTINF:-1 tvg-logo="https://upload.wikimedia.org/wikipedia/commons/5/53/Vatican_Museums_Logo.svg" group-title="Documentary",Vatican Media Live
        https://vaticanmedia-live.secure.footprint.net/hls-live/vaticanmedia/_definst_/live/stream1.m3u8
    """.trimIndent()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSlate,
        title = {
            Text(
                "Import IPTV Playlist",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tab controllers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { useRawTextTab = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!useRawTextTab) ElectricPurple else CardNavy
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Stream URL", color = Color.White)
                    }
                    Button(
                        onClick = { useRawTextTab = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (useRawTextTab) ElectricPurple else CardNavy
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Paste Text", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Name input
                Text("Playlist Name *", color = SlateText, style = MaterialTheme.typography.bodySmall)
                TextField(
                    value = pName,
                    onValueChange = { pName = it },
                    placeholder = { Text("E.g., World News Live", color = SlateText.copy(alpha = 0.5f)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = CardNavy,
                        unfocusedContainerColor = CardNavy
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!useRawTextTab) {
                    Text("M3U Playlist URL *", color = SlateText, style = MaterialTheme.typography.bodySmall)
                    TextField(
                        value = pUrl,
                        onValueChange = { pUrl = it },
                        placeholder = { Text("https://example.com/stream.m3u", color = SlateText.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = CardNavy,
                            unfocusedContainerColor = CardNavy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_url_input")
                    )
                } else {
                    Text("M3U Content Text *", color = SlateText, style = MaterialTheme.typography.bodySmall)
                    TextField(
                        value = rawTextM3u,
                        onValueChange = { rawTextM3u = it },
                        placeholder = { Text("#EXTM3U\n#EXTINF:-1,My Channel\nhttps://example.com/live.m3u8", color = SlateText.copy(alpha = 0.5f)) },
                        minLines = 4,
                        maxLines = 6,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = CardNavy,
                            unfocusedContainerColor = CardNavy
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (importError != null) {
                    Text("⚠️ $importError", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp))

                // Presets loading indicators
                Text("Quick Load Legal Presets:", color = SlateText, style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onImportCuratedPreset("Curated News", presetNewsM3U) },
                        colors = ButtonDefaults.buttonColors(containerColor = CardNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("📺 News Pack", color = NeonCyan)
                    }
                    Button(
                        onClick = { onImportCuratedPreset("Curated Culture", presetMusicM3U) },
                        colors = ButtonDefaults.buttonColors(containerColor = CardNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🌟 Culture Pack", color = NeonCyan)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (useRawTextTab) {
                        if (rawTextM3u.isNotBlank()) {
                            onImportCuratedPreset(pName.ifBlank { "Custom Copy" }, rawTextM3u)
                        }
                    } else {
                        if (pName.isNotBlank() && pUrl.isNotBlank()) {
                            onImportUrl(pName, pUrl)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text("Save & Parse", color = CosmicNavy, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateText)
            }
        }
    )
}
