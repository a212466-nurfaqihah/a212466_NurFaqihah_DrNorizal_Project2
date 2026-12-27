package com.example.a212466_drnorizal_project2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class DictionaryDefinition(
    val definition: String,
    val example: String = "",
    val synonyms: List<String> = emptyList()
)

data class DictionaryMeaning(
    val partOfSpeech: String,
    val definitions: List<DictionaryDefinition>
)

data class DictionaryEntry(
    val word: String,
    val phonetic: String = "",
    val meanings: List<DictionaryMeaning>
)

private sealed interface DictionaryUiState {
    data object Idle : DictionaryUiState
    data object Loading : DictionaryUiState
    data class Success(val entry: DictionaryEntry) : DictionaryUiState
    data class Error(val message: String) : DictionaryUiState
}

private val QuickStudyTerms = listOf(
    "education",
    "algorithm",
    "resilience",
    "synthesis",
    "research"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    onBack: (() -> Unit)? = null
) {
    var query by remember { mutableStateOf("") }
    var lastSearchedWord by remember { mutableStateOf("") }
    var uiState by remember { mutableStateOf<DictionaryUiState>(DictionaryUiState.Idle) }

    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val searchWord: (String) -> Unit = { input ->
        val cleaned = input.trim()
        if (cleaned.isNotEmpty()) {
            query = cleaned
            lastSearchedWord = cleaned
            keyboardController?.hide()
            uiState = DictionaryUiState.Loading

            scope.launch {
                val result = fetchWordDefinition(cleaned)
                uiState = result.fold(
                    onSuccess = { DictionaryUiState.Success(it) },
                    onFailure = {
                        DictionaryUiState.Error(
                            it.message ?: "Unable to fetch definition."
                        )
                    }
                )
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0),
                title = { Text("Smart Dictionary") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Type an English or study term...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    query = ""
                                    uiState = DictionaryUiState.Idle
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { searchWord(query) }
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { searchWord(query) },
                    enabled = query.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("Go")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(QuickStudyTerms) { term ->
                    Surface(
                        onClick = { searchWord(term) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = term,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = uiState) {
                    is DictionaryUiState.Idle -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Look up any academic term",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Search a word above or tap a quick suggestion chip to fetch live definitions from the web.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is DictionaryUiState.Loading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Fetching definition...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    is DictionaryUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Lookup failed",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            if (lastSearchedWord.isNotBlank()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { searchWord(lastSearchedWord) }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }

                    is DictionaryUiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = state.entry.word,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        if (state.entry.phonetic.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = state.entry.phonetic,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            items(state.entry.meanings) { meaning ->
                                MeaningCard(meaning = meaning)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeaningCard(meaning: DictionaryMeaning) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = meaning.partOfSpeech,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            meaning.definitions.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${index + 1}.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.definition,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (item.example.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${item.example}\"",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.synonyms.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Synonyms: ${item.synonyms.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun fetchWordDefinition(rawWord: String): Result<DictionaryEntry> =
    withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(rawWord.trim(), "UTF-8").replace("+", "%20")
            val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$encoded")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext Result.failure(
                    Exception("Word \"$rawWord\" not found. Please check your spelling.")
                )
            }
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext Result.failure(
                    Exception("Server returned error ($code). Please try again.")
                )
            }

            val responseBody = connection.inputStream.bufferedReader().use { it.readText() }
            val entry = parseDictionaryJson(responseBody)
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                Exception("Unable to connect. Check your internet connection and try again.")
            )
        } finally {
            connection?.disconnect()
        }
    }

private fun parseDictionaryJson(jsonText: String): DictionaryEntry {
    val rootArray = JSONArray(jsonText)
    val firstObj = rootArray.getJSONObject(0)
    val word = firstObj.optString("word", "")

    var phonetic = if (firstObj.isNull("phonetic")) "" else firstObj.optString("phonetic", "")
    if (phonetic.isBlank() && firstObj.has("phonetics")) {
        val phoneticsArray = firstObj.optJSONArray("phonetics")
        if (phoneticsArray != null) {
            for (i in 0 until phoneticsArray.length()) {
                val pObj = phoneticsArray.optJSONObject(i) ?: continue
                val text = if (pObj.isNull("text")) "" else pObj.optString("text", "")
                if (text.isNotBlank()) {
                    phonetic = text
                    break
                }
            }
        }
    }

    val meaningsList = mutableListOf<DictionaryMeaning>()
    val meaningsArray = firstObj.optJSONArray("meanings") ?: JSONArray()
    for (i in 0 until meaningsArray.length()) {
        val mObj = meaningsArray.optJSONObject(i) ?: continue
        val partOfSpeech = mObj.optString("partOfSpeech", "unknown")

        val defsList = mutableListOf<DictionaryDefinition>()
        val defsArray = mObj.optJSONArray("definitions") ?: JSONArray()
        val limit = minOf(defsArray.length(), 4)
        for (j in 0 until limit) {
            val dObj = defsArray.optJSONObject(j) ?: continue
            val defText = dObj.optString("definition", "")
            if (defText.isBlank()) continue

            val example = if (dObj.isNull("example")) "" else dObj.optString("example", "")

            val synonymsList = mutableListOf<String>()
            val synArray = dObj.optJSONArray("synonyms")
            if (synArray != null) {
                for (k in 0 until minOf(synArray.length(), 4)) {
                    val syn = synArray.optString(k, "")
                    if (syn.isNotBlank()) synonymsList.add(syn)
                }
            }

            defsList.add(
                DictionaryDefinition(
                    definition = defText,
                    example = example,
                    synonyms = synonymsList
                )
            )
        }

        if (defsList.isNotEmpty()) {
            meaningsList.add(
                DictionaryMeaning(
                    partOfSpeech = partOfSpeech,
                    definitions = defsList
                )
            )
        }
    }

    return DictionaryEntry(
        word = word,
        phonetic = phonetic,
        meanings = meaningsList
    )
}