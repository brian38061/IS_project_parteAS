package com.brian.is_project_v100.data

import com.brian.is_project_v100.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Servidor compartido con el portal, configurable en Gradle.
    private val BASE_URL = BuildConfig.BASE_URL

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val original = chain.request().newBuilder().header("Accept", "application/json").build()
                val token = SesionGuardada.token
                // Si hay sesión, el token viaja en todas las peticiones (salvo que la API ya lo ponga).
                val peticion = if (token != null && original.header("Authorization") == null) {
                    original.newBuilder().header("Authorization", "Bearer $token").build()
                } else {
                    original
                }
                val respuesta = chain.proceed(peticion)
                // 401 con token = la sesión ya no sirve (venció o se cerró): se borra y la app vuelve al login.
                val tokenUsado = peticion.header("Authorization")?.removePrefix("Bearer ")
                if (respuesta.code == 401 && tokenUsado != null) {
                    SesionGuardada.tokenRechazado(tokenUsado)
                }
                respuesta
            }
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
}
