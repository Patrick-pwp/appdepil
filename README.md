# AppDepil

SaaS web multi-tenant de agendamento e gestão para depiladoras. Construído sobre a estrutura do projeto didático
[spring-thymeleaf-tutorial23092026](https://github.com/aannddrree/spring-thymeleaf-tutorial23092026)
(Spring Boot + Thymeleaf, camadas `controller` / `model` / `repository` / `service`) e especificado pelo
*Levantamento AppDepil v3*.

**Stack:** Java 17, Spring Boot 4.1.1, Spring MVC + Thymeleaf, Spring Security, Spring Data JPA, Flyway,
MySQL 8 (produção/devcontainer), H2 (dev e testes), Bootstrap 5.3 (WebJar).

## Etapa 1 (esta versão): núcleo de agenda

- Cadastro e login da profissional; cada conta é um *studio* (tenant) com endereço público `/{slug}`.
- Clientes (telefone em E.164, único por conta, busca, ficha com histórico).
- Procedimentos (valor, custo, duração; lucro e margem calculados; inativar em vez de apagar).
- Horário de funcionamento por dia, intervalo de almoço e bloqueios pontuais.
- Agenda diária/semanal, novo atendimento, status (Pendente → Agendado → Realizado/Faltou/Cancelado), pago como marcador à parte.
- Página pública `/{slug}`: escolhe procedimento, data e horário livre; envia nome e telefone; nasce **Pendente**.
- Solicitações: a profissional confirma ou recusa; pendentes sem resposta expiram 2 h antes do horário.

Fora desta etapa (próximas): financeiro/DRE/exportação .xlsx, assinatura (gateway), notificações WhatsApp/e-mail,
verificação de e-mail e recuperação de senha, LGPD, landing institucional.

## Regras do levantamento já cobertas

| Regra | Como |
|---|---|
| RN-01 isolamento por conta | toda consulta recebe `studioId` do usuário logado (nunca do formulário); testes de vazamento |
| RN-03 congelamento | o atendimento copia preço, custo e duração do procedimento na criação |
| RN-05 nada no passado | validado em `AppointmentService.create` |
| RN-06 / A-01 / A-04 sem sobreposição | interseção de intervalos, com a linha do studio travada (`PESSIMISTIC_WRITE`) na transação; teste com 8 threads |
| RN-07 disponibilidade pública | `AvailabilityService` (expediente, almoço, bloqueios, antecedência) |
| RN-08 / RN-09 | público nasce Pendente; `ExpirationJob` cancela pendentes não respondidas |
| RN-12 / RN-14 | datas em UTC, exibidas no fuso da profissional; dinheiro em centavos |

## Como rodar

Requer JDK 17+ e Maven.

```bash
# desenvolvimento rápido (H2 em memória, sem banco externo)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# produção/devcontainer (MySQL 8) — variáveis opcionais, padrões em application.properties
DB_URL=jdbc:mysql://localhost:3306/appdepil DB_USER=appdepil DB_PASSWORD=appdepil mvn spring-boot:run

# testes
mvn test
```

Abra <http://localhost:8080>. No GitHub Codespaces / VS Code, o `.devcontainer` sobe Java 17 + MySQL 8 já configurados.

## Configuração por variáveis de ambiente

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | MySQL local | banco |
| `APP_BASE_URL` | `http://localhost:8080` | base dos links enviados por e-mail |
| `MAIL_MODE` | `log` | `log` escreve o e-mail no console (o link de verificação aparece lá); `smtp` envia de verdade (`SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `MAIL_FROM`) |
| `FORWARD_HEADERS_STRATEGY` | `none` | use `framework` atrás de Nginx/Cloudflare para o rate limit enxergar o IP real; com `none` o app ignora `X-Forwarded-For` |

A conta só ganha a página pública `/{slug}` depois de confirmar o e-mail (RF-04).

## Estrutura

```
src/main/java/br/com/appdepil/
  controller/  MVC (painel, agenda, clientes, procedimentos, config, página pública)
  form/        objetos de formulário (nunca ligamos entidades direto ao request)
  model/       entidades JPA e enums
  repository/  Spring Data
  service/     regras de negócio (AvailabilityService, AppointmentService, ...)
  security/    Spring Security
src/main/resources/db/migration/   Flyway
src/main/resources/templates/      Thymeleaf
```

## Limitações conhecidas

- Não há limite de tentativas de login (RF-02); o limite do formulário público é em memória, por instância.
- A garantia anti-duplicidade de horário vem da trava transacional; MySQL não tem restrição de intervalo, então não há índice único equivalente.
- A agenda é uma lista por dia/semana, sem o calendário visual (FullCalendar) previsto no levantamento.
- A suíte roda em H2 por padrão. As migrations e os 35 testes também passaram em **MariaDB 10.11** (stand-in; não havia MySQL 8 nem Docker no ambiente), com `-Dspring.jpa.database-platform=org.hibernate.dialect.MariaDBDialect`, porque o MariaDB não aceita o `FOR UPDATE OF` que o dialeto MySQL 8 gera. Falta validar em MySQL 8 de verdade.
- O `mvnw` foi copiado do modelo, mas o download do Maven falhou neste ambiente; use o `mvn` instalado.
