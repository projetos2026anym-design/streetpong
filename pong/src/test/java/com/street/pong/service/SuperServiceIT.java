package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import com.street.pong.enums.TipoUsuario;
import com.street.pong.exception.RegistroNaoEncontradoException;
import com.street.pong.model.Usuario;
import com.street.pong.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class SuperServiceIT extends AbstractIntegrationIT {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private ConcreteService concreteService;

    @BeforeMethod
    public void setupService() {
        concreteService = new ConcreteService(usuarioRepository);
    }

    private static class ConcreteService extends SuperService<Usuario, UUID, UsuarioRepository> {
        ConcreteService(UsuarioRepository repository) {
            super(repository);
        }
    }

    private Usuario novoUsuario() {
        return new Usuario("Test User", "99988877766", "test@superservice.com",
                TipoUsuario.ALUNO, "Teste@123", null);
    }

    @Test
    public void save_geraUuidSeNulo() {
        Usuario usuario = novoUsuario();
        assertThat(usuario.getUuid()).isNull();

        Usuario salvo = concreteService.save(usuario);

        assertThat(salvo.getUuid()).isNotNull();
    }

    @Test
    public void save_persisteNoBanco() {
        long before = usuarioRepository.count();

        concreteService.save(novoUsuario());

        assertThat(usuarioRepository.count()).isEqualTo(before + 1);
    }

    @Test
    public void findById_retornaEntidade() {
        Usuario salvo = concreteService.save(novoUsuario());

        Usuario encontrado = concreteService.findById(salvo.getUuid());

        assertThat(encontrado.getUuid()).isEqualTo(salvo.getUuid());
    }

    @Test(expectedExceptions = RegistroNaoEncontradoException.class,
            expectedExceptionsMessageRegExp = "Registro não encontrado")
    public void findById_lancaExcecaoSeNaoEncontrado() {
        concreteService.findById(UUID.randomUUID());
    }

    @Test
    public void delete_removeDoHanco() {
        Usuario salvo = concreteService.save(novoUsuario());
        long after = usuarioRepository.count();

        concreteService.delete(salvo);

        assertThat(usuarioRepository.count()).isEqualTo(after - 1);
    }
}
