package com.siteflow.atlas.vendor.di

import com.siteflow.atlas.vendor.data.VendorInvoiceApi
import com.siteflow.atlas.vendor.data.VendorInvoiceRepository
import com.siteflow.atlas.vendor.data.VendorQuoteApi
import com.siteflow.atlas.vendor.data.VendorQuoteRepository
import com.siteflow.atlas.vendor.domain.VendorInboxViewModel
import com.siteflow.atlas.vendor.domain.VendorInvoiceViewModel
import com.siteflow.atlas.vendor.domain.VendorQuoteViewModel
import org.koin.dsl.module

/**
 * Vendor portal DI. The inbox reuses [com.siteflow.atlas.jobs.data.JobRepository]
 * (jobsModule); the quote form reuses [com.siteflow.atlas.files.data.FileUploadRepository]
 * (filesModule) for uploads.
 */
val vendorModule = module {
    factory { VendorInboxViewModel(scope = get(), repository = get()) }

    single { VendorQuoteApi(get()) }
    single { VendorQuoteRepository(api = get()) }
    factory {
        VendorQuoteViewModel(
            scope = get(),
            uploadRepository = get(),
            quoteRepository = get(),
        )
    }

    single { VendorInvoiceApi(get()) }
    single { VendorInvoiceRepository(api = get()) }
    factory {
        VendorInvoiceViewModel(
            scope = get(),
            uploadRepository = get(),
            invoiceRepository = get(),
        )
    }
}
