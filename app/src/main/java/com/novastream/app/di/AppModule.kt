package com.novastream.app.di

import android.content.Context
import com.novastream.app.BuildConfig
import com.novastream.app.data.library.LibraryDao
import com.novastream.app.data.library.LibraryDatabase
import com.novastream.app.data.tmdb.TmdbRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideTmdbRepository(): TmdbRepository =
        TmdbRepository.create(BuildConfig.TMDB_READ_ACCESS_TOKEN)

    @Provides @Singleton
    fun provideLibraryDatabase(@ApplicationContext context: Context): LibraryDatabase =
        LibraryDatabase.get(context)

    @Provides
    fun provideLibraryDao(db: LibraryDatabase): LibraryDao = db.libraryDao()
}
