package br.com.appdepil.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.appdepil.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

class UtilsTest {

	@Test
	void normalizaTelefoneParaE164() {
		assertThat(PhoneUtil.normalize("(11) 91234-5678")).isEqualTo("+5511912345678");
		assertThat(PhoneUtil.normalize("11 3123-4567")).isEqualTo("+551131234567");
		assertThat(PhoneUtil.normalize("+55 11 91234-5678")).isEqualTo("+5511912345678");
		assertThat(PhoneUtil.normalize("12345")).isNull();
		assertThat(PhoneUtil.normalize(null)).isNull();
	}

	@Test
	void geraSlugSemAcentosEreservaCaminhosDoSistema() {
		assertThat(SlugUtil.from("Espaço Bela Pele!")).isEqualTo("espaco-bela-pele");
		assertThat(SlugUtil.isValid("espaco-bela-pele")).isTrue();
		assertThat(SlugUtil.isValid("painel")).isFalse();
		assertThat(SlugUtil.isValid("ab")).isFalse();
		assertThat(SlugUtil.isValid("-x-")).isFalse();
	}

	@Test
	void transicoesDeStatusSeguemAMaquinaDeEstados() {
		assertThat(AppointmentStatus.PENDENTE.canGoTo(AppointmentStatus.AGENDADO)).isTrue();
		assertThat(AppointmentStatus.PENDENTE.canGoTo(AppointmentStatus.REALIZADO)).isFalse();
		assertThat(AppointmentStatus.AGENDADO.canGoTo(AppointmentStatus.REALIZADO)).isTrue();
		assertThat(AppointmentStatus.AGENDADO.canGoTo(AppointmentStatus.FALTOU)).isTrue();
		assertThat(AppointmentStatus.REALIZADO.canGoTo(AppointmentStatus.AGENDADO)).isFalse();
		assertThat(AppointmentStatus.CANCELADO.allowedNext()).isEmpty();
		assertThat(AppointmentStatus.PENDENTE.isActive()).isTrue();
		assertThat(AppointmentStatus.FALTOU.isActive()).isFalse();
	}
}
