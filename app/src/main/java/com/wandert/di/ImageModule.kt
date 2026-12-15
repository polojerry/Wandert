package com.wandert.di

import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Coil's image loader. Wikimedia Commons answers OkHttp's default User-Agent with 403, so every request names the
 * app.
 */
val imageModule =
    module {
        single {
            OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    chain.proceed(
                        chain
                            .request()
                            .newBuilder()
                            .header("User-Agent", "WandertDemo/1.0 (Android demo app)")
                            .build(),
                    )
                }.build()
        }
        single {
            val client = get<OkHttpClient>()
            ImageLoader
                .Builder(androidContext())
                .components { add(OkHttpNetworkFetcherFactory(callFactory = { client })) }
                .crossfade(true)
                .build()
        }
    }
