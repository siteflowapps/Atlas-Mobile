package com.siteflow.atlas.raisepr.domain

import com.siteflow.atlas.budget.data.BudgetRepository
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.raisepr.data.RaisePrRepository
import com.siteflow.atlas.raisepr.data.dto.CreateJobRequest
import com.siteflow.atlas.reference.data.ReferenceRepository
import com.siteflow.atlas.reference.domain.model.Activity
import com.siteflow.atlas.reference.domain.model.Brand
import com.siteflow.atlas.reference.domain.model.BrandManager
import com.siteflow.atlas.reference.domain.model.Category
import com.siteflow.atlas.reference.domain.model.Location
import com.siteflow.atlas.reference.domain.model.Vendor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The three job types the backend accepts. */
enum class JobTypeOption(val apiKey: String, val label: String) {
    NON_ARC("NON_ARC", "Non-ARC"),
    ARC("ARC", "ARC"),
    AGREEMENT("AGREEMENT", "Agreement"),
}

data class RaisePrForm(
    val categoryId: String = "",
    val brandId: String = "",
    val brandManagerId: String = "",
    val activityId: String = "",
    val jobName: String = "",
    val jobDescription: String = "",
    val jobType: JobTypeOption = JobTypeOption.NON_ARC,
    val vendorId: String = "",
    val locationIds: Set<String> = emptySet(),
)

data class RaisePrState(
    val isLoadingRef: Boolean = true,
    val refError: String? = null,
    val categories: List<Category> = emptyList(),
    val brands: List<Brand> = emptyList(),
    val vendors: List<Vendor> = emptyList(),
    val activities: List<Activity> = emptyList(),
    val locations: List<Location> = emptyList(),
    val brandManagers: List<BrandManager> = emptyList(),
    val isLoadingManagers: Boolean = false,
    val availableByBudgetType: Map<String, Long> = emptyMap(),
    val locationQuery: String = "",
    val step: Int = 1,
    val form: RaisePrForm = RaisePrForm(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val createdJobRef: String? = null,
) {
    val totalSteps: Int get() = 2

    /** Step 1 — job details — is complete enough to advance. */
    val step1Valid: Boolean
        get() = form.categoryId.isNotBlank() && form.brandId.isNotBlank() &&
            form.brandManagerId.isNotBlank() && form.activityId.isNotBlank() &&
            form.jobName.isNotBlank() && form.jobDescription.isNotBlank()

    /** Step 2 — vendor + locations. */
    val step2Valid: Boolean get() = form.vendorId.isNotBlank() && form.locationIds.isNotEmpty()

    val brandsForCategory: List<Brand>
        get() = if (form.categoryId.isBlank()) emptyList() else brands.filter { it.categoryId == form.categoryId }

    /** Vendors mapped to the chosen category (backend rejects unmapped vendors). */
    val vendorsForCategory: List<Vendor>
        get() = if (form.categoryId.isBlank()) emptyList() else vendors.filter { form.categoryId in it.categoryIds }

    val selectedActivity: Activity? get() = activities.firstOrNull { it.id == form.activityId }

    /** Available balance for the selected activity's budget type (ATL/BTL). */
    val selectedBudgetType: String? get() = selectedActivity?.budgetType
    val selectedBudgetAvailable: Long? get() = selectedBudgetType?.let { availableByBudgetType[it] }

    val filteredLocations: List<Location>
        get() = if (locationQuery.isBlank()) locations
        else locations.filter { it.label.contains(locationQuery.trim(), ignoreCase = true) }

    val canSubmit: Boolean
        get() = form.categoryId.isNotBlank() && form.brandId.isNotBlank() &&
            form.brandManagerId.isNotBlank() && form.activityId.isNotBlank() &&
            form.jobName.isNotBlank() && form.jobDescription.isNotBlank() &&
            form.vendorId.isNotBlank() && form.locationIds.isNotEmpty()
}

class RaisePrViewModel(
    private val scope: CoroutineScope,
    private val referenceRepository: ReferenceRepository,
    private val budgetRepository: BudgetRepository,
    private val raisePrRepository: RaisePrRepository,
) {

    private val _state = MutableStateFlow(RaisePrState())
    val state = _state.asStateFlow()

    private var started = false

    fun start() {
        if (started) return
        started = true
        loadReference()
    }

    fun loadReference() {
        scope.launch {
            _state.update { it.copy(isLoadingRef = true, refError = null) }
            val cats = async { referenceRepository.getCategories() }
            val brs = async { referenceRepository.getBrands() }
            val vens = async { referenceRepository.getVendors() }
            val acts = async { referenceRepository.getActivities() }
            val locs = async { referenceRepository.getLocations() }
            val wallet = async { budgetRepository.getWallet() }

            val categories = (cats.await() as? NetworkResult.Success)?.data
            val brands = (brs.await() as? NetworkResult.Success)?.data
            val vendors = (vens.await() as? NetworkResult.Success)?.data
            val activities = (acts.await() as? NetworkResult.Success)?.data
            val locations = (locs.await() as? NetworkResult.Success)?.data
            val byType = (wallet.await() as? NetworkResult.Success)?.data?.availableByBudgetType ?: emptyMap()

            if (categories == null || brands == null || vendors == null || activities == null || locations == null) {
                _state.update { it.copy(isLoadingRef = false, refError = AppStrings.ERROR_GENERIC) }
            } else {
                _state.update {
                    it.copy(
                        isLoadingRef = false,
                        categories = categories,
                        brands = brands,
                        vendors = vendors,
                        activities = activities,
                        locations = locations,
                        availableByBudgetType = byType,
                    )
                }
            }
        }
    }

    // Changing category resets brand, brand manager and vendor (all category-scoped).
    fun onCategory(id: String) = _state.update {
        it.copy(
            form = it.form.copy(categoryId = id, brandId = "", brandManagerId = "", vendorId = ""),
            brandManagers = emptyList(),
        )
    }

    fun onBrand(id: String) {
        _state.update {
            it.copy(form = it.form.copy(brandId = id, brandManagerId = ""), brandManagers = emptyList(), isLoadingManagers = true)
        }
        scope.launch {
            val managers = (referenceRepository.getBrandManagers(id) as? NetworkResult.Success)?.data ?: emptyList()
            _state.update {
                // auto-select if only one BM
                val auto = if (managers.size == 1) managers.first().id else it.form.brandManagerId
                it.copy(brandManagers = managers, isLoadingManagers = false, form = it.form.copy(brandManagerId = auto))
            }
        }
    }

    fun goNext() = _state.update { if (it.step1Valid) it.copy(step = 2, submitError = null) else it }
    fun goBack() = _state.update { it.copy(step = 1, submitError = null) }

    fun onBrandManager(id: String) = _state.update { it.copy(form = it.form.copy(brandManagerId = id)) }
    fun onActivity(id: String) = _state.update { it.copy(form = it.form.copy(activityId = id)) }
    fun onJobName(v: String) = _state.update { it.copy(form = it.form.copy(jobName = v)) }
    fun onJobDescription(v: String) = _state.update { it.copy(form = it.form.copy(jobDescription = v)) }
    fun onJobType(t: JobTypeOption) = _state.update { it.copy(form = it.form.copy(jobType = t)) }
    fun onVendor(id: String) = _state.update { it.copy(form = it.form.copy(vendorId = id)) }
    fun onLocationQuery(q: String) = _state.update { it.copy(locationQuery = q) }
    fun onToggleLocation(id: String) = _state.update {
        val sel = it.form.locationIds.toMutableSet().apply { if (!add(id)) remove(id) }
        it.copy(form = it.form.copy(locationIds = sel))
    }

    fun submit() {
        val s = _state.value
        val activity = s.selectedActivity
        if (!s.canSubmit || activity == null) return
        scope.launch {
            _state.update { it.copy(isSubmitting = true, submitError = null) }
            val req = CreateJobRequest(
                jobName = s.form.jobName.trim(),
                jobDescription = s.form.jobDescription.trim(),
                categoryId = s.form.categoryId,
                brandId = s.form.brandId,
                budgetType = activity.budgetType,
                activityId = activity.id,
                activityLabel = activity.label,
                vendorId = s.form.vendorId,
                brandManagerId = s.form.brandManagerId,
                locationIds = s.form.locationIds.toList(),
                jobType = s.form.jobType.apiKey,
            )
            when (val r = raisePrRepository.createJob(req)) {
                is NetworkResult.Success -> _state.update { it.copy(isSubmitting = false, createdJobRef = r.data) }
                is NetworkResult.Error -> _state.update { it.copy(isSubmitting = false, submitError = r.error.message) }
            }
        }
    }
}
