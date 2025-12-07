package com.example.lab_week_13

import android.app.Application
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.lab_week_13.api.MovieService
import com.example.lab_week_13.database.MovieDatabase
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class MovieApplication : Application() {
    lateinit var movieRepository: MovieRepository

    override fun onCreate() {
        super.onCreate()

        // 1. Setup Retrofit (API)
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        val movieService = retrofit.create(MovieService::class.java)

        // 2. Setup Database (Room)
        val movieDatabase = MovieDatabase.getInstance(applicationContext)

        // 3. Setup Repository
        movieRepository = MovieRepository(movieService, movieDatabase)

        // ==========================================
        // TAMBAHAN KODE WORK MANAGER (PART 3)
        // ==========================================

        // Tentukan syarat: Harus ada internet (CONNECTED)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Buat request kerjaan: Jalan setiap 1 jam
        val workRequest = PeriodicWorkRequest.Builder(
            MovieWorker::class.java, // Pastikan class MovieWorker sudah dibuat
            1,
            TimeUnit.HOURS
        ).setConstraints(constraints)
            .addTag("movie-work")
            .build()

        // Jadwalkan kerjaan ke sistem
        WorkManager.getInstance(applicationContext).enqueue(workRequest)
    }
}