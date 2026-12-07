package com.agrosoft.app

import com.agrosoft.app.data.auth.MessageResponse
import com.agrosoft.app.data.auth.RegisterData
import com.agrosoft.app.data.auth.RegisterResult
import com.agrosoft.app.feature.auth.register.RegisterProgram
import com.agrosoft.app.feature.auth.register.RegisterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterPhotoTest {

    private val photo = byteArrayOf(1, 2, 3)
    private val data = RegisterData("Ana", "Pérez", "123456", "", "ana@correo.com", "ADSO", 2500000, "Clave1234", photo)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `la foto viaja como data URL y sin foto el campo se omite`() = runTest {
        val f = AuthFixture()
        assertEquals(RegisterResult.Success, f.repository.register(data))
        assertEquals("data:image/jpeg;base64,AQID", f.authApi.lastRegister?.fotoPerfil)

        f.repository.register(data.copy(photo = null))
        assertNull(f.authApi.lastRegister?.fotoPerfil)
    }

    @Test
    fun `si el servidor rechaza la foto se registra sin ella`() = runTest {
        val rejections = listOf(
            400 to """{"message":["fotoPerfil es demasiado grande (máx. 1 MB)"]}""",
            413 to """{"message":"request entity too large"}""",
        )
        for ((status, body) in rejections) {
            val f = AuthFixture()
            f.authApi.registerHandler = {
                if (f.authApi.lastRegister?.fotoPerfil != null) throw httpError(status, body)
                MessageResponse("ok")
            }
            assertEquals(RegisterResult.PhotoRejected(RegisterResult.Success), f.repository.register(data))
            assertNull(f.authApi.lastRegister?.fotoPerfil)
        }
    }

    @Test
    fun `un rechazo que no es de la foto no se reintenta`() = runTest {
        val f = AuthFixture()
        var calls = 0
        f.authApi.registerHandler = {
            calls++
            throw httpError(409, """{"message":"Ya existe una cuenta con ese correo"}""")
        }
        assertEquals(RegisterResult.EmailTaken, f.repository.register(data))
        assertEquals(1, calls)
    }

    @Test
    fun `elegir, cambiar, fallar y quitar la foto`() = runTest {
        val viewModel = RegisterViewModel(AuthFixture().repository) { if (it == "buena") photo else null }

        viewModel.onPhotoPicked("buena")
        assertArrayEquals(photo, viewModel.uiState.value.photo)

        // Una foto ilegible conserva la anterior y avisa.
        viewModel.onPhotoPicked("mala")
        assertArrayEquals(photo, viewModel.uiState.value.photo)
        assertTrue(viewModel.uiState.value.photoError)

        viewModel.onRemovePhoto()
        assertNull(viewModel.uiState.value.photo)
    }

    @Test
    fun `el registro sigue aunque la foto no se pueda leer`() = runTest {
        val f = AuthFixture()
        val viewModel = RegisterViewModel(f.repository) { null }
        viewModel.onFirstNameChange("Ana")
        viewModel.onLastNameChange("Pérez")
        viewModel.onIdentificationChange("123456")
        viewModel.onEmailChange("ana@correo.com")
        viewModel.onProgramChange(RegisterProgram.ADSO)
        viewModel.onFichaChange("2500000")
        viewModel.onPasswordChange("Clave1234")
        viewModel.onConfirmPasswordChange("Clave1234")
        viewModel.onPhotoPicked("mala")

        viewModel.onSubmit()

        assertEquals("ana@correo.com", viewModel.uiState.value.emailToVerify)
        assertNull(f.authApi.lastRegister?.fotoPerfil)
    }
}
