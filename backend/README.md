# Consultório API

API REST em Java 21 + Spring Boot 3 para gestão de pacientes de consultório (fichas, responsáveis legais, anotações de prontuário e base de questionários). É o backend do app mobile **Acolher**.

> **Próximos passos:** o módulo de **Agenda** e a estrutura detalhada de **Questionários** serão implementados em versões futuras.

> **Atenção:** parte deste projeto foi reconstruída (o documento de origem veio incompleto). Leia **RECONSTRUCAO.md** antes de rodar: ele diz o que é original, o que foi reconstruído e o que ainda não foi testado.

## Arquitetura

Organização **por feature** (`auth`, `profissional`, `paciente`, `responsavel`, `anotacao`, `questionario`) combinada com separação interna em camadas (`Controller` → `Service` → `Repository`). Isso mantém alta coesão entre regras de domínio, DTOs, mappers e endpoints de cada módulo, sem acoplar controllers a repositórios ou entidades JPA.

## Como rodar localmente (perfil `dev`, H2 em memória)

Não precisa instalar PostgreSQL. O perfil `dev` usa H2 em memória em modo PostgreSQL, aplica a migration Flyway (`V1__criar_schema.sql`) e carrega dados de exemplo.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

- URL base: http://localhost:8080/api/v1
- Health check (público): http://localhost:8080/actuator/health
- Swagger UI (somente dev): http://localhost:8080/swagger-ui.html

### Credenciais de teste (dev)

- E-mail: `mariana.albuquerque@consultorio.com`
- Senha: `Senha@123`

## Perfil `prod` (PostgreSQL)

Defina as variáveis de ambiente antes de iniciar com `-Dspring-boot.run.profiles=prod`:

- `DB_URL` (ex.: `jdbc:postgresql://host:5432/consultorio`)
- `DB_USER`
- `DB_PASSWORD`
- `JWT_SECRET` (mínimo 32 bytes aleatórios)
- `CORS_ALLOWED_ORIGINS` (lista separada por vírgula)
- `JWT_EXPIRATION_SECONDS` (opcional, padrão 3600)

## Decisões de contrato com o frontend

- `id`: UUID em string.
- `cpf` e `telefone`: aceitos com ou sem máscara; armazenados e retornados **apenas com dígitos**.
- Datas: `dataNascimento` em `yyyy-MM-dd`; `criadaEm` e `aplicadoEm` em UTC ISO-8601.
- `menorDeIdade`: campo calculado, somente leitura; a formatação "X anos e Y meses" fica no frontend.
- `anotacoes`: imutáveis nesta versão, sempre da mais recente para a mais antiga, com `criadaEm` definido pelo servidor.

### Equivalência de enums

| Campo | Valor na API | Rótulo no frontend |
| --- | --- | --- |
| sexo | FEMININO | Feminino |
| sexo | MASCULINO | Masculino |
| sexo | OUTRO | Outro |
| escolaridade | FUNDAMENTAL_INCOMPLETO | Fundamental incompleto |
| escolaridade | FUNDAMENTAL_COMPLETO | Fundamental completo |
| escolaridade | MEDIO_INCOMPLETO | Médio incompleto |
| escolaridade | MEDIO_COMPLETO | Médio completo |
| escolaridade | SUPERIOR_INCOMPLETO | Superior incompleto |
| escolaridade | SUPERIOR_COMPLETO | Superior completo |
| escolaridade | POS_GRADUACAO | Pós-graduação |

## Qualidade e testes

```bash
mvn clean test
mvn spotless:check   # ou mvn spotless:apply para formatar
```

> O Maven Wrapper (`mvnw`) não veio no documento. Para ter o `./mvnw`, rode uma vez `mvn -N wrapper:wrapper`.
