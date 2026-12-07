package dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.Normalizer

private const val SEARCH_DEBOUNCE_MS = 300L

fun HomeViewModel.onSearchQueryChanged(query: String) {
    updateUiState { it.copy(searchQuery = query) }
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
        delay(SEARCH_DEBOUNCE_MS)
        applySearchFilter(query)
    }
}

private fun String.removeAccents(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}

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
    updateUiState {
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
        val normalizedLabel = app.label.removeAccents().lowercase()
        val normalizedPackage = app.packageName.lowercase()

        val matchesLabel = expandedTerms.any { term -> normalizedLabel.contains(term) }
        val matchesPackage = expandedTerms.any { term -> normalizedPackage.contains(term) }

        matchesLabel || matchesPackage
    }

    return filtered.sortedBy { app ->
        val normalizedLabel = app.label.removeAccents().lowercase()
        when {
            normalizedLabel == normalizedQuery -> 0
            normalizedLabel.startsWith(normalizedQuery) -> 1
            else -> 2
        }
    }
}

fun HomeViewModel.updateAppsState(apps: List<AppInfo>) {
    updateUiState { it.withAppsList(apps) }
}

/**
 * [this] state with a new list of [apps] (a sync, a new icon, an app installed or updated): the favorites follow it,
 * and the list keeps the search typed in it ([MainUiState.searchQuery]). Showing every app again here dropped the
 * results under a query that was still in the field, so the person had to search again.
 */
internal fun MainUiState.withAppsList(apps: List<AppInfo>): MainUiState {
    val favApps = apps.filter { favoriteAppPackages.contains(it.packageName) }
        .sortedBy { favoriteAppPackages.indexOf(it.packageName) }
    val search = searchResultFor(apps, searchQuery)
    return copy(
        apps = apps,
        filteredApps = search.filteredApps,
        appliedSearchQuery = search.appliedQuery,
        favoriteApps = favApps,
        alphabet = search.alphabet,
        letterIndexMap = search.letterIndexMap,
        isLoading = apps.isEmpty() && isLoading,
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
