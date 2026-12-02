Sistema de Gestão de Consultório

Aplicação full-stack desenvolvida para o gerenciamento de consultórios clínicos, oferecendo cadastro de pacientes e responsáveis, prontuário com anotações, criação de modelos de questionários personalizados e aplicação de questionários aos pacientes.

O projeto está organizado no formato de monorepo, separando a API (backend) e o aplicativo (frontend) em diretórios independentes.

📁 Estrutura do Repositório

.
├── backend/       # API REST em Java com Spring Boot (consultorio-api)
├── frontend/      # Aplicativo mobile em React Native / Expo (consultorio-frontend)
└── README.md      # Documentação geral do repositório


Nota: Cada módulo possui sua própria documentação técnica detalhada:

Documentação do Backend

Documentação do Frontend

✨ Principais Funcionalidades

Autenticação e Segurança: Login com autenticação via JWT e proteção contra força bruta (rate limiting).

Gestão de Pacientes e Responsáveis: Cadastro completo com validação de CPF, cálculo de idade, máscaras de entrada e visualização em ficha detalhada.

Prontuário e Anotações: Registro e acompanhamento do histórico clínico do paciente.

Questionários Dinâmicos: Construtor de modelos de questionários personalizados com diferentes tipos de perguntas e aplicação direta na ficha do paciente.

Dashboard e Agenda: Visão geral de atendimentos e organização da rotina do profissional.

🛠️ Tecnologias Utilizadas

Backend (backend/)

Java & Spring Boot (Maven)

PostgreSQL com migrações de banco via Flyway

Spring Security & JWT

OpenAPI / Swagger para documentação da API

Docker & Docker Compose

JUnit & Testcontainers para testes unitários e de integração

Frontend (frontend/)

React Native & Expo

React Navigation para gerenciamento de rotas

Context API para controle de estado global (autenticação, pacientes e questionários)

ESLint & Prettier para padronização de código

🚀 Como Executar o Projeto

Pré-requisitos

Docker e Docker Compose (recomendado para subir o banco de dados e/ou a API)

Java (JDK) (caso queira rodar o backend localmente fora do Docker)

Node.js e npm (para o frontend)

Aplicativo Expo Go no celular ou um emulador Android/iOS

1. Clonando o repositório

git clone https://github.com/SEU-USUARIO/SEU-REPOSITORIO.git
cd SEU-REPOSITORIO


2. Subindo o Backend

Entre na pasta do backend e utilize o Docker Compose ou o Maven Wrapper:

cd backend
docker-compose up -d


(Para instruções detalhadas de variáveis de ambiente, perfis dev/prod e execução de testes, consulte o README do Backend.)

3. Subindo o Frontend

Em outro terminal, entre na pasta do frontend, configure as variáveis de ambiente e inicie o Expo:

cd frontend
cp .env.example .env


Edite o arquivo .env informando o endereço IP/URL onde o seu backend está rodando.

Em seguida, instale as dependências e inicie o aplicativo:

npm install
npx expo start


(Para mais detalhes sobre build e execução em dispositivos físicos ou emuladores, consulte o README do Frontend.)

📄 Licença

Este projeto está sob a licença MIT. Sinta-se à vontade para consultar, estudar e adaptar conforme necessário.
