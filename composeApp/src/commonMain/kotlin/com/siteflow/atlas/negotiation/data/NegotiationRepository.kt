package com.siteflow.atlas.negotiation.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.jobs.data.JobRepository
import com.siteflow.atlas.jobs.domain.model.JobDetail
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Backs the negotiation queue. `/negotiations` returns only job refs, so each is
 * hydrated in parallel via the shared jobs feature ([JobRepository]); refs that
 * fail to load are dropped rather than failing the whole list.
 */
class NegotiationRepository(
    private val api: NegotiationApi,
    private val jobRepository: JobRepository,
) {

    suspend fun getNegotiationJobs(): NetworkResult<List<JobDetail>, ApiError> = coroutineScope {
        when (val refs = api.getNegotiations()) {
            is NetworkResult.Error -> refs
            is NetworkResult.Success -> {
                val dto = refs.data
                if (!dto.success) {
                    NetworkResult.Error(ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC))
                } else {
                    val jobs = dto.data
                        .map { ref -> async { jobRepository.getJobDetail(ref) } }
                        .awaitAll()
                        .mapNotNull { (it as? NetworkResult.Success)?.data }
                    NetworkResult.Success(jobs)
                }
            }
        }
    }

    /** Approve the negotiated quote — final amount, required note, and optional supporting file IDs. */
    suspend fun approve(ref: String, negotiatedAmount: Double?, negotiationNote: String?, fileIds: List<String>): NetworkResult<Unit, ApiError> =
        api.approve(ref, negotiatedAmount, negotiationNote, fileIds).unwrap()

    /** Reject the negotiation with a reason. */
    suspend fun reject(ref: String, reason: String): NetworkResult<Unit, ApiError> =
        api.reject(ref, reason).unwrap()

    /** Request clarification / a revised quote from the vendor. */
    suspend fun clarify(ref: String, message: String): NetworkResult<Unit, ApiError> =
        api.clarify(ref, message).unwrap()

    private fun NetworkResult<com.siteflow.atlas.negotiation.data.dto.NegotiationActionResponseDto, ApiError>.unwrap(): NetworkResult<Unit, ApiError> =
        when (this) {
            is NetworkResult.Error -> this
            is NetworkResult.Success ->
                if (data.success) NetworkResult.Success(Unit)
                else NetworkResult.Error(ApiError(-1, data.error ?: data.errorCode ?: AppStrings.ERROR_GENERIC))
        }
}
