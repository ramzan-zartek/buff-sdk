// package com.buffup.sdk.ui.buffs
//
// import android.content.Context
// import android.content.res.Resources
// import android.util.DisplayMetrics
// import androidx.arch.core.executor.testing.InstantTaskExecutorRule
// import androidx.lifecycle.Observer
// import com.buffup.sdk.common.analytics.Analytics
// import com.buffup.sdk.data.api.models.account.Standing
// import com.buffup.sdk.data.repositories.account.AccountRepository
// import com.buffup.sdk.data.repositories.buffs.BuffsRepository
// import com.buffup.sdk.data.repositories.media.MediaRepository
// import com.buffup.sdk.di.commonModule
// import com.buffup.sdk.di.dataModule
// import com.buffup.sdk.di.networkModule
// import com.buffup.sdk.di.viewModelModule
// import com.buffup.sdk.models.DataResult
// import com.buffup.sdk.models.buffs.*
// import com.buffup.sdk.ui.buffs.managers.*
// import com.buffup.sdk.ui.config.onboarding.OnboardingProvider
// import com.buffup.sdk.ui.config.theme.LightTheme
// import com.buffup.sdk.ui.config.theme.ThemeAttributes
// import com.buffup.sdk.ui.config.theme.ThemeProvider
// import com.buffup.util.CoroutineTestRule
// import com.nhaarman.mockitokotlin2.*
// import kotlinx.coroutines.Dispatchers
// import kotlinx.coroutines.flow.MutableStateFlow
// import kotlinx.coroutines.flow.StateFlow
// import kotlinx.coroutines.flow.flowOf
// import kotlinx.coroutines.runBlocking
// import org.junit.After
// import org.junit.Assert.assertEquals
// import org.junit.Assert.assertTrue
// import org.junit.Before
// import org.junit.Rule
// import org.junit.Test
// import org.junit.runner.RunWith
// import org.koin.core.context.startKoin
// import org.koin.core.context.stopKoin
// import org.koin.test.KoinTest
// import org.mockito.Mockito
// import org.mockito.MockitoAnnotations
// import org.mockito.junit.MockitoJUnitRunner
//
// @RunWith(MockitoJUnitRunner::class)
// internal class BuffsViewModelTest : KoinTest {
//    private val mockBuffsRepository = mock<BuffsRepository>()
//    private val mockAccountRepository = mock<AccountRepository>()
//    private val mockDisplayMetrics = mock<DisplayMetrics>()
//    private val mockContext = mock<Context>()
//    private val mockAnalytics = mock<Analytics>()
//
//    private val mockMediaRepository = mock<MediaRepository>()
//
//    private val mockResources: Resources = mock()
//    private val lightTheme: LightTheme by lazy {
//        LightTheme(mockContext)
//    }
//
//    private var mockTheme = object : ThemeProvider {
//        override val themeFlow: StateFlow<ThemeAttributes>
//            get() = MutableStateFlow(lightTheme)
//
//        override suspend fun loadTheme() {
//        }
//    }
//
//    private lateinit var answerStateManager: BuffsAnswerStateManager
//    private lateinit var displayStateManager: BuffsDisplayStateManager
//    private lateinit var timerStateManager: BuffsTimerStateManager
//
//    private val mockOnboardingProvider = mock<OnboardingProvider>()
//
//    private val buffUiTransformer = BuffUiTransformer(mockDisplayMetrics, mockContext, mockTheme)
//
//    private val displayStateObserver: Observer<DisplayState> = mock()
//    private val timerObserver: Observer<Pair<Int, Int>> = mock()
//
//    private lateinit var buffsViewModel: BuffsViewModel
//
//    @get:Rule
//    val coroutineTestRule = CoroutineTestRule()
//
//    @get:Rule
//    val instantTaskExecutorRule = InstantTaskExecutorRule()
//
//    @Before
//    fun before() {
//
//        MockitoAnnotations.initMocks(this)
//
//        whenever(mockContext.resources).thenReturn(mockResources)
//
//        startKoin {
//            modules(
//                listOf(
//                    commonModule, networkModule, dataModule, viewModelModule
//                )
//            )
//        }
//
//        displayStateManager = BuffsDisplayStateManagerImpl()
//
//        timerStateManager = BuffsTimerStateManagerImpl(mockAnalytics, displayStateManager)
//
//        answerStateManager = BuffsAnswerStateManagerImpl(displayStateManager, timerStateManager)
//
//        buffsViewModel = BuffsViewModel(
//            workDispatcher = Dispatchers.Main,
//            buffsRepository = mockBuffsRepository,
//            accountRepository = mockAccountRepository,
//            buffUiTransformer = buffUiTransformer,
//            analytics = mockAnalytics,
//            mediaRepository = mockMediaRepository,
//            onboardingProvider = mockOnboardingProvider,
//            themeProvider = mockTheme,
//            answerStateManager = answerStateManager,
//            displayStateManager = displayStateManager,
//            timerStateManager = timerStateManager
//        )
//
//        buffsViewModel.displayState.observeForever(displayStateObserver)
//        buffsViewModel.timerValue.observeForever(timerObserver)
//    }
//
//    @After
//    fun after() {
//        buffsViewModel.displayState.removeObserver(displayStateObserver)
//        buffsViewModel.timerValue.removeObserver(timerObserver)
//        stopKoin()
//    }
//
//    @Test
//    fun `init should call all necessary functions`() {
//        runBlocking {
//            val callback: ((time: Long?) -> Unit) = {}
//            buffsViewModel.init(false, null, callback)
//            verify(mockBuffsRepository, times(1)).setNewBuffListener(any())
//            verify(mockBuffsRepository, times(1)).init(false, null, callback)
//            verify(mockBuffsRepository, times(1)).getBuff()
//        }
//    }
//
//    private fun <T> anyObject(): T {
//        return Mockito.anyObject<T>()
//    }
//
//    @Test
//    fun `selectAnswer should invoke hideClose, hideTimer, updateAnswers`() {
//        runBlocking {
//
//            val buff = BuffMockDataSource.generateBuff()
//            val selectedAnswerId = 0
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            buffsViewModel.init(false, null)
//
//            buffsViewModel.selectAnswer(selectedAnswerId)
//
//            argumentCaptor<DisplayState>().run {
//                verify(displayStateObserver, times(3)).onChanged(capture())
//                assertEquals(false, secondValue.displayClose)
//                assertEquals(false, secondValue.displayTimer)
//                val answers = thirdValue.updatedAnswers
//                assertTrue(answers?.filter { it is BuffAnswerState.NotResolved && it.answerState == BuffAnswerNotResolvedState.NOT_SELECTED }?.size == 1)
//                assertTrue(answers?.find { it.id == selectedAnswerId && it is BuffAnswerState.NotResolved && it.answerState == BuffAnswerNotResolvedState.SELECTED } != null)
//            }
//        }
//    }
//
//    @Test
//    fun `selectAnswer twice same answer should invoke only once hideClose, hideTimer, updateAnswers`() {
//        runBlocking {
//
//            val buff = BuffMockDataSource.generateBuff()
//            val selectedAnswerId = 0
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            buffsViewModel.init(false, null)
//
//            buffsViewModel.selectAnswer(selectedAnswerId)
//            buffsViewModel.selectAnswer(selectedAnswerId)
//
//            argumentCaptor<DisplayState>().run {
//                verify(displayStateObserver, times(3)).onChanged(capture())
//                assertEquals(false, secondValue.displayClose)
//                assertEquals(false, secondValue.displayTimer)
//                val answers = thirdValue.updatedAnswers
//                assertTrue(answers?.filter { it is BuffAnswerState.NotResolved && it.answerState == BuffAnswerNotResolvedState.NOT_SELECTED }?.size == 1)
//                assertTrue(answers?.find { it.id == selectedAnswerId && it is BuffAnswerState.NotResolved && it.answerState == BuffAnswerNotResolvedState.SELECTED } != null)
//            }
//        }
//    }
//
//    @Test
//    fun `setVideoProgress should call repository`() {
//        runBlocking {
//
//            val videoProgress = 10L
//            buffsViewModel.setVideoProgress(videoProgress)
//            verify(mockBuffsRepository, times(1)).setVideoProgress(videoProgress)
//        }
//    }
//
//    @Test
//    fun `when new buff received, show buff should be invoked`() {
//        runBlocking {
//
//            val buff = BuffMockDataSource.generateBuff()
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            buffsViewModel.init(false, null)
//
//            argumentCaptor<DisplayState>().run {
//                verify(displayStateObserver, times(1)).onChanged(capture())
//                assertTrue(firstValue.buffCompiled is BuffState.Question && firstValue.buffCompiled?.answers?.size == buff.answers.size)
//            }
//        }
//    }
//
//    @Test
//    fun `when new buff received, sound should be played`() {
//        runBlocking {
//            val buff = BuffMockDataSource.generateBuff()
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//
//            buffsViewModel.init(false, null)
//            val spyModel = spy(buffsViewModel)
//            spyModel.init(false, null)
//            verify(spyModel, times(1)).playMedia()
//        }
//    }
//
//    @Test
//    fun `when expired report received, set points should be invoked`() {
//        runBlocking {
//
//            val participationPoints = 123
//            val buff = BuffMockDataSource.generateBuff(
//                buffStatus = BuffStatus.EXPIRED_REPORT,
//                participationPoints = participationPoints
//            )
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            Mockito.`when`(mockBuffsRepository.getStreamStanding()).thenReturn(
//                flowOf(DataResult.Success(Standing(10, 4)))
//            )
//            buffsViewModel.init(false, null)
//
//            verify(mockAccountRepository).setPoints(any())
//        }
//    }
//
//    @Test
//    fun `when question received, set points should not be invoked`() {
//        runBlocking {
//            val participationPoints = 123
//            val buff = BuffMockDataSource.generateBuff(
//                buffStatus = BuffStatus.QUESTION,
//                participationPoints = participationPoints
//            )
//            Mockito.`when`(mockBuffsRepository.getBuff()).thenReturn(buff)
//
//            buffsViewModel.init(false, null)
//            verify(mockAccountRepository, never()).setPoints(any())
//        }
//    }
//
//    @Test
//    fun `when answer report received, set points should be invoked`() {
//        runBlocking {
//
//            val participationPoints = 123
//            val buff = BuffMockDataSource.generateBuff(
//                buffStatus = BuffStatus.ANSWER_REPORT,
//                participationPoints = participationPoints
//            )
//            Mockito.`when`(mockBuffsRepository.getBuff()).thenReturn(buff)
//            Mockito.`when`(mockBuffsRepository.getStreamStanding()).thenReturn(
//                flowOf(DataResult.Success(Standing(10, 4)))
//            )
//            buffsViewModel.init(false, null)
//            verify(mockAccountRepository).setPoints(any())
//        }
//    }
//
//    @Test
//    fun `closeBuff should invoke hideBuff`() {
//        runBlocking {
//            val buff = BuffMockDataSource.generateBuff()
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            whenever(mockAccountRepository.getPoints()).thenReturn(MutableStateFlow(0L))
//            buffsViewModel.init(false, null)
//
//            buffsViewModel.closeBuff()
//            argumentCaptor<DisplayState>().run {
//                verify(displayStateObserver, times(2)).onChanged(capture())
//                assertEquals(null, secondValue.buffCompiled)
//            }
//        }
//    }
//
//    @Test
//    fun `when answer is selected close buff should call send answer `() {
//        runBlocking {
//
//            val buff = BuffMockDataSource.generateBuff()
//            val selectedAnswerId = 1
//
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            doNothing().`when`(mockBuffsRepository).sendAnswer(any(), any())
//            whenever(mockAccountRepository.getPoints()).thenReturn(MutableStateFlow(0L))
//
//            buffsViewModel.init(false, null)
//            buffsViewModel.selectAnswer(selectedAnswerId)
//            buffsViewModel.closeBuff()
//
//            verify(mockBuffsRepository, times(1)).sendAnswer(buff.id, selectedAnswerId)
//        }
//    }
//
//    @Test
//    fun `when answer is not selected close buff should not call send answer`() {
//        runBlocking {
//
//            val buff = BuffMockDataSource.generateBuff()
//
//            whenever(mockBuffsRepository.getBuff()).thenReturn(buff)
//            whenever(mockAccountRepository.getPoints()).thenReturn(MutableStateFlow(0L))
//
//            buffsViewModel.init(false, null)
//            buffsViewModel.closeBuff()
//
//            verify(mockBuffsRepository, times(0)).sendAnswer(any(), any())
//        }
//    }
// }
