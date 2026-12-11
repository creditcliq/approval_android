package com.creditchek.approval_android.core.network

import android.os.Environment
import com.creditchek.approval_android.core.session.ApprovalEnv
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


object RetrofitClient {

    private fun createOkHttpClient(
        isDebug: Boolean = true,
        readTimeoutSeconds: Long = ApiConstants.READ_TIMEOUT_SECONDS,
        writeTimeoutSeconds: Long = ApiConstants.WRITE_TIMEOUT_SECONDS
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (isDebug) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .connectTimeout(ApiConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(writeTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    fun createRetrofit(environment: ApprovalEnv = ApprovalEnv.PRODUCTION): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.getBaseUrl(environment))
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }


    fun <T> createService(serviceClass: Class<T>, environment: ApprovalEnv = ApprovalEnv.PRODUCTION): T {
        return createRetrofit(environment).create(serviceClass)
    }

    /** Same as [createService], with longer read/write timeouts for slow requests. */
    fun <T> createService(serviceClass: Class<T>, environment: ApprovalEnv, timeoutSeconds: Long): T {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.getBaseUrl(environment))
            .client(
                createOkHttpClient(
                    readTimeoutSeconds = timeoutSeconds,
                    writeTimeoutSeconds = timeoutSeconds
                )
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(serviceClass)
    }
}