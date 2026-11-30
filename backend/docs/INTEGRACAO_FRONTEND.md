# Integração com o frontend (Acolher)

O frontend já concentra o acesso a dados em `src/services/patientsService.js`. Migrar dos mocks para esta API exige ajustes pontuais na camada de serviço e no login, preservando todas as telas.

## 1. Definir a BASE_URL por ambiente

Crie `src/services/apiClient.js` lendo `EXPO_PUBLIC_API_URL`, com fallback por plataforma:

- **Emulador Android:** `http://10.0.2.2:8080/api/v1` (no emulador, `localhost` aponta para o próprio emulador, não para o PC).
- **Simulador iOS / Web:** `http://localhost:8080/api/v1`.
- **Celular físico na mesma rede wi-fi:** `http://<IP_DA_MAQUINA>:8080/api/v1` (inclua essa origem em `app.cors.allowed-origins` se testar via web).

## 2. Armazenar o token JWT

- Instale `npx expo install expo-secure-store` e guarde o token recebido no login (na web do Expo, use fallback em memória).
- No `apiClient.js`, envie `Authorization: Bearer <token>` em todas as requisições autenticadas. Se a API responder **401**, limpe o token e redirecione para `ROUTES.LOGIN`.

## 3. Trocar o login fake

No `LoginScreen.js`, substitua o `navigation.replace(ROUTES.DASHBOARD)` direto por `POST /api/v1/auth/login` com `{ email, senha }`.

- Em **200**: salve o token e os dados do profissional (nome, e-mail) para o Dashboard e navegue com `navigation.replace(ROUTES.DASHBOARD)`.
- Em **401** ou **429**: mostre `problem.detail` abaixo do formulário.

## 4. Mapear enums e rótulos em `patientsService.js`

Crie dicionários bidirecionais:

- `SEXO_PARA_API` / `SEXO_DO_BACKEND` (ex.: `'Feminino'` ↔ `'FEMININO'`).
- `ESCOLARIDADE_PARA_API` / `ESCOLARIDADE_DO_BACKEND` (ex.: `'Médio completo'` ↔ `'MEDIO_COMPLETO'`).

Ao receber dados da API, aplique `aplicarMascaraCPF` e `aplicarMascaraTelefone` nos campos que chegam só com dígitos (`cpf`, `telefone` e `responsavel.*`), para as telas continuarem iguais.

## 5. Resumo da listagem x paciente completo

- `listar(busca, page = 0, size = 20)` → `GET /api/v1/pacientes?busca=...&page=...&size=...` e retorna `data.content`. Cada item traz `{ id, nome, dataNascimento, telefone, sexo, menorDeIdade }`, exatamente o que o `PatientListItem` precisa.
- `buscarPorId(id)` → `GET /api/v1/pacientes/${id}` ao abrir o detalhe ou o formulário em modo edição (traz `responsavel`, `anotacoes`, `questionarios`, `versao`).
- `criar(payload)` → `POST /api/v1/pacientes` com os enums convertidos; retorna o paciente completo.
- `atualizar(id, payload)` → `PUT /api/v1/pacientes/${id}`, incluindo `versao` (proteção contra sobrescrita simultânea).
- `adicionarAnotacao(patientId, texto)` → `POST /api/v1/pacientes/${patientId}/anotacoes`, em vez de enviar o array inteiro no PUT.
- Erros **400** no padrão RFC 7807: percorra `response.erros` (`[{ campo, mensagem }]`) para preencher o objeto `errors` do hook `usePatientForm`.
