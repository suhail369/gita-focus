package gita.pause.app

import android.app.Application
import gita.pause.watcher.WatcherHost

class PauseApplication : Application(), WatcherHost {

    lateinit var graph: AppGraph
        private set

    override val memory get() = graph.memory
    override val pauseControl get() = graph.pauseControl
    override val passes get() = graph.pauseControl.passes
    override val clock get() = graph.clock

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(context = this, host = this)
    }
}
