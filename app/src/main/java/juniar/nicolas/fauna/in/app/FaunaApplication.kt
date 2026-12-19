package juniar.nicolas.fauna.`in`.app

import android.app.Application
import juniar.nicolas.fauna.`in`.app.di.AppContainer

class FaunaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
