package com.siteflow.atlas.files.di

import com.siteflow.atlas.files.data.FileUploadApi
import com.siteflow.atlas.files.data.FileUploadRepository
import org.koin.dsl.module

/** Shared file-upload DI — the multipart `POST /files/upload` client. */
val filesModule = module {
    single { FileUploadApi(get()) }
    single { FileUploadRepository(api = get()) }
}
