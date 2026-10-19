package br.com.appdepil;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.appdepil.support.RecordingEmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(RecordingEmailSender.Config.class)
class ControllersTest {

	@Autowired MockMvc mvc;
	@Autowired RecordingEmailSender mail;

	@Test
	void painelExigeLogin() throws Exception {
		for (String path : new String[] { "/painel", "/agenda", "/clientes", "/procedimentos", "/config/horarios" }) {
			mvc.perform(get(path)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/entrar"));
		}
	}

	@Test
	void paginasPublicasAbremSemLogin() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk());
		mvc.perform(get("/entrar")).andExpect(status().isOk());
		mvc.perform(get("/cadastrar")).andExpect(status().isOk());
	}

	@Test
	void fluxoCompletoCadastroLoginEPaginaPublica() throws Exception {
		mvc.perform(post("/cadastrar").with(csrf()).param("name", "Joana").param("email", "joana@teste.com")
				.param("phone", "11 99999-8888").param("password", "senha12345").param("studioName", "Studio Joana"))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/entrar"));

		// RF-04: antes de verificar o e-mail a página pública não existe
		mvc.perform(get("/studio-joana")).andExpect(status().isNotFound());

		// com o link do e-mail, a página fica no ar, sem login
		mvc.perform(get("/verificar/" + mail.lastVerificationToken("joana@teste.com")))
				.andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/entrar"));
		mvc.perform(get("/studio-joana")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Studio Joana")));
		// o mesmo link não funciona duas vezes
		mvc.perform(get("/verificar/" + mail.lastVerificationToken("joana@teste.com"))).andExpect(status().isBadRequest());

		// login com credenciais corretas e erradas
		mvc.perform(post("/entrar").with(csrf()).param("email", "joana@teste.com").param("password", "senha12345"))
				.andExpect(redirectedUrl("/painel"));
		mvc.perform(post("/entrar").with(csrf()).param("email", "joana@teste.com").param("password", "errada"))
				.andExpect(redirectedUrl("/entrar?erro"));
	}

	@Test
	void slugInexistenteDa404() throws Exception {
		mvc.perform(get("/nao-existe-mesmo")).andExpect(status().isNotFound());
	}

	@Test
	void reenvioDeVerificacaoExigeLogin() throws Exception {
		mvc.perform(post("/verificar/reenviar").with(csrf())).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/entrar"));
	}

	@Test
	void cadastroSemCsrfEhRejeitado() throws Exception {
		mvc.perform(post("/cadastrar").param("name", "X")).andExpect(status().isForbidden());
	}
}
