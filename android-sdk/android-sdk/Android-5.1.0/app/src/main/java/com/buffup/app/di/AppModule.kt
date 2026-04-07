package com.buffup.app.di

import android.content.Context
import android.content.SharedPreferences
import com.buffup.app.BuildConfig
import com.buffup.app.data.SettingsRestService
import com.buffup.app.model.SettingsRepository
import com.buffup.app.model.SettingsRepositoryImpl
import com.buffup.app.ui.clientlist.ClientListViewModel
import com.buffup.app.ui.splashactivity.SplashViewModel
import com.buffup.app.ui.streamactivity.streamlist.StreamListViewModel
import com.buffup.app.ui.videolist.VideoListViewModel
import com.buffup.app.utils.StreamUITransformer
import com.google.gson.Gson
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidApplication
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val commonModule = module {

    single {
        StreamUITransformer()
    }

    single<SharedPreferences> {
        androidApplication().getSharedPreferences("BuffRedApp${BuildConfig.FLAVOR}SharedPreferences", Context.MODE_PRIVATE)
    }

    single<SettingsRepository> {
        SettingsRepositoryImpl(get(), get())
    }
}

val viewModelModule = module {

    viewModel {
        SplashViewModel()
    }

    viewModel {
        StreamListViewModel(
            get()
        )
    }

    viewModel {
        VideoListViewModel(get())
    }

    viewModel {
        ClientListViewModel(get())
    }
}

val networkModule = module {
    single {
        OkHttpClient.Builder().build()
    }

    single {
        Retrofit.Builder()
            .client(get())
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .baseUrl("https://buffup-public.prod.buffup.net").build()
    }
}

val dataModule = module {
    single {
        get<Retrofit>().create(SettingsRestService::class.java)
    }
}

val appModules = listOf(commonModule, viewModelModule, networkModule, dataModule)
