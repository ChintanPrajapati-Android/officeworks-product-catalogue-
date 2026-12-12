package com.catalogue.domain.error

sealed class CatalogException(override val message: String) : Exception(message) {
    class Network(message: String = "Unable to connect to the server. Check your connection and try again.") :
        CatalogException(message)

    class NotFound(message: String = "The requested item was not found.") :
        CatalogException(message)

    class Validation(message: String) : CatalogException(message)

    class Server(message: String = "The server encountered an error. Please try again shortly.") :
        CatalogException(message)
}
