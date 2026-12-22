package nirmal.auric.music.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.music.innertube.models.AlbumItem
import com.music.innertube.models.ArtistItem
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.YTItem
import com.music.innertube.utils.parseCookieString
import nirmal.auric.music.LocalPlayerAwareWindowInsets
import nirmal.auric.music.LocalPlayerConnection
import nirmal.auric.music.R
import nirmal.auric.music.constants.InnerTubeCookieKey
import nirmal.auric.music.constants.PreferredHomeLanguageCodesKey
import nirmal.auric.music.constants.ShowSpeedDialKey
import nirmal.auric.music.db.entities.Album
import nirmal.auric.music.db.entities.Artist
import nirmal.auric.music.db.entities.LocalItem
import nirmal.auric.music.db.entities.Playlist
import nirmal.auric.music.db.entities.Song
import nirmal.auric.music.models.toMediaMetadata
import nirmal.auric.music.extensions.toMediaItem
import nirmal.auric.music.playback.queues.ListQueue
import nirmal.auric.music.playback.queues.YouTubeQueue
import nirmal.auric.music.ui.component.HomeFeaturedCard
import nirmal.auric.music.ui.component.HomeLanguageChip
import nirmal.auric.music.ui.component.HomeRail
import nirmal.auric.music.ui.component.HomeRailRow
import nirmal.auric.music.ui.component.HomeRailTile
import nirmal.auric.music.ui.component.HomeSongColumnItem
import nirmal.auric.music.ui.component.HomeSongColumns
import nirmal.auric.music.ui.component.HomeSectionTitle
import nirmal.auric.music.ui.component.HomeTopPick
import nirmal.auric.music.ui.component.HomeTopPicks
import nirmal.auric.music.ui.component.LocalMenuState
import nirmal.auric.music.ui.component.shimmer.GridItemPlaceHolder
import nirmal.auric.music.ui.component.shimmer.ShimmerHost
import nirmal.auric.music.ui.component.shimmer.TextPlaceholder
import nirmal.auric.music.ui.menu.AlbumMenu
import nirmal.auric.music.ui.menu.ArtistMenu
import nirmal.auric.music.ui.menu.SongMenu
import nirmal.auric.music.ui.menu.YouTubeAlbumMenu
import nirmal.auric.music.ui.menu.YouTubeArtistMenu
import nirmal.auric.music.ui.menu.YouTubePlaylistMenu
import nirmal.auric.music.ui.menu.YouTubeSongMenu
import nirmal.auric.music.utils.isSaavnMediaId
import nirmal.auric.music.utils.rememberPreference
import nirmal.auric.music.utils.dataStore
import nirmal.auric.music.viewmodels.HomeViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.net.URLEncoder

private fun NavController.navigateToPlaylistItem(playlist: PlaylistItem) {
    when (val playlistId = playlist.id.removePrefix("VL")) {
        "LM" -> navigate("auto_playlist/liked")
        "SE" -> navigate("auto_playlist/downloaded")
        else -> navigate("online_playlist/$playlistId")
    }
}

private fun ytSubtitle(item: YTItem): String? = when (item) {
    is SongItem -> item.artists.joinToString { it.name }
    is AlbumItem -> item.artists?.joinToString { it.name }
    is PlaylistItem -> item.author?.name
    is ArtistItem -> null
}

private fun localSubtitle(item: LocalItem): String? = when (item) {
    is Song -> item.artists.joinToString { it.name }
    is Album -> item.artists.joinToString { it.name }
    else -> null
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val aiRecommendedPlaylist by viewModel.aiRecommendedPlaylist.collectAsStateWithLifecycle()
    val forgottenFavorites by viewModel.forgottenFavorites.collectAsStateWithLifecycle()
    val keepListening by viewModel.keepListening.collectAsStateWithLifecycle()
    val similarRecommendations by viewModel.similarRecommendations.collectAsStateWithLifecycle()
    val accountPlaylists by viewModel.accountPlaylists.collectAsStateWithLifecycle()
    val homePage by viewModel.homePage.collectAsStateWithLifecycle()
    val explorePage by viewModel.explorePage.collectAsStateWithLifecycle()
    val dailyDiscover by viewModel.dailyDiscover.collectAsStateWithLifecycle()
    val communityPlaylists by viewModel.communityPlaylists.collectAsStateWithLifecycle()
    val trendingPlaylists by viewModel.trendingPlaylists.collectAsStateWithLifecycle()
    val languageFilterActive by viewModel.languageFilterActive.collectAsStateWithLifecycle()
    val languageShelves by viewModel.languageShelves.collectAsStateWithLifecycle()
    val speedDialItems by viewModel.speedDialItems.collectAsStateWithLifecycle()
    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val innerTubeCookie by rememberPreference(InnerTubeCookieKey, "")
    val preferredHomeLanguages by remember {
        context.dataStore.data
            .map { it[PreferredHomeLanguageCodesKey].orEmpty() }
            .distinctUntilChanged()
    }.collectAsState(emptySet())
    val (showSpeedDial) = rememberPreference(ShowSpeedDialKey, true)
    val isLoggedIn = remember(innerTubeCookie) { "SAPISID" in parseCookieString(innerTubeCookie) }
    val pullRefreshState = rememberPullToRefreshState()
    val lazylistState = rememberLazyListState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop = backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsState()
    val visibleLanguages = remember(preferredHomeLanguages) {
        HomeLanguage.All.filter { it.code in preferredHomeLanguages }
    }

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            lazylistState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { lazylistState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                val len = lazylistState.layoutInfo.totalItemsCount
                if (lastVisibleIndex != null && len > 6 && lastVisibleIndex >= len - 2) {
                    viewModel.loadMoreYouTubeItems(homePage?.continuation)
                }
            }
    }

    NetworkReload(onReload = viewModel::refresh)

    if (selectedChip != null) {
        BackHandler { viewModel.toggleChip(selectedChip) }
    }

    fun playLocal(item: LocalItem, row: List<Song> = emptyList()) {
        if (item is Song) {
            if (item.id == mediaMetadata?.id) {
                playerConnection.togglePlayPause()
                return
            }
            val songs = (row + item).distinctBy { it.id }
            val index = songs.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
            playerConnection.playQueue(
                ListQueue(
                    items = songs.map { it.toMediaItem() },
                    startIndex = index,
                ),
                appendRadio = true,
            )
        }
    }

    fun playYt(item: YTItem, row: List<YTItem> = emptyList()) {
        when (item) {
            is SongItem -> {
                val songs = (row.filterIsInstance<SongItem>() + item).distinctBy { it.id }
                val index = songs.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                playerConnection.playQueue(
                    ListQueue(
                        items = songs.map { it.toMediaItem() },
                        startIndex = index,
                    ),
                    appendRadio = true,
                )
            }
            is AlbumItem -> if (item.id.isSaavnMediaId()) {
                navController.navigate("saavn/album/${URLEncoder.encode(item.id.removePrefix("saavn:album:"), "UTF-8")}")
            } else {
                navController.navigate("album/${item.id}")
            }
            is ArtistItem -> if (item.id.isSaavnMediaId()) {
                navController.navigate("saavn/artist/${URLEncoder.encode(item.id.removePrefix("saavn:artist:"), "UTF-8")}")
            } else {
                navController.navigate("artist/${item.id}")
            }
            is PlaylistItem -> if (item.id.isSaavnMediaId()) {
                navController.navigate("saavn/playlist/${URLEncoder.encode(item.id.removePrefix("saavn:playlist:"), "UTF-8")}")
            } else {
                navController.navigateToPlaylistItem(item)
            }
        }
    }

    fun openLocalMenu(item: LocalItem) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        menuState.show {
            when (item) {
                is Song -> SongMenu(originalSong = item, navController = navController, onDismiss = menuState::dismiss)
                is Album -> AlbumMenu(originalAlbum = item, navController = navController, onDismiss = menuState::dismiss)
                is Artist -> ArtistMenu(originalArtist = item, coroutineScope = scope, onDismiss = menuState::dismiss)
                is Playlist -> {}
            }
        }
    }

    fun openYtMenu(item: YTItem) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        menuState.show {
            when (item) {
                is SongItem -> YouTubeSongMenu(song = item, navController = navController, onDismiss = menuState::dismiss)
                is AlbumItem -> YouTubeAlbumMenu(albumItem = item, navController = navController, onDismiss = menuState::dismiss)
                is ArtistItem -> YouTubeArtistMenu(artist = item, onDismiss = menuState::dismiss)
                is PlaylistItem -> YouTubePlaylistMenu(playlist = item, coroutineScope = scope, onDismiss = menuState::dismiss)
            }
        }
    }

    PullToRefreshBox(
        state = pullRefreshState,
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refresh,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = pullRefreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(LocalPlayerAwareWindowInsets.current.asPaddingValues()),
            )
        }
    ) {
        val windowInsets = LocalPlayerAwareWindowInsets.current.asPaddingValues()
        val layoutDirection = LocalLayoutDirection.current
        LazyColumn(
            state = lazylistState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = windowInsets.calculateStartPadding(layoutDirection),
                top = windowInsets.calculateTopPadding(),
                end = windowInsets.calculateEndPadding(layoutDirection),
                bottom = windowInsets.calculateBottomPadding(),
            ),
        ) {
            item(key = "header", contentType = "header") {
                HomeGreeting()
            }

            if (!isLoggedIn) {
                item(key = "sign_in_personalization", contentType = "account") {
                    HomeSignInBanner(onSignIn = { navController.navigate("login") })
                }
            }

            item(key = "top_picks", contentType = "top_picks") {
                val madeForYou = stringResource(R.string.home_made_for_you)
                val picks = buildList {
                    keepListening.orEmpty().take(4).forEach { item ->
                        val title = when (item) {
                            is Song -> item.title
                            is Album -> item.title
                            is Artist -> item.title
                            is Playlist -> item.title
                        }
                        val subtitle = localSubtitle(item)
                        add(
                            HomeTopPick(
                                key = "keep_${item.id}",
                                eyebrow = madeForYou,
                                title = title,
                                subtitle = subtitle,
                                thumbnailUrl = item.thumbnailUrl,
                                onClick = {
                                    when (item) {
                                        is Song -> playLocal(item)
                                        is Album -> navController.navigate("album/${item.id}")
                                        is Artist -> navController.navigate("artist/${item.id}")
                                        is Playlist -> {}
                                    }
                                },
                                onLongClick = { openLocalMenu(item) },
                            )
                        )
                    }
                    if (!languageFilterActive) explorePage?.newReleaseAlbums.orEmpty().take(4).forEach { album ->
                        val artist = album.artists?.joinToString { it.name }.orEmpty()
                        add(
                            HomeTopPick(
                                key = "new_${album.id}",
                                eyebrow = if (artist.isBlank()) madeForYou else stringResource(R.string.home_new_from, artist),
                                title = album.title,
                                subtitle = artist.ifBlank { null },
                                thumbnailUrl = album.thumbnail,
                                onClick = { playYt(album) },
                                onLongClick = { openYtMenu(album) },
                            )
                        )
                    }
                }
                val shown = picks.distinctBy { it.key }.take(8)
                val featuredPick = shown.firstOrNull()?.takeIf { !languageFilterActive }
                if (featuredPick != null) {
                    HomeFeaturedCard(
                        eyebrow = featuredPick.eyebrow,
                        title = featuredPick.title,
                        subtitle = featuredPick.subtitle,
                        thumbnailUrl = featuredPick.thumbnailUrl,
                        onClick = featuredPick.onClick,
                        onLongClick = featuredPick.onLongClick,
                    )
                }
                HomeTopPicks(
                    title = stringResource(R.string.home_top_picks),
                    picks = if (featuredPick != null) shown.drop(1) else shown,
                )
            }

            if (!languageFilterActive && trendingPlaylists.isNotEmpty()) {
                item(key = "trending", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.trending_playlist)) {
                        HomeRailRow(
                            items = trendingPlaylists,
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = item.author?.name,
                                thumbnailUrl = item.thumbnail,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

            if (languageFilterActive) {
                languageShelves.forEachIndexed { index, section ->
                    val items = section.items.distinctBy { it.id }
                    val featured = items.firstOrNull()?.takeIf { index == 0 }
                    val rowItems = if (featured != null) items.drop(1) else items
                    if (featured != null) {
                        item(key = "lang_hero_${section.title}", contentType = "hero") {
                            HomeFeaturedCard(
                                eyebrow = section.title,
                                title = featured.title,
                                subtitle = ytSubtitle(featured),
                                thumbnailUrl = featured.thumbnail,
                                onClick = { playYt(featured, items) },
                                onLongClick = { openYtMenu(featured) },
                            )
                        }
                    }
                    if (rowItems.isNotEmpty()) {
                        item(key = "lang_${index}_${section.title}", contentType = "rail") {
                            HomeRail(title = section.title, showTitle = featured == null) {
                                HomeRailRow(
                                    items = rowItems,
                                    key = { it.id },
                                ) { item ->
                                    HomeRailTile(
                                        title = item.title,
                                        subtitle = ytSubtitle(item),
                                        thumbnailUrl = item.thumbnail,
                                        isCircle = item is ArtistItem,
                                        isActive = item.id == mediaMetadata?.id,
                                        modifier = Modifier.combinedClickable(
                                            onClick = { playYt(item, items) },
                                            onLongClick = { openYtMenu(item) },
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (visibleLanguages.isNotEmpty()) {
                item(key = "languages", contentType = "languages") {
                    Column {
                        HomeSectionTitle(
                            title = stringResource(R.string.home_languages),
                            actionText = stringResource(R.string.edit),
                            onActionClick = { navController.navigate("settings/content") },
                        )
                        HomeRailRow(
                            items = visibleLanguages,
                            key = { it.code },
                        ) { language ->
                            HomeLanguageChip(
                                language = language,
                                modifier = Modifier.clickable {
                                    navController.navigate("language/${language.code}")
                                },
                            )
                        }
                    }
                }
            }

            if (showSpeedDial && speedDialItems.isNotEmpty()) {
                item(key = "speed_dial", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.speed_dial)) {
                        HomeRailRow(
                            items = speedDialItems,
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                isCircle = item is ArtistItem,
                                isActive = item.id == mediaMetadata?.id || item.id == mediaMetadata?.album?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

aiRecommendedPlaylist?.takeIf { it.second.isNotEmpty() }?.let { (playlist, songs) ->
                item(key = "ai", contentType = "rail") {
                    HomeRail(
                        title = playlist.title,
                        onTitleClick = { navController.navigate("local_playlist/${playlist.id}") },
                    ) {
                        HomeRailRow(items = songs.distinctBy { it.id }.take(10), key = { it.id }) { song ->
                            HomeRailTile(
                                title = song.title,
                                subtitle = localSubtitle(song),
                                thumbnailUrl = song.thumbnailUrl,
                                isActive = song.id == mediaMetadata?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playLocal(song, songs) },
                                    onLongClick = { openLocalMenu(song) },
                                ),
                            )
                        }
                    }
                }
            }

            quickPicks?.takeIf { it.isNotEmpty() }?.let { picks ->
                item(key = "quick_picks", contentType = "songs") {
                    HomeSongColumns(
                        title = stringResource(R.string.quick_picks),
                        items = picks.distinctBy { it.id }.map { song ->
                            HomeSongColumnItem(
                                key = song.id,
                                title = song.title,
                                subtitle = localSubtitle(song),
                                thumbnailUrl = song.thumbnailUrl,
                                active = song.id == mediaMetadata?.id,
                                onClick = { playLocal(song, picks) },
                                onLongClick = { openLocalMenu(song) },
                            )
                        },
                    )
                }
            }

if (!languageFilterActive) explorePage?.moodAndGenres?.takeIf { it.isNotEmpty() }?.let { moods ->
                item(key = "moods", contentType = "moods") {
                    HomeRail(
                        title = stringResource(R.string.mood_and_genres),
                        onTitleClick = { navController.navigate("mood_and_genres") },
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(moods, key = { it.title }) { mood ->
                                MoodAndGenresButton(
                                    title = mood.title,
                                    onClick = {
                                        navController.navigate(
                                            "youtube_browse/${mood.endpoint.browseId}?params=${mood.endpoint.params}"
                                        )
                                    },
                                    modifier = Modifier.width(150.dp),
                                )
                            }
                        }
                    }
                }
            }

            keepListening?.takeIf { it.isNotEmpty() }?.let { items ->
                item(key = "keep_listening", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.keep_listening)) {
                        HomeRailRow(
                            items = items.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = localSubtitle(item),
                                thumbnailUrl = item.thumbnailUrl,
                                isCircle = item is Artist,
                                isActive = item.id == mediaMetadata?.id || item.id == mediaMetadata?.album?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = {
                                        when (item) {
                                            is Song -> playLocal(item)
                                            is Album -> navController.navigate("album/${item.id}")
                                            is Artist -> navController.navigate("artist/${item.id}")
                                            is Playlist -> {}
                                        }
                                    },
                                    onLongClick = { openLocalMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

accountPlaylists?.takeIf { it.isNotEmpty() }?.let { playlists ->
                item(key = "account_playlists", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.playlists)) {
                        HomeRailRow(
                            items = playlists.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

            forgottenFavorites?.takeIf { it.isNotEmpty() }?.let { songs ->
                item(key = "forgotten", contentType = "songs") {
                    HomeSongColumns(
                        title = stringResource(R.string.forgotten_favorites),
                        items = songs.distinctBy { it.id }.map { song ->
                            HomeSongColumnItem(
                                key = song.id,
                                title = song.title,
                                subtitle = localSubtitle(song),
                                thumbnailUrl = song.thumbnailUrl,
                                active = song.id == mediaMetadata?.id,
                                onClick = { playLocal(song, songs) },
                                onLongClick = { openLocalMenu(song) },
                            )
                        },
                    )
                }
            }

if (!languageFilterActive) dailyDiscover?.takeIf { it.isNotEmpty() }?.let { discovers ->
                item(key = "daily_discover", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.similar_to) + " " + discovers.first().seed.title) {
                        HomeRailRow(
                            items = discovers.map { it.recommendation }.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                isActive = item.id == mediaMetadata?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

if (!languageFilterActive) communityPlaylists?.takeIf { it.isNotEmpty() }?.let { playlists ->
                item(key = "community", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.from_the_community)) {
                        HomeRailRow(
                            items = playlists.distinctBy { it.playlist.id },
                            key = { it.playlist.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.playlist.title,
                                subtitle = item.playlist.author?.name,
                                thumbnailUrl = item.playlist.thumbnail,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item.playlist) },
                                    onLongClick = { openYtMenu(item.playlist) },
                                ),
                            )
                        }
                    }
                }
            }

if (!languageFilterActive) similarRecommendations.orEmpty().forEachIndexed { index, recommendation ->
                item(key = "similar_${index}_${recommendation.title.id}", contentType = "rail") {
                    HomeRail(title = stringResource(R.string.similar_to) + " " + recommendation.title.title) {
                        HomeRailRow(
                            items = recommendation.items.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                isCircle = item is ArtistItem,
                                isActive = item.id == mediaMetadata?.id || item.id == mediaMetadata?.album?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

if (!languageFilterActive) homePage?.sections.orEmpty().forEachIndexed { index, section ->
                item(
                    key = "yt_${index}_${section.endpoint?.browseId.orEmpty()}_${section.title}",
                    contentType = "rail",
                ) {
                    HomeRail(
                        title = section.title,
                        onTitleClick = section.endpoint?.let { endpoint ->
                            {
                                navController.navigate(
                                    "youtube_browse/${endpoint.browseId}?params=${endpoint.params.orEmpty()}"
                                )
                            }
                        },
                    ) {
                        HomeRailRow(
                            items = section.items.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                isCircle = item is ArtistItem,
                                isActive = item.id == mediaMetadata?.id || item.id == mediaMetadata?.album?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item, section.items) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

if (!languageFilterActive) explorePage?.newReleaseAlbums?.takeIf { it.isNotEmpty() }?.let { albums ->
                item(key = "new_releases", contentType = "rail") {
                    HomeRail(
                        title = stringResource(R.string.new_release_albums),
                        onTitleClick = { navController.navigate("new_release") },
                    ) {
                        HomeRailRow(
                            items = albums.distinctBy { it.id },
                            key = { it.id },
                        ) { item ->
                            HomeRailTile(
                                title = item.title,
                                subtitle = ytSubtitle(item),
                                thumbnailUrl = item.thumbnail,
                                isActive = item.id == mediaMetadata?.album?.id,
                                modifier = Modifier.combinedClickable(
                                    onClick = { playYt(item) },
                                    onLongClick = { openYtMenu(item) },
                                ),
                            )
                        }
                    }
                }
            }

            if (isLoading && homePage == null && quickPicks.isNullOrEmpty() && keepListening.isNullOrEmpty()) {
                item(key = "shimmer", contentType = "shimmer") {
                    ShimmerHost {
                        TextPlaceholder(height = 28.dp, modifier = Modifier.padding(16.dp).width(180.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(4) { GridItemPlaceHolder() }
                        }
                    }
                }
            }

            item(key = "bottom") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun HomeGreeting() {
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = when (hour) {
        in 5..11 -> stringResource(R.string.home_good_morning)
        in 12..16 -> stringResource(R.string.home_good_afternoon)
        else -> stringResource(R.string.home_good_evening)
    }
    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp)) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.home_listen_now),
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun HomeSignInBanner(onSignIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF3A2BD0), Color(0xFF8A3AD4), Color(0xFFE2548A)),
                ),
            )
            .clickable(onClick = onSignIn)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
    ) {
        Text(
            text = stringResource(R.string.home_sign_in_youtube),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_sign_in_google),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .padding(start = 16.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
        )
    }
}

