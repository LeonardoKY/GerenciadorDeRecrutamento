package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Perfil;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Usuario;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/* UsuarioDetailsService:
Fornece ao Spring Security os dados necessários para autenticar
um usuário durante o login.
Trata-se de testes do Security.
 */

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setNome("Administrador");
        usuario.setEmail("admin@vagacerta.com");
        usuario.setSenha("$2a$10$hashDaSenha");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);
    }

    // --------------------------------------------------
    // CARREGAMENTO DO USUÁRIO
    // --------------------------------------------------

    @Test
    void deveCarregarUsuarioPeloEmail() {
        when(usuarioRepository.findByEmail("admin@vagacerta.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService
                .loadUserByUsername("admin@vagacerta.com");

        assertNotNull(resultado);
        assertEquals("admin@vagacerta.com", resultado.getUsername());
        assertEquals("$2a$10$hashDaSenha", resultado.getPassword());
        assertTrue(resultado.isEnabled());

        verify(usuarioRepository).findByEmail("admin@vagacerta.com");
    }

    @Test
    void deveNormalizarEmailAntesDaConsulta() {
        when(usuarioRepository.findByEmail("admin@vagacerta.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService
                .loadUserByUsername("  ADMIN@VAGACERTA.COM  ");

        assertEquals("admin@vagacerta.com", resultado.getUsername());

        verify(usuarioRepository).findByEmail("admin@vagacerta.com");
    }

    @Test
    void deveLancarExcecaoQuandoEmailForNulo() {
        assertThrows(UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername(null));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void deveLancarExcecaoQuandoEmailEstiverEmBranco() {
        assertThrows(UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("   "));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExistir() {
        when(usuarioRepository.findByEmail("inexistente@vagacerta.com"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> usuarioDetailsService
                        .loadUserByUsername("inexistente@vagacerta.com"));

        verify(usuarioRepository).findByEmail("inexistente@vagacerta.com");
    }

    // --------------------------------------------------
    // AUTORIDADES E STATUS DA CONTA
    // --------------------------------------------------

    @Test
    void deveConverterPerfilAdminEmAutoridadeDoSpringSecurity() {
        usuario.setPerfil(Perfil.ADMIN);

        when(usuarioRepository.findByEmail("admin@vagacerta.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService
                .loadUserByUsername("admin@vagacerta.com");

        assertTrue(resultado.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals));
    }

    @Test
    void deveConverterPerfilRecrutadorEmAutoridadeDoSpringSecurity() {
        usuario.setPerfil(Perfil.RECRUTADOR);

        when(usuarioRepository.findByEmail("admin@vagacerta.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService
                .loadUserByUsername("admin@vagacerta.com");

        assertTrue(resultado.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_RECRUTADOR"::equals));
    }

    @Test
    void deveRetornarUsuarioDesabilitadoQuandoEstiverInativo() {
        usuario.setAtivo(false);

        when(usuarioRepository.findByEmail("admin@vagacerta.com"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado = usuarioDetailsService
                .loadUserByUsername("admin@vagacerta.com");

        assertFalse(resultado.isEnabled());
    }
}
