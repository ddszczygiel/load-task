package com.dszczygiel.loadstask.api

import arrow.core.raise.catch
import com.dszczygiel.loadstask.domain.PaymentService
import com.dszczygiel.loadstask.domain.model.LoadFundsDto
import com.dszczygiel.loadstask.domain.model.LoadStatus
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.io.BufferedReader

@Component
class FileEventProcessor(
    private val paymentService: PaymentService,
    private val objectMapper: ObjectMapper = jacksonObjectMapper(),
) {

    private val log = LoggerFactory.getLogger(FileEventProcessor::class.java)

    suspend fun processFile(input: BufferedReader, output: Appendable) {
        for (line in input.lineSequence()) {
            if (line.isBlank()) continue
            processLine(line, output)
        }
    }

    private suspend fun processLine(line: String, output: Appendable) {
        val request = catch({
            objectMapper.readValue<LoadRequestJson>(line)
        }) {
            log.error("invalid line format {}", line, it)
            return
        }

        val response = paymentService.loadFunds(
            LoadFundsDto(
                id = request.id,
                customerId = request.customerId,
                loadAmount = request.amount,
                timestamp = request.timestamp,
            ),
        ).fold(
            { error ->
                log.info(
                    "load declined, reason={}, loadId={}, customerId={}",
                    error.code,
                    request.id,
                    request.customerId
                )
                LoadResponseJson(id = request.id, customerId = request.customerId, accepted = false)
            },
            { result ->
                when (result.status) {
                    LoadStatus.ACCEPTED -> LoadResponseJson.from(result)
                    LoadStatus.ALREADY_PROCESSED -> null
                }
            },
        )

        if (response != null) {
            output.append(objectMapper.writeValueAsString(response))
            output.append('\n')
        }
    }
}
