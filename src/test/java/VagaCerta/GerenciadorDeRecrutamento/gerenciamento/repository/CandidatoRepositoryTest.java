package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Candidato;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Genero;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.NivelFormacao;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.specification.CandidatoSpecification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema=APP",
        "spring.datasource.url=jdbc:h2:mem:candidato-test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS APP"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class CandidatoRepositoryTest {

    @Autowired
    private CandidatoRepository candidatoRepository;

    // Cria um candidato válido para os testes.
    private Candidato criarCandidato(
            String nome,
            String cpf,
            String email) {

        Candidato candidato = new Candidato();

        candidato.setNome(nome);
        candidato.setCpf(cpf);
        candidato.setEmail(email);
        candidato.setNascimento(LocalDate.of(2000, 5, 15));
        candidato.setAnosExperiencia(2);
        candidato.setGenero(Genero.NAO_INFORMADO);
        candidato.setFormacao(NivelFormacao.GRADUACAO);

        return candidato;
    }

    // ---------------------------------------------------------
    // TESTES DE BUSCA POR CPF
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve encontrar candidato pelo CPF")
    void deveEncontrarCandidatoPorCpf() {

        Candidato candidato = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        candidatoRepository.saveAndFlush(candidato);

        Optional<Candidato> resultado =
                candidatoRepository.findByCpf("12345678901");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNome())
                .isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Não deve encontrar candidato com CPF inexistente")
    void naoDeveEncontrarCandidatoPorCpfInexistente() {

        Optional<Candidato> resultado =
                candidatoRepository.findByCpf("99999999999");

        assertThat(resultado).isEmpty();
    }

    // ---------------------------------------------------------
    // TESTES DE EXISTÊNCIA POR CPF
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve retornar verdadeiro quando CPF existe")
    void deveVerificarExistenciaDeCpf() {

        Candidato candidato = criarCandidato(
                "Maria Silva",
                "12345678901",
                "maria@email.com"
        );

        candidatoRepository.saveAndFlush(candidato);

        boolean resultado =
                candidatoRepository.existsByCpf("12345678901");

        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Deve retornar falso quando CPF não existe")
    void naoDeveEncontrarCpfInexistente() {

        boolean resultado =
                candidatoRepository.existsByCpf("99999999999");

        assertThat(resultado).isFalse();
    }

    // ---------------------------------------------------------
    // TESTES DE EXISTÊNCIA POR CPF E ID DIFERENTE
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve encontrar outro candidato com o mesmo CPF")
    void deveEncontrarOutroCandidatoComMesmoCpf() {

        Candidato candidato1 = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        Candidato candidato2 = criarCandidato(
                "Maria Silva",
                "98765432100",
                "maria@email.com"
        );

        candidatoRepository.saveAndFlush(candidato1);
        candidatoRepository.saveAndFlush(candidato2);

        boolean resultado =
                candidatoRepository.existsByCpfAndIdNot(
                        candidato1.getCpf(),
                        candidato2.getId()
                );

        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Não deve considerar o próprio candidato como duplicado")
    void naoDeveEncontrarMesmoCpfEmOutroId() {

        Candidato candidato = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        candidatoRepository.saveAndFlush(candidato);

        boolean resultado =
                candidatoRepository.existsByCpfAndIdNot(
                        candidato.getCpf(),
                        candidato.getId()
                );

        assertThat(resultado).isFalse();
    }

    // ---------------------------------------------------------
    // TESTES DE EXISTÊNCIA POR E-MAIL
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve retornar verdadeiro quando e-mail existe")
    void deveVerificarExistenciaDeEmail() {

        Candidato candidato = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        candidatoRepository.saveAndFlush(candidato);

        boolean resultado =
                candidatoRepository.existsByEmail("joao@email.com");

        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Deve retornar falso quando e-mail não existe")
    void naoDeveEncontrarEmailInexistente() {

        boolean resultado =
                candidatoRepository.existsByEmail("inexistente@email.com");

        assertThat(resultado).isFalse();
    }

    // ---------------------------------------------------------
    // TESTES DE EXISTÊNCIA POR E-MAIL E ID DIFERENTE
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve encontrar outro candidato com o mesmo e-mail")
    void deveEncontrarOutroCandidatoComMesmoEmail() {

        Candidato candidato1 = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        Candidato candidato2 = criarCandidato(
                "Maria Silva",
                "98765432100",
                "maria@email.com"
        );

        candidatoRepository.saveAndFlush(candidato1);
        candidatoRepository.saveAndFlush(candidato2);

        boolean resultado =
                candidatoRepository.existsByEmailAndIdNot(
                        candidato1.getEmail(),
                        candidato2.getId()
                );

        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Não deve considerar o próprio candidato como duplicado pelo e-mail")
    void naoDeveEncontrarMesmoEmailEmOutroId() {

        Candidato candidato = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        candidatoRepository.saveAndFlush(candidato);

        boolean resultado =
                candidatoRepository.existsByEmailAndIdNot(
                        candidato.getEmail(),
                        candidato.getId()
                );

        assertThat(resultado).isFalse();
    }

    // ---------------------------------------------------------
    // TESTES DE SPECIFICATION
    // ---------------------------------------------------------

    @Test
    @DisplayName("Deve filtrar candidatos pelo nome")
    void deveFiltrarCandidatosPorNome() {

        Candidato candidato1 = criarCandidato(
                "João Silva",
                "12345678901",
                "joao@email.com"
        );

        Candidato candidato2 = criarCandidato(
                "Maria Oliveira",
                "98765432100",
                "maria@email.com"
        );

        candidatoRepository.saveAndFlush(candidato1);
        candidatoRepository.saveAndFlush(candidato2);

        var resultado = candidatoRepository.findAll(
                CandidatoSpecification.filtrar(
                        "joão",
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        assertThat(resultado)
                .hasSize(1)
                .extracting(Candidato::getNome)
                .containsExactly("João Silva");
    }

    @Test
    @DisplayName("Deve retornar todos os candidatos quando nenhum filtro é informado")
    void deveRetornarTodosSemFiltros() {

        candidatoRepository.saveAndFlush(
                criarCandidato(
                        "João Silva",
                        "12345678901",
                        "joao@email.com"
                )
        );

        candidatoRepository.saveAndFlush(
                criarCandidato(
                        "Maria Oliveira",
                        "98765432100",
                        "maria@email.com"
                )
        );

        var resultado = candidatoRepository.findAll(
                CandidatoSpecification.filtrar(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        assertThat(resultado).hasSize(2);
    }
}
