package VagaCerta.GerenciadorDeRecrutamento.gerenciamento.repository;

import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.Empresa;
import VagaCerta.GerenciadorDeRecrutamento.gerenciamento.model.PorteEmpresa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema=APP",
        "spring.datasource.url=jdbc:h2:mem:empresa-test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS APP"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class EmpresaRepositoryTest {

    @Autowired
    private EmpresaRepository empresaRepository;

    private Empresa criarEmpresa(
            String nome,
            String cnpj,
            PorteEmpresa porte) {

        Empresa empresa = new Empresa();

        empresa.setNome(nome);
        empresa.setCnpj(cnpj);
        empresa.setPorte(porte);
        empresa.setAnoFundacao(2000);
        empresa.setQtdeRecrutadores(10);
        empresa.setClientesAtivos(5);

        return empresa;
    }

    @Test
    @DisplayName("Deve verificar se existe empresa pelo CNPJ")
    void deveVerificarExistenciaPorCnpj() {

        Empresa empresa = criarEmpresa(
                "Empresa A",
                "12345678000199",
                PorteEmpresa.MEDIA
        );

        empresaRepository.save(empresa);

        assertThat(empresaRepository.existsByCnpj("12345678000199"))
                .isTrue();

        assertThat(empresaRepository.existsByCnpj("99999999000199"))
                .isFalse();
    }

    @Test
    @DisplayName("Deve verificar se existe outra empresa com o mesmo CNPJ")
    void deveVerificarExistenciaPorCnpjDesconsiderandoId() {

        Empresa empresa1 = criarEmpresa(
                "Empresa A",
                "12345678000199",
                PorteEmpresa.MEDIA
        );

        Empresa empresa2 = criarEmpresa(
                "Empresa B",
                "98765432000199",
                PorteEmpresa.GRANDE
        );

        empresaRepository.save(empresa1);
        empresaRepository.save(empresa2);

        assertThat(
                empresaRepository.existsByCnpjAndIdNot(
                        empresa1.getCnpj(),
                        empresa2.getId()
                )
        ).isTrue();

        assertThat(
                empresaRepository.existsByCnpjAndIdNot(
                        empresa1.getCnpj(),
                        empresa1.getId()
                )
        ).isFalse();
    }

    @Test
    @DisplayName("Deve encontrar empresa pelo CNPJ")
    void deveBuscarEmpresaPorCnpj() {

        Empresa empresa = criarEmpresa(
                "Empresa A",
                "12345678000199",
                PorteEmpresa.PEQUENA
        );

        empresaRepository.save(empresa);

        Optional<Empresa> resultado =
                empresaRepository.findByCnpj("12345678000199");

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNome())
                .isEqualTo("Empresa A");
    }

    @Test
    @DisplayName("Deve retornar vazio quando CNPJ não existir")
    void deveRetornarVazioQuandoCnpjNaoExistir() {

        Optional<Empresa> resultado =
                empresaRepository.findByCnpj("99999999000199");

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar empresas por parte do nome ignorando maiúsculas e minúsculas")
    void deveBuscarEmpresasPorNomeIgnorandoCase() {

        empresaRepository.save(
                criarEmpresa(
                        "Tecnologia Brasil",
                        "12345678000199",
                        PorteEmpresa.MEDIA
                )
        );

        empresaRepository.save(
                criarEmpresa(
                        "Brasil Serviços",
                        "98765432000199",
                        PorteEmpresa.GRANDE
                )
        );

        List<Empresa> resultado =
                empresaRepository.findByNomeIgnoreCaseContaining("brasil");

        assertThat(resultado)
                .hasSize(2)
                .extracting(Empresa::getNome)
                .containsExactlyInAnyOrder(
                        "Tecnologia Brasil",
                        "Brasil Serviços"
                );
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhum nome corresponder")
    void deveRetornarListaVaziaQuandoNomeNaoEncontrado() {

        List<Empresa> resultado =
                empresaRepository.findByNomeIgnoreCaseContaining(
                        "Empresa inexistente"
                );

        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar empresas pelo porte")
    void deveBuscarEmpresasPorPorte() {

        empresaRepository.save(
                criarEmpresa(
                        "Empresa A",
                        "12345678000199",
                        PorteEmpresa.GRANDE
                )
        );

        empresaRepository.save(
                criarEmpresa(
                        "Empresa B",
                        "98765432000199",
                        PorteEmpresa.GRANDE
                )
        );

        empresaRepository.save(
                criarEmpresa(
                        "Empresa C",
                        "11223344000199",
                        PorteEmpresa.PEQUENA
                )
        );

        List<Empresa> resultado =
                empresaRepository.findByPorte(PorteEmpresa.GRANDE);

        assertThat(resultado)
                .hasSize(2)
                .allMatch(empresa ->
                        empresa.getPorte() == PorteEmpresa.GRANDE
                );
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver empresas do porte informado")
    void deveRetornarListaVaziaQuandoPorteNaoEncontrado() {

        empresaRepository.save(
                criarEmpresa(
                        "Empresa A",
                        "12345678000199",
                        PorteEmpresa.MEDIA
                )
        );

        List<Empresa> resultado =
                empresaRepository.findByPorte(PorteEmpresa.GRANDE);

        assertThat(resultado).isEmpty();
    }
}
