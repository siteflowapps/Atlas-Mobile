package com.siteflow.atlas.di

// import com.siteflow.atlas.di.campaignModule
// import com.siteflow.atlas.di.installationModule
import com.siteflow.atlas.approver.di.approverModule
import com.siteflow.atlas.budget.di.budgetModule
import com.siteflow.atlas.dashboard.di.dashboardModule
import com.siteflow.atlas.finance.di.financeModule
import com.siteflow.atlas.files.di.filesModule
import com.siteflow.atlas.invoices.di.invoiceModule
import com.siteflow.atlas.jobs.di.jobsModule
import com.siteflow.atlas.login.di.loginModule
import com.siteflow.atlas.negotiation.di.negotiationModule
import com.siteflow.atlas.notifications.di.notificationModule
import com.siteflow.atlas.profile.di.profileModule
import com.siteflow.atlas.prs.di.prsModule
import com.siteflow.atlas.raisepr.di.raisePrModule
import com.siteflow.atlas.reference.di.referenceModule
import com.siteflow.atlas.vendor.di.vendorModule
// import com.siteflow.atlas.di.recceModule

val appModules = listOf(
    coroutineModule,
    viewModelModule,
    loginModule,
    dashboardModule,
    budgetModule,
    jobsModule,
    prsModule,
    notificationModule,
    profileModule,
    referenceModule,
    raisePrModule,
    filesModule,
    vendorModule,
    invoiceModule,
    approverModule,
    financeModule,
    negotiationModule,
//    campaignModule,
//    recceModule,
//    installationModule,
//    profileModule,
    networkModule
)
