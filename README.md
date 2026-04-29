# 💰 Savings API

> Plataforma de gestão financeira inteligente para jovens — análise de extratos, detecção de anomalias e recomendações personalizadas com IA.

---

## 📌 Índice

- [O que é](#-o-que-é)
- [Tecnologias](#-tecnologias)
- [Arquitetura](#-arquitetura)
- [Como rodar](#-como-rodar)
- [Configuração da IA (Gemini)](#-configuração-da-ia-gemini)
- [Módulos](#-módulos)
- [Fluxo de dados](#-fluxo-de-dados)
- [Testando com Swagger](#-testando-com-swagger)

---

## 💡 O que é

A **Savings API** é o backend de um aplicativo mobile focado na organização financeira de jovens. O sistema processa faturas e extratos bancários para gerar visões mensais de gastos, detectar comportamentos anômalos e entregar recomendações financeiras personalizadas via Inteligência Artificial.

O processamento ocorre localmente — dados sensíveis nunca saem do servidor sem anonimização.

---

## 🛠 Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3 |
| Banco de dados | PostgreSQL (H2 em testes) |
| Segurança | Spring Security + JWT |
| Persistência | Spring Data JPA + Hibernate |
| Documentação | Swagger (OpenAPI 3) |
| IA | Google Gemini API |
| Auxiliares | Lombok, OpenCSV |

---

## 🏗 Arquitetura

O projeto segue uma **arquitetura modular por feature**: cada domínio do sistema vive em seu próprio pacote com Controller, Service e DTOs independentes. Isso facilita a manutenção e permite que cada módulo evolua sem impactar os outros.

```
com.savingsapp.savings
├── auth/           → autenticação e usuários
├── ingestao/       → processamento de CSV/extratos
├── inteligencia/   → cálculos de médias e anomalias
└── recomendacao/   → sistema especialista com IA
```

---

## 🚀 Como rodar

### Pré-requisitos

- Java 21
- Maven 3.x
- PostgreSQL rodando localmente

### Instalação

```bash
# Clone o repositório
git clone https://github.com/seu-usuario/savings-api.git

# Entre na pasta
cd savings-api

# Instale as dependências
mvn clean install

# Rode a aplicação
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

### Variáveis de ambiente necessárias

Antes de rodar, exporte sua chave do Gemini no terminal:

```bash
export GEMINI_API_KEY=sua_chave_aqui
```

> Veja a seção [Configuração da IA](#-configuração-da-ia-gemini) para saber como obter a chave.

---

## 🤖 Configuração da IA (Gemini)

O módulo de recomendação utiliza a **Google Gemini API** para gerar recomendações financeiras pedagógicas. Cada desenvolvedor precisa da própria chave gratuita para rodar localmente.

### Passo a passo para obter a chave

1. Acesse [aistudio.google.com](https://aistudio.google.com)
2. Faça login com sua conta Google
3. No menu lateral, clique em **Get API Key → Create API Key**
4. Copie a chave gerada (começa com `AIza...`)

### Configurar no projeto

No arquivo `application.properties`, as entradas já estão preparadas para ler a variável de ambiente:

```properties
gemini.api.key=${GEMINI_API_KEY}
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
```

Basta exportar a variável antes de rodar (conforme mostrado acima). **Nunca coloque a chave em texto puro no `application.properties`** — o arquivo vai para o repositório.

---

## 📦 Módulos

### `auth`
Gerenciamento de usuários e segurança. Responsável pelo registro, login e emissão de tokens JWT. Todo endpoint fora de `/auth/**` exige autenticação.

### `ingestao`
Processamento em lote de dados financeiros via upload de arquivo `.csv`. Utiliza OpenCSV para parse e persiste as transações associadas ao usuário autenticado.

**Fluxo resumido:**
```
POST /ingestao/csv
  → JWT validado
  → arquivo parseado pelo OpenCSV
  → linhas mapeadas para TransactionEntity
  → saveAll no banco
```

### `inteligencia`
Módulo de análise financeira. Calcula médias de gastos por categoria e identifica anomalias — transações 20% ou mais acima da média da categoria.

| Endpoint | Descrição |
|---|---|
| `GET /inteligencia/media-categorias` | Média de gastos por categoria |
| `GET /inteligencia/anomalias` | Transações anômalas detectadas |
| `GET /inteligencia/relatorio` | Relatório completo (médias + anomalias) |

Todos aceitam `?ano=2024&mes=3` como filtro opcional.

### `recomendacao`
Sistema especialista de educação financeira com IA. Anonimiza os dados do usuário, calcula projeções de quitação de dívida em Java e envia o contexto sanitizado ao Gemini para gerar recomendações pedagógicas.

**Dois modos de operação:**
- **Com dívida:** projeta quitação em 3 cenários (100%, 50% e 25% da economia mensal) e pede à IA dicas de corte de gastos
- **Sem dívida:** a IA sugere investimentos compatíveis com o perfil do usuário (conservador, moderado ou arrojado)

| Endpoint | Descrição |
|---|---|
| `POST /recomendacao` | Gera recomendação personalizada |

**Camada de privacidade:** nome, e-mail e ID real nunca chegam à IA. O `SanitizacaoService` substitui o ID por um hash de sessão e arredonda a renda antes de qualquer chamada externa.

---

## 🔄 Fluxo de dados

```
App mobile
    │
    ▼
POST /ingestao/csv ──────────────────────────────────────────┐
    │ JWT validado                                            │
    │ OpenCSV faz o parse                                     │
    │ TransactionEntity salva no banco                        │
    ▼                                                         │
GET /inteligencia/relatorio                                   │
    │ Agrupa por categoria                                     │
    │ Calcula médias                                           │
    │ Detecta anomalias (>20% acima da média)                 │
    ▼                                                         │
POST /recomendacao                                            │
    │ SanitizacaoService → anonimiza dados                    │
    │ ProjecaoService    → calcula cenários em Java           │
    │ GeminiService      → monta prompt + chama Gemini API    │
    ▼                                                         │
RecomendacaoResponseDTO ◄────────────────────────────────────┘
    │ projecao (cálculo Java)
    │ recomendacaoIA (texto do Gemini)
    │ modoDivida (flag para o front)
    ▼
App mobile renderiza resultado
```

---

## 📑 Testando com Swagger

Com a aplicação rodando, acesse:

```
http://localhost:8080/swagger-ui.html
```

### Como autenticar no Swagger

Os endpoints de `/inteligencia` e `/recomendacao` exigem JWT. Para testar:

1. Use `POST /auth/login` dentro do próprio Swagger para fazer login
2. Copie o token retornado
3. Clique no botão **Authorize** (cadeado no topo da página)
4. Digite `Bearer seu_token_aqui` e confirme
5. Todos os endpoints passam a enviar o token automaticamente

---

## 🔒 Segurança e Privacidade

- Autenticação via **JWT** em todos os endpoints fora de `/auth`
- Dados sensíveis processados **localmente** — nunca em texto puro para serviços externos
- Antes de qualquer chamada à IA: nome, e-mail e ID real são **removidos ou substituídos por hash**
- Chaves de API gerenciadas por **variáveis de ambiente**, nunca em código