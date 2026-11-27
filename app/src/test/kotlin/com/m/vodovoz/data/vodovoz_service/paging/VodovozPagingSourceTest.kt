package com.m.vodovoz.data.vodovoz_service.paging

import android.util.Log
import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.m.vodovoz.data.vodovoz_service.VodovozRequestExecutor
import com.m.vodovoz.data.vodovoz_service.model.VodovozResponseDTO
import com.squareup.moshi.Moshi
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class VodovozPagingSourceTest {
    @Before
    fun mockAndroidLog() {
        mockkStatic(Log::class)
        every { Log.isLoggable(any(), any()) } returns false
        every { Log.d(any(), any()) } returns 0
    }

    @After
    fun restoreAndroidLog() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `first page request supplies both items and metadata`() = runTest {
        val requests = mutableListOf<Int>()
        val result = VodovozPagerFactory.getResult(
            executor = VodovozRequestExecutor(Moshi.Builder().build()),
            request = { page, _ ->
                requests.add(page)
                rawResponse(if (page == 1) "1,2,3" else "4,5,6")
            },
            mapper = { items -> PagingSourceData(items.split(",").map(String::toInt)) },
            metaMapper = { items -> items },
        )
        val dispatcher = StandardTestDispatcher(testScheduler)
        val presenter = object : PagingDataPresenter<Int>(dispatcher) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Int>) = Unit
        }
        backgroundScope.launch(dispatcher) {
            result.flow.collect { presenter.collectFrom(it) }
        }

        testScheduler.runCurrent()
        assertEquals("1,2,3", result.meta.value.firstPageData)
        assertEquals(listOf(1, 2, 3), presenter.snapshot().items)
        assertEquals(listOf(1), requests)

        presenter[2]
        testScheduler.runCurrent()
        assertEquals("1,2,3", result.meta.value.firstPageData)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), presenter.snapshot().items)
        assertEquals(listOf(1, 2), requests)
    }

    @Test
    fun `first-page and append errors use their configured executors`() = runTest {
        val firstPageError = IllegalStateException("first page")
        val appendError = IllegalStateException("append")
        val moshi = Moshi.Builder().build()
        var firstPageAttempts = 0
        val result = VodovozPagerFactory.getResult(
            executor = failingExecutor(moshi, appendError),
            firstPageExecutor = failingExecutor(moshi, firstPageError),
            request = { page, _ ->
                if (page == 1 && ++firstPageAttempts > 1) {
                    rawResponse("1,2,3")
                } else {
                    Response.error(400, """{"data":"error"}""".toResponseBody())
                }
            },
            mapper = { items -> PagingSourceData(items.split(",").map(String::toInt)) },
            metaMapper = { items -> items },
        )
        val dispatcher = StandardTestDispatcher(testScheduler)
        val presenter = object : PagingDataPresenter<Int>(dispatcher) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Int>) = Unit
        }
        backgroundScope.launch(dispatcher) {
            result.flow.collect { presenter.collectFrom(it) }
        }

        testScheduler.runCurrent()
        assertSame(firstPageError, result.meta.value.firstPageError)

        presenter.retry()
        testScheduler.runCurrent()
        assertEquals("1,2,3", result.meta.value.firstPageData)
        assertNull(result.meta.value.firstPageError)

        presenter[2]
        testScheduler.runCurrent()
        assertSame(appendError, (presenter.loadStateFlow.value?.append as LoadState.Error).error)
        assertEquals("1,2,3", result.meta.value.firstPageData)
        assertNull(result.meta.value.firstPageError)
    }

    private fun failingExecutor(moshi: Moshi, error: Throwable) =
        object : VodovozRequestExecutor(moshi) {
            override fun <R : Any> onFail(response: Response<ResponseBody>): Result<R> =
                Result.failure(error)
        }

    @Suppress("UNCHECKED_CAST")
    private fun rawResponse(items: String): Response<VodovozResponseDTO<String>> =
        Response.success(
            """{"status":"Success","data":"$items","navigation":{"TOTAL_PAGES":2}}"""
        ) as Response<VodovozResponseDTO<String>>
}
