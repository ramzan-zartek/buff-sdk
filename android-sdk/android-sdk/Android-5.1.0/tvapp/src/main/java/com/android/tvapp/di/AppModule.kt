package com.android.tvapp.di

import com.android.tvapp.ui.streamlist.StreamListViewModel
import com.android.tvapp.utils.StreamUITransformer
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val commonModule = module {
    single {
        StreamUITransformer()
    }
}

val viewModelModule = module {
    viewModel {
        StreamListViewModel(
            get()
        )
    }
}

val appModules = listOf(commonModule, viewModelModule)
