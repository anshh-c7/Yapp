package com.yapp.app

import android.app.Application
import com.yapp.app.domain.repository.LogoRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class YappApplication : Application() {

    @Inject
    lateinit var logoRepository: LogoRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            logoRepository.reconcile()
        }
    }
}
