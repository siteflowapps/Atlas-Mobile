package com.siteflow.atlas.budget.di

import com.siteflow.atlas.budget.data.BudgetApi
import com.siteflow.atlas.budget.data.BudgetRepository
import com.siteflow.atlas.budget.domain.BudgetViewModel
import org.koin.dsl.module

val budgetModule = module {
    single { BudgetApi(get()) }
    single { BudgetRepository(api = get()) }
    factory { BudgetViewModel(scope = get(), repository = get()) }
}
