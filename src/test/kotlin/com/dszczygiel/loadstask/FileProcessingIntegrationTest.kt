package com.dszczygiel.loadstask

import com.dszczygiel.loadstask.api.FileEventProcessor
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.io.ClassPathResource
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertEquals

@SpringBootTest
@ActiveProfiles("test")
class FileProcessingIntegrationTest {

    @Autowired
    private lateinit var fileEventProcessor: FileEventProcessor

    @Test
    fun `processing input file reproduces the expected output file`() = runBlocking {
        val expected = readLines("output.txt")

        val output = StringBuilder()
        ClassPathResource("input.txt").inputStream.bufferedReader().use { reader ->
            fileEventProcessor.processFile(reader, output)
        }
        val actual = output.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }

        assertEquals(expected.size, actual.size, "unexpected number of response lines")
        assertEquals(expected, actual)
    }

    private fun readLines(resource: String): List<String> =
        ClassPathResource(resource).inputStream.bufferedReader().use { reader ->
            reader.readLines().map { it.trim() }.filter { it.isNotEmpty() }
        }
}
