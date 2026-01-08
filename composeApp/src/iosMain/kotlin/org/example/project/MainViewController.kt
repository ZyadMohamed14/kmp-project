package org.example.project

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import io.ktor.client.engine.darwin.Darwin
import networking.ApiClientServices

import networking.createHttpClient

fun MainViewController() = ComposeUIViewController {
//    MovieApp(
//        client = remember {
//            ApiClientServices(createHttpClient(Darwin.create()))
//        }
//    )
}