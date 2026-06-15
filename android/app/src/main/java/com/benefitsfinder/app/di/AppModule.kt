package com.benefitsfinder.app.di

import com.benefitsfinder.app.BuildConfig
import com.benefitsfinder.app.data.BenefitsApi
import com.benefitsfinder.app.data.UserIdentity
import com.benefitsfinder.app.data.UserSyncApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideUserIdInterceptor(userIdentity: UserIdentity): Interceptor {
        return Interceptor { chain ->
            val userId = runBlocking { userIdentity.ensureUserId() }
            val request = chain.request().newBuilder()
                .header("X-User-Id", userId)
                .build()
            chain.proceed(request)
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(userIdInterceptor: Interceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(userIdInterceptor)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(moshi: Moshi, okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideBenefitsApi(retrofit: Retrofit): BenefitsApi {
        return retrofit.create(BenefitsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserSyncApi(retrofit: Retrofit): UserSyncApi {
        return retrofit.create(UserSyncApi::class.java)
    }
}
