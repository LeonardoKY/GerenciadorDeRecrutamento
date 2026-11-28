package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.*;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VagaServiceTest {

    @Mock
    private VagaRepository vagaRepository;

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private ProcessoRepository processoRepository;

    @InjectMocks
    private VagaService vagaService;

    private UUID vagaId;
    private UUID empresaId;

    private Empresa empresa;
    private Vaga vaga;

    @BeforeEach
    void configurar() {

        vagaId = UUID.randomUUID();
        empresaId = UUID.randomUUID();

        empresa = new Empresa();
        empresa.setId(empresaId);
        empresa.setNome("Empresa Teste");

        vaga = new Vaga();

        vaga.setId(vagaId);
        vaga.setAbertura(
                LocalDateTime.of(2026, 11, 1, 8, 0)
        );
        vaga.setFechamento(
                LocalDateTime.of(2026, 12, 1, 18, 0)
        );
        vaga.setSalarioMensal(5000);
        vaga.setModalidade(Modalidade.HIBRIDO);
        vaga.setSenioridade(Senioridade.PLENO);
        vaga.setArea(AreaAtuacao.TECNOLOGIA);
        vaga.setStatus(StatusVaga.ABERTA);
        vaga.setFeedback(8.5f);
        vaga.setEmpresa(empresa);
    }

    // ==========================================
    // CADASTRO
    // ==========================================

    @Test
    void deveCadastrarVagaComSucesso() {

        vaga.setId(null);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(vagaRepository.save(any(Vaga.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vaga resultado = vagaService.salvar(vaga);

        assertNotNull(resultado);
        assertEquals(5000, resultado.getSalarioMensal());
        assertEquals(StatusVaga.ABERTA, resultado.getStatus());
        assertSame(empresa, resultado.getEmpresa());

        verify(empresaRepository).findById(empresaId);
        verify(vagaRepository).save(vaga);
    }

    @Test
    void deveImpedirCadastroComIdJaInformado() {

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroSemEmpresa() {

        vaga.setId(null);
        vaga.setEmpresa(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComEmpresaSemId() {

        Empresa empresaSemId = new Empresa();

        vaga.setId(null);
        vaga.setEmpresa(empresaSemId);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComEmpresaInexistente() {

        vaga.setId(null);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verify(empresaRepository).findById(empresaId);
        verify(vagaRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroSemDataDeAbertura() {

        vaga.setId(null);
        vaga.setAbertura(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComSalarioInvalido() {

        vaga.setId(null);

        vaga.setSalarioMensal(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setSalarioMensal(-1000);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setSalarioMensal(Double.NaN);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setSalarioMensal(Double.POSITIVE_INFINITY);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComFechamentoAnteriorAbertura() {

        vaga.setId(null);

        vaga.setFechamento(
                vaga.getAbertura().minusDays(1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComDadosObrigatoriosNulos() {

        vaga.setId(null);
        vaga.setModalidade(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setModalidade(Modalidade.HIBRIDO);
        vaga.setSenioridade(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setSenioridade(Senioridade.PLENO);
        vaga.setArea(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setArea(AreaAtuacao.TECNOLOGIA);
        vaga.setStatus(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void deveImpedirCadastroComFeedbackInvalido() {

        vaga.setId(null);

        vaga.setFeedback(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setFeedback(10.1f);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setFeedback(Float.NaN);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        vaga.setFeedback(Float.POSITIVE_INFINITY);

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.salvar(vaga)
        );

        verifyNoInteractions(
                empresaRepository,
                vagaRepository
        );
    }

    @Test
    void devePermitirCadastroSemDataDeFechamento() {

        vaga.setId(null);
        vaga.setFechamento(null);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(vagaRepository.save(any(Vaga.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vaga resultado = vagaService.salvar(vaga);

        assertNotNull(resultado);
        assertNull(resultado.getFechamento());

        verify(vagaRepository).save(vaga);
    }

    // ==========================================
    // ATUALIZAÇÃO
    // ==========================================

    @Test
    void deveAtualizarVagaComSucesso() {

        Vaga dados = new Vaga();

        dados.setAbertura(
                LocalDateTime.of(2026, 11, 10, 9, 0)
        );
        dados.setFechamento(
                LocalDateTime.of(2026, 12, 10, 18, 0)
        );
        dados.setSalarioMensal(7000);
        dados.setModalidade(Modalidade.PRESENCIAL);
        dados.setSenioridade(Senioridade.SENIOR);
        dados.setArea(AreaAtuacao.ENGENHARIA);
        dados.setStatus(StatusVaga.FECHADA);
        dados.setFeedback(9.0f);

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(vagaRepository.save(vaga))
                .thenReturn(vaga);

        Vaga resultado = vagaService.atualizar(vagaId, dados);

        assertNotNull(resultado);
        assertEquals(7000, resultado.getSalarioMensal());
        assertEquals(Modalidade.PRESENCIAL, resultado.getModalidade());
        assertEquals(Senioridade.SENIOR, resultado.getSenioridade());
        assertEquals(AreaAtuacao.ENGENHARIA, resultado.getArea());
        assertEquals(StatusVaga.FECHADA, resultado.getStatus());

        assertSame(empresa, resultado.getEmpresa());

        // O feedback não é alterado na atualização.
        assertEquals(8.5f, resultado.getFeedback());

        verify(vagaRepository).findById(vagaId);
        verify(vagaRepository).save(vaga);
    }

    @Test
    void deveImpedirAtualizacaoDeVagaInexistente() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.atualizar(vagaId, vaga)
        );

        verify(vagaRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComDadosInvalidos() {

        Vaga dados = new Vaga();

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.atualizar(vagaId, dados)
        );

        verify(vagaRepository, never()).save(any());
    }

    @Test
    void devePreservarEmpresaOriginalDuranteAtualizacao() {

        Empresa outraEmpresa = new Empresa();
        outraEmpresa.setId(UUID.randomUUID());

        Vaga dados = new Vaga();

        dados.setAbertura(vaga.getAbertura());
        dados.setFechamento(vaga.getFechamento());
        dados.setSalarioMensal(6000);
        dados.setModalidade(Modalidade.HIBRIDO);
        dados.setSenioridade(Senioridade.PLENO);
        dados.setArea(AreaAtuacao.TECNOLOGIA);
        dados.setStatus(StatusVaga.ABERTA);
        dados.setFeedback(8);
        dados.setEmpresa(outraEmpresa);

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(vagaRepository.save(vaga))
                .thenReturn(vaga);

        Vaga resultado = vagaService.atualizar(vagaId, dados);

        assertSame(empresa, resultado.getEmpresa());

        verify(vagaRepository).save(vaga);
        verifyNoInteractions(empresaRepository);
    }

    // ==========================================
    // EXCLUSÃO
    // ==========================================

    @Test
    void deveExcluirVagaSemProcessos() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(processoRepository.existsByVagaId(vagaId))
                .thenReturn(false);

        vagaService.excluir(vagaId);

        verify(processoRepository).existsByVagaId(vagaId);
        verify(vagaRepository).delete(vaga);
    }

    @Test
    void deveImpedirExclusaoDeVagaComProcessos() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        when(processoRepository.existsByVagaId(vagaId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> vagaService.excluir(vagaId)
        );

        verify(vagaRepository, never())
                .delete(any(Vaga.class));
    }

    @Test
    void deveImpedirExclusaoDeVagaInexistente() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> vagaService.excluir(vagaId)
        );

        verify(processoRepository, never())
                .existsByVagaId(any());

        verify(vagaRepository, never())
                .delete(any(Vaga.class));
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    @Test
    void deveBuscarVagaPorId() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.of(vaga));

        Optional<Vaga> resultado =
                vagaService.buscarPorId(vagaId);

        assertTrue(resultado.isPresent());
        assertEquals(vagaId, resultado.get().getId());

        verify(vagaRepository).findById(vagaId);
    }

    @Test
    void deveRetornarVazioQuandoVagaNaoExiste() {

        when(vagaRepository.findById(vagaId))
                .thenReturn(Optional.empty());

        Optional<Vaga> resultado =
                vagaService.buscarPorId(vagaId);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveListarTodasAsVagas() {

        when(vagaRepository.findAll())
                .thenReturn(List.of(vaga));

        List<Vaga> resultado = vagaService.listarTodas();

        assertEquals(1, resultado.size());
        assertEquals(vaga, resultado.get(0));

        verify(vagaRepository).findAll();
    }

    // ==========================================
    // PESQUISA COM SPECIFICATION
    // ==========================================

    @Test
    void deveBuscarVagasComFiltros() {

        when(vagaRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(vaga));

        List<Vaga> resultado = vagaService.buscar(
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                Modalidade.HIBRIDO,
                Senioridade.PLENO,
                AreaAtuacao.TECNOLOGIA,
                StatusVaga.ABERTA
        );

        assertEquals(1, resultado.size());
        assertEquals(vaga, resultado.get(0));

        verify(vagaRepository).findAll(
                any(Specification.class));
    }

    @Test
    void devePermitirPesquisaSemFiltros() {

        when(vagaRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(vaga));

        List<Vaga> resultado = vagaService.buscar(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertEquals(1, resultado.size());

        verify(vagaRepository).findAll(
                any(Specification.class));
    }
}
