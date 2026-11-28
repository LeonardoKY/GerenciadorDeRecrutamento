package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.*;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessoServiceTest {

    @Mock
    private ProcessoRepository processoRepository;

    @Mock
    private CandidatoRepository candidatoRepository;

    @Mock
    private VagaRepository vagaRepository;

    @InjectMocks
    private ProcessoService processoService;

    private UUID candidatoId;
    private UUID vagaId;
    private UUID processoId;

    private Candidato candidato;
    private Vaga vaga;
    private Processo processo;

    @BeforeEach
    void configurar() {

        candidatoId = UUID.randomUUID();
        vagaId = UUID.randomUUID();
        processoId = UUID.randomUUID();

        candidato = new Candidato();
        candidato.setId(candidatoId);

        vaga = new Vaga();
        vaga.setId(vagaId);
        vaga.setStatus(StatusVaga.ABERTA);

        processo = new Processo();
        processo.setId(processoId);
        processo.setCandidato(candidato);
        processo.setVaga(vaga);
        processo.setPretensaoSalarial(5000);
    }

    // ==========================================
    // TESTES DE INSCRIÇÃO
    // ==========================================

    @Test
    void deveRealizarInscricaoComSucesso() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(processoRepository.existsByCandidatoIdAndVagaId(
                candidatoId, vagaId))
                .thenReturn(false);

        when(processoRepository.save(any(Processo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Processo resultado = processoService.inscrever(
                candidatoId,
                vagaId,
                5000
        );

        assertNotNull(resultado);
        assertEquals(candidato, resultado.getCandidato());
        assertEquals(vaga, resultado.getVaga());
        assertEquals(5000, resultado.getPretensaoSalarial());
        assertNotNull(resultado.getInscricao());
        assertEquals(StatusProcesso.INSCRITO, resultado.getStatus());

        verify(processoRepository).save(any(Processo.class));
    }

    @Test
    void deveImpedirInscricaoComIdsNulos() {

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(null, vagaId, 5000)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(candidatoId, null, 5000)
        );

        verifyNoInteractions(
                candidatoRepository,
                vagaRepository,
                processoRepository
        );
    }

    @Test
    void deveImpedirInscricaoComPretensaoSalarialInvalida() {

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 0
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, -1000
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, Double.NaN
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, Double.POSITIVE_INFINITY
                )
        );

        verifyNoInteractions(
                candidatoRepository,
                vagaRepository,
                processoRepository
        );
    }

    @Test
    void deveImpedirInscricaoQuandoCandidatoNaoExiste() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 5000
                )
        );

        verify(vagaRepository, never()).findById(any());
        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirInscricaoQuandoVagaNaoExiste() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 5000
                )
        );

        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirInscricaoEmVagaFechada() {

        vaga.setStatus(StatusVaga.FECHADA);

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        assertThrows(
                IllegalStateException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 5000
                )
        );

        verify(processoRepository, never())
                .existsByCandidatoIdAndVagaId(any(), any());

        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirInscricaoEmVagaCancelada() {

        vaga.setStatus(StatusVaga.CANCELADA);

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        assertThrows(
                IllegalStateException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 5000
                )
        );

        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirInscricaoDuplicada() {

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(processoRepository.existsByCandidatoIdAndVagaId(
                candidatoId, vagaId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> processoService.inscrever(
                        candidatoId, vagaId, 5000
                )
        );

        verify(processoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES DE ATUALIZAÇÃO DE STATUS
    // ==========================================

    @Test
    void deveAtualizarStatusComTransicaoValida() {

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.of(processo));

        when(processoRepository.save(processo))
                .thenReturn(processo);

        Processo resultado = processoService.atualizarStatus(
                processoId,
                StatusProcesso.TRIAGEM
        );

        assertEquals(StatusProcesso.TRIAGEM, resultado.getStatus());

        verify(processoRepository).save(processo);
    }

    @Test
    void deveImpedirAtualizacaoComStatusNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.atualizarStatus(
                        processoId, null
                )
        );

        verify(processoRepository, never()).findById(any());
        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoDeProcessoInexistente() {

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.atualizarStatus(
                        processoId,
                        StatusProcesso.TRIAGEM
                )
        );

        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirReprovacaoDiretaDeProcessoInscrito() {

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.of(processo));

        assertEquals(StatusProcesso.INSCRITO, processo.getStatus());

        assertThrows(
                IllegalStateException.class,
                () -> processoService.atualizarStatus(
                        processoId,
                        StatusProcesso.REPROVADO
                )
        );

        assertEquals(StatusProcesso.INSCRITO, processo.getStatus());

        verify(processoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAlteracaoDeProcessoJaFinalizado() {

        processo.atualizarStatus(StatusProcesso.TRIAGEM);
        processo.atualizarStatus(StatusProcesso.REPROVADO);

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.of(processo));

        assertThrows(
                IllegalStateException.class,
                () -> processoService.atualizarStatus(
                        processoId,
                        StatusProcesso.ENTREVISTA
                )
        );

        verify(processoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES DE CONSULTA
    // ==========================================

    @Test
    void deveBuscarProcessoPorId() {

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.of(processo));

        Optional<Processo> resultado =
                processoService.buscarPorId(processoId);

        assertTrue(resultado.isPresent());
        assertEquals(processoId, resultado.get().getId());
    }

    @Test
    void deveRetornarVazioQuandoProcessoNaoExiste() {

        when(processoRepository.findById(processoId))
                .thenReturn(Optional.empty());

        Optional<Processo> resultado =
                processoService.buscarPorId(processoId);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarProcessosPorCandidato() {

        when(candidatoRepository.existsById(candidatoId))
                .thenReturn(true);

        when(processoRepository.findByCandidatoId(candidatoId))
                .thenReturn(List.of(processo));

        List<Processo> resultado =
                processoService.buscarPorCandidato(candidatoId);

        assertEquals(1, resultado.size());
        assertEquals(processo, resultado.get(0));
    }

    @Test
    void deveImpedirBuscaPorCandidatoInexistente() {

        when(candidatoRepository.existsById(candidatoId))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.buscarPorCandidato(candidatoId)
        );

        verify(processoRepository, never())
                .findByCandidatoId(any());
    }

    @Test
    void deveBuscarProcessosPorVaga() {

        when(vagaRepository.existsById(vagaId))
                .thenReturn(true);

        when(processoRepository.findByVagaId(vagaId))
                .thenReturn(List.of(processo));

        List<Processo> resultado =
                processoService.buscarPorVaga(vagaId);

        assertEquals(1, resultado.size());
        assertEquals(processo, resultado.get(0));
    }

    @Test
    void deveImpedirBuscaPorVagaInexistente() {

        when(vagaRepository.existsById(vagaId))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> processoService.buscarPorVaga(vagaId)
        );

        verify(processoRepository, never())
                .findByVagaId(any());
    }

    @Test
    void deveListarTodosOsProcessos() {

        when(processoRepository.findAll())
                .thenReturn(List.of(processo));

        List<Processo> resultado =
                processoService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals(processo, resultado.get(0));

        verify(processoRepository).findAll();
    }
}
