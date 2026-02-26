package com.example.plexytmusic.di

import android.content.Context
import com.example.plexytmusic.data.remote.plex.PlexApiService
import com.example.plexytmusic.data.remote.plex.PlexAuthInterceptor
import com.example.plexytmusic.data.remote.ytmusic.NewPipeDownloader
import com.example.plexytmusic.data.repository.PlexRepository
import com.example.plexytmusic.data.repository.YTMusicRepository
import com.example.plexytmusic.util.PlexConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.schabi.newpipe.extractor.NewPipe
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePlexConfig(@ApplicationContext context: Context): PlexConfig =
        PlexConfig(context)

    @Provides
    @Singleton
    fun providePlexOkHttpClient(config: PlexConfig): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(PlexAuthInterceptor { config.token })
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun providePlexRetrofit(config: PlexConfig, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(if (config.baseUrl.isNotBlank()) config.baseUrl else "http://localhost/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun providePlexApiService(retrofit: Retrofit): PlexApiService =
        retrofit.create(PlexApiService::class.java)

    @Provides
    @Singleton
    fun providePlexRepository(
        api: PlexApiService,
        config: PlexConfig,
    ): PlexRepository = PlexRepository(api, config)

    @Provides
    @Singleton
    fun provideYTMusicRepository(): YTMusicRepository = YTMusicRepository()

    /** Initialize NewPipeExtractor once at app start. */
    @Provides
    @Singleton
    fun provideNewPipeInit(): Boolean {
        NewPipe.init(NewPipeDownloader.create())
        return true
    }
}
