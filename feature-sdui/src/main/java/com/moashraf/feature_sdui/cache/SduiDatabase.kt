package com.moashraf.feature_sdui.cache

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [EnvelopeEntity::class], version = 1, exportSchema = false)
abstract class SduiDatabase : RoomDatabase() {
    abstract fun envelopeDao(): EnvelopeDao
}

@Module
@InstallIn(SingletonComponent::class)
object CacheModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext context: Context): SduiDatabase =
        Room.databaseBuilder(context, SduiDatabase::class.java, "sdui.db").build()

    @Provides @Singleton
    fun provideEnvelopeDao(db: SduiDatabase): EnvelopeDao = db.envelopeDao()
} 