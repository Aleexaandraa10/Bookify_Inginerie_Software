package com.bookifyapp.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.model.TopRatedBook
import com.bookifyapp.presentation.library.addBook.BookAddingViewModel
import com.bookifyapp.presentation.ui.theme.Black
import com.bookifyapp.presentation.ui.theme.BlackCherry
import com.bookifyapp.presentation.ui.theme.OldLace
import com.bookifyapp.presentation.ui.theme.PowderBlush
import com.bookifyapp.presentation.ui.theme.SoftBeige
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    bookAddingViewModel: BookAddingViewModel = hiltViewModel(),
    onBookClick: (Int) -> Unit = {}
) {
    val state = viewModel.state
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    // refresh la revenire pe ecran
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = OldLace
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OldLace)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {

            HomeHeader(
                photoUrl = state.userPhotoUrl,
                title = "Home Screen"
            )

            Spacer(Modifier.height(26.dp))

            WeeklyRecommendationsSection(
                loading = state.recsLoading,
                error = state.recsError,
                books = state.weeklyRecommendations,
                onRetry = viewModel::refreshRecommendations,
                onBookClick = onBookClick,
                onAddClick = { rec ->
                    // 1) scoate din listă + snackbar instant
                    viewModel.onRecommendationAdded(rec.bookId)

                    // 2) backend call async
                    scope.launch {
                        runCatching {
                            bookAddingViewModel.addRecommendedToLibrary(rec)
                        }.onFailure {
                            it.printStackTrace()
                            viewModel.onRecommendationAddFailed()
                        }
                    }
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

            TopRatedRecommendationsSection(
                loading = state.topRatedLoading,
                error = state.topRatedError,
                books = state.topRatedBooks,
                onRetry = viewModel::refreshTopRatedBooks,
                onBookClick = onBookClick,
                onAddClick = { rec ->
                    // 1) scoate din listă + snackbar instant
                    viewModel.onTopRatedAdded(rec.bookId)

                    // 2) backend call async
                    scope.launch {
                        runCatching {
                            bookAddingViewModel.addTopRatedBookToLibrary(rec)
                        }.onFailure {
                            it.printStackTrace()
                            viewModel.onRecommendationAddFailed()
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeHeader(
    photoUrl: String?,
    title: String
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            if (!photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "User Photo",
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Default User",
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(SoftBeige)
                        .padding(14.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Black
            )
        }
    }
}

@Composable
private fun WeeklyRecommendationsSection(
    loading: Boolean,
    error: String?,
    books: List<RecommendedBook>,
    onRetry: () -> Unit,
    onBookClick: (Int) -> Unit,
    onAddClick: (RecommendedBook) -> Unit
) {
    Column {
        Text(
            text = "Weekly recommendations",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Black
        )

        Spacer(Modifier.height(10.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBeige)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(error, color = BlackCherry)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRetry) { Text("Retry") }
                    }
                }
            }

            books.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBeige)
                ) {
                    Text(
                        modifier = Modifier.padding(14.dp),
                        text = "No recommendations yet. Add books to your library or join a group.",
                        color = Black
                    )
                }
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    books.forEach { book ->
                        RecommendedBookRowItem(
                            book = book,
                            onClick = { onBookClick(book.bookId) },
                            onAddClick = { onAddClick(book) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendedBookRowItem(
    book: RecommendedBook,
    onClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val buttonSize = 32.dp
    val buttonPadding = 12.dp
    val reservedEndSpace = buttonSize + buttonPadding * 2  // spațiu ca să nu intre textul sub buton

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBeige),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {

            // conținutul principal (fără buton), cu spațiu rezervat în dreapta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = reservedEndSpace),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // cover
                if (!book.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = book.title,
                        modifier = Modifier
                            .size(width = 72.dp, height = 100.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 100.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PowderBlush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No cover", fontSize = 10.sp, color = BlackCherry)
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = book.title,
                        fontWeight = FontWeight.SemiBold,
                        color = Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!book.author.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = book.author!!,
                            fontSize = 12.sp,
                            color = BlackCherry,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    val fromText = book.sourceUsername?.let { "From @$it" } ?: "From your group"
                    Text(
                        text = fromText,
                        fontSize = 12.sp,
                        color = BlackCherry,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // butonul overlay în dreapta-jos
            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(buttonPadding)
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(PowderBlush)
            ) {
                Text(
                    text = "+",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
            }
        }
    }
}



@Composable
fun TopRatedRecommendationsSection(
    loading: Boolean,
    error: String?,
    books: List<TopRatedBook>,
    onRetry: () -> Unit,
    onBookClick: (Int) -> Unit,
    onAddClick: (TopRatedBook) -> Unit
){
    Column {
        Text(
            text = "Top rated books",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Black
        )

        Spacer(Modifier.height(10.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBeige)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(error, color = BlackCherry)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRetry) { Text("Retry") }
                    }
                }
            }

            books.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBeige)
                ) {
                    Text(
                        modifier = Modifier.padding(14.dp),
                        text = "No top rated books yet.",
                        color = Black
                    )
                }
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    books.forEach { book ->
                        TopRatedBookRowItem(
                            book = book,
                            onClick = { onBookClick(book.bookId) },
                            onAddClick = { onAddClick(book) },
                            isInMyLibrary = book.isInMyLibrary
                        )
                    }
                }
            }
        }
    }
}







@Composable
private fun TopRatedBookRowItem(
    book: TopRatedBook,
    onClick: () -> Unit,
    onAddClick: () -> Unit,
    isInMyLibrary: Boolean
) {
    val buttonSize = 32.dp
    val buttonPadding = 12.dp
    val reservedEndSpace = buttonSize + buttonPadding * 2  // spațiu ca să nu intre textul sub buton

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBeige),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {

            // conținutul principal (fără buton), cu spațiu rezervat în dreapta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = reservedEndSpace),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // cover
                if (!book.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = book.coverUrl,
                        contentDescription = book.title,
                        modifier = Modifier
                            .size(width = 72.dp, height = 100.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 100.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PowderBlush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No cover", fontSize = 10.sp, color = BlackCherry)
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = book.title,
                        fontWeight = FontWeight.SemiBold,
                        color = Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!book.author.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = book.author,
                            fontSize = 12.sp,
                            color = BlackCherry,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Rating: ${book.score}/5",
                        fontSize = 12.sp,
                        color = BlackCherry,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                }
            }

            if(!isInMyLibrary){
                // butonul overlay în dreapta-jos
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(buttonPadding)
                        .size(buttonSize)
                        .clip(CircleShape)
                        .background(PowderBlush)
                ) {
                    Text(
                        text = "+",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Black
                    )
                }
            }


        }
    }
}