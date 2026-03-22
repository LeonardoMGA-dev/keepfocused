package com.example.domain.usecase

import app.cash.turbine.test
import com.example.domain.detector.MotionDetector
import com.example.domain.detector.NoiseDetector
import com.example.domain.entity.DistractionType
import com.example.domain.entity.Result
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MonitorDistractionUseCaseTest {

    private lateinit var noiseDetector: NoiseDetector
    private lateinit var motionDetector: MotionDetector
    private lateinit var useCase: MonitorDistractionUseCase

    private lateinit var noiseFlow: MutableSharedFlow<Int>
    private lateinit var motionFlow: MutableSharedFlow<Int>

    @Before
    fun setup() {
        noiseDetector = mockk()
        motionDetector = mockk()
        noiseFlow = MutableSharedFlow()
        motionFlow = MutableSharedFlow()
        every { noiseDetector.getNoiseLevel() } returns noiseFlow
        every { motionDetector.getMotionLevel() } returns motionFlow
        useCase = MonitorDistractionUseCase(noiseDetector, motionDetector)
    }

    @Test
    fun `emits NOISE when noise level exceeds threshold`() = runTest {
        useCase().test {
            motionFlow.emit(0)
            noiseFlow.emit(71)

            val result = awaitItem()
            assertEquals(DistractionType.NOISE, (result as Result.Success).data)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits MOTION when motion level exceeds threshold`() = runTest {
        useCase().test {
            motionFlow.emit(2)
            noiseFlow.emit(0)

            val result = awaitItem()
            assertEquals(DistractionType.MOTION, (result as Result.Success).data)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `filters out NONE when both levels are below thresholds`() = runTest {
        useCase().test {
            motionFlow.emit(0)
            noiseFlow.emit(50)

            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `noise takes priority when both exceed thresholds`() = runTest {
        useCase().test {
            motionFlow.emit(5)
            noiseFlow.emit(80)

            val result = awaitItem()
            assertEquals(DistractionType.NOISE, (result as Result.Success).data)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits MOTION when noise is exactly at threshold`() = runTest {
        useCase().test {
            motionFlow.emit(2)
            noiseFlow.emit(70)

            val result = awaitItem()
            assertEquals(DistractionType.MOTION, (result as Result.Success).data)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `does not emit when motion is 1 which is below threshold`() = runTest {
        useCase().test {
            motionFlow.emit(1)
            noiseFlow.emit(50)

            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `throttles subsequent distractions after first emission`() = runTest {
        useCase().test {
            motionFlow.emit(0)
            noiseFlow.emit(80)

            val result = awaitItem()
            assertEquals(DistractionType.NOISE, (result as Result.Success).data)

            // Emit another distraction — should be throttled (within 10s real time)
            noiseFlow.emit(90)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
