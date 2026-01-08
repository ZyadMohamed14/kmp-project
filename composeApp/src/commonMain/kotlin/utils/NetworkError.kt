package utils

sealed interface NetworkError {
    data object NO_INTERNET : NetworkError
    data object SERIALIZATION : NetworkError
    data object UNAUTHORIZED : NetworkError
    data object CONFLICT : NetworkError
    data object REQUEST_TIMEOUT : NetworkError
    data object PAYLOAD_TOO_LARGE : NetworkError
    data object SERVER_ERROR : NetworkError
    data object UNKNOWN : NetworkError
}

// Result sealed class
