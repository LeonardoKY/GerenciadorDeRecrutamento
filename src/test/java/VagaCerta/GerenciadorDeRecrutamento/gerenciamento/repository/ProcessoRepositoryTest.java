
package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.*;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:processo-test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS APP",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProcessoRepositoryTest {

    @Autowired
    private ProcessoRepository processoRepository;

    @Autowired
    private CandidatoRepository candidatoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private VagaRepository vagaRepository;

    // --------------------------------------------------
    // TESTES DE EXISTÊNCIA DE PROCESSOS
    // --------------------------------------------------

    @Test
    void deveRetornarVerdadeiroQuandoCandidatoJaEstiverInscritoNaVaga() {

        Candidato candidato = criarCandidato();
        Vaga vaga = criarVaga(criarEmpresa());

        processoRepository.save(criarProcesso(candidato, vaga));

        boolean existe =
                processoRepository.existsByCandidatoIdAndVagaId(
                        candidato.getId(),
                        vaga.getId()
                );

        assertThat(existe).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoCandidatoNaoEstiverInscritoNaVaga() {

        Candidato candidato = criarCandidato();
        Vaga vaga = criarVaga(criarEmpresa());

        boolean existe =
                processoRepository.existsByCandidatoIdAndVagaId(
                        candidato.getId(),
                        vaga.getId()
                );

        assertThat(existe).isFalse();
    }

    @Test
    void deveRetornarVerdadeiroQuandoCandidatoPossuirProcessos() {

        Candidato candidato = criarCandidato();
        Vaga vaga = criarVaga(criarEmpresa());

        processoRepository.save(criarProcesso(candidato, vaga));

        boolean existe =
                processoRepository.existsByCandidatoId(candidato.getId());

        assertThat(existe).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoCandidatoNaoPossuirProcessos() {

        Candidato candidato = criarCandidato();

        boolean existe =
                processoRepository.existsByCandidatoId(candidato.getId());

        assertThat(existe).isFalse();
    }

    @Test
    void deveRetornarVerdadeiroQuandoVagaPossuirProcessos() {

        Candidato candidato = criarCandidato();
        Vaga vaga = criarVaga(criarEmpresa());

        processoRepository.save(criarProcesso(candidato, vaga));

        boolean existe =
                processoRepository.existsByVagaId(vaga.getId());

        assertThat(existe).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoVagaNaoPossuirProcessos() {

        Vaga vaga = criarVaga(criarEmpresa());

        boolean existe =
                processoRepository.existsByVagaId(vaga.getId());

        assertThat(existe).isFalse();
    }

    // --------------------------------------------------
    // TESTES DE CONSULTA POR CANDIDATO
    // --------------------------------------------------

    @Test
    void deveBuscarTodosOsProcessosDeUmCandidato() {

        Candidato candidato = criarCandidato();

        Vaga vaga1 = criarVaga(criarEmpresa());
        Vaga vaga2 = criarVaga(criarEmpresa());

        processoRepository.save(criarProcesso(candidato, vaga1));
        processoRepository.save(criarProcesso(candidato, vaga2));

        List<Processo> processos =
                processoRepository.findByCandidatoId(candidato.getId());

        assertThat(processos).hasSize(2);
        assertThat(processos)
                .allMatch(processo ->
                        processo.getCandidato().getId().equals(candidato.getId()));
    }

    @Test
    void deveRetornarListaVaziaQuandoCandidatoNaoPossuirProcessos() {

        Candidato candidato = criarCandidato();

        List<Processo> processos =
                processoRepository.findByCandidatoId(candidato.getId());

        assertThat(processos).isEmpty();
    }

    // --------------------------------------------------
    // TESTES DE CONSULTA POR VAGA
    // --------------------------------------------------

    @Test
    void deveBuscarTodosOsProcessosDeUmaVaga() {

        Vaga vaga = criarVaga(criarEmpresa());

        Candidato candidato1 = criarCandidato();
        Candidato candidato2 = criarCandidato();

        processoRepository.save(criarProcesso(candidato1, vaga));
        processoRepository.save(criarProcesso(candidato2, vaga));

        List<Processo> processos =
                processoRepository.findByVagaId(vaga.getId());

        assertThat(processos).hasSize(2);
        assertThat(processos)
                .allMatch(processo ->
                        processo.getVaga().getId().equals(vaga.getId()));
    }

    @Test
    void deveRetornarListaVaziaQuandoVagaNaoPossuirProcessos() {

        Vaga vaga = criarVaga(criarEmpresa());

        List<Processo> processos =
                processoRepository.findByVagaId(vaga.getId());

        assertThat(processos).isEmpty();
    }

    // --------------------------------------------------
    // MÉTODOS AUXILIARES
    // --------------------------------------------------

    private Candidato criarCandidato() {

        Candidato candidato = new Candidato();

        candidato.setNome("Candidato Teste");
        candidato.setCpf(gerarCpf());
        candidato.setEmail(gerarEmail());
        candidato.setNascimento(LocalDate.of(2000, 1, 1));
        candidato.setGenero(Genero.NAO_INFORMADO);
        candidato.setFormacao(NivelFormacao.GRADUACAO);
        candidato.setAnosExperiencia(2);

        return candidatoRepository.save(candidato);
    }

    private Empresa criarEmpresa() {

        Empresa empresa = new Empresa();

        empresa.setNome("Empresa Teste");
        empresa.setCnpj(gerarCnpj());
        empresa.setAnoFundacao(2000);
        empresa.setQtdeRecrutadores(5);
        empresa.setPorte(PorteEmpresa.PEQUENA);

        return empresaRepository.save(empresa);
    }

    private Vaga criarVaga(Empresa empresa) {

        Vaga vaga = new Vaga();

        vaga.setAbertura(
                LocalDateTime.of(2026, 10, 15, 8, 0)
        );

        vaga.setFechamento(
                LocalDateTime.of(2026, 11, 15, 18, 0)
        );

        vaga.setSalarioMensal(5000);
        vaga.setModalidade(Modalidade.HIBRIDO);
        vaga.setSenioridade(Senioridade.PLENO);
        vaga.setArea(AreaAtuacao.TECNOLOGIA);
        vaga.setStatus(StatusVaga.ABERTA);
        vaga.setFeedback(8.5f);
        vaga.setEmpresa(empresa);

        return vagaRepository.save(vaga);
    }

    private Processo criarProcesso(Candidato candidato, Vaga vaga) {

        Processo processo = new Processo();

        processo.setPretensaoSalarial(5000);
        processo.setInscricao(
                LocalDateTime.of(2026, 10, 20, 10, 0)
        );

        processo.setCandidato(candidato);
        processo.setVaga(vaga);

        return processoRepository.save(processo);
    }

    private String gerarCpf() {
        return String.format("%011d", System.nanoTime() % 100000000000L);
    }

    private String gerarEmail() {
        return "candidato" + System.nanoTime() + "@teste.com";
    }

    private String gerarCnpj() {
        return String.format("%014d",
                Math.abs(new Random().nextLong() % 100_000_000_000_000L));
    }
}
