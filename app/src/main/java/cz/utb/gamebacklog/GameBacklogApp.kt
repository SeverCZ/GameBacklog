package cz.utb.gamebacklog

import android.app.Application

/**
 * Created by Android before any screen. Lives as long as the app process,
 * so it is the right place to keep objects shared by the whole app.
 */
class GameBacklogApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
