package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.dto.usuario.UsuarioCadastroRequest;
import com.street.pong.exception.PreCondicaoFalhouException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.mock.web.MockMultipartFile;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


public class UsuarioServiceIT extends AbstractIntegrationIT {
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @MockitoSpyBean
    private FileStorageService fileStorageService;


    @Test(expectedExceptions = PreCondicaoFalhouException.class,
            expectedExceptionsMessageRegExp = "Já existe usuário com este e-mail.")
    public void createUserEmailFail() {
        UsuarioCadastroRequest andreFranco = new UsuarioCadastroRequest("110.851.399-99", "andrefranco001@gmail.com",
                "André Franco", "Teste@123", "44984554263");
        usuarioService.createUser(andreFranco, null);
    }

    @Test(expectedExceptions =  PreCondicaoFalhouException.class,
    expectedExceptionsMessageRegExp = "Já existe um usuário cadastrado com este CPF.")
    public void createUserCpfFail() {
        UsuarioCadastroRequest request = new UsuarioCadastroRequest("110.851.399-99", "andre.franco@peon.moda",
                "André", " Teste@123", null);
        usuarioService.createUser(request, null);
    }

    @Test
    public void createUserEmailSucess() {
        long before = usuarioRepository.count();
        UsuarioCadastroRequest usuario = new UsuarioCadastroRequest("80061702900", "andre.franco@peon.moda",
                "André Franco", "Teste@123", "44984554263");
        usuarioService.createUser(usuario, null);

        long after = usuarioRepository.count();
        assertThat(after).isEqualTo(before + 1);
    }

    @Test
    public void createUserComFotoVazia() {
        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                "444.333.222-11", "foto.vazia@test.com",
                "Foto Vazia", "Teste@123", null);
        MockMultipartFile fotoVazia = new MockMultipartFile("foto", new byte[0]);

        usuarioService.createUser(request, fotoVazia);

        Usuario salvo = usuarioRepository.findByEmail("foto.vazia@test.com");
        assertThat(salvo).isNotNull();
        assertThat(salvo.getFotoCaminho()).isNull();
    }

    @Test
    public void createUserComFoto() {
        Mockito.doReturn("usuarios/fake-foto.jpg")
                .when(fileStorageService).store(Mockito.any(), Mockito.any(), Mockito.any());

        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                "555.444.333-22", "foto.usuario@test.com",
                "Foto Usuario", "Teste@123", null);
        MockMultipartFile foto = new MockMultipartFile(
                "foto", "perfil.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});

        usuarioService.createUser(request, foto);

        Usuario salvo = usuarioRepository.findByEmail("foto.usuario@test.com");
        assertThat(salvo).isNotNull();
        assertThat(salvo.getFotoCaminho()).isNotNull();
        assertThat(salvo.getFotoCaminho()).startsWith("usuarios/");
        assertThat(salvo.getFotoCaminho()).endsWith(".jpg");
    }

    @Test
    public void getFotoPathComFoto() {
        Mockito.doReturn("usuarios/fake-foto.jpg")
                .when(fileStorageService).store(Mockito.any(), Mockito.any(), Mockito.any());

        UsuarioCadastroRequest request = new UsuarioCadastroRequest(
                "111.222.333-44", "foto.path@test.com",
                "Foto Path", "Teste@123", null);
        MockMultipartFile foto = new MockMultipartFile(
                "foto", "perfil.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});

        usuarioService.createUser(request, foto);

        Usuario salvo = usuarioRepository.findByEmail("foto.path@test.com");
        Path path = usuarioService.getFotoPath(salvo.getUuid());

        assertThat(path).isNotNull();
        assertThat(salvo.getFotoCaminho()).endsWith(".jpg");
    }

    @Test
    public void getFotoPathSemFoto() {
        Usuario usuario = usuarioRepository.findByEmail("andrefranco001@gmail.com");
        Path path = usuarioService.getFotoPath(usuario.getUuid());
        assertThat(path).isNull();
    }

    @Test
    public void getFotoPathUsuarioInexistente() {
        Path path = usuarioService.getFotoPath(UUID.randomUUID());
        assertThat(path).isNull();
    }

    @Test
    public void getFotoContentTypeJpeg() {
        String contentType = usuarioService.getFotoContentType(Paths.get("foto.jpg"));
        assertThat(contentType).isEqualTo("image/jpeg");
    }

    @Test
    public void getFotoContentTypePng() {
        String contentType = usuarioService.getFotoContentType(Paths.get("foto.png"));
        assertThat(contentType).isEqualTo("image/png");
    }

}