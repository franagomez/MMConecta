package cl.grupo11.mmconecta.viewmodel

import cl.grupo11.mmconecta.model.UserProfile
import cl.grupo11.mmconecta.repository.LoginRepository
import cl.grupo11.mmconecta.repository.ProfileRepository
import cl.grupo11.mmconecta.repository.ResultadoCuenta
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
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
 * Pruebas unitarias de ProfileViewModel (EFT - IE3.2.1).
 * "Mi perfil" guarda nombre/negocio/intereses en el dispositivo
 * ([ProfileRepository]) y el correo en la cuenta real ([LoginRepository]).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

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
    fun `al iniciar carga el perfil guardado`() = runTest {
        val repository = mockk<ProfileRepository>()
        val loginRepository = mockk<LoginRepository>()
        val guardado = UserProfile("Francisca", "f@mail.com", "Pastelería", setOf("Pastelería"))
        coEvery { repository.load() } returns guardado

        val viewModel = ProfileViewModel(repository, "francisca", loginRepository)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.busy shouldBe false
        state.draft shouldBe guardado
        state.savedProfile shouldBe guardado
    }

    @Test
    fun `guardar con datos validos actualiza nombre local y correo en la cuenta real`() = runTest {
        val repository = mockk<ProfileRepository>()
        val loginRepository = mockk<LoginRepository>()
        coEvery { repository.load() } returns null
        coEvery { repository.save(any()) } returns Unit
        coEvery { loginRepository.editarPerfil("francisca", "nueva@mail.com") } returns
            ResultadoCuenta(true, "Correo actualizado")

        val viewModel = ProfileViewModel(repository, "francisca", loginRepository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.changeName("Francisca Gómez")
        viewModel.changeEmail("nueva@mail.com")
        viewModel.selectBusiness("Pastelería")
        viewModel.toggleInterest("Pastelería")
        viewModel.save()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.saved shouldBe true
        state.busy shouldBe false
        state.storageError shouldBe null
        // El propio estado ya guarda el perfil enviado (nombre y correo recortados),
        // asi que con esto basta para confirmar que se mando lo correcto.
        state.draft.name shouldBe "Francisca Gómez"
        state.draft.email shouldBe "nueva@mail.com"
        coVerify(exactly = 1) { repository.save(any()) }
        coVerify(exactly = 1) { loginRepository.editarPerfil("francisca", "nueva@mail.com") }
    }

    @Test
    fun `guardar con datos invalidos muestra errores y no llama a los repositorios`() = runTest {
        val repository = mockk<ProfileRepository>()
        val loginRepository = mockk<LoginRepository>()
        coEvery { repository.load() } returns null

        val viewModel = ProfileViewModel(repository, "francisca", loginRepository)
        dispatcher.scheduler.advanceUntilIdle()

        // nombre en blanco, correo invalido, sin negocio ni intereses
        viewModel.save()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.value.errors.isValid shouldBe false
        viewModel.uiState.value.saved shouldBe false
        coVerify(exactly = 0) { repository.save(any()) }
        coVerify(exactly = 0) { loginRepository.editarPerfil(any(), any()) }
    }

    @Test
    fun `si el backend rechaza el nuevo correo se muestra su mensaje`() = runTest {
        val repository = mockk<ProfileRepository>()
        val loginRepository = mockk<LoginRepository>()
        coEvery { repository.load() } returns null
        coEvery { repository.save(any()) } returns Unit
        coEvery { loginRepository.editarPerfil(any(), any()) } returns
            ResultadoCuenta(false, "Ese correo ya está en uso")

        val viewModel = ProfileViewModel(repository, "francisca", loginRepository)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.changeName("Francisca Gómez")
        viewModel.changeEmail("repetido@mail.com")
        viewModel.selectBusiness("Pastelería")
        viewModel.toggleInterest("Pastelería")
        viewModel.save()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        state.saved shouldBe false
        state.storageError shouldBe "Ese correo ya está en uso"
    }
}
