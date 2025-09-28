package com.example.weatherbasic.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton


//tạo custom annotation để phân biệt dependency cùng kiểu
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppScope

//sử dụng cho các tác vụ IO dài hơi muốn chạy tiếp cả khi Fragment/ViewModel bị huỷ
@Module
@InstallIn(SingletonComponent::class)
object AppCoroutineModule {
    //gán annomation để phân biệt nếu có nhiều CoroutineScope
    @AppScope
    @Provides
    @Singleton
    fun provideAppCoroutineScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
}