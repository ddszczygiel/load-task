package com.dszczygiel.loadstask.domain

import com.dszczygiel.loadstask.domain.model.LoadLimits

interface LoadLimisProvider {

    suspend fun getLoadLimits(): LoadLimits
}