package com.example.di

import com.example.data.SessionRepositoryImp
import com.example.data.detector.MotionDetectorImp
import com.example.data.detector.NoiseDetectorImp
import com.example.data.network.RestClient
import com.example.data.notifier.DistractionNotifierImp
import com.example.domain.detector.MotionDetector
import com.example.domain.detector.NoiseDetector
import com.example.domain.notifier.DistractionNotifier
import com.example.domain.repository.SessionRepository
import com.example.data.network.FakeInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class DiModule {

    @Binds
    abstract fun provideSessionRepository(
        sessionRepositoryImp: SessionRepositoryImp
    ): SessionRepository

    @Binds
    abstract fun provideNoiseDetector(
        noiseDetectorImp: NoiseDetectorImp
    ): NoiseDetector

    @Binds
    abstract fun provideMotionDetector(
        motionDetectorImp: MotionDetectorImp
    ): MotionDetector

    @Binds
    abstract fun provideDistractionNotifier(
        distractionNotifier: DistractionNotifierImp
    ): DistractionNotifier

    companion object {
        @Provides
        @Singleton
        fun provideRestClient(): RestClient {
            val client = OkHttpClient.Builder()
                .addInterceptor(FakeInterceptor())
                .build()

            return Retrofit.Builder()
                .baseUrl("https://mybackend.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RestClient::class.java)
        }
    }
}