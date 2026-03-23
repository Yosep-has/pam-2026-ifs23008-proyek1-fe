package org.delcom.pam_proyek1_ifs23008.module

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_proyek1_ifs23008.prefs.AuthTokenPref
import org.delcom.pam_proyek1_ifs23008.prefs.ThemePref
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PrefModule {

    @Provides
    @Singleton
    fun provideAuthTokenPref(@ApplicationContext context: Context): AuthTokenPref {
        return AuthTokenPref(context)
    }

    @Provides
    @Singleton
    fun provideThemePref(@ApplicationContext context: Context): ThemePref {
        return ThemePref(context)
    }
}