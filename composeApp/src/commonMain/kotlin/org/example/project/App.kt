package org.example.project

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.jetbrains.compose.ui.tooling.preview.Preview

import kotlinx.coroutines.launch
import movies.Movie
import movies.MovieApiConfig
import movies.MovieUiState
import movies.MovieViewModel
import networking.ApiClientServices
import networking.createHttpClient
import kotlin.coroutines.EmptyCoroutineContext.get

import kotlin.math.pow









val networkModule = module {
    single { createHttpClient() }
    single {
        ApiClientServices(
            httpClient = get(),
            baseUrl = MovieApiConfig.BASE_URL
        )
    }
    single { MovieRepository(apiClient = get()) }
    viewModel { MovieViewModel(movieRepository = get()) }
}

@Composable
fun MovieApp(viewModel: MovieViewModel) {
    MaterialTheme {
        var selectedTab by remember { mutableStateOf(0) }
        val tabs = listOf("Popular", "Top Rated", "Trending")

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Tab Row
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            // Content based on selected tab
            when (selectedTab) {
                0 -> PopularMoviesScreen(viewModel)
                1 -> TopRatedMoviesScreen(viewModel)
                2 -> TrendingMoviesScreen(viewModel)
            }
        }
    }
}

@Composable
fun PopularMoviesScreen(viewModel: MovieViewModel) {
    val uiState by viewModel.popularMoviesState.collectAsState()

    MovieListContent(
        uiState = uiState,
        onRetry = { viewModel.retryPopularMovies() },
        onMovieClick = { movieId -> viewModel.loadMovieDetails(movieId) }
    )
}

@Composable
fun TopRatedMoviesScreen(viewModel: MovieViewModel) {
    val uiState by viewModel.topRatedMoviesState.collectAsState()

    MovieListContent(
        uiState = uiState,
        onRetry = { viewModel.retryTopRatedMovies() },
        onMovieClick = { movieId -> viewModel.loadMovieDetails(movieId) }
    )
}

@Composable
fun TrendingMoviesScreen(viewModel: MovieViewModel) {
    val uiState by viewModel.trendingMoviesState.collectAsState()

    MovieListContent(
        uiState = uiState,
        onRetry = { viewModel.retryTrendingMovies() },
        onMovieClick = { movieId -> viewModel.loadMovieDetails(movieId) }
    )
}

@Composable
fun MovieListContent(
    uiState: MovieUiState,
    onRetry: () -> Unit,
    onMovieClick: (Int) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (uiState) {
            is MovieUiState.Loading -> {
                CircularProgressIndicator()
            }
            is MovieUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.movies) { movie ->
                        MovieCard(
                            movie = movie,
                            onClick = { onMovieClick(movie.id) }
                        )
                    }
                }
            }
            is MovieUiState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = uiState.message,
                        color = Color.Red,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Movie Poster
            AsyncImage(
                model = MovieApiConfig.IMAGE_BASE_URL + movie.posterPath,
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )

            // Movie Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = movie.releaseDate?.take(4) ?: "N/A",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = movie.voteAverage.format(1),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}


fun Double.format(decimals: Int): String {
    val factor = 10.0.pow(decimals)
    val rounded = kotlin.math.round(this * factor) / factor
    return rounded.toString()
}