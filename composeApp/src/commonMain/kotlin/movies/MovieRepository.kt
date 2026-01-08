package movies
import networking.ApiClientServices
import utils.NetworkError

class MovieRepository(
    private val apiClient: ApiClientServices
) {

    suspend fun getPopularMovies(page: Int = 1): utils.Result<MovieResponse, NetworkError> {
        return apiClient.get<MovieResponse>(
            endpoint = "/movie/popular",
            queryParams = mapOf(
                "api_key" to MovieApiConfig.API_KEY,
                "page" to page.toString()
            )
        )
    }

    suspend fun getMovieDetails(movieId: Int):  utils.Result<MovieDetail, NetworkError> {
        return apiClient.get(
            endpoint = "/movie/$movieId",
            queryParams = mapOf("api_key" to MovieApiConfig.API_KEY)
        )
    }

    suspend fun searchMovies(query: String, page: Int = 1):  utils.Result<MovieResponse, NetworkError> {
        return apiClient.get(
            endpoint = "/search/movie",
            queryParams = mapOf(
                "api_key" to MovieApiConfig.API_KEY,
                "query" to query,
                "page" to page.toString()
            )
        )
    }

    suspend fun getTrendingMovies(timeWindow: String = "day"):  utils.Result<MovieResponse, NetworkError> {
        return apiClient.get(
            endpoint = "/trending/movie/$timeWindow",
            queryParams = mapOf("api_key" to MovieApiConfig.API_KEY)
        )
    }

    suspend fun getTopRatedMovies(page: Int = 1):  utils.Result<MovieResponse, NetworkError> {
        return apiClient.get(
            endpoint = "/movie/top_rated",
            queryParams = mapOf(
                "api_key" to MovieApiConfig.API_KEY,
                "page" to page.toString()
            )
        )
    }

    fun getImageUrl(path: String?): String {
        return if (path != null) {
            "${MovieApiConfig.IMAGE_BASE_URL}$path"
        } else {
            ""
        }
    }
}