package com.yapp.app.data.fake

import com.yapp.app.domain.repository.ActivityRepository
import com.yapp.app.domain.repository.AuthRepository
import com.yapp.app.domain.repository.ForwardingManager
import com.yapp.app.domain.repository.LogoRepository
import com.yapp.app.domain.repository.ScenarioRepository
import com.yapp.app.domain.repository.TestCallRepository
import com.yapp.app.domain.repository.VoiceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FakeDataModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FakeAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindScenarioRepository(impl: FakeScenarioRepository): ScenarioRepository

    @Binds
    @Singleton
    abstract fun bindForwardingManager(impl: FakeForwardingManager): ForwardingManager

    @Binds
    @Singleton
    abstract fun bindActivityRepository(impl: FakeActivityRepository): ActivityRepository

    @Binds
    @Singleton
    abstract fun bindVoiceRepository(impl: FakeVoiceRepository): VoiceRepository

    @Binds
    @Singleton
    abstract fun bindTestCallRepository(impl: FakeTestCallRepository): TestCallRepository

    @Binds
    @Singleton
    abstract fun bindLogoRepository(impl: LogoRepositoryImpl): LogoRepository
}
