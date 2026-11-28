
package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.*;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.specification.VagaSpecification;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:vaga-test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS APP",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class VagaRepositoryTest {

    @Autowired
    private VagaRepository vagaRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    // --------------------------------------------------
    // TESTES DE EXISTÊNCIA DE VAGAS POR EMPRESA
    // --------------------------------------------------

    @Test
    void deveRetornarVerdadeiroQuandoEmpresaPossuirVagas() {

        Empresa empresa = criarEmpresa("12345678000199");

        Vaga vaga = criarVaga(empresa);

        vagaRepository.save(vaga);

        boolean existe =
                vagaRepository.existsByEmpresaId(empresa.getId());

        assertThat(existe).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoEmpresaNaoPossuirVagas() {

        Empresa empresa = criarEmpresa("12345678000199");

        boolean existe =
                vagaRepository.existsByEmpresaId(empresa.getId());

        assertThat(existe).isFalse();
    }

    // --------------------------------------------------
    // TESTES DE BUSCA COM SPECIFICATION
    // --------------------------------------------------

    @Test
    void deveRetornarTodasAsVagasQuandoNenhumFiltroForInformado() {

        Empresa empresa = criarEmpresa("12345678000199");

        vagaRepository.save(criarVaga(empresa));
        vagaRepository.save(criarVaga(empresa));

        List<Vaga> resultado = vagaRepository.findAll(
                VagaSpecification.filtrar(
                        null, null,
                        null, null,
                        null, null, null, null
                )
        );

        assertThat(resultado).hasSize(2);
    }

    @Test
    void deveFiltrarVagasPorTodosOsCriteriosInformados() {

        Empresa empresa = criarEmpresa("12345678000199");

        Vaga vaga = criarVaga(empresa);

        vaga.setAbertura(
                LocalDateTime.of(2026, 10, 15, 8, 0)
        );

        vaga.setFechamento(
                LocalDateTime.of(2026, 11, 15, 18, 0)
        );

        vaga.setModalidade(Modalidade.HIBRIDO);
        vaga.setSenioridade(Senioridade.PLENO);
        vaga.setArea(AreaAtuacao.TECNOLOGIA);
        vaga.setStatus(StatusVaga.ABERTA);

        vagaRepository.save(vaga);

        List<Vaga> resultado = vagaRepository.findAll(
                VagaSpecification.filtrar(
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 31),
                        LocalDate.of(2026, 11, 1),
                        LocalDate.of(2026, 11, 30),
                        Modalidade.HIBRIDO,
                        Senioridade.PLENO,
                        AreaAtuacao.TECNOLOGIA,
                        StatusVaga.ABERTA
                )
        );

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getModalidade())
                .isEqualTo(Modalidade.HIBRIDO);
        assertThat(resultado.get(0).getSenioridade())
                .isEqualTo(Senioridade.PLENO);
        assertThat(resultado.get(0).getArea())
                .isEqualTo(AreaAtuacao.TECNOLOGIA);
        assertThat(resultado.get(0).getStatus())
                .isEqualTo(StatusVaga.ABERTA);
    }

    @Test
    void deveRetornarListaVaziaQuandoNenhumaVagaAtenderAoFiltro() {

        Empresa empresa = criarEmpresa("12345678000199");

        Vaga vaga = criarVaga(empresa);
        vaga.setModalidade(Modalidade.PRESENCIAL);

        vagaRepository.save(vaga);

        List<Vaga> resultado = vagaRepository.findAll(
                VagaSpecification.filtrar(
                        null, null,
                        null, null,
                        Modalidade.HIBRIDO,
                        null, null, null
                )
        );

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveFiltrarVagasPeloPeriodoDeAbertura() {

        Empresa empresa = criarEmpresa("12345678000199");

        Vaga vagaDentroDoPeriodo = criarVaga(empresa);
        vagaDentroDoPeriodo.setAbertura(
                LocalDateTime.of(2026, 10, 15, 9, 0)
        );

        Vaga vagaForaDoPeriodo = criarVaga(empresa);
        vagaForaDoPeriodo.setAbertura(
                LocalDateTime.of(2026, 11, 15, 9, 0)
        );

        vagaRepository.save(vagaDentroDoPeriodo);
        vagaRepository.save(vagaForaDoPeriodo);

        List<Vaga> resultado = vagaRepository.findAll(
                VagaSpecification.filtrar(
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 31),
                        null, null,
                        null, null, null, null
                )
        );

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getAbertura())
                .isEqualTo(vagaDentroDoPeriodo.getAbertura());
    }

    @Test
    void deveConsiderarDataAtualQuandoFechamentoForNulo() {

        Empresa empresa = criarEmpresa("12345678000199");

        Vaga vaga = criarVaga(empresa);
        vaga.setFechamento(null);

        vagaRepository.save(vaga);

        LocalDate hoje = LocalDate.now();

        List<Vaga> resultado = vagaRepository.findAll(
                VagaSpecification.filtrar(
                        null, null,
                        hoje, hoje,
                        null, null, null, null
                )
        );

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getFechamento()).isNull();
    }

    // --------------------------------------------------
    // MÉTODOS AUXILIARES
    // --------------------------------------------------

    private Empresa criarEmpresa(String cnpj) {

        Empresa empresa = new Empresa();

        empresa.setNome("Empresa Teste");
        empresa.setCnpj(cnpj);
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

        return vaga;
    }
}
