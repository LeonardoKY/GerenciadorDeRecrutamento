
package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Candidato;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Empresa;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Endereco;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Genero;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.NivelFormacao;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.PorteEmpresa;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:endereco-test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS APP",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EnderecoRepositoryTest {

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private CandidatoRepository candidatoRepository;

    // --------------------------------------------------
    // TESTES DE ENDEREÇOS DE EMPRESAS
    // --------------------------------------------------

    @Test
    void deveBuscarEnderecosPorEmpresa() {

        Empresa empresa = criarEmpresa();

        Endereco endereco1 = criarEnderecoEmpresa(empresa, "Rua A", 100);
        Endereco endereco2 = criarEnderecoEmpresa(empresa, "Rua B", 200);

        enderecoRepository.save(endereco1);
        enderecoRepository.save(endereco2);

        List<Endereco> enderecos =
                enderecoRepository.findByEmpresaId(empresa.getId());

        assertThat(enderecos).hasSize(2);
        assertThat(enderecos)
                .extracting(Endereco::getLogradouro)
                .containsExactlyInAnyOrder("Rua A", "Rua B");
    }

    @Test
    void deveRetornarListaVaziaQuandoEmpresaNaoPossuirEnderecos() {

        Empresa empresa = criarEmpresa();

        List<Endereco> enderecos =
                enderecoRepository.findByEmpresaId(empresa.getId());

        assertThat(enderecos).isEmpty();
    }

    // --------------------------------------------------
    // TESTES DE ENDEREÇOS DE CANDIDATOS
    // --------------------------------------------------

    @Test
    void deveBuscarEnderecoPorCandidato() {

        Candidato candidato = criarCandidato();

        Endereco endereco = criarEnderecoCandidato(candidato);

        enderecoRepository.save(endereco);

        Optional<Endereco> resultado =
                enderecoRepository.findByCandidatoId(candidato.getId());

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getLogradouro())
                .isEqualTo("Rua do Candidato");
    }

    @Test
    void deveRetornarOptionalVazioQuandoCandidatoNaoPossuirEndereco() {

        Candidato candidato = criarCandidato();

        Optional<Endereco> resultado =
                enderecoRepository.findByCandidatoId(candidato.getId());

        assertThat(resultado).isEmpty();
    }

    // --------------------------------------------------
    // TESTES DE EXISTÊNCIA DE ENDEREÇO DE CANDIDATO
    // --------------------------------------------------

    @Test
    void deveRetornarVerdadeiroQuandoCandidatoPossuirEndereco() {

        Candidato candidato = criarCandidato();

        Endereco endereco = criarEnderecoCandidato(candidato);

        enderecoRepository.save(endereco);

        boolean existe =
                enderecoRepository.existsByCandidatoId(candidato.getId());

        assertThat(existe).isTrue();
    }

    @Test
    void deveRetornarFalsoQuandoCandidatoNaoPossuirEndereco() {

        Candidato candidato = criarCandidato();

        boolean existe =
                enderecoRepository.existsByCandidatoId(candidato.getId());

        assertThat(existe).isFalse();
    }

    // --------------------------------------------------
    // MÉTODOS AUXILIARES
    // --------------------------------------------------

    private Empresa criarEmpresa() {

        Empresa empresa = new Empresa();

        empresa.setNome("Empresa Teste");
        empresa.setCnpj("12345678000199");
        empresa.setAnoFundacao(2000);
        empresa.setQtdeRecrutadores(5);
        empresa.setPorte(PorteEmpresa.PEQUENA);

        return empresaRepository.save(empresa);
    }

    private Candidato criarCandidato() {

        Candidato candidato = new Candidato();

        candidato.setNome("Candidato Teste");
        candidato.setCpf("12345678901");
        candidato.setEmail("candidato@teste.com");
        candidato.setNascimento(LocalDate.of(2000, 1, 1));
        candidato.setGenero(Genero.NAO_INFORMADO);
        candidato.setFormacao(NivelFormacao.GRADUACAO);
        candidato.setAnosExperiencia(2);

        return candidatoRepository.save(candidato);
    }

    private Endereco criarEnderecoEmpresa(
            Empresa empresa,
            String logradouro,
            int numero) {

        Endereco endereco = new Endereco();

        endereco.setCep("12345678");
        endereco.setNumero(numero);
        endereco.setComplemento("Sala comercial");
        endereco.setLogradouro(logradouro);
        endereco.setBairro("Centro");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        endereco.setEmpresa(empresa);

        return endereco;
    }

    private Endereco criarEnderecoCandidato(Candidato candidato) {

        Endereco endereco = new Endereco();

        endereco.setCep("87654321");
        endereco.setNumero(150);
        endereco.setComplemento("Casa");
        endereco.setLogradouro("Rua do Candidato");
        endereco.setBairro("Jardim");
        endereco.setCidade("São Paulo");
        endereco.setEstado("SP");

        endereco.setCandidato(candidato);

        return endereco;
    }
}
