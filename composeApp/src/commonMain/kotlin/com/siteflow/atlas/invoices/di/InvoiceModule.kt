package com.siteflow.atlas.invoices.di

import com.siteflow.atlas.invoices.data.InvoiceApi
import com.siteflow.atlas.invoices.data.InvoiceRepository
import com.siteflow.atlas.invoices.domain.InvoiceDetailViewModel
import com.siteflow.atlas.invoices.domain.InvoiceListViewModel
import org.koin.dsl.module

val invoiceModule = module {
    single { InvoiceApi(get()) }
    single { InvoiceRepository(api = get()) }
    factory { InvoiceListViewModel(scope = get(), repository = get()) }
    factory { InvoiceDetailViewModel(scope = get(), repository = get()) }
}
