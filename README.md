# Limiar da Taverna — Escola de RPG de Mesa

Plataforma de **e-learning** em arquitetura **MVC**, voltada ao ensino de RPG de mesa. O sistema permite a criação e o gerenciamento de cursos, organizados em módulos e aulas, disponibilização de um catálogo público, matrícula de alunos, acompanhamento de progresso, quizzes por módulo com correção automática e consulta aos cursos matriculados.

A aplicação possui duas áreas de navegação: **Área do Aluno** e **Área do Instrutor**. O perfil ativo é escolhido por meio de um seletor no cabeçalho, que apresenta somente os links correspondentes ao perfil selecionado.

Trabalho da **Avaliação IV** de Linguagem de Programação III — UNEB, Sistemas de Informação, 2026.2 — Prof. Vagner Fonseca.

Tema escolhido: **Plataforma de E-learning**.

---

## Integrantes

| Integrante | Nome | Responsabilidade principal |
|---|---|---|
| 1 | Mirella Almeida Fernandes | Front-end: Conteúdo e Matrícula (módulos, aulas, catálogo) |
| 2 | Lucy Lima Santos | Front-end: Jornada do Aluno (Meus cursos, Sala de aula, Quiz) |
| 3 | Dimitrius Khouri Mariano dos Santos | Back-end e front-end base (CRUD de Curso, estrutura, tratamento de erros) |
| 4 | Bruno Barreto da Mota | Back-end: Conteúdo e Matrícula |
| 5 | Guilherme Souza Lopes | Back-end: Jornada do Aluno (progresso, quiz, meus cursos) |

---

## Tecnologias e versões

| Camada | Tecnologia | Versão |
|---|---|---|
| Back-end | Java (JDK) | 26 |
| | Spring Boot (Web MVC, Data JPA, Validation) | 4.2.0 |
| | Spring Data JPA | Gerenciada pela configuração do projeto |
| | Banco H2 (em memória) | Definida no `pom.xml` |
| | Lombok | Definida no `pom.xml` |
| | Maven Wrapper | 3.10.2 |
| Front-end | Node.js | 22.22.3 |
| | npm | 11.20.0 |
| | Angular / Angular CLI | 22.2.0 |
| | Angular Material | 22.3.4 |
| | TypeScript | 6.0.2 |
| | RxJS | 7.8.x |
| Testes da API | Bruno | Coleção na pasta `bruno/` |

As versões configuradas nos arquivos `pom.xml`, `package.json` e `package-lock.json` são as referências definitivas para a instalação e execução do projeto.

---

## Estrutura do repositório

```text
limiar-da-taverna/
├── backend/
│   └── src/main/java/com/uneb/lp3/limiar/
│       ├── controller/   recebem as requisições HTTP e chamam os services
│       ├── service/      regras de negócio (RN01 a RN04)
│       ├── repository/   acesso ao banco de dados (Spring Data JPA)
│       ├── model/        entidades JPA e enums
│       ├── dto/          dados de entrada e saída da API e mappers
│       ├── exception/    exceções próprias e tratamento global
│       └── config/       configurações e carga inicial dos dados
│
├── frontend/
│   └── src/
│       ├── app/          aplicação Angular e organização das funcionalidades
│       │   ├── inicio/       página inicial e apresentação da área ativa
│       │   ├── cursos/       gerenciamento de cursos, módulos e aulas
│       │   ├── alunos/       funcionalidades relacionadas aos alunos
│       │   ├── instrutores/  funcionalidades relacionadas aos instrutores
│       │   ├── catalogo/     catálogo de cursos publicados
│       │   ├── matriculas/   matrícula, progresso, sala de aula e quiz
│       │   └── shared/       serviços e componentes compartilhados
│       └── ...
│
├── bruno/      coleção de requisições para testar a API
└── docs/       material de estudo, comandos e explicações do grupo
```

### Organização do back-end

O back-end segue a separação de responsabilidades:

- **Controller:** recebe as requisições HTTP, valida os dados de entrada e encaminha as operações para os serviços.
- **Service:** concentra as regras de negócio e o processamento das operações.
- **Repository:** realiza o acesso e a consulta aos dados por meio do Spring Data JPA.
- **Model:** representa as entidades persistidas e os enums do sistema.
- **DTO:** define os dados recebidos e retornados pela API, evitando expor diretamente as entidades.
- **Exception:** reúne exceções específicas e o tratamento global de erros.
- **Config:** contém configurações da aplicação e a carga inicial de dados.

### Organização do front-end

O front-end utiliza componentes standalone do Angular, serviços para comunicação HTTP, Reactive Forms para formulários, Angular Material para os componentes visuais e organização por funcionalidades.

O seletor de perfil e os serviços compartilhados permitem alternar entre a Área do Aluno e a Área do Instrutor sem duplicar as funcionalidades existentes.

---

## Como executar

### Pré-requisitos

- JDK 26 instalado e configurado.
- Node.js 22.22.3.
- npm 11.20.0.
- Git.

O projeto possui Maven Wrapper, portanto não é necessário instalar o Maven separadamente.

São utilizados dois terminais: um para o back-end e outro para o front-end.

### 1. Clonar o repositório

```powershell
git clone https://github.com/DKMariano/limiar-da-taverna.git
cd limiar-da-taverna
```

### 2. Back-end (terminal 1)

Entre na pasta do back-end:

```powershell
cd backend
```

Para executar os testes e verificar a compilação:

```powershell
.\mvnw.cmd clean test
```

Para iniciar a aplicação:

```powershell
.\mvnw.cmd spring-boot:run
```

- A aplicação estará pronta quando aparecer a mensagem `Started LimiarApplication`.
- A API ficará disponível em **http://localhost:8080/api**.
- O console do H2 estará disponível em **http://localhost:8080/h2-console**.

Dados para conexão ao H2:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:limiardb` |
| User Name | `sa` |
| Password | Deixar vazio |

O banco utiliza armazenamento em memória. Ao encerrar o servidor, os dados são perdidos. Ao iniciar novamente, a carga inicial é executada e os dados de demonstração são recriados.

**Importante:** mantenha o terminal do back-end aberto enquanto utilizar o sistema.

### 3. Front-end (terminal 2)

Abra um segundo terminal e entre na pasta do front-end:

```powershell
cd frontend
```

Instale as dependências:

```powershell
npm ci
```

Inicie a aplicação:

```powershell
npm start
```

- A aplicação estará disponível em **http://localhost:4200/**.
- O comando `npm start` utiliza o `proxy.conf.js`, que encaminha as requisições para a API na porta 8080.
- O back-end precisa estar em execução para que as funcionalidades que dependem de dados funcionem corretamente.

Caso o PowerShell bloqueie a execução do arquivo `npm.ps1`, utilize os comandos abaixo:

```powershell
npm.cmd ci
npm.cmd start
```

### 4. Testar a API no Bruno

No Bruno, clique em **Open Collection** e selecione a pasta `bruno/`.

A coleção contém requisições organizadas por funcionalidade, incluindo cursos, instrutores, alunos, módulos, aulas, catálogo, matrículas, progresso e quiz.

As requisições possuem exemplos de sucesso e de validação de erros. Consulte a documentação de cada requisição para verificar o resultado esperado.

Algumas operações dependem de registros criados em requisições anteriores. Caso os dados de demonstração sejam alterados durante os testes, reinicie o back-end para executar novamente a carga inicial.

### 5. Gerar a versão de produção do front-end

Para verificar a compilação do Angular:

```powershell
cd frontend
npm run build
```

O comando deve concluir sem erros de compilação.

### Problemas comuns

| Mensagem | Solução |
|---|---|
| `release version 26 not supported` | Confira se o terminal está utilizando o JDK 26 e se o `JAVA_HOME` aponta para a instalação correta. |
| `mvnw.cmd não é reconhecido` | Verifique se o terminal está dentro da pasta `backend`. |
| `Port 8080 was already in use` | Há outro processo utilizando a porta 8080. Encerre a execução anterior do back-end. |
| `Port 4200 is already in use` | Há outro processo Angular utilizando a porta 4200. Encerre a execução anterior. |
| `npm.ps1 não pode ser carregado` | Utilize `npm.cmd ci` e `npm.cmd start` no PowerShell. |
| Falha no `npm ci` | Confira as versões do Node.js e do npm e verifique a conexão com a internet. |
| O site abre, mas não carrega os dados | Confira se o back-end está em execução na porta 8080. |
| Erro de comunicação com a API | Confira o `proxy.conf.js` e a disponibilidade do back-end. |

---

## Como usar o sistema

### Seletor de perfil

O sistema não utiliza login ou autenticação. O perfil ativo é escolhido por meio de um seletor localizado no cabeçalho da aplicação.

O seletor apresenta os alunos e instrutores cadastrados, permitindo alternar entre os perfis disponíveis.

A seleção fica armazenada no navegador para preservar o perfil escolhido durante a utilização da aplicação.

A navegação é organizada de acordo com o perfil ativo. Ao selecionar um aluno, são apresentados os links da Área do Aluno. Ao selecionar um instrutor, são apresentados os links da Área do Instrutor.

Essa seleção é um recurso demonstrativo de navegação e não representa autenticação ou controle de acesso seguro.

### Área do Aluno

A Área do Aluno concentra as funcionalidades relacionadas à experiência de aprendizagem.

| Tela | O que faz |
|---|---|
| **Início** | Apresenta a Área do Aluno e os acessos às funcionalidades disponíveis. |
| **Catálogo** | Exibe os cursos publicados, com busca por título, filtro por categoria e possibilidade de matrícula. |
| **Meus cursos** | Apresenta as matrículas do aluno selecionado, com progresso e situação de cada curso, e permite cancelar a matrícula após confirmação. |
| **Sala de aula** | Permite visualizar as aulas dos cursos matriculados e marcar aulas como concluídas. |
| **Quiz** | Apresenta questões de múltipla escolha dos módulos e realiza a correção automática. |

O aluno selecionado é utilizado nas operações de matrícula e consulta de seus cursos.

### Área do Instrutor

A Área do Instrutor concentra as funcionalidades relacionadas à criação e manutenção dos cursos.

| Tela | O que faz |
|---|---|
| **Início** | Apresenta a Área do Instrutor e os acessos ao gerenciamento de cursos. |
| **Cursos ministrados** | Lista os cursos associados ao instrutor selecionado. |
| **Gerenciar curso** | Permite criar, editar, publicar, arquivar e excluir cursos, respeitando as regras de negócio. |
| **Gerenciar módulos** | Permite criar, editar, consultar e excluir módulos dos cursos. |
| **Gerenciar aulas** | Permite criar, editar, consultar e excluir aulas dos módulos. |

Ao selecionar um instrutor, a listagem de cursos considera o identificador desse instrutor. Ao criar um curso pela Área do Instrutor, o formulário utiliza o instrutor selecionado como referência para o cadastro.

A filtragem de cursos por instrutor organiza a apresentação dos dados na interface. Como o projeto não possui autenticação, ela não impede que uma pessoa realize chamadas diretamente à API.

---

## Requisitos atendidos

### Requisitos funcionais

| ID | Requisito | Onde |
|---|---|---|
| RF01 | Manter cursos (título, descrição, carga horária, categoria, instrutor e status) | Área do Instrutor · `/api/cursos` |
| RF02 | Manter módulos e aulas (título, ordem, tipo, conteúdo e duração) | Gerenciamento do curso · `/api/cursos/{id}/modulos` e `/api/modulos/{id}/aulas` |
| RF03 | Disponibilizar catálogo de cursos publicados com busca e filtro por categoria | Área do Aluno · `/api/catalogo` |
| RF04 | Matricular aluno em curso | Catálogo · `POST /api/matriculas` |
| RF05 | Visualizar aulas, marcar conclusão e acompanhar progresso | Sala de aula · `/api/matriculas/{id}/aulas-concluidas` |
| RF06 | Realizar quiz por módulo com correção automática | Quiz · `/api/modulos/{id}/questoes` e `/api/matriculas/{id}/resultados-quiz` |
| RF07 | Consultar cursos matriculados, progresso e situação | Meus cursos · `/api/alunos/{id}/matriculas` |

A seleção de perfil e a separação da navegação entre Área do Aluno e Área do Instrutor são melhorias de organização da interface. Elas não substituem os requisitos funcionais definidos para o projeto.

### Regras de negócio

| ID | Regra de negócio | Onde está implementada |
|---|---|---|
| RN01 | Só é permitido matricular-se em cursos com status `PUBLICADO`, e cada aluno pode possuir no máximo uma matrícula por curso. | `MatriculaService.criar` e restrição única no banco. |
| RN02 | O progresso é calculado pela quantidade de aulas concluídas em relação ao total de aulas. Marcar a mesma aula novamente não duplica o registro. | `ProgressoService`. |
| RN03 | Um curso só é considerado `CONCLUIDO` quando todas as aulas foram concluídas e a nota mínima de 70 foi atingida em todos os módulos que possuem quiz. Em cursos sem quiz, a conclusão de todas as aulas é suficiente. | `MeusCursosService.calcularSituacao` e `QuizService.NOTA_MINIMA`. |
| RN04 | Um curso que possui matrículas não pode ser excluído. A ordem de uma aula deve ser única dentro do módulo. | `CursoService.excluir` e `AulaService.criar/atualizar`, além das restrições do banco. |

Além das regras acima, existem proteções para preservar o histórico de aprendizagem:

- Uma aula que já foi concluída por algum aluno não pode ser excluída.
- Um módulo que possui aula concluída ou resultado de quiz registrado não pode ser excluído.
- Quando uma exclusão é bloqueada por essas condições, a API retorna HTTP `409 Conflict` com uma mensagem correspondente.

A exceção é o cancelamento da matrícula pelo aluno, que apaga o progresso e os resultados de quiz daquela matrícula.

O progresso e a situação das matrículas são calculados a partir dos registros de aulas concluídas e resultados de quiz, não sendo armazenados como valores independentes.

---

## Dados de teste (carga inicial)

Os dados de demonstração são criados automaticamente ao iniciar o back-end, por meio de `config/DadosIniciais.java`.

### Instrutores (5)

1. Aurora Valente
2. Bruno Ferraz
3. Célia Duarte
4. Davi Montenegro
5. Elisa Rocha

### Cursos (6)

| ID | Título | Categoria | Status | Instrutor |
|---|---|---|---|---|
| 1 | Primeiros passos no RPG de mesa | FUNDAMENTOS | PUBLICADO | Aurora Valente |
| 2 | Mestrando sua primeira mesa | MESTRAGEM | PUBLICADO | Bruno Ferraz |
| 3 | Criando personagens memoráveis | PERSONAGENS | PUBLICADO | Célia Duarte |
| 4 | Construção de mundos | CENARIOS | PUBLICADO | Davi Montenegro |
| 5 | Sistemas de regras: do d20 ao narrativo | SISTEMAS | RASCUNHO | Elisa Rocha |
| 6 | Improviso para mestres | MESTRAGEM | ARQUIVADO | Bruno Ferraz |

### Alunos (5)

1. Ana Lima
2. Caio Mendes
3. Helena Souza
4. Igor Santana
5. Lara Nogueira

### Módulos, aulas e quizzes

A carga inicial contém:

- 6 módulos.
- 9 aulas.
- 10 questões de quiz.
- Quizzes nos módulos 1 e 5, com 5 questões cada.

Os cursos 1 a 4 possuem módulos e aulas cadastrados.

### Matrículas (6) e situações para demonstrar as regras

| Matrícula | Aluno | Curso | Situação de partida |
|---|---|---|---|
| 1 | Ana | 1 | 2 de 4 aulas concluídas, quiz do módulo 1 com nota 80 → Em andamento |
| 2 | Ana | 3 | 100% das aulas e quiz com nota 100 → **Concluído** |
| 3 | Caio | 1 | 1 de 4 aulas concluída, quiz ainda não realizado |
| 4 | Helena | 2 | 1 de 3 aulas concluída (curso sem quiz) |
| 5 | Igor | 3 | 100% das aulas, mas quiz com nota 60 → **Em andamento** |
| 6 | Lara | 4 | Nenhuma aula concluída |

Esses dados permitem demonstrar diferentes situações de progresso, aprovação e conclusão de cursos.

### Distribuição dos cursos por instrutor

A listagem da Área do Instrutor utiliza o relacionamento entre curso e instrutor.

| Instrutor | Cursos associados |
|---|---|
| Aurora Valente | Curso 1 |
| Bruno Ferraz | Cursos 2 e 6 |
| Célia Duarte | Curso 3 |
| Davi Montenegro | Curso 4 |
| Elisa Rocha | Curso 5 |

A listagem apresenta os cursos vinculados ao instrutor selecionado, considerando seus diferentes status.

### Casos que violam regras de negócio

Os seguintes casos podem ser utilizados para testar o tratamento de erros:

- Matricular novamente Ana no curso 1 → violação da RN01.
- Matricular um aluno no curso 5 (`RASCUNHO`) → violação da RN01.
- Matricular um aluno no curso 6 (`ARQUIVADO`) → violação da RN01.
- Excluir o curso 1, que possui matrículas → violação da RN04.
- Criar uma aula com ordem 1 no módulo 1, quando essa ordem já está ocupada → violação da RN04.
- Excluir uma aula que já foi concluída por algum aluno → exclusão bloqueada para preservar o histórico.
- Excluir um módulo com aula concluída ou quiz realizado → exclusão bloqueada para preservar o histórico.

---

## Endpoints da API

Base: `http://localhost:8080/api`.

Todas as requisições e respostas utilizam JSON, salvo quando indicado.

### Cursos

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| GET | `/cursos?titulo=&categoria=&status=&instrutorId=&pagina=0&tamanho=10` | Lista paginada com filtros opcionais, incluindo instrutor | 200 |
| GET | `/cursos/{id}` | Busca um curso por ID | 200 |
| POST | `/cursos` | Cria um curso, inicialmente com status `RASCUNHO` | 201 |
| PUT | `/cursos/{id}` | Edita os campos permitidos, sem alterar ID ou status | 200 |
| PUT | `/cursos/{id}/status` | Altera o status do curso | 200 |
| DELETE | `/cursos/{id}` | Exclui um curso, desde que não possua matrículas | 204 |

O parâmetro `instrutorId` é opcional e permite filtrar os cursos associados a um instrutor específico. Ele é utilizado pela Área do Instrutor para exibir os cursos correspondentes ao perfil selecionado.

Exemplo:

```http
GET /api/cursos?instrutorId=2&pagina=0&tamanho=10
```

Valores aceitos:

- `categoria`: `FUNDAMENTOS`, `MESTRAGEM`, `PERSONAGENS`, `CENARIOS`, `SISTEMAS`.
- `status`: `RASCUNHO`, `PUBLICADO`, `ARQUIVADO`.

Exemplos de requisição:

```json
// POST /api/cursos e PUT /api/cursos/{id}
{
  "titulo": "Campanhas de horror",
  "descricao": "Como criar tensão e medo na mesa.",
  "cargaHoraria": 8,
  "categoria": "MESTRAGEM",
  "instrutorId": 2
}
```

```json
// PUT /api/cursos/{id}/status
{
  "status": "PUBLICADO"
}
```

Exemplo de resposta de um curso:

```json
{
  "id": 7,
  "titulo": "Campanhas de horror",
  "descricao": "Como criar tensão e medo na mesa.",
  "cargaHoraria": 8,
  "categoria": "MESTRAGEM",
  "status": "RASCUNHO",
  "instrutorId": 2,
  "instrutorNome": "Bruno Ferraz"
}
```

Exemplo de resposta paginada:

```json
{
  "conteudo": [
    {
      "id": 1,
      "titulo": "Primeiros passos no RPG de mesa",
      "categoria": "FUNDAMENTOS",
      "status": "PUBLICADO"
    }
  ],
  "pagina": 0,
  "tamanho": 10,
  "totalElementos": 6,
  "totalPaginas": 1
}
```

### Módulos e aulas

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| GET | `/cursos/{cursoId}/modulos` | Lista os módulos de um curso, em ordem | 200 |
| POST | `/cursos/{cursoId}/modulos` | Cria um módulo no curso | 201 |
| GET | `/modulos/{id}` | Busca um módulo | 200 |
| PUT | `/modulos/{id}` | Edita um módulo | 200 |
| DELETE | `/modulos/{id}` | Exclui um módulo, se não houver histórico dependente | 204 |
| GET | `/modulos/{moduloId}/aulas` | Lista as aulas de um módulo, em ordem | 200 |
| POST | `/modulos/{moduloId}/aulas` | Cria uma aula no módulo | 201 |
| GET | `/aulas/{id}` | Busca uma aula | 200 |
| PUT | `/aulas/{id}` | Edita uma aula | 200 |
| DELETE | `/aulas/{id}` | Exclui uma aula, se não houver conclusão registrada | 204 |

Exemplo de criação de módulo:

```json
// POST /api/cursos/1/modulos
{
  "titulo": "Combate",
  "ordem": 3
}
```

Exemplo de criação de aula:

```json
// POST /api/modulos/1/aulas
{
  "titulo": "Iniciativa e turnos",
  "ordem": 3,
  "tipo": "TEXTO",
  "conteudo": "A iniciativa define a ordem em que cada personagem age.",
  "duracaoMinutos": 10
}
```

Valores aceitos para `tipo`:

- `VIDEO`: o conteúdo corresponde à URL do vídeo.
- `TEXTO`: o conteúdo corresponde ao texto da aula.

A ordem das aulas deve ser única dentro de cada módulo.

As operações de exclusão de módulos e aulas verificam a existência de histórico de aprendizagem antes de permitir a remoção.

### Catálogo, alunos e instrutores

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| GET | `/catalogo?titulo=&categoria=&pagina=0&tamanho=10` | Lista apenas cursos publicados, com paginação e filtros | 200 |
| GET | `/instrutores` | Lista os instrutores cadastrados | 200 |
| GET | `/alunos` | Lista os alunos cadastrados | 200 |

O catálogo é público dentro da aplicação e apresenta somente cursos com status `PUBLICADO`.

As listagens de alunos e instrutores são utilizadas para alimentar o seletor de perfil e os formulários correspondentes.

### Matrículas

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| POST | `/matriculas` | Matricula um aluno em um curso, respeitando RN01 | 201 |
| GET | `/alunos/{alunoId}/matriculas` | Lista as matrículas do aluno, com progresso e situação | 200 |
| DELETE | `/matriculas/{id}` | Cancela a matrícula e apaga o progresso e os resultados de quiz dela | 204 |

Exemplo de requisição:

```json
// POST /api/matriculas
{
  "alunoId": 2,
  "cursoId": 3
}
```

Exemplo de resposta:

```json
{
  "id": 7,
  "alunoId": 2,
  "alunoNome": "Caio Mendes",
  "cursoId": 3,
  "cursoTitulo": "Criando personagens memoráveis",
  "dataMatricula": "2026-12-18"
}
```

O identificador e a data da matrícula dependem dos registros existentes no momento da execução.

Exemplo representativo de resposta de Meus cursos:

```json
[
  {
    "matriculaId": 1,
    "cursoId": 1,
    "cursoTitulo": "Primeiros passos no RPG de mesa",
    "progresso": 50,
    "situacao": "EM_ANDAMENTO"
  },
  {
    "matriculaId": 2,
    "cursoId": 3,
    "cursoTitulo": "Criando personagens memoráveis",
    "progresso": 100,
    "situacao": "CONCLUIDO"
  }
]
```

Ao cancelar uma matrícula, as aulas concluídas e os resultados de quiz dela são apagados na mesma transação, pois dependem da matrícula. A resposta é `204` sem corpo, ou `404` se a matrícula não existir. Depois disso, o aluno pode se matricular novamente no curso (RN01), começando do zero. Se não restar nenhuma matrícula no curso, ele volta a poder ser excluído (RN04).

### Progresso e conclusão de aulas

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| POST | `/matriculas/{matriculaId}/aulas-concluidas` | Marca uma aula como concluída e retorna o progresso | 200 |
| GET | `/matriculas/{matriculaId}/aulas-concluidas` | Lista os IDs das aulas concluídas na matrícula | 200 |

Exemplo:

```json
// POST /api/matriculas/3/aulas-concluidas
{
  "aulaId": 2
}
```

Resposta:

```json
{
  "matriculaId": 3,
  "aulasConcluidas": 2,
  "totalAulas": 4,
  "progresso": 50
}
```

Marcar a mesma aula novamente não cria um segundo registro de conclusão.

O progresso é calculado pela relação entre a quantidade de aulas concluídas e o total de aulas do curso.

### Quiz

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| GET | `/modulos/{moduloId}/questoes` | Lista as questões do módulo, sem expor as respostas corretas | 200 |
| POST | `/matriculas/{matriculaId}/resultados-quiz` | Corrige as respostas e registra o resultado do quiz | 200 |

Exemplo de requisição:

```json
// POST /api/matriculas/3/resultados-quiz
{
  "moduloId": 1,
  "respostas": [
    {
      "questaoId": 1,
      "alternativa": "B"
    },
    {
      "questaoId": 2,
      "alternativa": "A"
    },
    {
      "questaoId": 3,
      "alternativa": "C"
    },
    {
      "questaoId": 4,
      "alternativa": "D"
    },
    {
      "questaoId": 5,
      "alternativa": "B"
    }
  ]
}
```

Exemplo de resposta:

```json
{
  "matriculaId": 3,
  "moduloId": 1,
  "acertos": 5,
  "totalQuestoes": 5,
  "nota": 100,
  "aprovado": true
}
```

A nota é calculada automaticamente pelo back-end. A nota mínima para aprovação é 70.

Ao refazer um quiz, o resultado anterior correspondente à matrícula e ao módulo é atualizado.

---

## Tratamento de erros

As exceções da API são centralizadas pelo `TratadorGlobalExcecoes`, utilizando `@RestControllerAdvice`.

As respostas são apresentadas em português e não expõem stack traces ou detalhes internos da aplicação.

Exemplo de resposta de validação:

```json
{
  "status": 400,
  "mensagem": "Dados inválidos. Corrija os campos indicados.",
  "erros": [
    "titulo: O título é obrigatório."
  ]
}
```

Principais códigos HTTP utilizados:

| Status | Quando ocorre |
|---|---|
| 400 | Campo inválido ou vazio, ID inválido, valor de enum inexistente ou JSON malformado |
| 404 | Registro inexistente, como um curso com ID 999 |
| 409 | Regra de negócio violada ou exclusão bloqueada por registros dependentes |
| 500 | Erro inesperado, com mensagem genérica sem exposição de detalhes internos |

Exemplos de situações:

- Tentar matricular um aluno em um curso não publicado.
- Tentar criar uma matrícula duplicada.
- Tentar excluir um curso com matrículas.
- Tentar cadastrar aulas com ordem repetida no mesmo módulo.
- Tentar excluir uma aula que já possui conclusão registrada.
- Tentar excluir um módulo que possui histórico de aprendizagem associado.

---

## Observações sobre a implementação

- O sistema utiliza H2 em memória para persistência durante a execução.
- A carga inicial é executada automaticamente na inicialização do back-end.
- O front-end utiliza serviços Angular para centralizar a comunicação com a API.
- Os formulários utilizam Reactive Forms e validações.
- Os dados de entrada e saída são organizados por DTOs.
- O tratamento de exceções é centralizado no back-end.
- O progresso e a situação das matrículas são calculados a partir dos registros existentes.
- A correção do quiz é realizada no back-end, sem expor o gabarito na consulta das questões.
- A escolha de perfil organiza a navegação entre as áreas do aluno e do instrutor, mas não constitui autenticação ou autorização de acesso.
- O projeto não possui login, Spring Security ou controle de permissões por usuário.

---

**Limiar da Taverna — Escola de RPG de Mesa**

Avaliação IV — Linguagem de Programação III  
UNEB — Sistemas de Informação — 2026.2