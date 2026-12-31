package com.example.studentregistration

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Alignment

// Stateless card (R1): gets its data and reports taps. It holds no state.
@Composable
fun BookCard(
    book: Book,
    expanded: Boolean,
    inReadingList: Boolean,
    onClick: () -> Unit,
    onToggleReading: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(book.title, style = MaterialTheme.typography.titleMedium)
            Text(book.author, style = MaterialTheme.typography.bodyMedium)
            Text(book.category, style = MaterialTheme.typography.bodySmall)
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                Text("Year: ${book.year}")
                Text("Book ID: ${book.id}")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onToggleReading) {
                Text(if (inReadingList) "Remove" else "Add")
            }
        }
    }
}
enum class SortOrder(val label: String) {
    TITLE("Title A to Z"),
    NEWEST("Newest first")
}

// Saves the reading list (a set of book ids) across rotation.
private val readingListSaver = listSaver<Set<Int>, Int>(
    save = { it.toList() },
    restore = { it.toSet() }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCatalogueScreen() {
    // All state is hoisted here and saved across rotation.
    var searchText by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.TITLE) }
    var readingList by rememberSaveable(stateSaver = readingListSaver) {
        mutableStateOf(emptySet<Int>())
    }
    var expandedId by rememberSaveable { mutableStateOf<Int?>(null) }

    // Derived, not stored: recalculated whenever search, category or sort changes.
    val visibleBooks = remember(searchText, category, sortOrder) {
        val query = searchText.trim()
        sampleBooks
            .filter { book ->
                // R3: category chip ("All" means no category limit)
                (category == "All" || book.category == category) &&
                        // R2: any part of title or author, ignoring case and outer spaces
                        (book.title.contains(query, ignoreCase = true) ||
                                book.author.contains(query, ignoreCase = true))
            }
            .let { list ->
                // R4: sort order, with ties broken by title
                when (sortOrder) {
                    SortOrder.TITLE -> list.sortedBy { it.title.lowercase() }
                    SortOrder.NEWEST -> list.sortedWith(
                        compareByDescending<Book> { it.year }.thenBy { it.title.lowercase() }
                    )
                }
            }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search title or author") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Category chips (R3)
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(c) }
                )
            }
        }

        // Sort control (R4)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sort:")
            SortOrder.entries.forEach { s ->
                FilterChip(
                    selected = sortOrder == s,
                    onClick = { sortOrder = s },
                    label = { Text(s.label) }
                )
            }
        }

        Text(
            "Showing ${visibleBooks.size} of ${sampleBooks.size} · Reading list: ${readingList.size}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Step 4 will replace sampleBooks with the derived visible list.
        if (visibleBooks.isEmpty()) {
            // R7: empty state
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "No books match your search.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    searchText = ""
                    category = "All"
                    // sortOrder, readingList and expandedId are left alone on purpose
                }) {
                    Text("Clear filters")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = visibleBooks, key = { it.id }) { book ->
                    BookCard(
                        book = book,
                        expanded = expandedId == book.id,
                        inReadingList = book.id in readingList,
                        onClick = {
                            expandedId = if (expandedId == book.id) null else book.id
                        },
                        onToggleReading = {
                            readingList = if (book.id in readingList) readingList - book.id
                            else readingList + book.id
                        }
                    )
                }
            }
        }
        }
    }
