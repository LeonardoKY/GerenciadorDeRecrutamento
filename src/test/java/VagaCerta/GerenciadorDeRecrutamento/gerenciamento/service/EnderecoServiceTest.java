package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.service;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Candidato;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Empresa;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Endereco;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.CandidatoRepository;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.EmpresaRepository;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository.EnderecoRepository;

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
class EnderecoServiceTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private CandidatoRepository candidatoRepository;

    @InjectMocks
    private EnderecoService enderecoService;

    private UUID enderecoId;
    private UUID empresaId;
    private UUID candidatoId;

    private Empresa empresa;
    private Candidato candidato;

    @BeforeEach
    void setUp() {
        enderecoId = UUID.randomUUID();
        empresaId = UUID.randomUUID();
        candidatoId = UUID.randomUUID();

        empresa = new Empresa();
        empresa.setId(empresaId);

        candidato = new Candidato();
        candidato.setId(candidatoId);
    }

    // --------------------------------------------------
    // MÉTODO AUXILIAR
    // --------------------------------------------------

    // Cria um endereço novo, sem ID.
    private Endereco criarEndereco() {
        Endereco endereco = new Endereco();

        endereco.setCep("12345678");
        endereco.setNumero(100);
        endereco.setComplemento("Sala 5");
        endereco.setLogradouro("Rua das Flores");
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        return endereco;
    }

    // --------------------------------------------------
    // BUSCAR POR ID
    // --------------------------------------------------

    @Test
    void deveBuscarEnderecoPorId() {
        Endereco endereco = criarEndereco();
        endereco.setId(enderecoId);

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(endereco));

        Optional<Endereco> resultado =
                enderecoService.buscarPorId(enderecoId);

        assertTrue(resultado.isPresent());
        assertEquals(enderecoId, resultado.get().getId());

        verify(enderecoRepository).findById(enderecoId);
    }

    @Test
    void deveRetornarVazioQuandoEnderecoNaoExistir() {
        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.empty());

        Optional<Endereco> resultado =
                enderecoService.buscarPorId(enderecoId);

        assertTrue(resultado.isEmpty());

        verify(enderecoRepository).findById(enderecoId);
    }

    // --------------------------------------------------
    // LISTAR ENDEREÇOS DA EMPRESA
    // --------------------------------------------------

    @Test
    void deveListarEnderecosDaEmpresa() {
        Endereco endereco = criarEndereco();
        endereco.setId(enderecoId);
        endereco.setEmpresa(empresa);

        when(empresaRepository.existsById(empresaId))
                .thenReturn(true);

        when(enderecoRepository.findByEmpresaId(empresaId))
                .thenReturn(List.of(endereco));

        List<Endereco> resultado =
                enderecoService.listarPorEmpresa(empresaId);

        assertEquals(1, resultado.size());
        assertEquals(empresa, resultado.get(0).getEmpresa());

        verify(empresaRepository).existsById(empresaId);
        verify(enderecoRepository).findByEmpresaId(empresaId);
    }

    @Test
    void deveRetornarListaVaziaQuandoEmpresaNaoPossuirEnderecos() {
        when(empresaRepository.existsById(empresaId))
                .thenReturn(true);

        when(enderecoRepository.findByEmpresaId(empresaId))
                .thenReturn(List.of());

        List<Endereco> resultado =
                enderecoService.listarPorEmpresa(empresaId);

        assertTrue(resultado.isEmpty());

        verify(enderecoRepository).findByEmpresaId(empresaId);
    }

    @Test
    void deveImpedirListagemDeEnderecosDeEmpresaInexistente() {
        when(empresaRepository.existsById(empresaId))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.listarPorEmpresa(empresaId)
        );

        verify(empresaRepository).existsById(empresaId);
        verifyNoInteractions(enderecoRepository);
    }

    // --------------------------------------------------
    // BUSCAR ENDEREÇO DO CANDIDATO
    // --------------------------------------------------

    @Test
    void deveBuscarEnderecoDoCandidato() {
        Endereco endereco = criarEndereco();
        endereco.setId(enderecoId);
        endereco.setCandidato(candidato);

        when(candidatoRepository.existsById(candidatoId))
                .thenReturn(true);

        when(enderecoRepository.findByCandidatoId(candidatoId))
                .thenReturn(Optional.of(endereco));

        Optional<Endereco> resultado =
                enderecoService.buscarPorCandidato(candidatoId);

        assertTrue(resultado.isPresent());
        assertEquals(candidato, resultado.get().getCandidato());

        verify(candidatoRepository).existsById(candidatoId);
        verify(enderecoRepository).findByCandidatoId(candidatoId);
    }

    @Test
    void deveRetornarVazioQuandoCandidatoNaoPossuirEndereco() {
        when(candidatoRepository.existsById(candidatoId))
                .thenReturn(true);

        when(enderecoRepository.findByCandidatoId(candidatoId))
                .thenReturn(Optional.empty());

        Optional<Endereco> resultado =
                enderecoService.buscarPorCandidato(candidatoId);

        assertTrue(resultado.isEmpty());

        verify(enderecoRepository).findByCandidatoId(candidatoId);
    }

    @Test
    void deveImpedirBuscaDeEnderecoDeCandidatoInexistente() {
        when(candidatoRepository.existsById(candidatoId))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.buscarPorCandidato(candidatoId)
        );

        verify(candidatoRepository).existsById(candidatoId);
        verifyNoInteractions(enderecoRepository);
    }

    // --------------------------------------------------
    // CADASTRAR ENDEREÇO PARA EMPRESA
    // --------------------------------------------------

    @Test
    void deveCadastrarEnderecoParaEmpresaComSucesso() {
        Endereco endereco = criarEndereco();

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaEmpresa(empresaId, endereco);

        assertNotNull(resultado);
        assertEquals(empresa, resultado.getEmpresa());
        assertNull(resultado.getCandidato());
        assertEquals("12345678", resultado.getCep());

        verify(empresaRepository).findById(empresaId);
        verify(enderecoRepository).save(endereco);
    }

    @Test
    void deveNormalizarCepDuranteCadastroParaEmpresa() {
        Endereco endereco = criarEndereco();
        endereco.setCep("12345-678");

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaEmpresa(empresaId, endereco);

        assertEquals("12345678", resultado.getCep());
    }

    @Test
    void deveImpedirCadastroParaEmpresaInexistente() {
        Endereco endereco = criarEndereco();

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verify(empresaRepository).findById(empresaId);
        verify(enderecoRepository, never()).save(any());
    }

    @Test
    void deveImpedirCadastroComIdInformado() {
        Endereco endereco = criarEndereco();
        endereco.setId(enderecoId);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    // --------------------------------------------------
    // CADASTRAR ENDEREÇO PARA CANDIDATO
    // --------------------------------------------------

    @Test
    void deveCadastrarEnderecoParaCandidatoComSucesso() {
        Endereco endereco = criarEndereco();

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(enderecoRepository.existsByCandidatoId(candidatoId))
                .thenReturn(false);

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaCandidato(candidatoId, endereco);

        assertNotNull(resultado);
        assertEquals(candidato, resultado.getCandidato());
        assertNull(resultado.getEmpresa());
        assertEquals("12345678", resultado.getCep());

        verify(candidatoRepository).findById(candidatoId);
        verify(enderecoRepository).existsByCandidatoId(candidatoId);
        verify(enderecoRepository).save(endereco);
    }

    @Test
    void deveImpedirCadastroParaCandidatoInexistente() {
        Endereco endereco = criarEndereco();

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaCandidato(candidatoId, endereco)
        );

        verify(candidatoRepository).findById(candidatoId);
        verify(enderecoRepository, never()).save(any());
        verify(enderecoRepository, never()).existsByCandidatoId(any());
    }

    @Test
    void deveImpedirCadastroDeSegundoEnderecoParaCandidato() {
        Endereco endereco = criarEndereco();

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(enderecoRepository.existsByCandidatoId(candidatoId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> enderecoService.salvarParaCandidato(candidatoId, endereco)
        );

        verify(enderecoRepository).existsByCandidatoId(candidatoId);
        verify(enderecoRepository, never()).save(any());
    }

    @Test
    void deveGarantirQueEnderecoDeCandidatoNaoPertencaAEmpresa() {
        Endereco endereco = criarEndereco();

        when(candidatoRepository.findById(candidatoId))
                .thenReturn(Optional.of(candidato));

        when(enderecoRepository.existsByCandidatoId(candidatoId))
                .thenReturn(false);

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaCandidato(candidatoId, endereco);

        assertEquals(candidato, resultado.getCandidato());
        assertNull(resultado.getEmpresa());
    }

    @Test
    void deveGarantirQueEnderecoDeEmpresaNaoPertencaACandidato() {
        Endereco endereco = criarEndereco();

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaEmpresa(empresaId, endereco);

        assertEquals(empresa, resultado.getEmpresa());
        assertNull(resultado.getCandidato());
    }

    @Test
    void deveImpedirCadastroComEnderecoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, null)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    // --------------------------------------------------
    // VALIDAÇÕES DOS CAMPOS
    // --------------------------------------------------

    @Test
    void deveImpedirCepInvalido() {
        Endereco endereco = criarEndereco();
        endereco.setCep("1234567");

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void deveImpedirNumeroNegativo() {
        Endereco endereco = criarEndereco();
        endereco.setNumero(-1);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void devePermitirNumeroZero() {
        Endereco endereco = criarEndereco();
        endereco.setNumero(0);

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaEmpresa(empresaId, endereco);

        assertEquals(0, resultado.getNumero());
    }

    @Test
    void deveImpedirLogradouroVazio() {
        Endereco endereco = criarEndereco();
        endereco.setLogradouro("");

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void deveImpedirBairroNulo() {
        Endereco endereco = criarEndereco();
        endereco.setBairro(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void deveImpedirCidadeEmBranco() {
        Endereco endereco = criarEndereco();
        endereco.setCidade("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void deveImpedirEstadoNulo() {
        Endereco endereco = criarEndereco();
        endereco.setEstado(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, endereco)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    @Test
    void devePermitirComplementoVazio() {
        Endereco endereco = criarEndereco();
        endereco.setComplemento("");

        when(empresaRepository.findById(empresaId))
                .thenReturn(Optional.of(empresa));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.salvarParaEmpresa(empresaId, endereco);

        assertEquals("", resultado.getComplemento());
    }

    @Test
    void deveImpedirCamposComMaisDeCinquentaCaracteres() {
        String textoGrande = "A".repeat(51);

        Endereco enderecoLogradouro = criarEndereco();
        enderecoLogradouro.setLogradouro(textoGrande);

        Endereco enderecoBairro = criarEndereco();
        enderecoBairro.setBairro(textoGrande);

        Endereco enderecoCidade = criarEndereco();
        enderecoCidade.setCidade(textoGrande);

        Endereco enderecoEstado = criarEndereco();
        enderecoEstado.setEstado(textoGrande);

        Endereco enderecoComplemento = criarEndereco();
        enderecoComplemento.setComplemento(textoGrande);

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, enderecoLogradouro)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, enderecoBairro)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, enderecoCidade)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, enderecoEstado)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.salvarParaEmpresa(empresaId, enderecoComplemento)
        );

        verifyNoInteractions(empresaRepository, enderecoRepository);
    }

    // --------------------------------------------------
    // ATUALIZAR ENDEREÇO
    // --------------------------------------------------

    @Test
    void deveAtualizarEnderecoComSucesso() {
        Endereco enderecoExistente = criarEndereco();
        enderecoExistente.setId(enderecoId);
        enderecoExistente.setEmpresa(empresa);

        Endereco novosDados = criarEndereco();
        novosDados.setCep("98765-432");
        novosDados.setNumero(200);
        novosDados.setLogradouro(" Avenida Brasil ");
        novosDados.setBairro(" Jardim ");
        novosDados.setCidade(" Campinas ");
        novosDados.setEstado(" SP ");
        novosDados.setComplemento(" Conjunto 10 ");

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(enderecoExistente));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.atualizar(enderecoId, novosDados);

        assertEquals("98765432", resultado.getCep());
        assertEquals(200, resultado.getNumero());
        assertEquals("Avenida Brasil", resultado.getLogradouro());
        assertEquals("Jardim", resultado.getBairro());
        assertEquals("Campinas", resultado.getCidade());
        assertEquals("SP", resultado.getEstado());
        assertEquals("Conjunto 10", resultado.getComplemento());

        // A atualização preserva o proprietário.
        assertEquals(empresa, resultado.getEmpresa());
        assertNull(resultado.getCandidato());

        verify(enderecoRepository).findById(enderecoId);
        verify(enderecoRepository).save(enderecoExistente);
    }

    @Test
    void devePreservarCandidatoDuranteAtualizacao() {
        Endereco enderecoExistente = criarEndereco();
        enderecoExistente.setId(enderecoId);
        enderecoExistente.setCandidato(candidato);

        Endereco novosDados = criarEndereco();
        novosDados.setNumero(300);

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(enderecoExistente));

        when(enderecoRepository.save(any(Endereco.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Endereco resultado =
                enderecoService.atualizar(enderecoId, novosDados);

        assertEquals(candidato, resultado.getCandidato());
        assertNull(resultado.getEmpresa());
        assertEquals(300, resultado.getNumero());
    }

    @Test
    void deveImpedirAtualizacaoDeEnderecoInexistente() {
        Endereco novosDados = criarEndereco();

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.atualizar(enderecoId, novosDados)
        );

        verify(enderecoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComDadosNulos() {
        Endereco enderecoExistente = criarEndereco();
        enderecoExistente.setId(enderecoId);

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(enderecoExistente));

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.atualizar(enderecoId, null)
        );

        verify(enderecoRepository, never()).save(any());
    }

    @Test
    void deveImpedirAtualizacaoComCepInvalido() {
        Endereco enderecoExistente = criarEndereco();
        enderecoExistente.setId(enderecoId);

        Endereco novosDados = criarEndereco();
        novosDados.setCep("123");

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(enderecoExistente));

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.atualizar(enderecoId, novosDados)
        );

        verify(enderecoRepository, never()).save(any());
    }

    // --------------------------------------------------
    // EXCLUIR ENDEREÇO
    // --------------------------------------------------

    @Test
    void deveExcluirEnderecoComSucesso() {
        Endereco endereco = criarEndereco();
        endereco.setId(enderecoId);

        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.of(endereco));

        assertDoesNotThrow(
                () -> enderecoService.excluir(enderecoId)
        );

        verify(enderecoRepository).findById(enderecoId);
        verify(enderecoRepository).delete(endereco);
    }

    @Test
    void deveImpedirExclusaoDeEnderecoInexistente() {
        when(enderecoRepository.findById(enderecoId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> enderecoService.excluir(enderecoId)
        );

        verify(enderecoRepository, never()).delete(any());
    }
}
