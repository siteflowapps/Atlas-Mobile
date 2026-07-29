package com.siteflow.atlas.reference.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.reference.data.dto.toDomain
import com.siteflow.atlas.reference.domain.model.Activity
import com.siteflow.atlas.reference.domain.model.Brand
import com.siteflow.atlas.reference.domain.model.BrandManager
import com.siteflow.atlas.reference.domain.model.Category
import com.siteflow.atlas.reference.domain.model.Location
import com.siteflow.atlas.reference.domain.model.Vendor

class ReferenceRepository(private val api: ReferenceApi) {

    suspend fun getCategories(): NetworkResult<List<Category>, ApiError> =
        when (val r = api.getCategories()) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    suspend fun getBrandManagers(brandId: String): NetworkResult<List<BrandManager>, ApiError> =
        when (val r = api.getBrandManagers(brandId)) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    suspend fun getBrands(): NetworkResult<List<Brand>, ApiError> =
        when (val r = api.getBrands()) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    suspend fun getVendors(): NetworkResult<List<Vendor>, ApiError> =
        when (val r = api.getVendors()) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    suspend fun getActivities(): NetworkResult<List<Activity>, ApiError> =
        when (val r = api.getActivities()) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    suspend fun getLocations(): NetworkResult<List<Location>, ApiError> =
        when (val r = api.getLocations()) {
            is NetworkResult.Error -> r
            is NetworkResult.Success ->
                if (!r.data.success || r.data.data == null) err(r.data.error, r.data.errorCode)
                else NetworkResult.Success(r.data.data.map { it.toDomain() })
        }

    private fun err(msg: String?, code: String?): NetworkResult.Error<ApiError> =
        NetworkResult.Error(ApiError(-1, msg ?: code ?: AppStrings.ERROR_GENERIC))
}
