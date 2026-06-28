package com.virginactive.core.data.repository

import com.virginactive.core.data.mapper.toDomain
import com.virginactive.core.model.ManifestBlock
import com.virginactive.core.network.VirginActiveApiService
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val apiService: VirginActiveApiService,
) : HomeRepository {

    override suspend fun getHomeManifest(): Result<List<ManifestBlock>> =
        runCatching {
            apiService.getHomeManifest().blocks.map { it.toDomain() }
        }
}
