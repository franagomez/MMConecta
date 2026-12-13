package cl.grupo11.mmconecta.viewmodel

import cl.grupo11.mmconecta.repository.ContentNotifier
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de NotificationsViewModel (EFT - IE3.2.1), que respalda
 * la notificación de prueba (otro de los recursos nativos).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendTestNotification exitosa deja un mensaje de confirmacion`() = runTest {
        val notifier = mockk<ContentNotifier>()
        every { notifier.notifyNewContent(any(), any()) } returns Unit

        val viewModel = NotificationsViewModel(notifier)
        viewModel.sendTestNotification()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.busy shouldBe false
        state.isError shouldBe false
        state.message shouldBe "Notificación enviada."
    }

    @Test
    fun `si falta el permiso muestra un mensaje especifico`() = runTest {
        val notifier = mockk<ContentNotifier>()
        every { notifier.notifyNewContent(any(), any()) } throws SecurityException("sin permiso")

        val viewModel = NotificationsViewModel(notifier)
        viewModel.sendTestNotification()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.isError shouldBe true
        state.message shouldBe "No se pudo enviar: falta el permiso de notificaciones."
    }

    @Test
    fun `permissionDenied muestra un mensaje de error`() = runTest {
        val notifier = mockk<ContentNotifier>()

        val viewModel = NotificationsViewModel(notifier)
        viewModel.permissionDenied()

        val state = viewModel.uiState.value
        state.isError shouldBe true
        state.message shouldBe "No se pudo enviar la notificación: permiso denegado. Puedes habilitarlo en Ajustes."
    }

    @Test
    fun `un error generico muestra un mensaje de reintentar`() = runTest {
        val notifier = mockk<ContentNotifier>()
        every { notifier.notifyNewContent(any(), any()) } throws RuntimeException("falla inesperada")

        val viewModel = NotificationsViewModel(notifier)
        viewModel.sendTestNotification()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.isError shouldBe true
        state.message shouldBe "No pudimos enviar la notificación. Vuelve a intentarlo."
    }
}
