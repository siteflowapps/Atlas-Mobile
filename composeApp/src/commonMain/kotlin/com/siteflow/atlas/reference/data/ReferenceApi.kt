package com.siteflow.atlas.reference.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.reference.data.dto.ActivityListResponseDto
import com.siteflow.atlas.reference.data.dto.BrandListResponseDto
import com.siteflow.atlas.reference.data.dto.BrandManagerListResponseDto
import com.siteflow.atlas.reference.data.dto.CategoryListResponseDto
import com.siteflow.atlas.reference.data.dto.LocationListResponseDto
import com.siteflow.atlas.reference.data.dto.VendorListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class ReferenceApi(private val client: HttpClient) {

    suspend fun getCategories(): NetworkResult<CategoryListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.CATEGORIES) })

    suspend fun getBrands(): NetworkResult<BrandListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.BRANDS) })

    suspend fun getBrandManagers(brandId: String): NetworkResult<BrandManagerListResponseDto, ApiError> =
        safeRequest(block = {
            client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.BRANDS + "/" + brandId + AppConstants.Endpoints.BRAND_MANAGERS_SUFFIX)
        })

    suspend fun getVendors(): NetworkResult<VendorListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.VENDORS) })

    suspend fun getActivities(): NetworkResult<ActivityListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.ACTIVITIES) })

    suspend fun getLocations(): NetworkResult<LocationListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.LOCATIONS) })
}
