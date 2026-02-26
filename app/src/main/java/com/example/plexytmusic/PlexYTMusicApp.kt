package com.example.plexytmusic

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.schabi.newpipe.extractor.NewPipe
import com.example.plexytmusic.data.remote.ytmusic.NewPipeDownloader

@HiltAndroidApp
class PlexYTMusicApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize NewPipe extractor with our OkHttp-backed downloader
        NewPipe.init(NewPipeDownloader.create())
    }
}
