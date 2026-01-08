package networking

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException
import movies.MovieApiConfig
import utils.NetworkError
import utils.Result

class ApiClientServices(
    val httpClient: HttpClient,
    var baseUrl: String = MovieApiConfig.BASE_URL,
) {

    suspend inline fun <reified T> get(
        endpoint: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T, NetworkError> {
        return executeRequest {
            httpClient.get(urlString = "$baseUrl$endpoint") {
                queryParams.forEach { (key, value) ->
                    parameter(key, value)
                }
                headers.forEach { (key, value) ->
                    header(key, value)
                }
            }
        }
    }

    suspend inline fun <reified T> post(
        endpoint: String,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T, NetworkError> {
        return executeRequest {
            httpClient.post(urlString = "$baseUrl$endpoint") {
                contentType(ContentType.Application.Json)
                queryParams.forEach { (key, value) ->
                    parameter(key, value)
                }
                headers.forEach { (key, value) ->
                    header(key, value)
                }
                body?.let { setBody(it) }
            }
        }
    }

    suspend inline fun <reified T> put(
        endpoint: String,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T, NetworkError> {
        return executeRequest {
            httpClient.put(urlString = "$baseUrl$endpoint") {
                contentType(ContentType.Application.Json)
                queryParams.forEach { (key, value) ->
                    parameter(key, value)
                }
                headers.forEach { (key, value) ->
                    header(key, value)
                }
                body?.let { setBody(it) }
            }
        }
    }

    suspend inline fun <reified T> delete(
        endpoint: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T, NetworkError> {
        return executeRequest {
            httpClient.delete(urlString = "$baseUrl$endpoint") {
                queryParams.forEach { (key, value) ->
                    parameter(key, value)
                }
                headers.forEach { (key, value) ->
                    header(key, value)
                }
            }
        }
    }

    suspend inline fun <reified T> patch(
        endpoint: String,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T, NetworkError> {
        return executeRequest {
            httpClient.patch(urlString = "$baseUrl$endpoint") {
                contentType(ContentType.Application.Json)
                queryParams.forEach { (key, value) ->
                    parameter(key, value)
                }
                headers.forEach { (key, value) ->
                    header(key, value)
                }
                body?.let { setBody(it) }
            }
        }
    }

     suspend inline fun <reified T> executeRequest(
        crossinline request: suspend () -> HttpResponse
    ): Result<T, NetworkError> {
        val response = try {
            request()
        } catch (e: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        } catch (e: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION)
        } catch (e: Exception) {
            return Result.Error(NetworkError.UNKNOWN)
        }

        return when (response.status.value) {
            in 200..299 -> {
                try {
                    Result.Success(response.body<T>())
                } catch (e: Exception) {
                    Result.Error(NetworkError.SERIALIZATION)
                }
            }
            401 -> Result.Error(NetworkError.UNAUTHORIZED)
            409 -> Result.Error(NetworkError.CONFLICT)
            408 -> Result.Error(NetworkError.REQUEST_TIMEOUT)
            413 -> Result.Error(NetworkError.PAYLOAD_TOO_LARGE)
            in 500..599 -> Result.Error(NetworkError.SERVER_ERROR)
            else -> Result.Error(NetworkError.UNKNOWN)
        }
    }
}
