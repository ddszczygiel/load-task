package com.dszczygiel.loadstask.app

import com.dszczygiel.loadstask.domain.LoadLimisProvider
import com.dszczygiel.loadstask.domain.model.LoadLimits
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(
    PaymentProperties::class,
)
class PaymentsConfiguration {

    @Bean
    fun loadLimitsProvider(paymentProperties: PaymentProperties): LoadLimisProvider =
        object : LoadLimisProvider {
            override suspend fun getLoadLimits(): LoadLimits =
                LoadLimits(
                    dailyMaxLoadsCount = paymentProperties.dailyMaxLoadsCount,
                    dailyMaximumLoadAmount = paymentProperties.dailyMaximumLoadAmount,
                    weeklyMaximumLoadAmount = paymentProperties.weeklyMaximumLoadAmount,
                )
        }
}
