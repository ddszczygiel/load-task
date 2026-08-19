package com.dszczygiel.loadstask.app

import com.dszczygiel.loadstask.api.FileEventProcessor
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import java.io.File

@Component
@Profile("!test")
class LoadFileRunner(
    private val fileEventProcessor: FileEventProcessor,
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(LoadFileRunner::class.java)

    override fun run(args: ApplicationArguments) = runBlocking {
        log.info("processing '{}' file; output: '{}'", InputResourceFileName, OutputFileName)
        val output = StringBuilder()

        ClassPathResource(InputResourceFileName).inputStream.bufferedReader().use { reader ->
            fileEventProcessor.processFile(reader, output)
        }

        File(OutputFileName).writeText(output.toString())
        print(output)
    }

    private companion object {
        const val InputResourceFileName = "input.txt"
        const val OutputFileName = "run_result.txt"
    }
}