package com.virginactive.core.data.repository

import com.virginactive.core.model.ManifestBlock

interface HomeRepository {
    suspend fun getHomeManifest(): Result<List<ManifestBlock>>
}
