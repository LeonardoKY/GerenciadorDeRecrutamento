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

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private UUID usuarioId;

    private Usuario usuario;

    @BeforeEach
    void configurar() {

        usuarioId = UUID.randomUUID();

        usuario = criarUsuario(
                usuarioId,
                "João Silva",
                "joao@email.com",
                Perfil.ADMIN,
                true
        );
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private Usuario criarUsuario(
            UUID id,
            String nome,
            String email,
            Perfil perfil,
            boolean ativo) {

        Usuario usuario = new Usuario();

        usuario.setId(id);
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha("senhaCriptografada");
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);

        return usuario;
    }

    // ==========================================
    // TESTES DE CONSULTA
    // ==========================================

    @Test
    void deveListarTodosOsUsuarios() {

        Usuario outroUsuario = criarUsuario(
                UUID.randomUUID(),
                "Maria Souza",
                "maria@email.com",
                Perfil.RECRUTADOR,
                true
        );

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario, outroUsuario));

        List<Usuario> resultado = usuarioService.listarTodos();

        assertEquals(2, resultado.size());
        assertSame(usuario, resultado.get(0));
        assertSame(outroUsuario, resultado.get(1));

        verify(usuarioRepository).findAll();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremUsuarios() {

        when(usuarioRepository.findAll())
                .thenReturn(List.of());

        List<Usuario> resultado = usuarioService.listarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(usuarioRepository).findAll();
    }

    @Test
    void deveBuscarUsuarioPorId() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorId(usuarioId);

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    void deveRetornarOptionalVazioQuandoUsuarioNaoForEncontradoPorId() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        Optional<Usuario> resultado =
                usuarioService.buscarPorId(usuarioId);

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository).findById(usuarioId);
    }

    @Test
    void deveBuscarUsuarioPorEmailNormalizandoMaiusculasEEspacos() {

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        Optional<Usuario> resultado =
                usuarioService.buscarPorEmail("  JOAO@EMAIL.COM  ");

        assertTrue(resultado.isPresent());
        assertSame(usuario, resultado.get());

        verify(usuarioRepository)
                .findByEmail("joao@email.com");
    }

    @Test
    void deveRetornarOptionalVazioQuandoEmailNaoForEncontrado() {

        when(usuarioRepository.findByEmail("inexistente@email.com"))
                .thenReturn(Optional.empty());

        Optional<Usuario> resultado =
                usuarioService.buscarPorEmail("inexistente@email.com");

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository)
                .findByEmail("inexistente@email.com");
    }

    @Test
    void deveImpedirBuscaPorEmailVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.buscarPorEmail(" ")
        );

        verify(usuarioRepository, never()).findByEmail(any());
    }

    // ==========================================
    // TESTES DE CADASTRO
    // ==========================================

    @Test
    void deveCadastrarUsuarioComSucesso() {

        when(usuarioRepository.existsByEmail("novo@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("senha1234"))
                .thenReturn("hashSenha");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        Usuario resultado = usuarioService.cadastrar(
                "  Carlos Souza  ",
                "  NOVO@EMAIL.COM  ",
                "senha1234",
                Perfil.RECRUTADOR
        );

        assertNotNull(resultado);
        assertEquals("Carlos Souza", resultado.getNome());
        assertEquals("novo@email.com", resultado.getEmail());
        assertEquals("hashSenha", resultado.getSenha());
        assertEquals(Perfil.RECRUTADOR, resultado.getPerfil());
        assertTrue(resultado.isAtivo());

        verify(usuarioRepository)
                .existsByEmail("novo@email.com");

        verify(passwordEncoder).encode("senha1234");

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveImpedirCadastroComEmailDuplicado() {

        when(usuarioRepository.existsByEmail("joao@email.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        "Outro João",
                        "joao@email.com",
                        "senha1234",
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deveImpedirCadastroComNomeVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        " ",
                        "novo@email.com",
                        "senha1234",
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComNomeNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        null,
                        "novo@email.com",
                        "senha1234",
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComEmailVazio() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        "Carlos",
                        " ",
                        "senha1234",
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComSenhaNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        "Carlos",
                        "carlos@email.com",
                        null,
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComSenhaMenorQueOitoCaracteres() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        "Carlos",
                        "carlos@email.com",
                        "1234567",
                        Perfil.RECRUTADOR
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroSemPerfil() {

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.cadastrar(
                        "Carlos",
                        "carlos@email.com",
                        "senha1234",
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    // ==========================================
    // TESTES DE ATUALIZAÇÃO
    // ==========================================

    @Test
    void deveAtualizarUsuarioComSucesso() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("novo@email.com"))
                .thenReturn(Optional.empty());

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.atualizar(
                usuarioId,
                "João Santos",
                "NOVO@EMAIL.COM",
                Perfil.ADMIN,
                null
        );

        assertEquals("João Santos", resultado.getNome());
        assertEquals("novo@email.com", resultado.getEmail());
        assertEquals(Perfil.ADMIN, resultado.getPerfil());

        // A senha original deve permanecer inalterada.
        assertEquals("senhaCriptografada", resultado.getSenha());

        verify(usuarioRepository).save(usuario);

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void devePermitirManterOProprioEmailNaAtualizacao() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.atualizar(
                usuarioId,
                "João Silva",
                "JOAO@EMAIL.COM",
                Perfil.ADMIN,
                null
        );

        assertNotNull(resultado);

        assertEquals("joao@email.com", resultado.getEmail());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveAtualizarSenhaQuandoNovaSenhaForInformada() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.encode("novasenha123"))
                .thenReturn("novoHash");

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.atualizar(
                usuarioId,
                "João Silva",
                "joao@email.com",
                Perfil.ADMIN,
                "novasenha123"
        );

        assertEquals("novoHash", resultado.getSenha());

        verify(passwordEncoder).encode("novasenha123");

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveImpedirAtualizacaoDeUsuarioInexistente() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        "joao@email.com",
                        Perfil.ADMIN,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComEmailDeOutroUsuario() {

        Usuario outroUsuario = criarUsuario(
                UUID.randomUUID(),
                "Maria",
                "outro@email.com",
                Perfil.RECRUTADOR,
                true
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("outro@email.com"))
                .thenReturn(Optional.of(outroUsuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        "outro@email.com",
                        Perfil.ADMIN,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComNomeVazio() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        " ",
                        "joao@email.com",
                        Perfil.ADMIN,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComEmailVazio() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        " ",
                        Perfil.ADMIN,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoSemPerfil() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        "joao@email.com",
                        null,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComNovaSenhaInvalida() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        "joao@email.com",
                        Perfil.ADMIN,
                        "1234567"
                )
        );

        verify(passwordEncoder, never()).encode(anyString());

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveImpedirRebaixamentoDoUltimoAdministradorAtivo() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario));

        assertThrows(
                IllegalStateException.class,
                () -> usuarioService.atualizar(
                        usuarioId,
                        "João Silva",
                        "joao@email.com",
                        Perfil.RECRUTADOR,
                        null
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void devePermitirRebaixamentoQuandoExisteOutroAdminAtivo() {

        Usuario outroAdmin = criarUsuario(
                UUID.randomUUID(),
                "Maria",
                "maria@email.com",
                Perfil.ADMIN,
                true
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findByEmail("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario, outroAdmin));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.atualizar(
                usuarioId,
                "João Silva",
                "joao@email.com",
                Perfil.RECRUTADOR,
                null
        );

        assertEquals(Perfil.RECRUTADOR, resultado.getPerfil());

        verify(usuarioRepository).save(usuario);
    }

    // ==========================================
    // TESTES DE ALTERAÇÃO DE STATUS
    // ==========================================

    @Test
    void deveDesativarUsuarioComSucesso() {

        usuario.setPerfil(Perfil.RECRUTADOR);

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.alterarStatus(usuarioId, false);

        assertFalse(resultado.isAtivo());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveAtivarUsuarioComSucesso() {

        usuario.setAtivo(false);

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.alterarStatus(usuarioId, true);

        assertTrue(resultado.isAtivo());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveImpedirDesativacaoDoUltimoAdministradorAtivo() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario));

        assertThrows(
                IllegalStateException.class,
                () -> usuarioService.alterarStatus(
                        usuarioId,
                        false
                )
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void devePermitirDesativacaoQuandoExisteOutroAdminAtivo() {

        Usuario outroAdmin = criarUsuario(
                UUID.randomUUID(),
                "Maria",
                "maria@email.com",
                Perfil.ADMIN,
                true
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario, outroAdmin));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.alterarStatus(usuarioId, false);

        assertFalse(resultado.isAtivo());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void devePermitirDesativacaoDeAdminQuandoNaoForUltimoAdminAtivo() {

        Usuario outroAdmin = criarUsuario(
                UUID.randomUUID(),
                "Maria",
                "maria@email.com",
                Perfil.ADMIN,
                true
        );

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.findAll())
                .thenReturn(List.of(usuario, outroAdmin));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                usuarioService.alterarStatus(usuarioId, false);

        assertFalse(resultado.isAtivo());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveImpedirAlteracaoDeStatusDeUsuarioInexistente() {

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.alterarStatus(
                        usuarioId,
                        false
                )
        );

        verify(usuarioRepository, never()).save(any());

        verify(usuarioRepository, never()).findAll();
    }
}
