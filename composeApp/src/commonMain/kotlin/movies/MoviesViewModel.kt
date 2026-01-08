package movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import utils.NetworkError

class MovieViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    // Popular Movies State
    private val _popularMoviesState = MutableStateFlow<MovieUiState>(MovieUiState.Loading)
    val popularMoviesState: StateFlow<MovieUiState> = _popularMoviesState.asStateFlow()

    // Top Rated Movies State
    private val _topRatedMoviesState = MutableStateFlow<MovieUiState>(MovieUiState.Loading)
    val topRatedMoviesState: StateFlow<MovieUiState> = _topRatedMoviesState.asStateFlow()

    // Trending Movies State
    private val _trendingMoviesState = MutableStateFlow<MovieUiState>(MovieUiState.Loading)
    val trendingMoviesState: StateFlow<MovieUiState> = _trendingMoviesState.asStateFlow()

    // Movie Detail State
    private val _movieDetailState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val movieDetailState: StateFlow<MovieDetailUiState> = _movieDetailState.asStateFlow()

    // Search State
    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    init {
        loadPopularMovies()
        loadTopRatedMovies()
        loadTrendingMovies()
    }

    fun loadPopularMovies(page: Int = 1) {
        viewModelScope.launch {
            _popularMoviesState.value = MovieUiState.Loading
            when (val result = movieRepository.getPopularMovies(page)) {
                is utils.Result.Success -> {
                    _popularMoviesState.value = MovieUiState.Success(result.data.results)
                }
                is utils.Result.Error -> {
                    _popularMoviesState.value = MovieUiState.Error(
                        message = result.error.toErrorMessage()
                    )
                }
            }
        }
    }

    fun loadTopRatedMovies(page: Int = 1) {
        viewModelScope.launch {
            _topRatedMoviesState.value = MovieUiState.Loading
            when (val result = movieRepository.getTopRatedMovies(page)) {
                is utils.Result.Success -> {
                    _topRatedMoviesState.value = MovieUiState.Success(result.data.results)
                }
                is utils.Result.Error -> {
                    _topRatedMoviesState.value = MovieUiState.Error(
                        message = result.error.toErrorMessage()
                    )
                }
            }
        }
    }

    fun loadTrendingMovies(timeWindow: String = "day") {
        viewModelScope.launch {
            _trendingMoviesState.value = MovieUiState.Loading
            when (val result = movieRepository.getTrendingMovies(timeWindow)) {
                is utils.Result.Success -> {
                    _trendingMoviesState.value = MovieUiState.Success(result.data.results)
                }
                is utils.Result.Error -> {
                    _trendingMoviesState.value = MovieUiState.Error(
                        message = result.error.toErrorMessage()
                    )
                }
            }
        }
    }

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            _movieDetailState.value = MovieDetailUiState.Loading
            when (val result = movieRepository.getMovieDetails(movieId)) {
                is utils.Result.Success -> {
                    _movieDetailState.value = MovieDetailUiState.Success(result.data)
                }
                is utils.Result.Error -> {
                    _movieDetailState.value = MovieDetailUiState.Error(
                        message = result.error.toErrorMessage()
                    )
                }
            }
        }
    }

    fun searchMovies(query: String, page: Int = 1) {
        if (query.isBlank()) {
            _searchState.value = SearchUiState.Idle
            return
        }

        viewModelScope.launch {
            _searchState.value = SearchUiState.Loading
            when (val result = movieRepository.searchMovies(query, page)) {
                is utils.Result.Success -> {
                    _searchState.value = SearchUiState.Success(
                        movies = result.data.results,
                        query = query
                    )
                }
                is utils.Result.Error -> {
                    _searchState.value = SearchUiState.Error(
                        message = result.error.toErrorMessage()
                    )
                }
            }
        }
    }

    fun clearSearch() {
        _searchState.value = SearchUiState.Idle
    }

    fun retryPopularMovies() {
        loadPopularMovies()
    }

    fun retryTopRatedMovies() {
        loadTopRatedMovies()
    }

    fun retryTrendingMovies() {
        loadTrendingMovies()
    }

    fun retryMovieDetails(movieId: Int) {
        loadMovieDetails(movieId)
    }

    private fun NetworkError.toErrorMessage(): String {
        return when (this) {
            NetworkError.NO_INTERNET -> "No internet connection. Please check your network."
            NetworkError.SERVER_ERROR -> "Server error. Please try again later."
            NetworkError.UNAUTHORIZED -> "Unauthorized access. Please check your API key."
            NetworkError.REQUEST_TIMEOUT -> "Request timeout. Please try again."
            NetworkError.SERIALIZATION -> "Failed to parse response. Please try again."
            NetworkError.CONFLICT -> "A conflict occurred. Please try again."
            NetworkError.PAYLOAD_TOO_LARGE -> "Request is too large."
            NetworkError.UNKNOWN -> "An unexpected error occurred. Please try again."
        }
    }
}