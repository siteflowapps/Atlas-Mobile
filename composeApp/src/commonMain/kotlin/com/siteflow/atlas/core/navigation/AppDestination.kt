package com.siteflow.atlas.core.navigation

sealed class AppDestination(val route: String) {

    object Login : AppDestination("login")
    object SelectCampaign : AppDestination("select-campaign")
    object Recce : AppDestination("recce")
    object Installation : AppDestination("installation")
    object Profile : AppDestination("profile")
    object Notifications : AppDestination("notifications")

    // ── Home (ME) bottom-nav destinations ─────────────────
    object Home : AppDestination("home")
    object Jobs : AppDestination("jobs")
    object RaisePr : AppDestination("raise-pr")
    object MyPrs : AppDestination("my-prs")
    object PoTracker : AppDestination("po-tracker")
    object Budget : AppDestination("budget")

    // ── Vendor portal destinations ────────────────────────
    object VendorInbox : AppDestination("vendor-inbox")
    object VendorPrs : AppDestination("vendor-prs")

    // ── Brand Manager portal destinations ─────────────────
    object BrandApprovals : AppDestination("brand-approvals")
    object BrandPrs : AppDestination("brand-prs")
    object BrandDashboard : AppDestination("brand-dashboard")
    object BrandInvoices : AppDestination("brand-invoices")

    // ── Category Lead portal destinations ─────────────────
    object CatApprovals : AppDestination("cat-approvals")
    object CatPrs : AppDestination("cat-prs")
    object CatDashboard : AppDestination("cat-dashboard")

    // ── PO Creation portal destinations ───────────────────
    object PoQueue : AppDestination("po-queue")

    // ── Finance portal destinations ───────────────────────
    object FinDashboard : AppDestination("finance-dashboard")
    object FinRelease : AppDestination("finance-po-release")
    object FinInvoices : AppDestination("finance-invoices")

    // ── Procurement portal destinations ───────────────────
    object ProcRelease : AppDestination("procurement-po-release")

    // ── Procurement Negotiation portal destinations ───────
    object NegJobs : AppDestination("negotiation-jobs")

    /** Invoice tracking detail — `invoiceId` passed on tap. */
    object InvoiceDetail : AppDestination("invoice-detail/{invoiceId}") {
        const val ARG = "invoiceId"
        const val PREFIX = "invoice-detail/"
        fun route(id: String) = "$PREFIX$id"
    }

    /** Vendor quote submission for a job — `jobRef` passed on tap. */
    object SubmitQuote : AppDestination("submit-quote/{jobRef}") {
        const val ARG = "jobRef"
        const val PREFIX = "submit-quote/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    /** Vendor invoice/proof submission for a released PR — `prRef` passed on tap. */
    object SubmitInvoice : AppDestination("submit-invoice/{prRef}") {
        const val ARG = "prRef"
        const val PREFIX = "submit-invoice/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    /** PR / PO detail — `prRef` (e.g. "PR-2026-00008") passed on tap. */
    object PrDetail : AppDestination("pr-detail/{prRef}") {
        const val ARG = "prRef"
        const val PREFIX = "pr-detail/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    /** Job detail — `jobRef` (e.g. "JOB-2026-00016") passed on tap. */
    object JobDetail : AppDestination("job-detail/{jobRef}") {
        const val ARG = "jobRef"
        const val PREFIX = "job-detail/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    object AddRecce : AppDestination("recce/add")
    object AddInstallation : AppDestination("installation/add")
    object InstallationReport : AppDestination("installation/report")
    object EditRecceImage : AppDestination("recce/image/edit")

}
