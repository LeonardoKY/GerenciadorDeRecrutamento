package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Empresa;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.PorteEmpresa;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.EmpresaRepository;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.VagaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmpresaServiceTest {

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private VagaRepository vagaRepository;

    @InjectMocks
    private EmpresaService empresaService;

    private UUID empresaId;
    private Empresa empresa;

    @BeforeEach
    void configurar() {

        empresaId = UUID.randomUUID();

        empresa = criarEmpresa();

        empresa.setId(empresaId);
    }

    // ==========================================
    // CADASTRO
    // ==========================================

    @Test
    void deveCadastrarEmpresaComSucesso() {

        Empresa novaEmpresa = criarEmpresa();

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(false);

        when(empresaRepository.save(novaEmpresa))
                .thenReturn(novaEmpresa);

        Empresa resultado = empresaService.salvar(novaEmpresa);

        assertNotNull(resultado);
        assertEquals("Empresa Teste", resultado.getNome());
        assertEquals("12345678000199", resultado.getCnpj());
        assertEquals(PorteEmpresa.MEDIA, resultado.getPorte());

        verify(empresaRepository).existsByCnpj("12345678000199");
        verify(empresaRepository).save(novaEmpresa);
    }

    @Test
    void deveNormalizarCnpjDuranteOCadastro() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setCnpj("12.345.678/0001-99");

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(false);

        when(empresaRepository.save(novaEmpresa))
                .thenReturn(novaEmpresa);

        Empresa resultado = empresaService.salvar(novaEmpresa);

        assertEquals("12345678000199", resultado.getCnpj());

        verify(empresaRepository).existsByCnpj("12345678000199");
        verify(empresaRepository).save(novaEmpresa);
    }

    @Test
    void deveImpedirCadastroComIdJaInformado() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setId(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void deveImpedirCadastroComCnpjDuplicado() {

        Empresa novaEmpresa = criarEmpresa();

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verify(empresaRepository).existsByCnpj("12345678000199");
        verify(empresaRepository, never()).save(any());
    }

    // ==========================================
    // VALIDAÇÕES DE CADASTRO
    // ==========================================

    @Test
    void deveImpedirCadastroComNomeVazio() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setNome("");

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void deveImpedirCadastroComNomeNulo() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setNome(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void deveImpedirCadastroComAnoDeFundacaoInvalido() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setAnoFundacao(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        novaEmpresa.setAnoFundacao(Year.now().getValue() + 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void devePermitirCadastroComAnoDeFundacaoAtual() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setAnoFundacao(Year.now().getValue());

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(false);

        when(empresaRepository.save(novaEmpresa))
                .thenReturn(novaEmpresa);

        Empresa resultado = empresaService.salvar(novaEmpresa);

        assertNotNull(resultado);
        assertEquals(Year.now().getValue(), resultado.getAnoFundacao());

        verify(empresaRepository).save(novaEmpresa);
    }

    @Test
    void deveImpedirCadastroComQuantidadeDeRecrutadoresNegativa() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setQtdeRecrutadores(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void deveImpedirCadastroComQuantidadeDeClientesNegativa() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setClientesAtivos(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void devePermitirQuantidadeZeroDeRecrutadoresEClientes() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setQtdeRecrutadores(0);
        novaEmpresa.setClientesAtivos(0);

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(false);

        when(empresaRepository.save(novaEmpresa))
                .thenReturn(novaEmpresa);

        Empresa resultado = empresaService.salvar(novaEmpresa);

        assertEquals(0, resultado.getQtdeRecrutadores());
        assertEquals(0, resultado.getClientesAtivos());

        verify(empresaRepository).save(novaEmpresa);
    }

    @Test
    void deveImpedirCadastroSemPorte() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setPorte(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    @Test
    void deveImpedirCadastroComCnpjInvalido() {

        Empresa novaEmpresa = criarEmpresa();

        novaEmpresa.setCnpj("123456");

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        novaEmpresa.setCnpj("ABCDEFGHIJKLMN");

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        novaEmpresa.setCnpj(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.salvar(novaEmpresa)
        );

        verifyNoInteractions(empresaRepository);
    }

    // ==========================================
    // ATUALIZAÇÃO
    // ==========================================

    @Test
    void deveAtualizarEmpresaComSucesso() {

        Empresa dados = criarEmpresa();

        dados.setNome("Empresa Atualizada");
        dados.setAnoFundacao(2000);
        dados.setQtdeRecrutadores(20);
        dados.setClientesAtivos(50);
        dados.setPorte(PorteEmpresa.GRANDE);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(empresaRepository.save(empresa))
                .thenReturn(empresa);

        Empresa resultado = empresaService.atualizar(
                empresaId,
                dados
        );

        assertNotNull(resultado);

        assertEquals("Empresa Atualizada", resultado.getNome());
        assertEquals(2000, resultado.getAnoFundacao());
        assertEquals(20, resultado.getQtdeRecrutadores());
        assertEquals(50, resultado.getClientesAtivos());
        assertEquals(PorteEmpresa.GRANDE, resultado.getPorte());

        verify(empresaRepository).findById(empresaId);
        verify(empresaRepository).save(empresa);
    }

    @Test
    void devePreservarCnpjDuranteAtualizacao() {

        Empresa dados = criarEmpresa();

        dados.setCnpj("98765432000188");

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(empresaRepository.save(empresa))
                .thenReturn(empresa);

        Empresa resultado = empresaService.atualizar(
                empresaId,
                dados
        );

        assertEquals("12345678000199", resultado.getCnpj());

        verify(empresaRepository).save(empresa);
    }

    @Test
    void devePreservarIdDuranteAtualizacao() {

        Empresa dados = criarEmpresa();

        UUID idOriginal = empresa.getId();

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(empresaRepository.save(empresa))
                .thenReturn(empresa);

        Empresa resultado = empresaService.atualizar(
                empresaId,
                dados
        );

        assertEquals(idOriginal, resultado.getId());

        verify(empresaRepository).save(empresa);
    }

    @Test
    void deveImpedirAtualizacaoDeEmpresaInexistente() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.atualizar(empresaId, criarEmpresa())
        );

        verify(empresaRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComDadosInvalidos() {

        Empresa dados = criarEmpresa();

        dados.setNome(null);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.atualizar(empresaId, dados)
        );

        verify(empresaRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComCnpjInvalido() {

        Empresa dados = criarEmpresa();

        dados.setCnpj("123");

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.atualizar(empresaId, dados)
        );

        verify(empresaRepository, never()).save(any());
    }

    // ==========================================
    // EXCLUSÃO
    // ==========================================

    @Test
    void deveExcluirEmpresaSemVagasAssociadas() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(vagaRepository.existsByEmpresaId(empresaId))
                .thenReturn(false);

        empresaService.excluir(empresaId);

        verify(vagaRepository).existsByEmpresaId(empresaId);
        verify(empresaRepository).delete(empresa);
    }

    @Test
    void deveImpedirExclusaoDeEmpresaComVagas() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(vagaRepository.existsByEmpresaId(empresaId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> empresaService.excluir(empresaId)
        );

        verify(empresaRepository, never())
                .delete(any(Empresa.class));
    }

    @Test
    void deveImpedirExclusaoDeEmpresaInexistente() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> empresaService.excluir(empresaId)
        );

        verify(vagaRepository, never())
                .existsByEmpresaId(any());

        verify(empresaRepository, never())
                .delete(any(Empresa.class));
    }

    // ==========================================
    // CONSULTAS
    // ==========================================

    @Test
    void deveBuscarEmpresaPorId() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        Optional<Empresa> resultado =
                empresaService.buscarPorId(empresaId);

        assertTrue(resultado.isPresent());
        assertEquals(empresaId, resultado.get().getId());

        verify(empresaRepository).findById(empresaId);
    }

    @Test
    void deveRetornarVazioQuandoEmpresaNaoExiste() {

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.empty());

        Optional<Empresa> resultado =
                empresaService.buscarPorId(empresaId);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveBuscarEmpresaPorCnpj() {

        when(empresaRepository.findByCnpj("12345678000199"))
                .thenReturn(Optional.of(empresa));

        Optional<Empresa> resultado =
                empresaService.buscarPorCnpj("12.345.678/0001-99");

        assertTrue(resultado.isPresent());
        assertEquals("12345678000199", resultado.get().getCnpj());

        verify(empresaRepository).findByCnpj("12345678000199");
    }

    @Test
    void deveVerificarExistenciaPorCnpj() {

        when(empresaRepository.existsByCnpj("12345678000199"))
                .thenReturn(true);

        boolean resultado =
                empresaService.existePorCnpj("12.345.678/0001-99");

        assertTrue(resultado);

        verify(empresaRepository).existsByCnpj("12345678000199");
    }

    @Test
    void deveBuscarEmpresaPorNome() {

        when(empresaRepository.findByNomeIgnoreCaseContaining("Teste"))
                .thenReturn(List.of(empresa));

        List<Empresa> resultado =
                empresaService.buscarPorNome("Teste");

        assertEquals(1, resultado.size());
        assertEquals(empresa, resultado.get(0));

        verify(empresaRepository)
                .findByNomeIgnoreCaseContaining("Teste");
    }

    @Test
    void deveBuscarEmpresaPorPorte() {

        when(empresaRepository.findByPorte(PorteEmpresa.MEDIA))
                .thenReturn(List.of(empresa));

        List<Empresa> resultado =
                empresaService.buscarPorPorte(PorteEmpresa.MEDIA);

        assertEquals(1, resultado.size());
        assertEquals(PorteEmpresa.MEDIA, resultado.get(0).getPorte());

        verify(empresaRepository).findByPorte(PorteEmpresa.MEDIA);
    }

    @Test
    void deveListarTodasAsEmpresas() {

        when(empresaRepository.findAll())
                .thenReturn(List.of(empresa));

        List<Empresa> resultado = empresaService.listarTodas();

        assertEquals(1, resultado.size());
        assertEquals(empresa, resultado.get(0));

        verify(empresaRepository).findAll();
    }

    // ==========================================
    // MÉTODO AUXILIAR
    // ==========================================

    private Empresa criarEmpresa() {

        Empresa novaEmpresa = new Empresa();

        novaEmpresa.setNome("Empresa Teste");
        novaEmpresa.setAnoFundacao(2010);
        novaEmpresa.setQtdeRecrutadores(10);
        novaEmpresa.setClientesAtivos(25);
        novaEmpresa.setCnpj("12345678000199");
        novaEmpresa.setPorte(PorteEmpresa.MEDIA);

        return novaEmpresa;
    }
}
