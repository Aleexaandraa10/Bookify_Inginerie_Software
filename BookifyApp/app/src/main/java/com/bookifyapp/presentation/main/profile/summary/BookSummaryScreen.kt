package com.bookifyapp.presentation.main.profile.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.ui.theme.BlackCherry
import com.bookifyapp.presentation.ui.theme.Pink80
import com.bookifyapp.presentation.ui.theme.SmokyRose

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSummaryScreen(
    navController: NavHostController,
    bookId: Int,
    viewModel: BookSummaryViewModel = hiltViewModel()
) {
    LaunchedEffect(bookId) {
        viewModel.loadSummary(bookId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Book Summary",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            if (viewModel.title.isNotBlank()) {
                Text(
                    text = viewModel.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (viewModel.author.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = viewModel.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(14.dp))
            }

            when {
                viewModel.loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(strokeWidth = 3.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Generating summary...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                viewModel.error != null -> {
                    Text(
                        text = viewModel.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadSummary(bookId) }) {
                        Text("Retry")
                    }
                }

                viewModel.summaryText != null -> {
                    val parsed = remember(viewModel.summaryText) {
                        parseAiSummary(viewModel.summaryText!!)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (parsed.bullets.isNotEmpty()) {
                            parsed.bullets.forEach { bullet ->
                                BulletRow(text = bullet)
                            }
                        } else {
                            // fallback dacă AI nu respectă formatul
                            Text(
                                text = stripMarkdown(viewModel.summaryText!!),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        parsed.idealFor?.let { ideal ->
                            IdealForCard(text = ideal)
                        }
                    }
                }

                else -> {
                    Text(
                        text = "No data.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

/* ------------------------------ UI components ------------------------------ */

@Composable
private fun BulletRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("•", style = MaterialTheme.typography.bodyMedium)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun IdealForCard(text: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Pink80,
        border = BorderStroke(1.dp, BlackCherry.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ideal for readers who",
                style = MaterialTheme.typography.titleSmall, // mai mare decât label
                color = BlackCherry
            )

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = BlackCherry.copy(alpha = 0.9f)
            )
        }
    }
}

/* ------------------------------ Parsing ------------------------------ */

private data class AiSummaryParsed(
    val bullets: List<String>,
    val idealFor: String?
)

private fun parseAiSummary(raw: String): AiSummaryParsed {
    val lines = raw.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val bullets = mutableListOf<String>()
    val idealLines = mutableListOf<String>()

    var inIdealSection = false

    lines.forEach { line ->
        when {
            line.startsWith("Ideal for readers who", ignoreCase = true) -> {
                inIdealSection = true
                // Dacă linia are deja text după ":", îl luăm direct
                val after = line.substringAfter(":", missingDelimiterValue = "").trim()
                if (after.isNotBlank()) idealLines += stripMarkdown(after)
            }

            inIdealSection -> {
                idealLines += stripMarkdown(line)
            }

            line.startsWith("* ") || line.startsWith("- ") -> {
                bullets += stripMarkdown(line.drop(2)).trim()
            }
        }
    }

    return AiSummaryParsed(
        bullets = bullets,
        idealFor = idealLines.joinToString(" ").trim().ifBlank { null }
    )
}

private fun stripMarkdown(text: String): String =
    text.replace("**", "")
        .replace("*", "")
        .replace("_", "")
        .trim()
