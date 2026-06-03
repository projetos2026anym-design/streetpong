package com.street.pong.controller;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.dto.usuario.UsuarioCadastroRequest;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import com.street.pong.service.FileStorageService;
import com.street.pong.service.UsuarioService;
import lombok.SneakyThrows;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class UsuarioRestControllerIT extends AbstractIntegrationIT {

    private static final String BASE_URL = "/api/v0/usuarios";

    @MockitoSpyBean
    private FileStorageService fileStorageService;

    @MockitoSpyBean
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @SneakyThrows
    public void createUsuarioEmailExistente() {
        var dados = new UsuarioCadastroRequest(
                "52998224725",
                "andrefranco001@gmail.com",
                "Novo Usuario",
                "senha123",
                null
        );
        multipartRequest(BASE_URL + "/create", dados, null, getStatus().isPreconditionFailed(), null)
                .andExpect(jsonPath("$.detail").value("Já existe usuário com este e-mail."));
    }

    @Test
    @SneakyThrows

    public void createUsuarioCpfExistente() {
        var dados = new UsuarioCadastroRequest(
                "11085139999",
                "novo.usuario@test.com",
                "Novo Usuario",
                "senha123",
                null
        );
        multipartRequest(BASE_URL + "/create", dados, null, getStatus().isPreconditionFailed(), null)
                .andExpect(jsonPath("$.detail").value("Já existe um usuário cadastrado com este CPF."));
    }

    @Test
    public void createUsuario() {
        var dados = new UsuarioCadastroRequest(
                "52998224725",
                "novo.usuario@test.com",
                "Novo Usuario",
                "senha123",
                null
        );
        multipartRequest(BASE_URL + "/create", dados, null, getStatus().isCreated(), null);
    }

    @SneakyThrows
    @Test
    public void createUsuarioComFoto() {
        Mockito.doReturn("usuarios/fake-foto.jpg")
                .when(fileStorageService).store(Mockito.any(), Mockito.any(), Mockito.any());

        var dados = new UsuarioCadastroRequest(
                "52998224725",
                "usuario.foto@test.com",
                "Usuario Foto",
                "Teste@123",
                null
        );
        MockMultipartFile foto = new MockMultipartFile(
                "foto", "perfil.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});

        multipartRequest(BASE_URL + "/create", dados, foto, getStatus().isCreated(), null);
    }

    @SneakyThrows
    @Test
    public void getFotoSemFoto() {
        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        getRequest(BASE_URL + "/" + usuario.getUuid() + "/foto", getStatus().isNotFound(), BASIC_AUTH_TOKENS);
    }

    @SneakyThrows
    @Test
    public void getFotoUsuarioInexistente() {
        getRequest(BASE_URL + "/" + UUID.randomUUID() + "/foto", getStatus().isNotFound(), BASIC_AUTH_TOKENS);
    }

    @SneakyThrows
    @Test
    public void getFotoComSucesso() {
        Path tempFoto = Files.createTempFile("foto-test-", ".jpg");
        tempFoto.toFile().deleteOnExit();

        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        Mockito.doReturn(tempFoto).when(usuarioService).getFotoPath(usuario.getUuid());

        getRequest(BASE_URL + "/" + usuario.getUuid() + "/foto", getStatus().isOk(), BASIC_AUTH_TOKENS)
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_JPEG));
    }


}
