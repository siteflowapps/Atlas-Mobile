package com.siteflow.atlas.reference.data.dto

import com.siteflow.atlas.reference.domain.model.Activity
import com.siteflow.atlas.reference.domain.model.Brand
import com.siteflow.atlas.reference.domain.model.BrandManager
import com.siteflow.atlas.reference.domain.model.Category
import com.siteflow.atlas.reference.domain.model.Location
import com.siteflow.atlas.reference.domain.model.Vendor
import kotlinx.serialization.Serializable

@Serializable
data class CategoryListResponseDto(
    val success: Boolean = false,
    val data: List<CategoryDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class CategoryDto(val id: String = "", val code: String = "", val name: String = "")

@Serializable
data class BrandListResponseDto(
    val success: Boolean = false,
    val data: List<BrandDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class BrandDto(
    val id: String = "",
    val name: String = "",
    val category: CategoryDto? = null,
)

@Serializable
data class VendorListResponseDto(
    val success: Boolean = false,
    val data: List<VendorDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class VendorDto(
    val id: String = "",
    val name: String = "",
    val sapCode: String? = null,
    val categoryIds: List<String> = emptyList(),
)

@Serializable
data class ActivityListResponseDto(
    val success: Boolean = false,
    val data: List<ActivityDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class ActivityDto(
    val id: String = "",
    val budgetType: String = "",
    val nature: String = "",
)

@Serializable
data class LocationListResponseDto(
    val success: Boolean = false,
    val data: List<LocationDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class LocationDto(
    val id: String = "",
    val region: String = "",
    val state: String = "",
    val city: String = "",
    val pincode: String = "",
)

@Serializable
data class BrandManagerListResponseDto(
    val success: Boolean = false,
    val data: List<BrandManagerDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class BrandManagerDto(
    val id: String = "",
    val name: String = "",
    val email: String? = null,
    val budgetTypes: List<String> = emptyList(),
)

fun BrandManagerDto.toDomain() = BrandManager(id = id, name = name, email = email, budgetTypes = budgetTypes)

fun CategoryDto.toDomain() = Category(id = id, name = name)
fun BrandDto.toDomain() = Brand(id = id, name = name, categoryId = category?.id.orEmpty())
fun VendorDto.toDomain() = Vendor(id = id, name = name, sapCode = sapCode, categoryIds = categoryIds)
fun ActivityDto.toDomain() = Activity(id = id, budgetType = budgetType, nature = nature)
fun LocationDto.toDomain() = Location(id = id, region = region, state = state, city = city)
