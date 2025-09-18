package com.moashraf.feature_sdui.di

import com.moashraf.feature_sdui.SduiRepositoryExt
import com.moashraf.feature_sdui.cache.EnvelopeDao
import com.moashraf.network.repository.SduiRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FeatureModule {
    @Provides
    @Singleton
    fun provideRepositoryExt(base: SduiRepository, dao: EnvelopeDao, json: Json): SduiRepositoryExt =
        SduiRepositoryExt(base, dao, json)
} 