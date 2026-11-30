# O que é original e o que foi reconstruído

O documento de origem (exportação do chat do Gemini) começava no meio do `GlobalExceptionHandler`, então tudo que vinha antes se perdeu. Este projeto junta o que sobreviveu com o que foi reconstruído a partir do que o código existente exige.

## Status: NÃO TESTADO

Nesta conversa não havia Maven, rede nem JDK completo, então **nada foi compilado com Maven nem executado, e os testes não rodaram**. O que foi feito:

- Compilação com `javac` de todas as fontes. Todos os erros restantes são de bibliotecas externas ausentes no ambiente (Spring, JPA, JUnit etc.). Nenhum erro de assinatura entre as classes do projeto (construtores, constantes, enums, acessores de propriedades), o que indica que as peças se encaixam entre si.
- Isso **não prova** que a aplicação sobe. O primeiro `mvn test` e o primeiro `spring-boot:run` podem revelar ajustes.

## Arquivos originais (do documento): 55

Todo o código Java dos pacotes `auth`, `profissional`, `paciente`, `responsavel`, `anotacao`, `questionario` e `common/util` e `common/validation`, os 5 testes e o `application-test.yml`.

## Arquivos reconstruídos

| Arquivo | Base da reconstrução |
| --- | --- |
| `pom.xml` | Imports do código (jjwt 0.12, springdoc, Flyway, H2, PostgreSQL), README (Java 21, Boot 3.4.5, Spotless) |
| `ConsultorioApplication` | Padrão Spring Boot + `@ConfigurationPropertiesScan` |
| `common/constants/ApiConstants` | Constantes usadas nos controllers, filtro JWT e testes; caminhos conforme README (`/api/v1/...`) |
| `common/constants/BusinessConstants` | Constantes usadas nas entidades e DTOs; **os valores numéricos são escolha minha** (ver abaixo) |
| `common/exception/*` (6 classes) | Usos no código e nos testes (`getErros()`, `new ErroCampo(campo, msg)`, mensagem "Credenciais inválidas") |
| `common/exception/GlobalExceptionHandler` | O final original foi mantido. Reconstruí o início (400 de validação com `erros[].campo`, JSON ilegível, parâmetro ausente) e acrescentei 404 de rota inexistente e 405 |
| `config/AppProperties` | Acessores usados em `JwtService`, `LoginRateLimiter`, `AnotacaoService` e chaves do `application-test.yml` |
| `config/SecurityConfig` | JWT stateless, 401 com título "Não autenticado" (esperado pelos testes), CORS por ambiente, BCrypt |
| `config/ClockConfig`, `config/OpenApiConfig` | `Clock` injetável (UTC) e Swagger só em dev |
| `config/DevDataSeeder` | README: 1 profissional + 8 pacientes. Gerado a partir do `mockPatients.js` do app (mesmos nomes, CPFs, responsáveis e anotações) |
| `application.yml`, `-dev`, `-prod` | README (variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `JWT_EXPIRATION_SECONDS`) |
| `db/migration/V1__criar_schema.sql` | Colunas e tipos das 4 entidades; PKs UUID, FKs com `ON DELETE CASCADE`, `UNIQUE (profissional_id, cpf)`, índices e CHECKs de enum (conforme checklist do README) |
| `Dockerfile`, `.dockerignore`, `.gitignore` | Multi-stage, usuário sem root, perfil `prod` por padrão |

Não reconstruído: o Maven Wrapper (`mvnw`). Rode `mvn -N wrapper:wrapper` se quiser.

## Alterações em arquivos ORIGINAIS (3, todas pequenas)

1. **`LoginRateLimiter`**: chamava `janelaMinutes()`, mas o `application-test.yml` usa `janela-minutos` (português). Os nomes não combinavam e o valor não seria lido do YAML. Troquei por `janelaMinutos()`.
2. **`Paciente`** (campos `sexo` e `escolaridade`) e **`Responsavel`** (campo `sexo`): adicionei `@JdbcTypeCode(SqlTypes.VARCHAR)`. O Hibernate 6 pode mapear enums como tipo ENUM nativo no H2, e com `ddl-auto: validate` isso daria erro contra a coluna VARCHAR da migration. A anotação garante VARCHAR em H2 e PostgreSQL.

## Decisões minhas que você pode ajustar

- **Valores de `BusinessConstants`:** nome 3 a 150, e-mail 150, RG 20, endereço 255, motivo da consulta 2.000, detalhes clínicos 500, título de questionário 150, conteúdo 10.000, página padrão 20 e máxima 100. As colunas da migration são maiores que esses limites, então dá para subir os limites sem nova migration (até 10.000 nos textos longos).
- **Textos longos como `VARCHAR(10000)` e não `TEXT`:** evita divergência de tipo na validação do Hibernate entre H2 e PostgreSQL.
- **`JwtAuthenticationFilter` desligado como filtro de servlet** (bean `FilterRegistrationBean` no `SecurityConfig`): sem isso o filtro rodaria fora da cadeia do Spring Security e o login nunca "pegaria".
- **Sem perfil padrão:** é preciso escolher `dev` ou `prod`, para não subir produção com o segredo de desenvolvimento por engano.

## Se algo falhar no primeiro uso

| Sintoma | Provável causa / ajuste |
| --- | --- |
| Erro de "wrong column type" ao subir | Troque `spring.jpa.hibernate.ddl-auto` para `none` e me mande o erro |
| `mvn` não encontrado | Instale Maven 3.9+ e JDK 21 |
| Teste de controller devolvendo 401 em rota autenticada | Confira o `SecurityConfig` (filtro JWT) e me mande o relatório |
| Spotless reclamando de formatação | `mvn spotless:apply` |
