# Limiar da Taverna — Comandos do dia a dia (Windows / PowerShell)

> Use sempre o **terminal do VS Code** (PowerShell), com a pasta `limiar-da-taverna` aberta.
> Abrir terminal: **Ctrl+'** ou menu **Terminal → New Terminal**.
> Texto entre `< >` ou em MAIÚSCULAS (ex.: `<mensagem>`, `SEU-USUARIO`) é para **trocar** pelo valor real, sem os `< >`.

---

## Ligar o projeto (copiar e colar)

Os comandos já entram na pasta certa, de onde quer que o terminal esteja. Use **um terminal para cada bloco** (botão **+** do terminal).
Caminho do PC do Integrante 3: os colegas trocam pelo caminho da própria pasta, mantendo as **aspas** (há espaços no nome).

**Terminal 1: back-end**

```powershell
cd "C:\Users\Dimmy Neutron\Documents\UNEB\4 Semestre\Linguagem de Programa 3\AV4\limiar-da-taverna\backend"
mvn clean spring-boot:run
```

Pronto quando aparecer `Started LimiarApplication`.

**Terminal 2: front-end**

```powershell
cd "C:\Users\Dimmy Neutron\Documents\UNEB\4 Semestre\Linguagem de Programa 3\AV4\limiar-da-taverna\frontend"
npm start
```

Pronto quando aparecer `Local: http://localhost:4200/`. Abra esse endereço no navegador.

**Terminal 3: raiz do projeto (comandos do Git)**

```powershell
cd "C:\Users\Dimmy Neutron\Documents\UNEB\4 Semestre\Linguagem de Programa 3\AV4\limiar-da-taverna"
git status
```

---

## 0. Em qual pasta rodar cada comando

Antes de rodar, olhe o **final do caminho** no prompt do terminal.

| Comando | Onde rodar | O prompt termina em |
|---|---|---|
| `mvn ...` | pasta `backend` (onde está o `pom.xml`) | `\backend>` |
| `git ...` | raiz do projeto | `\limiar-da-taverna>` |
| `npm ...` / `ng ...` (Parte 2) | pasta `frontend` | `\frontend>` |

Para trocar de pasta: `cd backend` / `cd frontend` (entrar) e `cd ..` (voltar para a raiz).

Erros típicos de pasta errada:
- `there is no POM in this directory` → rodou `mvn` fora de `backend`.
- `not a git repository` → saiu do projeto (ex.: `cd ..` estando na raiz). Volte com `cd limiar-da-taverna`.
- `Não é possível localizar o caminho ...\backend\backend` → já estava em `backend` e rodou `cd backend` de novo.

---

## 1. Git — rotina de trabalho

| Quando | Comando |
|---|---|
| **Antes de começar** (pega o que os colegas enviaram) | `git pull` |
| Ver o que mudou | `git status` |
| Preparar tudo para o commit | `git add .` |
| Registrar o commit | `git commit -m "<o que foi feito>"` |
| Enviar para o GitHub | `git push` |
| Ver os últimos commits | `git log --oneline -10` |
| Descartar alteração de um arquivo (ainda sem commit) | `git restore <caminho\do\arquivo>` |

Sequência padrão:

```powershell
git pull
# ... trabalha nos arquivos ...
git add .
git commit -m "Parte X: descricao curta"
git push
```

Se o `git push` for recusado (`rejected ... fetch first`): rode `git pull`, confira se o projeto ainda roda e faça `git push` de novo.

Primeira vez no PC (só uma vez):

```powershell
git config --global user.name "Seu Nome"
git config --global user.email "email-da-sua-conta-github"
git clone https://github.com/DKMariano/limiar-da-taverna.git
```

---

## 2. Back-end (Spring Boot)

| Ação | Comando |
|---|---|
| Entrar na pasta, de qualquer lugar | `cd "C:\Users\Dimmy Neutron\Documents\UNEB\4 Semestre\Linguagem de Programa 3\AV4\limiar-da-taverna\backend"` |
| Entrar na pasta, estando na raiz | `cd backend` |
| Subir o servidor | `mvn spring-boot:run` |
| Recompilar tudo do zero e subir | `mvn clean spring-boot:run` |
| Parar o servidor | **Ctrl+C**, depois **S** + Enter em "Deseja finalizar o arquivo em lotes?" |
| Voltar para a raiz | `cd ..` |

Subiu certo quando aparece: `Started LimiarApplication`.

**Console do banco (H2):** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:limiardb`
- User Name: `sa`
- Password: (vazio)

**Porta 8080 ocupada** (`Port 8080 was already in use`): tem outro servidor rodando. Feche o outro terminal ou:

```powershell
netstat -ano | findstr :8080
taskkill /PID <numero-da-ultima-coluna> /F
```

---

## 3. Front-end (Angular) — a partir da Parte 2

| Ação | Comando |
|---|---|
| Entrar na pasta, de qualquer lugar | `cd "C:\Users\Dimmy Neutron\Documents\UNEB\4 Semestre\Linguagem de Programa 3\AV4\limiar-da-taverna\frontend"` |
| Entrar na pasta, estando na raiz | `cd frontend` |
| Instalar dependências (após clonar ou quando o `package.json` mudar) | `npm install` |
| Subir o front | `npm start` |
| Criar componente, service, interface ou pipe | `ng g ...` (ver "Gerar arquivos", abaixo) |
| Parar | **Ctrl+C**, depois **S** |

Abrir no navegador: http://localhost:4200
O back precisa estar rodando ao mesmo tempo (use **dois terminais**: botão **+** do terminal).

### Gerar arquivos (`ng g`)

`ng g` é a abreviação de `ng generate`: cria os arquivos do Angular com a estrutura básica pronta. Rode dentro de `frontend`; tudo vai para `frontend/src/app/`.

| Comando | O que cria | Para que serve |
|---|---|---|
| `ng g c <pasta>/<nome>` | Pasta com `<nome>.ts`, `<nome>.html` e `<nome>.scss` | Componente: uma tela ou parte dela |
| `ng g s <pasta>/services/<nome>-service` | `<nome>-service.ts` | Service: chamadas HTTP para a API |
| `ng g interface <pasta>/model/<nome>` | `<nome>.ts` | Model: os campos do JSON, iguais ao DTO do back |
| `ng g pipe shared/pipes/<nome>` | `<nome>-pipe.ts` | Pipe: muda como um valor aparece (ex.: `MESTRAGEM` → `Mestragem`) |

Os três arquivos de um componente: `.ts` é a lógica, `.html` é o que aparece e `.scss` é a aparência.

Exemplos usados na Parte 2.1:

| Comando | Resultado |
|---|---|
| `ng g c inicio` | Tela inicial, em `inicio/` |
| `ng g c cursos/cursos` | Página de Cursos. O primeiro `cursos` é a pasta da funcionalidade; o segundo é a página |
| `ng g interface alunos/model/aluno` | Interface `Aluno` (`id`, `nome`, `email`), igual ao `AlunoDTO` |
| `ng g s alunos/services/aluno-service` | `AlunoService`: busca `/api/alunos` e guarda o aluno atual |

- **Conferir antes de criar:** acrescente `--dry-run` no fim. O Angular mostra o que criaria, sem criar nada.
- **Criou com o nome errado?** Apague o que foi criado e rode o comando de novo.

### Criar uma tela nova (passo a passo)

1. `ng g c <pasta>/<nome>`
2. Criar a rota em `src/app/app.routes.ts` (ou no arquivo de rotas da funcionalidade, ex.: `cursos/cursos-routes.ts`).
3. Acrescentar uma linha em `itensMenu`, no `src/app/app.ts`, para a tela aparecer no menu.
4. Conferir em http://localhost:4200 se o menu abre a tela.

---

## 4. Testar a API (Bruno)

Abrir o Bruno → **Open Collection** → pasta `limiar-da-taverna\bruno`.
O back precisa estar rodando (`mvn spring-boot:run`).

---

## 5. Problemas comuns

| Mensagem | Solução |
|---|---|
| `execução de scripts foi desabilitada` (npm / ng) | `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` e responder **S** |
| `release version 26 not supported` | Instalar o **JDK 26** e apontar o `JAVA_HOME` para ele (ver `parte-0-ambiente.md`) |
| `mvn` / `java` não é reconhecido | Variável de ambiente errada ou terminal não foi reaberto |
| `Repository not found` no clone | Use o endereço copiado do botão verde **Code** do GitHub |
| Caminho com espaços dá erro no `cd` | Coloque entre aspas: `cd "C:\pasta com espaco"` |
| Terminal "travado" com `Deseja finalizar o arquivo em lotes (S/N)?` | Digite **S** e Enter |
| `there is no POM in this directory` | Rode o `mvn` dentro de `backend` (ver seção 0) |
| `not a git repository` | Volte para a raiz do projeto (ver seção 0) |