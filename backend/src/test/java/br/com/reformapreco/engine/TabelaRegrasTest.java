package br.com.reformapreco.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TabelaRegrasTest {

    @Test
    @DisplayName("versao 2027 soma 10,5%")
    void aliquota2027() {
        assertThat(TabelaRegras.porVersao("2027").aliquotaTotal())
                .isEqualByComparingTo("0.1050");
    }

    @Test
    @DisplayName("versao 2026 soma 1,0%")
    void aliquota2026() {
        assertThat(TabelaRegras.porVersao("2026").aliquotaTotal())
                .isEqualByComparingTo("0.0100");
    }

    @Test
    @DisplayName("vigencia escolhe a regra correta por data")
    void vigenciaPorData() {
        assertThat(TabelaRegras.vigenteEm(LocalDate.of(2026, 6, 1)).versao()).isEqualTo("2026");
        assertThat(TabelaRegras.vigenteEm(LocalDate.of(2027, 1, 1)).versao()).isEqualTo("2027");
        assertThat(TabelaRegras.vigenteEm(LocalDate.of(2029, 3, 1)).versao()).isEqualTo("2028");
    }

    @Test
    @DisplayName("versao desconhecida falha com mensagem clara")
    void versaoDesconhecida() {
        assertThatThrownBy(() -> TabelaRegras.porVersao("2030"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("2030");
    }
}
