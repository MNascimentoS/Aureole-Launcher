package dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.extensions.updateDrawerState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.Normalizer

/**
 * How long the search waits for the next letter before filtering. Filtering a few hundred apps takes a few
 * milliseconds, so the wait is almost all the delay the person sees: short, so results follow the typing.
 */
private const val SEARCH_DEBOUNCE_MS = 100L

fun HomeViewModel.onSearchQueryChanged(query: String) {
    updateDrawerState { it.copy(searchQuery = query) }
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
        delay(SEARCH_DEBOUNCE_MS)
        applySearchFilter(query)
    }
}

private val COMBINING_MARKS = Regex("\\p{InCombiningDiacriticalMarks}+")

private fun String.removeAccents(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(COMBINING_MARKS, "")

private val APP_SEARCH_SYNONYMS = mapOf(
    "browser" to listOf("chrome", "edge", "firefox", "brave", "opera", "navegador", "internet"),
    "navegador" to listOf("chrome", "edge", "firefox", "brave", "opera", "browser", "internet"),
    "email" to listOf("gmail", "outlook", "mail", "e-mail"),
    "e-mail" to listOf("gmail", "outlook", "mail", "email"),
    "maps" to listOf("maps", "mapa", "waze", "navegacao", "gps"),
    "mapa" to listOf("maps", "mapa", "waze", "navegacao", "gps"),
    "music" to listOf("spotify", "deezer", "music", "musica", "audio"),
    "musica" to listOf("spotify", "deezer", "music", "musica", "audio"),
    "video" to listOf("youtube", "netflix", "prime", "video", "player"),
    "social" to listOf("facebook", "instagram", "twitter", "x", "tiktok"),
    "chat" to listOf("whatsapp", "telegram", "messenger", "mensagem", "sms", "zap"),
    "mensagem" to listOf("whatsapp", "telegram", "messenger", "chat", "sms", "zap"),
    "foto" to listOf("gallery", "galeria", "photos", "fotos", "camera"),
    "galeria" to listOf("gallery", "galeria", "photos", "fotos"),
    "banco" to listOf(
        "bank", "nubank", "itau", "bradesco", "caixa", "inter", "pagbank", "picpay", "c6", "mercado pago"
    ),
    "bank" to listOf(
        "banco", "nubank", "itau", "bradesco", "caixa", "inter", "pagbank", "picpay", "c6", "mercado pago"
    )
)

/** What the apps list shows for [appliedQuery]: the filtered apps and the letters that index them. */
internal data class AppsSearchResult(
    val appliedQuery: String,
    val filteredApps: List<AppInfo>,
    val alphabet: List<Char>,
    val letterIndexMap: Map<Char, Int>
)

/** Everything that depends on the query, computed together so the list never shows a mix of two queries. */
internal fun searchResultFor(allApps: List<AppInfo>, query: String): AppsSearchResult =
    if (query.isBlank()) {
        val (alphabet, indexMap) = computeAlphabetAndIndexMap(allApps)
        AppsSearchResult(appliedQuery = "", filteredApps = allApps, alphabet = alphabet, letterIndexMap = indexMap)
    } else {
        AppsSearchResult(
            appliedQuery = query,
            filteredApps = filterAppsByQuery(allApps, query),
            alphabet = emptyList(),
            letterIndexMap = emptyMap()
        )
    }

internal fun HomeViewModel.applySearchFilter(query: String) {
    val result = searchResultFor(uiState.value.apps, query)
    updateDrawerState {
        it.copy(
            appliedSearchQuery = result.appliedQuery,
            filteredApps = result.filteredApps,
            alphabet = result.alphabet,
            letterIndexMap = result.letterIndexMap
        )
    }
}

private fun filterAppsByQuery(allApps: List<AppInfo>, query: String): List<AppInfo> {
    val normalizedQuery = query.removeAccents().lowercase().trim()
    val queryTerms = normalizedQuery.split("\\s+".toRegex())

    val expandedTerms = queryTerms.flatMap { term ->
        APP_SEARCH_SYNONYMS[term]?.plus(term) ?: listOf(term)
    }

    val filtered = allApps.filter { app ->
        val matchesLabel = expandedTerms.any { term -> app.searchLabel.contains(term) }
        val matchesPackage = expandedTerms.any { term -> app.searchPackage.contains(term) }

        matchesLabel || matchesPackage
    }

    return filtered.sortedBy { app ->
        when {
            app.searchLabel == normalizedQuery -> 0
            app.searchLabel.startsWith(normalizedQuery) -> 1
            else -> 2
        }
    }
}

fun HomeViewModel.updateAppsState(apps: List<AppInfo>) {
    updateAreas {
        it.copy(
            main = it.main.withAppsList(apps),
            drawer = it.drawer.withSearchOf(apps),
            groups = it.groups.withFavoriteAppsOf(apps)
        )
    }
}

/** [this] groups area with the favorites taken from the new list of [apps], in the order they were favorited. */
internal fun GroupsUiState.withFavoriteAppsOf(apps: List<AppInfo>): GroupsUiState = copy(
    favoriteApps = apps.filter { favoriteAppPackages.contains(it.packageName) }
        .sortedBy { favoriteAppPackages.indexOf(it.packageName) }
)

/** [this] state with a new list of [apps] (a sync, a new icon, an app installed or updated). */
internal fun MainUiState.withAppsList(apps: List<AppInfo>): MainUiState =
    copy(apps = apps, isLoading = apps.isEmpty() && isLoading)

/**
 * [this] drawer with the results of a new list of [apps]: the list keeps the search typed in it
 * ([DrawerUiState.searchQuery]). Showing every app again here dropped the results under a query that was still in
 * the field, so the person had to search again.
 */
internal fun DrawerUiState.withSearchOf(apps: List<AppInfo>): DrawerUiState {
    val search = searchResultFor(apps, searchQuery)
    return copy(
        filteredApps = search.filteredApps,
        appliedSearchQuery = search.appliedQuery,
        alphabet = search.alphabet,
        letterIndexMap = search.letterIndexMap
    )
}

private fun computeAlphabetAndIndexMap(apps: List<AppInfo>): Pair<List<Char>, Map<Char, Int>> {
    val firstOccurrenceMap = mutableMapOf<Char, Int>()
    apps.forEachIndexed { index, app ->
        val letter = if (app.firstLetter.uppercaseChar() in 'A'..'Z') {
            app.firstLetter.uppercaseChar()
        } else {
            '#'
        }
        firstOccurrenceMap.putIfAbsent(letter, index)
    }

    val presentAlphabet = (listOf('#') + ('A'..'Z').toList()).filter { char ->
        firstOccurrenceMap.containsKey(char)
    }

    val indexMap = presentAlphabet.associateWith { char ->
        firstOccurrenceMap[char] ?: 0
    }

    return Pair(presentAlphabet, indexMap)
}
