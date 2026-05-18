package com.playverse.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import java.util.concurrent.TimeUnit
import okhttp3.Dispatcher
import okhttp3.OkHttpClient

/**
 * Manual-DI app singleton. Currently used to configure the singleton Coil
 * [ImageLoader] so every `AsyncImage` in the app picks it up automatically.
 *
 * Why a custom ImageLoader: every cover/hero/screenshot URL is on the same
 * host (`image.pollinations.ai`). OkHttp's default `maxRequestsPerHost = 5`
 * serializes the ~170 unique URLs the catalog references and starves the UI;
 * lifting the per-host cap dramatically reduces blank covers on first launch.
 * The longer timeouts give Pollinations' first-generation step room before
 * Coil gives up on a request.
 */
class PlayVerseApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient {
                val dispatcher = Dispatcher().apply {
                    maxRequests = 96
                    maxRequestsPerHost = 32
                }
                OkHttpClient.Builder()
                    .dispatcher(dispatcher)
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(90, TimeUnit.SECONDS)
                    .callTimeout(120, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .build()
            }
            .crossfade(true)
            .crossfade(220)
            .respectCacheHeaders(false)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.30)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("playverse_image_cache"))
                    .maxSizeBytes(256L * 1024L * 1024L)
                    .build()
            }
            .build()
}
