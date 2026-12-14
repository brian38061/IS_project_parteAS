package com.brian.is_project_v100.data

import com.brian.is_project_v100.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Se define en app/build.gradle.kts (por omisión localhost con `adb reverse`, o la IP de la PC en local.properties).
    private val BASE_URL = BuildConfig.BASE_URL

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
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
