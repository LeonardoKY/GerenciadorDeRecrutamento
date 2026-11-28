
package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Candidato;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Endereco;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Genero;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.NivelFormacao;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.CandidatoRepository;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.ProcessoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidatoServiceTest {

    @Mock
    private CandidatoRepository candidatoRepository;

    @Mock
    private ProcessoRepository processoRepository;

    @InjectMocks
    private CandidatoService candidatoService;

    private UUID candidatoId;

    private Candidato candidato;

    private Endereco endereco;

    @BeforeEach
    void configurar() {

        candidatoId = UUID.randomUUID();

        candidato = new Candidato();

        candidato.setId(candidatoId);
        candidato.setNome("João Silva");
        candidato.setCpf("12345678901");
        candidato.setEmail("joao@email.com");
        candidato.setNascimento(LocalDate.of(1995, 5, 10));
        candidato.setAnosExperiencia(5);
        candidato.setGenero(Genero.MASCULINO);
        candidato.setFormacao(NivelFormacao.GRADUACAO);

        endereco = new Endereco();

        candidato.setEndereco(endereco);
    }

    // ==========================================
    // TESTES DE CADASTRO
    // ==========================================

    @Test
    void deveCadastrarCandidatoComSucesso() {

        when(candidatoRepository.existsByCpf(candidato.getCpf()))
                .thenReturn(false);

        when(candidatoRepository.existsByEmail(candidato.getEmail()))
                .thenReturn(false);

        when(candidatoRepository.save(candidato))
                .thenReturn(candidato);

        Candidato resultado = candidatoService.salvar(candidato);

        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        assertEquals("12345678901", resultado.getCpf());
        assertEquals("joao@email.com", resultado.getEmail());

        verify(candidatoRepository).save(candidato);
    }

    @Test
    void deveCadastrarCandidatoComCpfFormatadoENormalizar() {

        candidato.setCpf("123.456.789-01");

        when(candidatoRepository.existsByCpf("12345678901"))
                .thenReturn(false);

        when(candidatoRepository.existsByEmail(candidato.getEmail()))
                .thenReturn(false);

        when(candidatoRepository.save(candidato))
                .thenReturn(candidato);

        Candidato resultado = candidatoService.salvar(candidato);

        assertNotNull(resultado);
        assertEquals("12345678901", resultado.getCpf());

        verify(candidatoRepository).existsByCpf("12345678901");
        verify(candidatoRepository).save(candidato);
    }

    @Test
    void deveImpedirCadastroComCpfDeDezDigitos() {

        candidato.setCpf("1234567890");

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.salvar(candidato)
        );

        verifyNoInteractions(candidatoRepository);
    }

    @Test
    void deveImpedirCadastroComCpfDeDozeDigitos() {

        candidato.setCpf("123456789012");

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.salvar(candidato)
        );

        verifyNoInteractions(candidatoRepository);
    }

    @Test
    void deveImpedirCadastroComCpfEmFormatoInvalido() {

        candidato.setCpf("123.456.78901");

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.salvar(candidato)
        );

        verifyNoInteractions(candidatoRepository);
    }

    @Test
    void deveImpedirCadastroComCpfNulo() {

        candidato.setCpf(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.salvar(candidato)
        );

        verifyNoInteractions(candidatoRepository);
    }

    @Test
    void deveImpedirCadastroComCpfVazio() {

        candidato.setCpf("");

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.salvar(candidato)
        );

        verifyNoInteractions(candidatoRepository);
    }

    @Test
    void deveImpedirCadastroComCpfDuplicado() {

        when(candidatoRepository.existsByCpf(candidato.getCpf()))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> candidatoService.salvar(candidato)
        );

        verify(candidatoRepository, never()).save(any());
        verify(candidatoRepository, never())
                .existsByEmail(any());
    }

    @Test
    void deveImpedirCadastroComEmailDuplicado() {

        when(candidatoRepository.existsByCpf(candidato.getCpf()))
                .thenReturn(false);

        when(candidatoRepository.existsByEmail(candidato.getEmail()))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> candidatoService.salvar(candidato)
        );

        verify(candidatoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES DE ATUALIZAÇÃO
    // ==========================================

    @Test
    void deveAtualizarCandidatoComSucesso() {

        Candidato dados = new Candidato();

        dados.setNome("João Santos");
        dados.setCpf("12345678901");
        dados.setEmail("joao.novo@email.com");
        dados.setNascimento(LocalDate.of(1995, 5, 10));
        dados.setAnosExperiencia(7);
        dados.setGenero(Genero.MASCULINO);
        dados.setFormacao(NivelFormacao.POS_GRADUACAO);

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(candidatoRepository.existsByCpfAndIdNot(
                dados.getCpf(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.existsByEmailAndIdNot(
                dados.getEmail(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.save(candidato))
                .thenReturn(candidato);

        Candidato resultado =
                candidatoService.atualizar(candidatoId, dados);

        assertEquals("João Santos", resultado.getNome());
        assertEquals("12345678901", resultado.getCpf());
        assertEquals("joao.novo@email.com", resultado.getEmail());
        assertEquals(7, resultado.getAnosExperiencia());
        assertEquals(
                NivelFormacao.POS_GRADUACAO,
                resultado.getFormacao()
        );

        // O endereço original deve ser preservado.
        assertSame(endereco, resultado.getEndereco());

        verify(candidatoRepository).save(candidato);
    }

    @Test
    void deveAtualizarCandidatoComCpfFormatadoENormalizar() {

        candidato.setCpf("123.456.789-01");

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(candidatoRepository.existsByCpfAndIdNot(
                "12345678901", candidatoId))
                .thenReturn(false);

        when(candidatoRepository.existsByEmailAndIdNot(
                candidato.getEmail(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.save(candidato))
                .thenReturn(candidato);

        Candidato resultado =
                candidatoService.atualizar(candidatoId, candidato);

        assertEquals("12345678901", resultado.getCpf());

        verify(candidatoRepository).existsByCpfAndIdNot(
                "12345678901", candidatoId);

        verify(candidatoRepository).save(candidato);
    }

    @Test
    void deveImpedirAtualizacaoComCpfInvalido() {

        candidato.setCpf("1234567890");

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.atualizar(
                        candidatoId, candidato
                )
        );

        verify(candidatoRepository, never())
                .existsByCpfAndIdNot(any(), any());

        verify(candidatoRepository, never()).save(any());
    }

    @Test
    void devePermitirManterCpfEEmailDoProprioCandidato() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(candidatoRepository.existsByCpfAndIdNot(
                candidato.getCpf(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.existsByEmailAndIdNot(
                candidato.getEmail(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.save(candidato))
                .thenReturn(candidato);

        Candidato resultado =
                candidatoService.atualizar(candidatoId, candidato);

        assertNotNull(resultado);

        verify(candidatoRepository).save(candidato);
    }

    @Test
    void deveImpedirAtualizacaoDeCandidatoInexistente() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.atualizar(
                        candidatoId, candidato
                )
        );

        verify(candidatoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComCpfDeOutroCandidato() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(candidatoRepository.existsByCpfAndIdNot(
                candidato.getCpf(), candidatoId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> candidatoService.atualizar(
                        candidatoId, candidato
                )
        );

        verify(candidatoRepository, never())
                .existsByEmailAndIdNot(any(), any());

        verify(candidatoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComEmailDeOutroCandidato() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(candidatoRepository.existsByCpfAndIdNot(
                candidato.getCpf(), candidatoId))
                .thenReturn(false);

        when(candidatoRepository.existsByEmailAndIdNot(
                candidato.getEmail(), candidatoId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> candidatoService.atualizar(
                        candidatoId, candidato
                )
        );

        verify(candidatoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES DE EXCLUSÃO
    // ==========================================

    @Test
    void deveExcluirCandidatoSemProcessos() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(processoRepository.existsByCandidatoId(candidatoId))
                .thenReturn(false);

        candidatoService.excluir(candidatoId);

        verify(candidatoRepository).delete(candidato);
    }

    @Test
    void deveImpedirExclusaoDeCandidatoComProcessos() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(processoRepository.existsByCandidatoId(candidatoId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> candidatoService.excluir(candidatoId)
        );

        verify(candidatoRepository, never())
                .delete(any(Candidato.class));
    }

    @Test
    void deveImpedirExclusaoDeCandidatoInexistente() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> candidatoService.excluir(candidatoId)
        );

        verify(processoRepository, never())
                .existsByCandidatoId(any());

        verify(candidatoRepository, never())
                .delete(any(Candidato.class));
    }

    // ==========================================
    // TESTES DE CONSULTA
    // ==========================================

    @Test
    void deveBuscarCandidatoPorId() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        Optional<Candidato> resultado =
                candidatoService.buscarPorId(candidatoId);

        assertTrue(resultado.isPresent());
        assertEquals(candidatoId, resultado.get().getId());
    }

    @Test
    void deveBuscarCandidatoPorCpf() {

        when(candidatoRepository.findByCpf("12345678901"))
                .thenReturn(Optional.of(candidato));

        Optional<Candidato> resultado =
                candidatoService.buscarPorCpf("12345678901");

        assertTrue(resultado.isPresent());
        assertEquals(candidato.getCpf(), resultado.get().getCpf());
    }

    @Test
    void deveBuscarCandidatoPorCpfFormatado() {

        when(candidatoRepository.findByCpf("12345678901"))
                .thenReturn(Optional.of(candidato));

        Optional<Candidato> resultado =
                candidatoService.buscarPorCpf("123.456.789-01");

        assertTrue(resultado.isPresent());

        verify(candidatoRepository).findByCpf("12345678901");
    }

    @Test
    void deveVerificarExistenciaDeCpf() {

        when(candidatoRepository.existsByCpf("12345678901"))
                .thenReturn(true);

        boolean resultado =
                candidatoService.existePorCpf("12345678901");

        assertTrue(resultado);
    }

    @Test
    void deveVerificarExistenciaDeCpfFormatado() {

        when(candidatoRepository.existsByCpf("12345678901"))
                .thenReturn(true);

        boolean resultado =
                candidatoService.existePorCpf("123.456.789-01");

        assertTrue(resultado);

        verify(candidatoRepository).existsByCpf("12345678901");
    }

    @Test
    void deveListarTodosOsCandidatos() {

        when(candidatoRepository.findAll())
                .thenReturn(List.of(candidato));

        List<Candidato> resultado =
                candidatoService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals(candidato, resultado.get(0));

        verify(candidatoRepository).findAll();
    }

    // ==========================================
    // TESTES DE PESQUISA COM SPECIFICATION
    // ==========================================

    @Test
    void deveBuscarCandidatosComFiltros() {

        when(candidatoRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(candidato));

        List<Candidato> resultado =
                candidatoService.buscar(
                        "João",
                        "12345678901",
                        "joao@email.com",
                        "GRADUACAO",
                        "São Paulo",
                        "SP"
                );

        assertEquals(1, resultado.size());
        assertEquals(candidato, resultado.get(0));

        verify(candidatoRepository).findAll(
                any(Specification.class));
    }

    @Test
    void devePermitirBuscaSemFiltros() {

        when(candidatoRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(candidato));

        List<Candidato> resultado =
                candidatoService.buscar(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        assertEquals(1, resultado.size());

        verify(candidatoRepository).findAll(
                any(Specification.class));
    }
}
