package com.echolens.app.di

import android.content.Context
import androidx.room.Room
import com.echolens.app.data.local.db.EchoDao
import com.echolens.app.data.local.db.EchoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideEchoDatabase(@ApplicationContext context: Context): EchoDatabase =
        Room.databaseBuilder(context, EchoDatabase::class.java, EchoDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideEchoDao(database: EchoDatabase): EchoDao = database.echoDao()
}
