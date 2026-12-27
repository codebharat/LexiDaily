package com.lexidaily.app.data.remote

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class FreeDictionaryRemoteDataSourceTest {

    private lateinit var server: MockWebServer
    private lateinit var dataSource: FreeDictionaryRemoteDataSource

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dataSource = FreeDictionaryRemoteDataSource(
            randomWordBaseUrl = server.url("/word").toString(),
            dictionaryBaseUrl = server.url("/api/v2/entries/en").toString()
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun fetchRandomWords_retriesWithoutDiffWhenFirstCallEmpty() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("""["serendipity","lucid"]"""))

        val words = dataSource.fetchRandomWords(count = 5, difficulty = 1)
        assertEquals(listOf("serendipity", "lucid"), words)

        val firstReq = server.takeRequest()
        assertEquals("/word?number=5&diff=1", firstReq.path)
        val secondReq = server.takeRequest()
        assertEquals("/word?number=8", secondReq.path)
    }

    @Test
    fun lookupWord_retriesTransient502ThenParsesWord() = runTest {
        server.enqueue(MockResponse().setResponseCode(502))
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"word":"lucid","meanings":[{"partOfSpeech":"adjective","definitions":[{"definition":"Expressed clearly."}]}]}]"""
            )
        )

        val result = dataSource.lookupWord("lucid", "2026-12-27", 100L)
        assertNotNull(result)
        assertEquals("lucid", result?.word)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun lookupWord_returnsNullOn404WithoutRetrying() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))
        val result = dataSource.lookupWord("notawordxyz", "2026-12-27", 100L)
        assertNull(result)
        assertEquals(1, server.requestCount)
    }
}
