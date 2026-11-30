# O que NÃO veio no documento de origem

O arquivo .docx do backend **começa no meio** do `GlobalExceptionHandler`: tudo que vinha antes dele se perdeu na exportação. Por isso esta pasta tem os 55 arquivos que sobreviveram, mas **não compila sozinha**. Nada abaixo foi inventado aqui; é a lista do que as outras classes e o README citam.

## Classes Java referenciadas e ausentes

| Arquivo (pacote `br.com.consultorio`) | O que as outras classes esperam dele |
| --- | --- |
| `common/constants/ApiConstants` | `AUTH_PATH`, `AUTH_LOGIN_PATH`, `PACIENTES_PATH`, `BEARER_PREFIX`, `TOKEN_TYPE`, `PROBLEM_TYPE_BASE` |
| `common/constants/BusinessConstants` | `NOME_MIN_LENGTH`, `NOME_MAX_LENGTH`, `EMAIL_MAX_LENGTH`, `RG_MAX_LENGTH`, `ENDERECO_MAX_LENGTH`, `MOTIVO_CONSULTA_MAX_LENGTH`, `DETALHES_CLINICOS_MAX_LENGTH`, `QUESTIONARIO_TITULO_MAX_LENGTH`, `QUESTIONARIO_CONTEUDO_MAX_LENGTH`, `CPF_DIGITOS` (11), `TELEFONE_MIN_DIGITOS` (10), `TELEFONE_MAX_DIGITOS` (11), `IDADE_MAIORIDADE` (18), `DEFAULT_PAGE_SIZE`, `MAX_PAGE_SIZE` |
| `common/exception/ErroCampo` | `new ErroCampo(campo, mensagem)` |
| `common/exception/RecursoNaoEncontradoException` | `new ...("Paciente não encontrado.")` |
| `common/exception/ValidacaoNegocioException` | `new ...("texto", "mensagem")` (campo + mensagem; também recebe lista de `ErroCampo`) |
| `common/exception/ConflitoException` | mensagem de conflito (HTTP 409) |
| `common/exception/CredenciaisInvalidasException` | construtor sem argumentos (HTTP 401, "Credenciais inválidas") |
| `common/exception/MuitasTentativasException` | HTTP 429 |
| `common/exception/GlobalExceptionHandler` | só o final do arquivo sobrou no documento (handlers de 400 por parâmetro inválido, 401, 404, 409, 429 e 500 em RFC 7807) |
| `config/AppProperties` | record com `jwt(secret, expirationSeconds)`, `cors(allowedOrigins)`, `openapi(enabled)`, `anotacao(tamanhoMaximo)`, `loginRateLimit(maxTentativas, janelaMinutos)` |

## Outros arquivos citados no README/checklist e ausentes

- `pom.xml` (Java 21, Spring Boot 3.4.5; web, data-jpa, security, validation, actuator, Flyway, H2, PostgreSQL, jjwt, springdoc-openapi, testes, Spotless com google-java-format) e o `mvnw`
- Classe principal da aplicação (`@SpringBootApplication`)
- Configurações de segurança (SecurityConfig com JWT stateless, CORS por ambiente), bean de `Clock` e config do OpenAPI
- `application.yml`, `application-dev.yml` e `application-prod.yml`
- `src/main/resources/db/migration/V1__criar_schema.sql` (Flyway: PKs UUID, FKs com ON DELETE CASCADE, UNIQUE (profissional_id, cpf), índices e CHECKs de enum)
- `DevDataSeeder` (`@Profile("dev")`: 1 profissional + 8 pacientes, 2 menores com responsável)
- `Dockerfile` multi-stage e `.gitignore`

## Como resolver

Peça para o Claude reconstruir esses arquivos a partir do que o código existente já exige (dá para deduzir bastante coisa, como valores das constantes, formato das propriedades e as colunas da migration a partir das entidades). A alternativa é refazer a exportação do chat original completo e mandar de novo.
