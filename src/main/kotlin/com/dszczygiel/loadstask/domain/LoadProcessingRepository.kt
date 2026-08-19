package com.dszczygiel.loadstask.domain

interface LoadProcessingRepository {

    suspend fun loadProcessed(loadId: String, customerId: String): Boolean

    suspend fun recordProcessedLoad(loadId: String, customerId: String)
}
