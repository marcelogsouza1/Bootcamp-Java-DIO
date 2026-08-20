# 🏦 Budgeting API com Spring AI

> Projeto final do bootcamp DIO — API inteligente de orçamento pessoal que processa comandos de voz para registrar e consultar transações financeiras usando **Spring AI** e **OpenAI**.

---

## 📌 O que o projeto faz

Esta API recebe comandos de voz do usuário e os converte em ações financeiras reais. O fluxo principal é:

```
🎙️ Áudio do usuário
      ↓
🔤 Transcrição via Whisper (Speech-to-Text)
      ↓
🤖 GPT-4o-mini analisa o texto e escolhe a ferramenta certa (Tool Calling)
      ↓
⚙️  Use case Java executa a ação (salvar ou consultar transação)
      ↓
🔊 Resposta convertida em áudio (Text-to-Speech)
```

**Exemplos de comandos de voz suportados:**
- *"Gastei 50 reais no mercado hoje"* → registra uma transação na categoria GROCERIES
- *"Paguei 120 reais de remédio"* → registra na categoria PHARMA
- *"Quanto eu gastei esse mês?"* → retorna um resumo financeiro por categoria

Além do fluxo de IA por voz, a API também expõe **endpoints REST tradicionais** para criar, listar e resumir transações diretamente.

---

## 🚀 Como executar a aplicação

### Pré-requisitos

- ☕ **Java 21** (LTS)
- 🐳 **Docker** (para subir o MySQL)
- 🔑 **Chave de API da OpenAI** ([obter aqui](https://platform.openai.com/api-keys))

### Passo a passo

**1. Clone o repositório e entre na pasta do projeto**

```bash
git clone https://github.com/seu-usuario/dio-spring-boot-learning-track.git
cd dio-spring-boot-learning-track/05-spring-ai
```

**2. Suba o banco de dados MySQL via Docker Compose**

```bash
docker compose up -d
```

> O banco sobe na porta `3307` com usuário `app`, senha `app` e banco `transaction`.

**3. Configure sua chave da OpenAI**

```bash
# Windows (PowerShell)
$env:OPENAI_API_KEY="sk-sua-chave-aqui"

# Linux / macOS
export OPENAI_API_KEY="sk-sua-chave-aqui"
```

**4. Execute a aplicação**

```bash
./gradlew bootRun
```

A aplicação sobe em **`http://localhost:8080`** 🚀

---

## ✅ Melhorias implementadas

Em relação ao projeto base apresentado nas aulas, as seguintes evoluções foram adicionadas:

### 1. 🗂️ Expansão de categorias (3 → 11)

O projeto original tinha apenas `GROCERIES`, `PHARMA` e `AUTO`. Foram adicionadas 8 novas categorias para tornar a classificação da IA mais precisa:

| Categoria | Descrição |
|-----------|-----------|
| `GROCERIES` | Supermercado e mercearia |
| `PHARMA` | Farmácia |
| `AUTO` | Automóvel e combustível |
| `RESTAURANT` | Alimentação fora de casa |
| `ENTERTAINMENT` | Lazer e entretenimento |
| `TRANSPORT` | Transporte e mobilidade |
| `HEALTH` | Saúde e bem-estar |
| `EDUCATION` | Educação e cursos |
| `UTILITIES` | Contas (água, luz, internet) |
| `CLOTHING` | Roupas e calçados |
| `OTHER` | Outros |

### 2. 🤖 Novo Tool de IA: Resumo Financeiro

Criado o `SummarizeTransactionsUseCase` anotado com `@Tool`. A IA pode usá-lo automaticamente quando o usuário perguntar *"quanto eu gastei?"* — sem precisar de código extra no controller. Retorna:

```json
{
  "totalTransactions": 5,
  "totalAmountCents": 28500,
  "totalAmountBrl": 285.00,
  "byCategory": {
    "GROCERIES": { "count": 2, "amountCents": 12000, "amountBrl": 120.00 },
    "RESTAURANT": { "count": 3, "amountCents": 16500, "amountBrl": 165.00 }
  }
}
```

### 3. 🔌 Novo endpoint REST: `GET /transactions/summary`

O resumo financeiro também pode ser consultado diretamente via REST, sem passar pela IA.

### 4. ✅ Validações no use case de persistência

Antes de salvar uma transação, são verificadas:
- `amount > 0` — valor deve ser positivo
- `description` não pode ser nula ou em branco

### 5. 🛡️ Tratamento global de erros (`@ControllerAdvice`)

Criado `GlobalExceptionHandler` que captura `IllegalArgumentException` e retorna **HTTP 400** no formato padrão RFC-7807:

```json
{
  "status": 400,
  "title": "Requisição inválida",
  "detail": "O valor da transação deve ser maior que zero. Valor recebido: 0"
}
```

### 6. 🧪 Testes unitários (10 testes)

Criados testes para os 3 use cases cobrindo casos de sucesso e casos de borda:

| Classe de teste | Cenários |
|-----------------|----------|
| `PersistTransactionUseCaseTest` | sucesso, amount zero, amount negativo, description vazia, description nula |
| `ListTransactionsByCategoryUseCaseTest` | listagem com resultados, listagem vazia |
| `SummarizeTransactionsUseCaseTest` | resumo vazio, agrupamento por categoria, cálculo de totais |

### 7. 💬 System prompt aprimorado

O prompt do sistema foi expandido para informar à IA todas as 11 categorias disponíveis e instruí-la a usar a ferramenta de resumo quando o usuário perguntar sobre gastos totais.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Java | 21 (LTS) | Linguagem principal |
| Spring Boot | 4.0.5 | Framework base |
| Spring AI | 2.0.0-M4 | Integração com modelos de IA |
| OpenAI GPT-4o-mini | — | Modelo de linguagem (Tool Calling) |
| OpenAI Whisper | whisper-1 | Transcrição de áudio (STT) |
| OpenAI TTS | gpt-4o-mini-tts | Síntese de voz (TTS) |
| Spring Data JPA | — | Persistência de dados |
| MySQL | 9.6 | Banco de dados (via Docker) |
| Lombok | — | Redução de boilerplate |
| JUnit 5 + Mockito | — | Testes unitários |
| Gradle | 9.4.1 | Build e gerenciamento de dependências |
| Docker Compose | — | Ambiente de banco de dados |

---

## 🧪 Como testar o fluxo principal

### Testes automatizados

```bash
./gradlew test
```

> Resultado esperado: `10 tests completed, 0 failed` ✅

### Fluxo REST (sem IA)

**1. Criar uma transação:**
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description": "Compra no mercado", "amount": 8500, "category": "GROCERIES"}'
```

**2. Listar transações por categoria:**
```bash
curl http://localhost:8080/transactions/GROCERIES
```

**3. Ver o resumo financeiro:**
```bash
curl http://localhost:8080/transactions/summary
```

**4. Testar validação (deve retornar HTTP 400):**
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description": "Teste", "amount": 0, "category": "OTHER"}'
```

### Fluxo de voz com IA

**5. Enviar um áudio e receber resposta em voz:**
```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@meu_audio.mp3" \
  --output resposta.mp3
```

> 💡 Grave um áudio dizendo algo como *"gastei trinta reais no restaurante hoje"* e envie. A API transcreve, entende, salva a transação e responde em áudio confirmando o registro.

---

## 📐 Arquitetura do projeto

O projeto segue uma **arquitetura em camadas** (Clean Architecture / DDD):

```
src/main/java/dio/budgeting/
│
├── domain/                          ← Regras de negócio puras (sem framework)
│   ├── Category.java                  11 categorias
│   ├── Transaction.java
│   ├── TransactionId.java
│   └── TransactionRepository.java    Contrato do repositório
│
├── application/                     ← Use cases (@Tool = disponíveis para a IA)
│   ├── PersistTransactionUseCase      Salva transação + validações
│   ├── ListTransactionsByCategoryUseCase
│   ├── SummarizeTransactionsUseCase   ← NOVO: resumo financeiro
│   ├── input/
│   └── output/
│
└── infrastructure/                  ← Adaptadores (HTTP + JPA)
    ├── http/
    │   ├── TransactionController      REST + IA endpoint
    │   ├── GlobalExceptionHandler     ← NOVO: HTTP 400 padronizado
    │   ├── request/
    │   └── response/
    └── persistence/
        ├── entity/
        └── repository/
```

> **Princípio chave:** os use cases não conhecem HTTP nem JPA — eles dependem apenas do domínio. Isso os torna reutilizáveis tanto via REST quanto via Tool Calling da IA.

---

## 💡 O que aprendi durante o desafio

**Sobre Spring AI:**
- Como configurar o `ChatClient` com um system prompt e registrar tools com `@Tool`
- Como o **Tool Calling** funciona na prática: o LLM lê as descrições das ferramentas e decide qual chamar, sem código condicional no controller
- Como encadear **Speech-to-Text (Whisper)** → LLM → **Text-to-Speech (TTS)** para criar uma API totalmente conversacional por voz

**Sobre arquitetura:**
- A importância de manter os **use cases agnósticos** ao transporte: o mesmo `PersistTransactionUseCase` é chamado via HTTP e via IA sem nenhuma duplicação
- Como **validar na camada de aplicação** (e não no banco ou no controller) garante que a regra vale independentemente de quem chama o use case
- Como o `ProblemDetail` do Spring MVC torna as respostas de erro REST mais padronizadas e descritivas

**Sobre testes:**
- A importância de testar os **casos de borda** (valor zero, descrição vazia) — não apenas o caminho feliz
- Como usar **Mockito** para isolar completamente o use case do repositório nos testes unitários
