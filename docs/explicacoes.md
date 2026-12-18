# Limiar da Taverna — Explicações para estudo

> Material de estudo do grupo. Na apresentação, **qualquer integrante** pode ser sorteado para alterar o back e o front ao vivo, sem IA.
> Atualizado a cada parte concluída.

---

## Padrão de comentários do projeto

O barema (D3) pede que os comentários expliquem **regras de negócio não óbvias, sem comentar o óbvio**. Por isso:
- **No código:** Javadoc em **todas as classes e todos os métodos**, com `@param` e `@return` quando houver parâmetros ou retorno (inclusive métodos auxiliares). Nos **campos**, Javadoc só quando há regra (RN), restrição importante ou campo controlado pelo sistema. Nada de comentário linha a linha explicando o óbvio.
- **Neste arquivo:** a explicação didática completa (o que faz cada anotação, cada configuração, cada linha importante).

---

## Parte 1 — Back-end base

### 1.1 Como o projeto foi criado
- Gerado pelo **Spring Initializr** dentro do VS Code (`Ctrl+Shift+P` → *Spring Initializr: Create a Maven Project*), como no slide do professor.
- Escolhas: Spring Boot **4.2.0**, Java, Group `com.uneb.lp3`, Artifact `limiar`, empacotamento **Jar**.
- Dependências (ficam no `backend/pom.xml`):
  | Dependência | Para que serve |
  |---|---|
  | Spring Web | Criar a API REST (controllers, `@GetMapping`, `@PostMapping`…) e o servidor Tomcat na porta 8080 |
  | Spring Data JPA | Acessar o banco com *repositories* (`findAll`, `findById`, `save`…) sem escrever SQL |
  | H2 Database | Banco de dados que roda **em memória**, dentro do próprio servidor |
  | Validation | Validar os dados recebidos (`@NotBlank`, `@Size`, `@Valid`…) |
  | Lombok | Gera getters, setters e construtores automaticamente (`@Getter`, `@Setter`…) |
- A pasta gerada (`limiar`) foi renomeada para `backend`. O pacote Java continua `com.uneb.lp3.limiar`.

### 1.2 Versão do Java
- No `pom.xml`: `<java.version>26</java.version>` (versão passada em sala).
- O Initializr só oferecia 17, 21, 25 e 27; escolhemos 25 e trocamos para 26 no `pom.xml`.
- Todo o grupo precisa do **JDK 26** instalado; com outro JDK aparece `release version 26 not supported`.
- Os avisos `WARNING: sun.misc.Unsafe ... lombok` são normais com Java novo e não atrapalham.

### 1.3 Configuração do banco (`backend/src/main/resources/application.properties`)
Esse arquivo **não é o banco**: é a configuração que diz ao Spring qual banco usar e como.

| Linha | O que faz |
|---|---|
| `spring.application.name=limiar` | Nome da aplicação (aparece no log) |
| `spring.datasource.url=jdbc:h2:mem:limiardb` | Cria um banco H2 **em memória** chamado `limiardb` |
| `spring.datasource.driverClassName=org.h2.Driver` | Driver usado para conversar com o H2 |
| `spring.datasource.username=sa` / `password=` | Usuário `sa`, senha vazia |
| `spring.h2.console.enabled=true` | Liga o console web do banco em `/h2-console` |
| `spring.jpa.hibernate.ddl-auto=create-drop` | Cria as tabelas a partir das classes `@Entity` ao subir e apaga ao desligar |
| `spring.jpa.show-sql=true` | Mostra no terminal o SQL que o Hibernate executa |
| `spring.jpa.open-in-view=false` | Consultas ao banco só acontecem no *service* (e tira um aviso do log) |

**Ciclo do banco em memória:**
1. `mvn spring-boot:run` → o Spring lê o `application.properties`.
2. O H2 cria o banco `limiardb` na memória.
3. O Hibernate cria as tabelas a partir das entidades.
4. A carga inicial (CommandLineRunner, Parte 7) insere os registros.
5. `Ctrl+C` → o banco some. Na próxima execução, tudo é recriado do zero.

**Ver o banco:** com o servidor rodando, abrir http://localhost:8080/h2-console
→ JDBC URL `jdbc:h2:mem:limiardb`, usuário `sa`, senha vazia → **Connect**.
Na apresentação, o professor confere no banco o que a API gravou: é por aqui.

**Como saber se a configuração foi aplicada:** no log aparece `url=jdbc:h2:mem:limiardb`. Se aparecer um nome aleatório (`jdbc:h2:mem:40c6161e-...`), o arquivo não foi salvo ou o servidor não foi reiniciado.

### 1.4 Enums e entidades (pacote `com.uneb.lp3.limiar.model`)

**Entidade** = classe Java que vira tabela no banco (`@Entity`). Cada campo vira coluna.
**Enum** = lista fechada de valores (status, categoria…). Garante que só valores válidos entram (RNF09).

**Enums (`model/enums`)**
| Enum | Valores | Usado em |
|---|---|---|
| `StatusCurso` | RASCUNHO, PUBLICADO, ARQUIVADO | `Curso.status` (RN01: só PUBLICADO aceita matrícula; RN04: arquivar em vez de excluir) |
| `CategoriaCurso` | FUNDAMENTOS, MESTRAGEM, PERSONAGENS, CENARIOS, SISTEMAS | `Curso.categoria` e filtro do catálogo |
| `TipoAula` | VIDEO, TEXTO | `Aula.tipo` (VIDEO → `conteudo` é URL; TEXTO → `conteudo` é o texto) |
| `Alternativa` | A, B, C, D | `Questao.respostaCorreta` e resposta do aluno no quiz |
| `SituacaoMatricula` | EM_ANDAMENTO, CONCLUIDO | Só no "Meus cursos"; **não é gravado**, é calculado (RN03) |

**Entidades e relacionamentos**
```
Instrutor 1───N Curso 1───N Modulo 1───N Aula
                  │             └────N Questao
Aluno 1───N Matricula N───1 Curso
            Matricula 1───N AulaConcluida N───1 Aula
            Matricula 1───N ResultadoQuiz N───1 Modulo
```
| Entidade | Campos principais | Restrições importantes |
|---|---|---|
| `Instrutor` | nome, email | email único |
| `Aluno` | nome, email | email único |
| `Curso` | titulo, descricao, cargaHoraria, categoria, status, instrutor, modulos | status começa RASCUNHO |
| `Modulo` | titulo, ordem, curso, aulas, questoes | aulas ordenadas por `ordem` |
| `Aula` | titulo, ordem, tipo, conteudo, duracaoMinutos, modulo | (modulo, ordem) único → RN04 |
| `Questao` | enunciado, alternativaA..D, respostaCorreta, modulo | resposta correta nunca vai para o front |
| `Matricula` | aluno, curso, dataMatricula | (aluno, curso) único → RN01 |
| `AulaConcluida` | matricula, aula, dataConclusao | (matricula, aula) único → RN02 |
| `ResultadoQuiz` | matricula, modulo, nota (0–100), dataRealizacao | (matricula, modulo) único; refazer o quiz atualiza a nota |

**Anotações que aparecem em todas**
| Anotação | O que faz |
|---|---|
| `@Entity` | A classe vira tabela |
| `@Id` + `@GeneratedValue` | Chave primária gerada pelo banco |
| `@Column(length, nullable, unique)` | Tamanho máximo, obrigatório, sem repetição |
| `@Enumerated(EnumType.STRING)` | Grava o nome do enum ("PUBLICADO"), não um número |
| `@ManyToOne` + `@JoinColumn` | Lado "muitos": cria a chave estrangeira (ex.: `curso_id`). É o **lado dono** |
| `@OneToMany(mappedBy=...)` | Lado "um": só aponta para o campo dono; `cascade` + `orphanRemoval` apagam os filhos junto |
| `@OrderBy("ordem ASC")` | A lista vem ordenada |
| `@Table(uniqueConstraints=...)` | Impede repetição de uma combinação de colunas no banco |
| `@Getter @Setter @NoArgsConstructor` (Lombok) | Gera getters, setters e construtor vazio. Não usamos `@Data` para evitar loop com relacionamentos |

**Por que progresso e situação não são colunas?** São calculados a partir de `AulaConcluida` e `ResultadoQuiz` sempre que alguém consulta. Assim nunca ficam desatualizados.

### 1.5 Exceções e tratamento global de erros

**Objetivo (RNF13, RNF18, RNF19; barema E3):** todo erro da API volta como JSON, com o código HTTP certo e mensagem em português, sem stack trace.

**Arquivos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `ErroResposta` | `dto` | Formato do JSON de erro: `status`, `mensagem`, `erros` (lista por campo). É um `record` (classe só de dados, imutável) |
| `RegistroNaoEncontradoException` | `exception` | O service lança quando o `findById` não acha o registro → **404** |
| `RegraNegocioException` | `exception` | O service lança quando uma RN é violada → **409** |
| `TratadorGlobalExcecoes` | `exception` | `@RestControllerAdvice`: captura as exceções de todos os controllers e monta a resposta |

**Como funciona o caminho de um erro**
1. O controller chama o service.
2. O service encontra um problema e lança, por exemplo, `throw new RegraNegocioException("Só é possível matricular-se em curso publicado.")`.
3. A exceção "sobe" sem nenhum `try/catch`.
4. O `@RestControllerAdvice` procura o método com `@ExceptionHandler` daquela exceção.
5. Esse método devolve o `ErroResposta`; o `@ResponseStatus` define o código HTTP.

**Tabela de códigos**
| Situação | Exceção | Código |
|---|---|---|
| Registro não existe | `RegistroNaoEncontradoException` | 404 |
| Regra de negócio violada | `RegraNegocioException` | 409 |
| Campo inválido no corpo (`@Valid` + `@NotBlank`, `@Size`…) | `MethodArgumentNotValidException` | 400 |
| Id inválido na URL (`@Positive`) | `HandlerMethodValidationException` / `ConstraintViolationException` | 400 |
| Tipo errado na URL (`/api/cursos/abc`) | `MethodArgumentTypeMismatchException` | 400 |
| JSON malformado ou enum inexistente | `HttpMessageNotReadableException` | 400 |
| Restrição do banco (unique/FK) | `DataIntegrityViolationException` | 409 |
| URL inexistente / método errado | erros do Spring (`ErrorResponse`) | 404 / 405 / 415 |
| Qualquer outro | `Exception` | 500 (stack trace só no log do servidor) |

**`spring.web.error.include-stacktrace=never`** no `application.properties` (no Spring Boot 4 substitui o antigo `server.error.include-stacktrace`): garante que o Spring nunca inclua o stack trace na resposta (RNF19).

**`@Slf4j` (Lombok):** cria o objeto `log`, usado para registrar o erro 500 no terminal do servidor.

### 1.6 Curso completo (RF01) — o molde do projeto

Todas as outras funcionalidades seguem este mesmo caminho em camadas (MVC):

```
Cliente (Bruno / Angular)
   │  JSON
   ▼
CursoController   → recebe a requisição, valida (@Valid, @Positive) e chama o service
   ▼
CursoService      → regras de negócio (RN04), transação, monta o DTO de resposta
   ▼
CursoRepository   → acesso ao banco (Spring Data JPA)
   ▼
Banco H2 (tabela CURSO)
```

**Arquivos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `CursoRepository` | `repository` | `JpaRepository` + consulta JPQL `buscarComFiltros` (título, categoria, status, paginação) |
| `InstrutorRepository` | `repository` | Buscar o instrutor informado no curso |
| `MatriculaRepository` | `repository` | `existsByCursoId` para a RN04 (o Integrante 4 completa) |
| `CursoEntradaDTO` | `dto` | O que o cliente envia no POST/PUT: só campos editáveis + validações |
| `CursoSaidaDTO` | `dto` | O que a API devolve (inclui id, status e nome do instrutor) |
| `AlteracaoStatusDTO` | `dto` | Corpo do PUT `/api/cursos/{id}/status` |
| `PaginaDTO` | `dto` | Formato das listagens paginadas (`conteudo`, `pagina`, `tamanho`, `totalElementos`, `totalPaginas`) |
| `CursoMapper` | `dto.mapper` | Converte entidade ↔ DTO; copia só os campos editáveis |
| `CursoService` | `service` | listar, buscarPorId, criar, atualizar, alterarStatus, excluir (RN04) |
| `CursoController` | `controller` | Endpoints REST de `/api/cursos` |
| `DadosIniciais` | `config` | `CommandLineRunner`: 5 instrutores e 6 cursos ao subir |

**Endpoints**
| Método e URL | O que faz | Sucesso |
|---|---|---|
| `GET /api/cursos?titulo=&categoria=&status=&pagina=0&tamanho=10` | Lista paginada com filtros opcionais | 200 |
| `GET /api/cursos/{id}` | Busca um curso | 200 |
| `POST /api/cursos` | Cria (nasce RASCUNHO) | 201 |
| `PUT /api/cursos/{id}` | Edita os campos editáveis | 200 |
| `PUT /api/cursos/{id}/status` | Muda o status | 200 |
| `DELETE /api/cursos/{id}` | Exclui; com matrícula → 409 (RN04) | 204 |

**Por que dois DTOs (entrada e saída)?** O de entrada não tem `id` nem `status`: assim o cliente não consegue alterar campos controlados pelo sistema pelo JSON (RNF27, barema F3). O de saída mostra tudo, inclusive o nome do instrutor.

**Por que a busca é no banco?** O barema (E2) exige filtros feitos por consulta, e não `findAll()` seguido de filtro em memória. A consulta JPQL usa parâmetros (`:titulo`), nunca texto concatenado (RNF26).

**Como o filtro opcional funciona:** `(:categoria IS NULL OR c.categoria = :categoria)`. Se a categoria não for enviada, ela chega `null` e a condição fica sempre verdadeira.

**Anotações novas**
| Anotação | O que faz |
|---|---|
| `@RestController` + `@RequestMapping("/api/cursos")` | Classe que responde JSON no endereço `/api/cursos` |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | Liga o método ao verbo HTTP |
| `@PathVariable` | Pega o `{id}` da URL |
| `@RequestParam` | Pega parâmetros da URL (`?titulo=...`) |
| `@RequestBody` | Converte o JSON do corpo em DTO |
| `@Valid` | Executa as validações do DTO (`@NotBlank`, `@Size`, `@Positive`...) |
| `@ResponseStatus(HttpStatus.CREATED)` | Define o código de sucesso (201, 204) |
| `@Service` / `@Component` | O Spring cria o objeto e injeta onde for pedido |
| `@RequiredArgsConstructor` (Lombok) | Gera o construtor com os campos `final` (injeção de dependência) |
| `@Transactional` | O método roda numa transação; `readOnly = true` nas consultas |
| `@Query` | Consulta JPQL escrita à mão no repository |
| `@Configuration` + `@Bean CommandLineRunner` | Código que roda ao iniciar a aplicação (carga inicial) |

**Coleção do Bruno (`bruno/cursos`)**: 13 requisições — 7 de sucesso e 6 de erro/segurança (400, 404, tentativa de alterar id/status pelo PUT). O teste de 409 da RN04 entra quando existir matrícula (Integrante 4).

**Para criar uma funcionalidade nova seguindo o molde:** Repository → DTOs (entrada/saída) → Mapper → Service (regras + `RegistroNaoEncontradoException`/`RegraNegocioException`) → Controller → dados iniciais em `DadosIniciais` → requisições no Bruno.

### 1.7 Consulta de instrutores e alunos

Instrutores e alunos **não têm cadastro pela tela**: vêm só dos dados iniciais. A API só precisa listá-los.

| Endpoint | Para que serve no front | Sucesso |
|---|---|---|
| `GET /api/instrutores` | Campo de seleção de instrutor no formulário de curso | 200 |
| `GET /api/alunos` | Seletor de "aluno atual" na barra superior (não há login) | 200 |

**Arquivos novos:** `InstrutorDTO` e `AlunoDTO` (`dto`), `AlunoRepository` (`repository`), `InstrutorService` e `AlunoService` (`service`), `InstrutorController` e `AlunoController` (`controller`). O `DadosIniciais` ganhou 5 alunos.

**Por que aqui não tem classe Mapper?** São DTOs só de leitura, com 3 campos. A conversão cabe num método estático do próprio record: `InstrutorDTO.de(instrutor)`. Quando houver DTO de entrada (POST/PUT), use uma classe Mapper como o `CursoMapper`.

**`findAll(Sort.by("nome"))`:** busca todos já ordenados pelo banco. Listas curtas (5 registros) não precisam de paginação.

**`.stream().map(InstrutorDTO::de).toList()`:** percorre a lista de entidades e converte cada uma em DTO. `InstrutorDTO::de` é a forma curta de escrever `instrutor -> InstrutorDTO.de(instrutor)`.

---

## Parte 3 — Conteúdo e Matrícula (back-end do Integrante 4)

### 3.1 Módulos e aulas (RF02 + RN04, segunda parte)

Mesmo caminho em camadas do Curso: **Controller → Service → Repository → banco**. Um módulo sempre pertence a um curso, e uma aula sempre pertence a um módulo.

**Arquivos novos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `ModuloRepository` | `repository` | `findByCursoIdOrderByOrdem`: módulos de um curso, em ordem |
| `AulaRepository` | `repository` | `findByModuloIdOrderByOrdem` e as duas consultas da RN04 (`existsByModuloIdAndOrdem`, `existsByModuloIdAndOrdemAndIdNot`) |
| `ModuloEntradaDTO` / `ModuloSaidaDTO` | `dto` | Entrada: `titulo`, `ordem`. Saída: `id`, `titulo`, `ordem`, `cursoId` |
| `AulaEntradaDTO` / `AulaSaidaDTO` | `dto` | Entrada: `titulo`, `ordem`, `tipo`, `conteudo`, `duracaoMinutos`. Saída: os mesmos + `id` e `moduloId` |
| `ModuloMapper` / `AulaMapper` | `dto.mapper` | `paraSaidaDTO` e `copiarCamposEditaveis`, como o `CursoMapper` |
| `ModuloService` / `AulaService` | `service` | listar, buscarPorId, criar, atualizar, excluir; a RN04 fica no `AulaService` |
| `ModuloController` / `AulaController` | `controller` | Endpoints abaixo |

O `DadosIniciais` ganhou, no bloco do Integrante 4, **6 módulos** (ids 1–6, nos cursos 1 a 4) e **9 aulas** (ids 1–9, VIDEO e TEXTO).

| Módulo (id) | Curso | Aulas (ids) |
|---|---|---|
| 1 O que é RPG | 1 | 1 (ordem 1), 2 (ordem 2) |
| 2 Dados e fichas | 1 | 3, 4 |
| 3 Preparando a sessão | 2 | 5, 6 |
| 4 Conduzindo a mesa | 2 | 7 |
| 5 Motivações e histórico | 3 | 8 |
| 6 Mapas e geografia | 4 | 9 |

**Endpoints**
| Método e URL | O que faz | Sucesso | Erros |
|---|---|---|---|
| `GET /api/cursos/{cursoId}/modulos` | Módulos do curso, em ordem | 200 | 404 curso |
| `POST /api/cursos/{cursoId}/modulos` | Cria módulo no curso | 201 | 400, 404 curso |
| `GET /api/modulos/{id}` | Busca um módulo | 200 | 404 |
| `PUT /api/modulos/{id}` | Edita título e ordem | 200 | 400, 404 |
| `DELETE /api/modulos/{id}` | Exclui o módulo **e as aulas dele** | 204 | 404 |
| `GET /api/modulos/{moduloId}/aulas` | Aulas do módulo, em ordem | 200 | 404 módulo |
| `POST /api/modulos/{moduloId}/aulas` | Cria aula no módulo | 201 | 400, 404, **409 ordem repetida** |
| `GET /api/aulas/{id}` | Busca uma aula | 200 | 404 |
| `PUT /api/aulas/{id}` | Edita a aula | 200 | 400, 404, **409 ordem repetida** |
| `DELETE /api/aulas/{id}` | Exclui a aula | 204 | 404 |

**Por que `@RequestMapping("/api")` nos controllers novos?** Os endereços de módulo começam de dois jeitos (`/cursos/{cursoId}/modulos` e `/modulos/{id}`). Com `/api` na classe, cada método escreve o resto do caminho. Assim o `CursoController` não precisou ser alterado.

**De onde vem o curso (ou o módulo) do registro novo?** Da **URL**, nunca do JSON. O service busca o curso pelo id da URL (404 se não existir) e faz `modulo.setCurso(curso)`. Na edição, o curso não muda: o mapper só copia `titulo` e `ordem`. Se o cliente mandar `cursoId` ou `id` no corpo, o Jackson ignora, porque esses campos não existem no DTO de entrada (RNF27, barema F3; requisição Bruno `modulos/09` e `aulas/11`).

**RN04 — ordem da aula única no módulo**
- O banco já impede a repetição (`@UniqueConstraint(modulo_id, ordem)` na entidade `Aula`). Mas, se dependêssemos só dele, o erro seria genérico ("registro duplicado").
- Por isso o `AulaService` verifica **antes de salvar** e lança `RegraNegocioException` → **409** com a mensagem: *"Já existe uma aula com a ordem 1 neste módulo. A ordem das aulas deve ser única no módulo."*
- **Na criação:** `existsByModuloIdAndOrdem(moduloId, ordem)` → existe alguma aula no módulo com essa ordem?
- **Na edição:** `existsByModuloIdAndOrdemAndIdNot(moduloId, ordem, id)` → existe **outra** aula (id diferente) com essa ordem? Sem o `IdNot`, a própria aula seria encontrada e editar uma aula sem mudar a ordem sempre daria 409.
- Ordem igual em **módulos diferentes** é permitida (a aula 1 do módulo 1 e a aula 3 do módulo 2 têm ordem 1).

**Como o Spring Data lê o nome do método**
| Nome | Consulta gerada |
|---|---|
| `findByCursoIdOrderByOrdem(cursoId)` | `WHERE curso.id = ? ORDER BY ordem` |
| `existsByModuloIdAndOrdem(moduloId, ordem)` | "existe" `WHERE modulo.id = ? AND ordem = ?` |
| `existsByModuloIdAndOrdemAndIdNot(moduloId, ordem, id)` | "existe" `WHERE modulo.id = ? AND ordem = ? AND id <> ?` |

**Por que a lista de módulos/aulas não é paginada?** São listas curtas (poucos módulos por curso, poucas aulas por módulo) e a tela mostra todas de uma vez. A paginação (barema E2) está na listagem principal, a de cursos (e no catálogo, na 3.2). O filtro por curso/módulo é feito no banco, não com `findAll()`.

**Exclusão em cascata:** `Modulo.aulas` tem `cascade = ALL` + `orphanRemoval`, então `DELETE /api/modulos/{id}` apaga as aulas do módulo junto. Se, na Parte 5, alguma aula já tiver sido concluída por um aluno, o banco recusa (chave estrangeira) e o `TratadorGlobalExcecoes` devolve 409.

**Dados iniciais:** os cursos do Integrante 3 foram salvos sem variável; no bloco do Integrante 4 eles são buscados com `cursoRepository.findById(1L).orElseThrow()`. Os módulos e aulas são montados por `novoModulo(...)` e `novaAula(...)` (métodos auxiliares no fim da classe).

**Coleção do Bruno:** `bruno/modulos` (9 requisições) e `bruno/aulas` (11 requisições), com sucesso, 400, 404, os dois 409 da RN04 (criar e editar) e os testes de segurança do PUT.

**Exemplo de alteração ao vivo:** "a ordem do módulo também deve ser única no curso". Copiar o padrão da aula: `existsByCursoIdAndOrdem` no `ModuloRepository`, o `if` com `RegraNegocioException` no `ModuloService.criar` (e `...AndIdNot` no `atualizar`).

### 3.2 Catálogo de cursos (RF03)

O catálogo é a "vitrine" do aluno: mostra **só cursos PUBLICADOS**, com busca por título, filtro por categoria e paginação.

**Arquivos novos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `CatalogoService` | `service` | `listar`: chama `cursoRepository.buscarComFiltros(titulo, categoria, StatusCurso.PUBLICADO, paginacao)` |
| `CatalogoController` | `controller` | `GET /api/catalogo` |

Nada foi criado no repository nem nos DTOs: a consulta (`buscarComFiltros`), o DTO (`CursoSaidaDTO`), o mapper (`CursoMapper`) e a paginação (`PaginaDTO`) são os mesmos do Curso.

**Endpoint**
| Método e URL | O que faz | Sucesso | Erros |
|---|---|---|---|
| `GET /api/catalogo?titulo=&categoria=&pagina=0&tamanho=10` | Cursos PUBLICADOS, paginados e ordenados por título | 200 | 400 (categoria inexistente, página/tamanho inválidos) |

**Onde está a regra "só PUBLICADO"?** No `CatalogoService`, que passa `StatusCurso.PUBLICADO` fixo para a consulta. O controller **não tem** parâmetro `status`: se alguém chamar `/api/catalogo?status=RASCUNHO`, o Spring ignora o parâmetro e a resposta continua só com cursos publicados (Bruno `catalogo/06`). Por isso a regra vale mesmo chamando a API direto, sem o front (exigência do barema).

**Diferença entre `/api/cursos` e `/api/catalogo`**
| | `/api/cursos` | `/api/catalogo` |
|---|---|---|
| Quem usa | Tela de administração (Cursos) | Aluno (Catálogo) |
| Filtro de status | Opcional, o cliente escolhe | Sempre PUBLICADO, decidido no back |
| Consulta | `buscarComFiltros` | A mesma `buscarComFiltros` |

**Estado vazio:** uma busca sem resultados devolve 200 com `conteudo: []` e `totalElementos: 0`. O front mostra a mensagem "nenhum curso encontrado" (Bruno `catalogo/05`).

**Exemplo de alteração ao vivo:** "o catálogo deve ordenar por carga horária". Trocar `Sort.by("titulo")` por `Sort.by("cargaHoraria")` no `CatalogoService`.

### 3.3 Matrícula (RF04 + RN01)

**Arquivos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `MatriculaEntradaDTO` | `dto` | `{alunoId, cursoId}` com `@NotNull` e `@Positive` |
| `MatriculaSaidaDTO` | `dto` | `id`, `alunoId`, `alunoNome`, `cursoId`, `cursoTitulo`, `dataMatricula` |
| `MatriculaMapper` | `dto.mapper` | Só `paraSaidaDTO` (não há campo de texto editável para copiar) |
| `MatriculaService` | `service` | `criar` com a RN01 |
| `MatriculaController` | `controller` | `POST /api/matriculas` |
| `MatriculaRepository` (já existia) | `repository` | Ganhou `existsByAlunoIdAndCursoId` |

O `DadosIniciais` ganhou **6 matrículas** (ids 1–6), todas em cursos PUBLICADOS:
| Matrícula | Aluno | Curso |
|---|---|---|
| 1 | Ana (1) | 1 Primeiros passos |
| 2 | Ana (1) | 3 Criando personagens |
| 3 | Caio (2) | 1 Primeiros passos |
| 4 | Helena (3) | 2 Mestrando |
| 5 | Igor (4) | 3 Criando personagens |
| 6 | Lara (5) | 4 Construção de mundos |

O curso 6 (ARQUIVADO) ficou **sem** matrícula de propósito: o teste `cursos/07` exclui esse curso e espera 204.

**Endpoint**
| Método e URL | O que faz | Sucesso | Erros |
|---|---|---|---|
| `POST /api/matriculas` body `{"alunoId": 2, "cursoId": 2}` | Matricula o aluno no curso | 201 | 400 dados inválidos, 404 aluno/curso, **409 RN01** |

**Ordem das verificações no `MatriculaService.criar`**
1. O aluno existe? Senão **404** (`buscarAluno`).
2. O curso existe? Senão **404** (`buscarCurso`).
3. O curso está PUBLICADO? Senão **409**: *"Só é possível matricular-se em curso PUBLICADO. Este curso está RASCUNHO."*
4. O aluno já tem matrícula nesse curso? Se sim, **409**: *"O aluno já está matriculado neste curso."* (`existsByAlunoIdAndCursoId`).
5. Monta a matrícula, define `dataMatricula = LocalDate.now()` e salva.

**Por que verificar antes, se o banco já tem `unique (aluno_id, curso_id)`?** Sem a verificação, o banco recusaria e o `TratadorGlobalExcecoes` daria um 409 genérico ("registro duplicado"). Verificando no service, a mensagem explica a regra. A restrição do banco continua como segunda proteção.

**A data vem do sistema:** `dataMatricula` não existe no DTO de entrada. Se o cliente mandar `"dataMatricula": "2000-01-01"` ou `"id": 99`, os campos são ignorados (RNF27, barema F3; Bruno `matriculas/09`).

**RN04, primeira parte, agora testável:** o `CursoService.excluir` (Parte 1) já verificava `existsByCursoId`. Com as matrículas dos dados iniciais, `DELETE /api/cursos/1` responde **409** (Bruno `matriculas/05`).

**Comparação de enum com `!=`:** `curso.getStatus() != StatusCurso.PUBLICADO` funciona porque cada valor de enum existe uma única vez na memória. Não precisa de `equals`.

**Coleção do Bruno:** `bruno/matriculas` (9 requisições), com sucesso, 400, 404, os dois 409 da RN01, o 409 da RN04 (excluir curso com matrícula) e o teste de segurança. A `matriculas/03` volta o curso 5 para RASCUNHO antes do teste da `04`, porque a `cursos/06` publica esse curso. Assim o resultado é o mesmo rodando a pasta sozinha ou a coleção inteira.

**Exemplo de alteração ao vivo:** "um aluno pode ter no máximo 3 matrículas". Acrescentar `long countByAlunoId(Long alunoId);` no `MatriculaRepository` e, no `MatriculaService.criar`, `if (matriculaRepository.countByAlunoId(aluno.getId()) >= 3) throw new RegraNegocioException("...");`.

---

## Parte 5 — Jornada do Aluno (back-end do Integrante 5)

A Parte 5 cobre o que o aluno faz **depois de matriculado**: marcar aulas como concluídas, responder o quiz de cada módulo e ver os seus cursos com progresso e situação. O caminho é o mesmo de sempre: **Controller → Service → Repository → banco**.

**Regra de ouro desta parte (barema F3):** `progresso`, `nota`, `acertos`, `aprovado` e `situacao` **nunca vêm do JSON** e **nunca são gravados como coluna de "resultado"**. O cliente só envia *o que fez* (qual aula, quais respostas); o back calcula o resto. E a **resposta correta de uma questão nunca sai da API**.

### 5.1 Aula concluída e progresso (RF05 + RN02)

**Arquivos novos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `AulaConcluidaRepository` | `repository` | `existsByMatriculaIdAndAulaId` (RN02), `countByMatriculaId` (numerador do progresso) e `buscarIdsDasAulas` (`@Query` com os ids concluídos, em ordem) |
| `AulaConcluidaEntradaDTO` | `dto` | `{aulaId}` com `@NotNull` e `@Positive`. A matrícula vem da URL; id e data não existem aqui |
| `ProgressoDTO` | `dto` | Saída: `matriculaId`, `aulasConcluidas`, `totalAulas`, `progresso` (0 a 100) |
| `ProgressoService` | `service` | `marcarConcluida`, `listarConcluidas` e `calcularProgresso` (público) |
| `ProgressoController` | `controller` | `@RequestMapping("/api")` com os dois endpoints abaixo |
| `AulaRepository` (já existia) | `repository` | Ganhou `countByModuloCursoId`: total de aulas de um curso |

**Endpoints**
| Método e URL | Corpo | Sucesso | Erros |
|---|---|---|---|
| `POST /api/matriculas/{matriculaId}/aulas-concluidas` | `{"aulaId": 2}` | 200 `ProgressoDTO` | 400, 404 matrícula/aula, **409 aula de outro curso** |
| `GET /api/matriculas/{matriculaId}/aulas-concluidas` | — | 200 `[1, 2]` (ids) | 400, 404 matrícula |

**Por que o POST responde 200 e não 201?** Marcar uma aula que já estava concluída não é erro e não cria registro novo (RN02): o resultado é o mesmo progresso. Como nem sempre nasce algo, não há `@ResponseStatus(CREATED)`.

**Ordem das verificações no `ProgressoService.marcarConcluida`**
1. A matrícula existe? Senão **404** (`buscarMatricula`).
2. A aula existe? Senão **404** (`buscarAula`).
3. A aula é do curso da matrícula? Senão **409**: *"Esta aula não pertence ao curso da matrícula."* (compara `aula.getModulo().getCurso().getId()` com `matricula.getCurso().getId()`).
4. Só se **ainda não existe** `AulaConcluida` para essa matrícula e essa aula: cria, define `dataConclusao = LocalDateTime.now()` e salva.
5. Devolve `calcularProgresso(matricula)`.

**RN02 — como marcar de novo não duplica**
- O service pergunta **antes de gravar**: `if (!aulaConcluidaRepository.existsByMatriculaIdAndAulaId(...))`. Se já existe, pula o `save` e devolve o mesmo progresso (200, sem erro).
- O banco tem a segunda proteção: `@UniqueConstraint(matricula_id, aula_id)` na entidade `AulaConcluida`. Sem a verificação do service, a repetição viraria um 409 genérico ("registro duplicado") em vez do 200 que a regra pede.
- Prova no Bruno: `progresso/02` marca a aula 2 de novo. No H2, `SELECT * FROM AULA_CONCLUIDA WHERE MATRICULA_ID = 3;` continua com 2 linhas.

**O cálculo do progresso (RN02)**
```java
long total = aulaRepository.countByModuloCursoId(matricula.getCurso().getId());
long concluidas = aulaConcluidaRepository.countByMatriculaId(matricula.getId());
int progresso = (total == 0) ? 0 : (int) (concluidas * 100 / total);
```
- **Exemplo:** o curso 1 tem 4 aulas (módulo 1: aulas 1 e 2; módulo 2: aulas 3 e 4). Com 2 concluídas: `2 * 100 / 4 = 50`.
- A divisão é **inteira** (arredonda para baixo): 1 aula de 3 dá `1 * 100 / 3 = 33` (Helena).
- Multiplica por 100 **antes** de dividir. Em inteiros, `2 / 4` daria `0`.
- Curso sem aulas: `total == 0` evita a divisão por zero e o progresso é 0.

**Como o Spring Data lê o nome do método**
| Nome | Consulta gerada |
|---|---|
| `existsByMatriculaIdAndAulaId(matriculaId, aulaId)` | "existe" `WHERE matricula.id = ? AND aula.id = ?` |
| `countByMatriculaId(matriculaId)` | `COUNT(*) WHERE matricula.id = ?` |
| `countByModuloCursoId(cursoId)` | `COUNT(*)` das aulas `WHERE modulo.curso.id = ?` (atravessa Aula → Modulo → Curso) |

**Por que o progresso NÃO é uma coluna?** Porque ele depende de duas coisas que mudam: as aulas concluídas e a quantidade de aulas do curso. Se o professor cadastrar mais uma aula no curso, o progresso de todos os alunos muda sozinho. Calculado a cada consulta, ele **nunca fica desatualizado**.

**Por que `calcularProgresso` é público?** Porque o "Meus cursos" (5.3) precisa do mesmo cálculo. O `MeusCursosService` chama `progressoService.calcularProgresso(matricula)` e a fórmula fica em **um lugar só**. Ele não tem `@Transactional` próprio: sempre é chamado de dentro de um método transacional, que mantém a sessão aberta para ler `matricula.getCurso()` (LAZY).

**Por que a contagem vem depois do `save`?** Dentro do `@Transactional`, o Hibernate faz o *flush automático* antes de executar uma consulta. Assim o `countByMatriculaId` já enxerga a aula recém-marcada e o progresso devolvido (50, e não 25) está certo.

**Coleção do Bruno:** `bruno/progresso` (7 requisições), usando a matrícula 3 (Caio, curso 1).

### 5.2 Quiz (RF06)

**Arquivos novos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `QuestaoRepository` | `repository` | `findByModuloIdOrderById` (questões do módulo) e `contarModulosComQuiz` (`@Query`, usada na RN03 em 5.3) |
| `ResultadoQuizRepository` | `repository` | `findByMatriculaIdAndModuloId` (`Optional`) e `countByMatriculaIdAndNotaGreaterThanEqual` (usada na RN03) |
| `QuestaoDTO` | `dto` | Questão como o aluno a vê: `id`, `enunciado` e as 4 alternativas. **Não tem a resposta correta** |
| `RespostaQuestaoDTO` | `dto` | Uma resposta do aluno: `questaoId` e `alternativa` (A a D) |
| `ResultadoQuizEntradaDTO` | `dto` | O que o aluno envia: `moduloId` e a lista `respostas` (`@NotEmpty`, cada item com `@Valid`) |
| `ResultadoQuizSaidaDTO` | `dto` | `matriculaId`, `moduloId`, `acertos`, `totalQuestoes`, `nota`, `aprovado` |
| `QuizService` | `service` | `listarQuestoes`, `corrigir` e a constante `NOTA_MINIMA` |
| `QuizController` | `controller` | `@RequestMapping("/api")` com os dois endpoints abaixo |

**Endpoints**
| Método e URL | Corpo | Sucesso | Erros |
|---|---|---|---|
| `GET /api/modulos/{moduloId}/questoes` | — | 200 lista de `QuestaoDTO` (módulo sem quiz → `[]`) | 400, 404 módulo |
| `POST /api/matriculas/{matriculaId}/resultados-quiz` | `{"moduloId": 1, "respostas": [{"questaoId": 1, "alternativa": "B"}]}` | 200 `ResultadoQuizSaidaDTO` | 400, 404, **409** (4 casos, abaixo) |

O POST também responde 200 (e não 201), porque refazer o quiz **atualiza** o resultado que já existe.

**Por que a correção é no back e a resposta correta nunca sai?** Se o `GET /questoes` entregasse o gabarito, qualquer aluno veria a resposta no navegador (aba Rede) e tiraria 100 sem estudar (barema F3, RNF27). Por isso:
- O `QuestaoDTO` **não tem** o campo `respostaCorreta`. O método `QuestaoDTO.de(questao)` copia só id, enunciado e alternativas. A entidade `Questao` nunca é devolvida.
- O aluno envia só **qual letra escolheu**. O `QuizService` é o único lugar que conhece o gabarito: compara, conta os acertos e calcula a nota.
- `acertos`, `nota` e `aprovado` não existem no DTO de entrada. Se o cliente mandar `"nota": 100` no JSON, o campo é ignorado.

**Passo a passo do `QuizService.corrigir` (as 6 verificações)**
| # | Verificação | Se falhar |
|---|---|---|
| 1 | A matrícula existe? | **404** `Matrícula` |
| 2 | O módulo existe? | **404** `Módulo` |
| 3 | O módulo é do curso da matrícula? | **409** *"Este módulo não pertence ao curso da matrícula."* |
| 4 | O módulo tem questões? | **409** *"Este módulo não tem quiz."* |
| 5 | Cada questão enviada é do módulo? | **409** *"A questão X não pertence a este módulo."* |
| 6 | Cada questão foi respondida só uma vez? | **409** *"A questão X foi respondida mais de uma vez."* |

Depois das verificações:
1. Para cada resposta, se `resposta.alternativa() == questao.getRespostaCorreta()`, soma 1 em `acertos`. (Enum se compara com `==`, como vimos na 3.3.)
2. `nota = acertos * 100 / totalQuestoes`. O total é o de **questões do módulo**, então questão não respondida conta como erro. **Exemplo:** 3 acertos em 5 questões = `3 * 100 / 5 = 60`.
3. Grava o resultado (próximo item) e devolve `acertos`, `totalQuestoes`, `nota` e `aprovado = nota >= NOTA_MINIMA`.

As questões do módulo são colocadas num `Map<Long, Questao>` (id → questão). Assim, achar a questão de cada resposta é uma busca no mapa, sem consultar o banco de novo a cada resposta.

**"Refazer substitui a nota"**
```java
ResultadoQuiz resultado = resultadoQuizRepository
        .findByMatriculaIdAndModuloId(matricula.getId(), modulo.getId())
        .orElseGet(ResultadoQuiz::new);
resultado.setMatricula(matricula);
resultado.setModulo(modulo);
resultado.setNota(nota);
resultado.setDataRealizacao(LocalDateTime.now());
resultadoQuizRepository.save(resultado);
```
- O `findBy...` devolve um `Optional`. Se o aluno já fez o quiz, `orElseGet` entrega **o registro que já existe** (com id); se é a primeira vez, entrega um `new ResultadoQuiz()` vazio.
- Como o `save` recebe um objeto **com id**, o JPA faz *UPDATE*. Sem id, faz *INSERT*. Resultado: **uma linha por matrícula + módulo**, e vale a última tentativa.
- A segunda proteção é o `@UniqueConstraint(matricula_id, modulo_id)` da entidade.
- Qualquer 409 acontece **antes** do `save`, então um envio recusado não mexe na nota anterior.

**A guarda "questão respondida mais de uma vez" (409)**
- É um acréscimo deliberado ao plano. Sem ela, dava para **burlar o quiz**: enviar a questão 1 com A, B, C e D garante 1 acerto sem saber a resposta; enviar a questão certa 5 vezes faria a nota passar de 100.
- No código: `Set<Long> jaRespondidas = new HashSet<>();` e `if (!jaRespondidas.add(questao.getId())) throw ...`. O `add()` devolve `false` quando o id já está no conjunto.
- Prova no Bruno: `quiz/10` (a requisição extra, opcional).

**A constante `NOTA_MINIMA`**
```java
public static final int NOTA_MINIMA = 70;
```
Mora no `QuizService` e é usada em **dois** lugares: no `aprovado` do quiz e na RN03 do `MeusCursosService` (`QuizService.NOTA_MINIMA`). Mudar o número em um ponto muda os dois (veja o exemplo 5.5.1).

**Coleção do Bruno:** `bruno/quiz` (10 requisições: 9 do plano + a `10`, extra).

### 5.3 Meus cursos (RF07 + RN03)

**Arquivos**
| Arquivo | Pacote | Papel |
|---|---|---|
| `MeuCursoDTO` (novo) | `dto` | `matriculaId`, `cursoId`, `cursoTitulo`, `dataMatricula`, `progresso`, `situacao` |
| `MeusCursosService` (novo) | `service` | `listar(alunoId)` e `calcularSituacao` (privado, a RN03) |
| `MatriculaRepository` (já existia) | `repository` | Ganhou `findByAlunoIdOrderByDataMatriculaDesc` |
| `AlunoController` (já existia) | `controller` | Ganhou `GET /api/alunos/{alunoId}/matriculas`, que só chama o `MeusCursosService` |

Também entram aqui `contarModulosComQuiz` e `countByMatriculaIdAndNotaGreaterThanEqual`, criados em 5.2.

**Endpoint**
| Método e URL | O que faz | Sucesso | Erros |
|---|---|---|---|
| `GET /api/alunos/{alunoId}/matriculas` | Cursos do aluno, da matrícula mais recente para a mais antiga, com progresso e situação | 200 `MeuCursoDTO[]` (aluno sem matrículas → `[]`) | 400 (id ≤ 0 ou não numérico), 404 aluno |

**RN03 — quando a situação é CONCLUIDO**
```java
long modulosComQuiz = questaoRepository.contarModulosComQuiz(matricula.getCurso().getId());
long aprovados = resultadoQuizRepository.countByMatriculaIdAndNotaGreaterThanEqual(
        matricula.getId(), QuizService.NOTA_MINIMA);
boolean concluido = progresso == 100 && aprovados == modulosComQuiz;
```
- `modulosComQuiz`: quantos módulos do curso têm pelo menos uma questão (o `DISTINCT` conta cada módulo uma vez).
- `aprovados`: quantos resultados da matrícula têm nota **maior ou igual** a 70.
- Por que `aprovados == modulosComQuiz` funciona? Cada módulo com quiz tem **no máximo um** resultado por matrícula (refazer substitui). Então "aprovado em todos os quizzes" é o mesmo que "número de aprovados igual ao número de quizzes".
- Se nenhuma das duas condições falha, `CONCLUIDO`; senão, `EM_ANDAMENTO`.

**Os três casos (dados iniciais)**
| Caso | Quem | progresso | aprovados / modulosComQuiz | Situação |
|---|---|---|---|---|
| **Aulas incompletas** | Ana, curso 1 | 50 (2 de 4 aulas) | 1 / 1 (nota 80) | `EM_ANDAMENTO`: a nota é boa, mas faltam aulas |
| **Nota baixa** | Igor, curso 3 | 100 | 0 / 1 (nota 60 < 70) | `EM_ANDAMENTO`: fez todas as aulas, mas não passou no quiz |
| **Tudo ok** | Ana, curso 3 | 100 | 1 / 1 (nota 100) | `CONCLUIDO` |

**Curso sem quiz:** `modulosComQuiz = 0` e `aprovados = 0`, então a segunda condição já é verdadeira e **basta 100% das aulas**. Exemplo: o curso 4 (Lara) tem uma só aula (a 9) e nenhum quiz. Ela está em 0%; ao marcar a aula 9, vai para 100% e `CONCLUIDO`.

**Por que progresso e situação não são gravados?** Mesmo motivo do 5.1: dependem de aulas e notas que mudam. Se a situação fosse uma coluna, cada marcação de aula ou refação de quiz teria de lembrar de atualizá-la, e um esquecimento deixaria "CONCLUIDO" para quem não terminou. Calculada na consulta, ela nunca contradiz os dados. (Por isso o enum `SituacaoMatricula` não aparece em nenhuma entidade.)

**Por que o DTO é montado dentro do `@Transactional`?** `Matricula.curso` é `LAZY` e o projeto usa `open-in-view=false`: fora da transação a sessão do Hibernate já fechou e ler `matricula.getCurso().getTitulo()` daria `LazyInitializationException`. Por isso `listar` é `@Transactional(readOnly = true)` e converte cada matrícula em `MeuCursoDTO` ali mesmo. O controller só recebe DTOs prontos.

**Coleção do Bruno:** `bruno/meus-cursos` (4 requisições).

### 5.4 Dados iniciais, Bruno e como conferir

O `DadosIniciais` ganhou o bloco **"Integrante 5"**: 3 repositories novos na assinatura do `carregarDados` e os métodos auxiliares `novaQuestao`, `novaAulaConcluida` e `novoResultadoQuiz`. As matrículas e aulas são buscadas por id (`findById(...).orElseThrow()`), como na Parte 3.

**As 10 questões** (gabarito: Q1 B, Q2 A, Q3 C, Q4 D, Q5 B · Q6 A, Q7 C, Q8 D, Q9 B, Q10 C)
| Questão | Módulo (curso) | Tema | Resposta correta |
|---|---|---|---|
| 1 | 1 O que é RPG (curso 1) | Papel do mestre | **B** |
| 2 | 1 | O que cada jogador controla | **A** |
| 3 | 1 | O que significa a sigla RPG | **C** |
| 4 | 1 | Ação incerta: rola-se um dado | **D** |
| 5 | 1 | O que é uma campanha | **B** |
| 6 | 5 Motivações e histórico (curso 3) | Desejo, medo e motivo do personagem | **A** |
| 7 | 5 | Para que serve o histórico (*background*) | **C** |
| 8 | 5 | O que é a motivação | **D** |
| 9 | 5 | Um bom gancho de histórico | **B** |
| 10 | 5 | Por que um medo ou defeito enriquece o personagem | **C** |

**As 6 aulas concluídas** (6 linhas em `AULA_CONCLUIDA`)
| Matrícula | Aluno / curso | Aula concluída |
|---|---|---|
| 1 | Ana / curso 1 | 1 e 2 (duas linhas) |
| 2 | Ana / curso 3 | 8 |
| 3 | Caio / curso 1 | 1 |
| 4 | Helena / curso 2 | 5 |
| 5 | Igor / curso 3 | 8 |

**Os 3 resultados de quiz**
| Matrícula | Módulo | Nota | Aprovado (≥ 70) |
|---|---|---|---|
| 1 (Ana) | 1 | 80 | sim |
| 2 (Ana) | 5 | 100 | sim |
| 5 (Igor) | 5 | 60 | **não** |

**Cenário esperado no "Meus cursos"**
| Aluno | Curso | progresso | situacao | Por quê |
|---|---|---|---|---|
| Ana (1) | 3 | 100 | `CONCLUIDO` | todas as aulas e nota 100 |
| Ana (1) | 1 | 50 | `EM_ANDAMENTO` | nota 80, mas só 2 de 4 aulas |
| Caio (2) | 1 | 25 | `EM_ANDAMENTO` | 1 de 4 aulas |
| Helena (3) | 2 | 33 | `EM_ANDAMENTO` | 1 de 3 aulas |
| Igor (4) | 3 | 100 | `EM_ANDAMENTO` | nota 60 < 70 (viola a RN03, para a demonstração) |
| Lara (5) | 4 | 0 | `EM_ANDAMENTO` | nenhuma aula concluída |

Os dados têm um `CONCLUIDO` e vários `EM_ANDAMENTO`, e os dois módulos com quiz têm 5 questões cada.

**Coleção do Bruno — o que cada pasta prova**
Reinicie o servidor (`Ctrl+C`, `S`, `mvn clean spring-boot:run`) **antes de cada pasta** e rode em ordem numérica.
| Pasta | Requisições | O que prova |
|---|---|---|
| `bruno/progresso` | 7 | `01` marca a aula 2 (200, 50%); `02` marca de novo e o progresso **continua** 50 (RN02); `03` lista `[1, 2]`; `04` aula de outro curso → 409; `05` matrícula inexistente → 404; `06` aula inexistente → 404; `07` `aulaId` nulo → 400 |
| `bruno/quiz` | 9 + 1 extra | `01` lista as 5 questões **sem** o gabarito (F3); `02` módulo sem quiz → `[]`; `03` acerta tudo (nota 100, aprovado); `04` **refaz** (nota 60, aprovado `false`, mesma linha no H2); `05` módulo de outro curso → 409; `06` módulo sem quiz → 409; `07` questão de outro módulo → 409; `08` lista vazia → 400; `09` matrícula inexistente → 404; `10` (extra) questão repetida → 409 |
| `bruno/meus-cursos` | 4 | `01` Ana: curso 3 `CONCLUIDO` e curso 1 `EM_ANDAMENTO`; `02` Igor: 100% mas `EM_ANDAMENTO` (RN03); `03` aluno inexistente → 404; `04` id `abc` → 400 |

**Consultas úteis no H2** (http://localhost:8080/h2-console)
```sql
SELECT * FROM QUESTAO;                                  -- 10 linhas
SELECT * FROM AULA_CONCLUIDA;                           -- 6 linhas
SELECT * FROM RESULTADO_QUIZ;                           -- 3 linhas
SELECT * FROM AULA_CONCLUIDA WHERE MATRICULA_ID = 3;    -- depois do progresso/02: 2 linhas (RN02)
SELECT * FROM RESULTADO_QUIZ WHERE MATRICULA_ID = 3;    -- depois do quiz/04: 1 linha, nota 60 (refazer substitui)
SELECT * FROM MATRICULA;                                -- não há coluna de progresso nem de situação
```

### 5.5 Exemplos de alteração ao vivo (E4)

Em todos os exemplos o **controller não muda** (só recebe e delega) e o **repository também não**: as consultas necessárias já existem. A alteração fica no service.

**Exemplo 1 — "A nota mínima passa de 70 para 60"**
- **Arquivo:** só o `QuizService`.
```java
// antes
public static final int NOTA_MINIMA = 70;
// depois
public static final int NOTA_MINIMA = 60;
```
- **Efeito:** a constante é usada no `aprovado` do quiz **e** na RN03. Igor (nota 60) passa a ter `aprovados = 1 == modulosComQuiz` e vira `CONCLUIDO` no "Meus cursos". Ana não muda. **Nenhum dado precisa ser migrado**, porque a situação é calculada a cada consulta (e não está gravada em lugar nenhum).
- **Como testar:** reinicie o servidor e rode `meus-cursos/02`: Igor agora vem `"situacao": "CONCLUIDO"` (antes, `EM_ANDAMENTO`). Rode `quiz/03` e depois `quiz/04`: o `aprovado` da nota 60 passa a `true`.
- **Observação:** alguns comentários ainda citam "70" (Javadoc do `aprovado` no `ResultadoQuizSaidaDTO`, por exemplo). Eles não afetam o funcionamento; se quiser, ajuste o texto.

**Exemplo 2 — "Não permitir marcar aula concluída em curso ARQUIVADO"**
- **Arquivo:** só o `ProgressoService`, método `marcarConcluida`. Acrescente o `import com.uneb.lp3.limiar.model.enums.StatusCurso;` e o `if` logo depois do `buscarMatricula`:
```java
Matricula matricula = buscarMatricula(matriculaId);
if (matricula.getCurso().getStatus() == StatusCurso.ARQUIVADO) {
    throw new RegraNegocioException("Não é possível concluir aulas de um curso arquivado.");
}
Aula aula = buscarAula(dto.aulaId());
```
- **Efeito:** a `RegraNegocioException` vira **409** pelo `TratadorGlobalExcecoes`, sem `try/catch`. O `matricula.getCurso()` (LAZY) funciona porque o método é `@Transactional`. Enum se compara com `==`. A leitura (`GET .../aulas-concluidas`) continua 200: a regra está só no `marcarConcluida`.
- **Como testar:**
  1. No Bruno, copie a `cursos/06 Publicar curso`, troque a URL para `/api/cursos/1/status` e o corpo para `{"status": "ARQUIVADO"}` → 200.
  2. Rode `progresso/01` (matrícula 3, curso 1) → **409** com a mensagem nova.
  3. No H2, `SELECT * FROM AULA_CONCLUIDA WHERE MATRICULA_ID = 3;` continua com 1 linha (aula 1).
- **Atenção:** com esse `if` antes do `buscarAula`, uma aula inexistente numa matrícula de curso arquivado também dá 409 (e não 404). Reinicie o servidor depois do teste para voltar aos dados originais.

**Exemplo 3 — "O quiz só vale se o aluno responder todas as questões"**
- **Arquivo:** só o `QuizService`, método `corrigir`. O `if` entra **depois** de buscar as questões e de checar "módulo sem quiz", antes do `Map`:
```java
List<Questao> questoes = questaoRepository.findByModuloIdOrderById(modulo.getId());
if (questoes.isEmpty()) {
    throw new RegraNegocioException("Este módulo não tem quiz.");
}
if (dto.respostas().size() != questoes.size()) {
    throw new RegraNegocioException("Responda todas as questões do módulo.");
}
```
- **Efeito:** quem envia menos respostas que questões recebe **409** e **nada é gravado** (o `throw` vem antes do `save`, então a nota anterior fica intacta). Se o `if` ficasse antes do `isEmpty()`, um módulo sem quiz com 1 resposta daria a mensagem errada.
- **Como testar:** `quiz/07` (2 respostas) e `quiz/10` (4 respostas) agora respondem 409 com *"Responda todas as questões do módulo."* no lugar das mensagens antigas. Para um teste dedicado, copie a `quiz/03` e apague duas respostas → 409. `quiz/03` e `quiz/04` (5 respostas) continuam 200. No H2, `SELECT * FROM RESULTADO_QUIZ WHERE MATRICULA_ID = 3;` não muda.
- **Observação:** o `if` só compara quantidades. Enviar a mesma questão 5 vezes passa nele e cai na guarda de questão repetida (409 do `quiz/10`).

---

## Parte 2 — Front-end base (Angular)

### 2.1 Projeto, proxy, layout e aluno atual

**Como o projeto foi criado** (comandos do slide do professor):
- `ng new frontend --style=scss --ssr=false --skip-tests --skip-git --ai-config=none`: Angular 22, componentes standalone, SCSS, sem renderização no servidor e sem arquivos de teste (`.spec.ts`).
- `ng add @angular/material`: instala o Angular Material e inclui as fontes e os ícones no `index.html`.

**Caminho de uma informação na tela** (é o que o professor pede para explicar no C4):
```
Componente (app.ts)  →  Service (aluno-service.ts)  →  /api/alunos
                                                          │ proxy.conf.js
                                                          ▼
                                             Spring (localhost:8080/api/alunos)
```

**Arquivos** (em `frontend/`)
| Arquivo | Papel |
|---|---|
| `proxy.conf.js` | Encaminha `/api` para `localhost:8080`. O navegador só conversa com `localhost:4200`, por isso não há erro de CORS (RNF16) |
| `package.json` | O `npm start` roda `ng serve --proxy-config proxy.conf.js`. Com `ng serve` puro, o proxy **não** funciona |
| `src/styles.scss` | Cores do site (paletas) e classes `btn-primary`, `btn-warn` e `btn-accent` |
| `src/app/app.ts`, `.html`, `.scss` | Barra superior: menu e seletor de aluno. Aparece em todas as telas |
| `src/app/app.routes.ts` | Rotas principais |
| `src/app/cursos/cursos-routes.ts` | Rotas só de Cursos |
| `src/app/alunos/model/aluno.ts` | Interface `Aluno`, igual ao `AlunoDTO` do back |
| `src/app/alunos/services/aluno-service.ts` | `GET /api/alunos` e o aluno atual |

**Conceitos**
| Código | O que faz |
|---|---|
| `imports: [...]` no `@Component` | O que o HTML daquele componente usa. Componente do Material que não aparece: confira se está aqui |
| `@Service()` | O Angular cria um único objeto da classe e o entrega a quem pedir |
| `inject(AlunoService)` | Pede esse objeto (injeção de dependência) |
| `signal(valor)` | Variável que avisa a tela quando muda. Lê com `alunos()`, altera com `alunos.set(...)` |
| `.asReadonly()` | Deixa as telas lerem o aluno atual, mas só o service alterá-lo |
| `Observable` + `.subscribe({ next, error })` | A requisição só sai no `subscribe`. `next` roda se der certo, `error` se der errado |
| `@for (...; track ...)` / `@empty` | Repete o bloco para cada item / mostra o bloco se a lista estiver vazia |
| `@if` | Mostra o bloco só se a condição for verdadeira |
| `routerLink` / `routerLinkActive` | Navega sem recarregar a página / põe uma classe no link da tela atual |
| `<router-outlet>` | Lugar onde a tela da rota atual aparece |
| `loadChildren` | Carrega o código da funcionalidade só quando o usuário entra nela |
| `[matMenuTriggerFor]` | Liga o botão ao `mat-menu` que ele abre |

**Por que um seletor de aluno?** O sistema não tem login. Matrícula, Meus cursos, Sala de aula e Quiz precisam saber quem é o aluno. Qualquer tela lê assim: `private readonly alunoService = inject(AlunoService);` e depois `this.alunoService.alunoAtual()`.

**Responsivo:** a regra `@media (max-width: 767px)` do `app.scss` esconde os links e mostra o botão de menu. As duas versões usam a mesma lista `itensMenu`.

**Back desligado (barema C3):** aparece um aviso em português e o menu do aluno mostra "Tentar novamente". A tela não trava.

**Exemplos de alteração ao vivo**
- *"Acrescente um item ao menu"*: uma linha em `itensMenu` (`app.ts`), com uma rota que exista em `app.routes.ts`.
- *"Mostre o e-mail do aluno no seletor"*: no `app.html`, trocar `{{ aluno.nome }}` por `{{ aluno.nome }} ({{ aluno.email }})`. O model já tem `email`.
- *"Mude a cor do site"*: trocar `mat.$orange-palette` no `styles.scss`.

### 2.2 Pasta `shared/` (o que todas as telas usam) e aluno lembrado no F5

**Regra:** o que serve a mais de uma funcionalidade fica em `src/app/shared/` (RNF01, barema A1).

| Arquivo | Papel | Como usar numa tela |
|---|---|---|
| `services/aviso-service.ts` | Todos os avisos e perguntas ao usuário | `private readonly avisoService = inject(AvisoService);` |
| `components/dialogo-confirmacao/` | Diálogo "Sim" ou "Não" | Não se usa direto: quem abre é o `AvisoService` |
| `components/dialogo-erro/` | Diálogo de erro | Idem |
| `pipes/categoria-pipe.ts` | `CENARIOS` → `Cenários` | `{{ curso.categoria \| categoria }}` |
| `pipes/status-pipe.ts` | `PUBLICADO` → `Publicado` | `{{ curso.status \| status }}` |
| `form/formulario-service.ts` | Mensagem de erro de cada campo | `<mat-error>{{ formularioService.mensagemErro(form.controls.titulo) }}</mat-error>` |
| `model/erro-resposta.ts` | Formato do JSON de erro, igual ao `ErroResposta` do back | Usado pelo `AvisoService` |

**Qual aviso usar**
| Situação | Método | O que aparece |
|---|---|---|
| A ação deu certo | `avisoService.sucesso('Curso salvo.')` | Snackbar (aviso no rodapé) |
| A ação falhou (salvar, excluir, matricular) | `avisoService.erro(erro)` | Snackbar com a mensagem do back |
| A tela não conseguiu carregar | `avisoService.erroAoCarregar(erro)` | Diálogo de erro |
| Antes de excluir | `avisoService.confirmar('Deseja excluir?')` | Diálogo Sim/Não; devolve `true` só no Sim |

**De onde vem o texto do erro (barema C3)?** Do back. No 409, o `RegraNegocioException` do service Java vira `{status, mensagem, erros}`, e o front mostra a `mensagem`. No 400, mostra também a lista `erros`. Com o back desligado não há JSON, então aparece "Não foi possível conectar ao servidor. Verifique se ele está ligado."

**Por que um service só para os avisos?** Para não repetir em cada tela o código de abrir snackbar e diálogo. Mudou o tempo do aviso? Altera-se um lugar só (`duration: 5000`, em milissegundos).

**Por que o "Não" vem antes do "Sim"?** O diálogo põe o foco no primeiro botão. Assim, um Enter sem querer não exclui nada.

**Pipe:** função que muda como um valor **aparece**, sem mudar o valor. Para o back continua indo `CENARIOS`.

**Aluno lembrado no F5:** `localStorage` é um espaço do navegador que guarda textos e sobrevive ao F5. O `AlunoService` grava o id em `selecionar()` e lê em `selecionarInicial()`. Só o **id** é guardado: os dados do aluno vêm sempre da API. Se o id não existir mais, vale o primeiro da lista.
- `alunos.find(...)`: procura o aluno com aquele id; se não achar, devolve `undefined`.
- `?? alunos[0]`: se o lado esquerdo for `null` ou `undefined`, usa o da direita.

**Exemplos de alteração ao vivo**
- *"Categoria nova no curso"*: no back, um valor no enum `CategoriaCurso`; no front, um `case` no `categoria-pipe.ts`.
- *"O aviso deve sumir em 3 segundos"*: `duration: 3000` no `aviso-service.ts`.
- *"Mude o texto de campo obrigatório"*: `formulario-service.ts`.

### 2.3 Tela Início

Tela `/inicio`, com um card para cada funcionalidade. O enunciado pede "página inicial com acesso às principais funcionalidades" (itens comuns a todos os temas).

| Arquivo (em `src/app/inicio/`) | Papel |
|---|---|
| `inicio.ts` | A lista `cards`: título, descrição, ícone e rota de cada um |
| `inicio.html` | Um `@for` que desenha um `mat-card` por item da lista |
| `inicio.scss` | A grade responsiva |

**Como funciona:** os cards são **dados** (uma lista no `.ts`), e o HTML é escrito uma vez só. Para mudar ou acrescentar um card, mexe-se apenas na lista.

**"Em breve":** com `rota: ''`, o `@if (card.rota)` é falso (texto vazio vale como falso) e aparece o botão desativado. Quando a tela ficar pronta, basta preencher a rota:
- Integrante 1: `rota: '/catalogo'` no card Catálogo.
- Integrante 2: `rota: '/meus-cursos'` no card Meus cursos.

**Tela nova pronta: 3 lugares.** Rota em `app.routes.ts`, linha em `itensMenu` (`app.ts`) e rota do card em `inicio.ts`.

**A grade sem `@media`:** `repeat(auto-fit, minmax(260px, 1fr))` quer dizer "coloque quantas colunas de pelo menos 260px couberem, com larguras iguais". Dá 1 coluna em 360px, 2 em 768px e 3 em 1280px.

**`<a>` ou `<button>`?** `<a routerLink>` leva a outra tela; `<button>` executa uma ação (salvar, excluir). Os leitores de tela dependem dessa diferença (barema B3).

**Exemplos de alteração ao vivo**
- *"Acrescente um card"*: mais um item na lista `cards`.
- *"Troque o ícone"*: outro nome em `icone` (lista em https://fonts.google.com/icons).
- *"Mostre o nome do aluno atual na saudação"*: no `inicio.ts`, `protected readonly alunoAtual = inject(AlunoService).alunoAtual;` e, no HTML, `Olá, {{ alunoAtual()?.nome }}`.

### 2.4 Lista de Cursos (o molde das telas de lista)

**Caminho de uma busca:** `cursos.html` (formulário) → `Cursos.filtrar()` → `Cursos.carregar()` → `CursoService.listar()` → `GET /api/cursos?titulo=&categoria=&status=&pagina=0&tamanho=5` → `CursoController` → `CursoService` (Java) → `CursoRepository`.

| Arquivo (em `src/app/`) | Papel |
|---|---|
| `cursos/model/curso.ts` | Interfaces `Curso` (igual ao `CursoSaidaDTO`) e `FiltroCursos`; listas `CATEGORIAS` e `STATUS` |
| `cursos/services/curso-service.ts` | Chamadas HTTP: `listar`, `alterarStatus`, `excluir` |
| `cursos/cursos/` | **Página:** filtro, paginação, ações. É quem chama o service |
| `cursos/cursos-lista/` | **Lista:** só a tabela. Recebe os cursos e avisa quando um botão é clicado |
| `shared/model/pagina.ts` | `Pagina<T>`, igual ao `PaginaDTO` do back |
| `shared/paginador-portugues.ts` | Textos do paginador em português, registrados no `app.config.ts` |

**Por que separar página e lista (barema A1)?** A lista só mostra; a página decide. Elas conversam assim:
- `input()` na lista: a página **envia** dados, com `[cursos]="pagina.conteudo"`.
- `output()` na lista: a lista **avisa** a página, com `excluir.emit(curso)`; a página escuta com `(excluir)="excluir($event)"`. O `$event` é o curso enviado.

**O que a tela mostra em cada momento**
| `pagina()` | Aparece |
|---|---|
| `null` | Spinner (carregando) |
| com cursos | Tabela e paginador |
| com lista vazia | "Nenhum curso encontrado." |

**Por que o filtro só vale ao clicar em Filtrar (ou Enter)?** O `filtro` em uso fica guardado à parte do formulário. Assim, quem digita algo e troca de página sem filtrar não mistura os dois.

**Por que `carregar()` depois de cada ação (barema C2)?** Para a tabela e o total virem de novo do banco, sem recarregar a página.

**RN04 no front:** o front **não** verifica se o curso tem matrícula. Ele manda excluir, o back responde 409, e o `AvisoService` mostra a mensagem. Regra só no front não conta no barema.

**Conceitos**
| Código | O que faz |
|---|---|
| `formBuilder.group({ ... })` | Cria o formulário reativo; cada campo se liga ao HTML por `formControlName` |
| `getRawValue()` | Os valores preenchidos, num objeto |
| `(ngSubmit)` | Roda ao clicar no botão `type="submit"` ou apertar Enter |
| `params: { ...filtro, pagina, tamanho }` | Monta o `?titulo=...&pagina=...` da URL. Os `...` copiam os campos do `filtro` |
| `matColumnDef` | Define uma coluna. Só aparece se o nome estiver na lista `colunas` do `.ts` |
| `PageEvent` | O que o paginador informa: `pageIndex` (começa em 0) e `pageSize` |
| `@if (pagina(); as pagina)` | Se não for `null`, guarda o valor com esse nome para usar no bloco |

**Exemplos de alteração ao vivo**
- *"Acrescente uma coluna"* (ex.: descrição): um `<ng-container matColumnDef="descricao">` no `cursos-lista.html` e `'descricao'` na lista `colunas`.
- *"Mude os itens por página"*: `tamanhoPagina` no `cursos.ts` e `[pageSizeOptions]` no `cursos.html`.
- *"Acrescente um filtro"*: campo na interface `FiltroCursos`, no `formFiltro`, no HTML e, no back, no `CursoController`, no `CursoService` e na consulta do `CursoRepository`.
- *"Peça confirmação antes de arquivar"*: copiar o `avisoService.confirmar(...)` do método `excluir`.

**Para fazer outra lista seguindo o molde:** model → service → componente de lista (tabela) → página → rota → item no menu.

### 2.5 Formulário de Curso (o molde dos formulários)

**Um componente, duas rotas:** `/cursos/novo` cria e `/cursos/edit/:id` edita. A diferença é ter ou não o `id` na URL.

**Caminho ao salvar:** `curso-form.html` → `CursoForm.salvar()` → `CursoService.salvar()` → `POST /api/cursos` (sem id) ou `PUT /api/cursos/{id}` (com id) → `CursoController` → `CursoService` (Java) → `CursoRepository`.

| Arquivo (em `src/app/`) | Papel |
|---|---|
| `cursos/curso-form/` | O formulário: campos, validações e botões |
| `cursos/cursos-routes.ts` | Rotas `novo` e `edit/:id` |
| `cursos/model/curso.ts` | Nova interface `CursoEntrada`, igual ao `CursoEntradaDTO` (sem id e sem status, RNF27) |
| `cursos/services/curso-service.ts` | Novos métodos `buscarPorId` e `salvar` |
| `instrutores/` | Model e service do campo Instrutor (`GET /api/instrutores`) |

**Validação: front e back**
| Onde | Para que serve |
|---|---|
| Front (`Validators`) | Ajudar quem preenche: erro junto do campo e botão Salvar desativado (RNF20) |
| Back (`@NotBlank`, `@Size`, `@Positive`) | Garantir de verdade: a API pode ser chamada pelo Bruno, sem passar pelo front |

**Demonstrar dado aceito no front e recusado no back (barema C3, caso b):** preencha o título só com espaços. O `Validators.required` aceita, o `@NotBlank` recusa, e aparece "O título é obrigatório.".

**Recarregar a página de edição (RNF21, barema A1):** o `id` vem da **URL** e o curso é buscado na API quando a tela abre. Nada depende da tela anterior, por isso o F5 funciona. Se o id não existir, aparece a mensagem do 404 e a tela volta para a lista.

**Por que não usamos o resolver dos slides?** Com ele, se a busca falhar (back desligado ou id inexistente), o Angular cancela a navegação e a tela fica em branco. Buscando no `ngOnInit`, dá para mostrar o spinner e a mensagem de erro.

**Conceitos**
| Código | O que faz |
|---|---|
| `titulo: ['', [Validators.required, ...]]` | Valor inicial e validações do campo |
| `formBuilder.control<number \| null>(null, ...)` | Campo numérico que começa vazio |
| `snapshot.paramMap.get('id')` | Lê o `:id` da URL; devolve `null` se a rota não tiver |
| `form.patchValue(curso)` | Preenche os campos que têm o mesmo nome; ignora o resto |
| `form.invalid` | Verdadeiro se algum campo tiver erro |
| `<mat-error>` | Só aparece quando o campo está inválido **e** já foi visitado |
| `[disabled]="form.invalid \|\| salvando()"` | Desativa o botão se houver erro ou se já estiver salvando |
| `*` no rótulo | O Material põe sozinho quando há `Validators.required` |

**Exemplos de alteração ao vivo**
- *"O título deve ter no mínimo 5 caracteres"*: no `curso-form.ts`, `Validators.minLength(5)` no `titulo` (a mensagem já existe no `FormularioService`); no back, `@Size(min = 5, max = 100, ...)` no `CursoEntradaDTO`.
- *"Carga horária máxima de 200 horas"*: no front, `Validators.max(200)` e, no `FormularioService`, um `if (campo.hasError('max'))`; no back, `@Max(200)` no DTO.
- *"Acrescente um campo"* (ex.: nível do curso): no back, `Curso`, `CursoEntradaDTO`, `CursoSaidaDTO`, `CursoMapper` e `DadosIniciais`; no front, `Curso`, `CursoEntrada`, o `form` e um `mat-form-field` no HTML.

**Para fazer outro formulário seguindo o molde:** interface de entrada → `buscarPorId` e `salvar` no service → `ng g c` do formulário → `form` com as validações do DTO → HTML → rotas `novo` e `edit/:id` → botões na lista.

### 2.6 Revisão do front base e como criar uma tela nova

**Ajustes da revisão**
- Os avisos (snackbar) passaram para o **topo** da tela, como nos slides: no rodapé, cobriam os botões Salvar e Cancelar.
- A barra superior ganhou `role="banner"`, para o leitor de tela reconhecer o cabeçalho.

**O front no barema: onde mostrar cada item**
| Critério | Onde está | Falta |
|---|---|---|
| A1 pastas e rotas | Pasta por funcionalidade + `shared/`; página separada da lista; F5 em `/cursos/edit/3` | Rotas das Partes 4 e 6 |
| A2 navegação | Menu persistente, Cancelar, volta à lista atualizada após salvar | Catálogo e Meus cursos no menu |
| B1 visual | Tema único em `styles.scss`, mesmos componentes em todas as telas | Trocar os "Em breve" dos cards |
| B2 responsivo | 360, 768 e 1280 px, sem rolagem da página; a tabela rola no card | Repetir o teste nas telas novas |
| B3 acessibilidade | `aria-label` nos botões de ícone, rótulo nos campos, formulário e diálogos pelo teclado | Repetir nas telas novas |
| B4 feedback | Spinner, avisos, confirmação, `mat-error`, lista vazia, pipes | — |
| C1 API | HTTP só nos services, `API` em constante, interfaces | CRUD da 2ª entidade (Módulos/Aulas, Parte 4) |
| C2 atualização | `carregar()` depois de cada ação; filtro no back; F5 mantém | Progresso (Parte 6) |
| C3 erros | Regra: excluir curso com matrícula. Dado inválido: título só com espaços. Back desligado: aviso e tela utilizável | — |

**Receita de uma tela nova** (exemplo: Catálogo)
1. **Model:** `ng g interface catalogo/model/...`, com os mesmos campos do DTO. Se já existir (ex.: `Curso`), reaproveite.
2. **Service:** `ng g s catalogo/services/catalogo-service`, com `API` e um método por endpoint.
3. **Lista (se houver tabela):** `ng g c catalogo/catalogo-lista`, com `input()` e `output()`.
4. **Página:** `ng g c catalogo/catalogo`, que chama o service, mostra spinner, lista vazia e avisos.
5. **Rota:** em `app.routes.ts`, **antes** do `'**'`.
6. **Acesso:** uma linha em `itensMenu` (`app.ts`) e a `rota` do card em `inicio.ts`.
7. **Testar:** F5 na tela, back desligado, lista vazia, 360/768/1280 px e só com o teclado.

**Se algo der errado**
| Mensagem | Causa provável |
|---|---|
| `Cannot find module './...'` | Arquivo na pasta errada ou caminho errado no `import` |
| `'app-...' is not a known element` | Faltou o componente em `imports`, ou ele tem erro de compilação |
| `No pipe found with name '...'` | Faltou o pipe em `imports` |
| Tela sem dados e aviso de conexão | Back desligado, ou front ligado com `ng serve` em vez de `npm start` |
| Coluna não aparece | Faltou o nome dela na lista `colunas` |

Quando há muitos erros, comece pelo **primeiro** do terminal do `npm start`: os outros costumam ser consequência dele.

---

## Parte 4 — Conteúdo e Matrícula (front-end)

Esta parte entrega três funcionalidades: **módulos e aulas de um curso** (RF02 + RN04), o **Catálogo** (RF03) e a **matrícula** do aluno atual (RF04 + RN01). Tudo segue os moldes da Parte 2: página que chama o service, lista que só mostra, formulário com um componente e duas rotas.

### 4.1 Detalhe do curso (RF02)

**Caminho de uma busca** (é o que o professor pede para explicar no C4):
```
Cursos → botão "Módulos e aulas" → /cursos/:id (CursoDetalhe)
   CursoDetalhe.carregarCurso()   → CursoService.buscarPorId()      → GET /api/cursos/{id}
   CursoDetalhe.carregarModulos() → ModuloService.listarPorCurso()  → GET /api/cursos/{id}/modulos
   cada ModuloDetalhe.carregarAulas() → AulaService.listarPorModulo() → GET /api/modulos/{id}/aulas
                                          │ proxy.conf.js
                                          ▼
   Spring (localhost:8080) → Controller → Service Java → Repository
```

**Arquivos novos** (em `src/app/`)
| Arquivo | Papel |
|---|---|
| `modulos/model/modulo.ts` | Interfaces `Modulo` (igual ao `ModuloSaidaDTO`) e `ModuloEntrada` (igual ao `ModuloEntradaDTO`, sem id e sem `cursoId`) |
| `modulos/services/modulo-service.ts` | `listarPorCurso`, `buscarPorId`, `salvar` (POST ou PUT) e `excluir` |
| `aulas/model/aula.ts` | Interfaces `Aula` e `AulaEntrada`; lista `TIPOS_AULA` (`VIDEO`, `TEXTO`) |
| `aulas/services/aula-service.ts` | `listarPorModulo`, `buscarPorId`, `salvar` (POST ou PUT) e `excluir` |
| `shared/pipes/tipo-aula-pipe.ts` | `VIDEO` → `Vídeo`, `TEXTO` → `Texto` (`{{ aula.tipo \| tipoAula }}`) |
| `aulas/aulas-lista/` | **Lista:** só a tabela de aulas. Não chama o service |
| `modulos/modulo-detalhe/` | Card de **um módulo**, com a tabela das aulas dele e os botões. Busca as próprias aulas |
| `cursos/curso-detalhe/` | **Página** `/cursos/:id`: dados do curso e um card por módulo |
| `modulos/modulo-form/` e `aulas/aula-form/` | Formulários (seções 4.2 e 4.3) |

**Acréscimos em arquivos que já existiam**
| Arquivo | O que ganhou |
|---|---|
| `cursos/cursos-lista/cursos-lista.ts` e `.html` | `output` `detalhar` e o botão "Módulos e aulas" (ícone `list`) |
| `cursos/cursos/cursos.ts` e `.html` | Método `detalhar(curso)`, que navega para `/cursos/:id`, e o `(detalhar)` na lista |
| `cursos/cursos-routes.ts` | As rotas do detalhe, dos módulos e das aulas (seção 4.5) |

**Por que `API = '/api'` nos dois services?** Os endereços começam de dois jeitos: `/api/cursos/{cursoId}/modulos` (listar e criar, o módulo ainda não tem id) e `/api/modulos/{id}` (buscar, editar e excluir). O mesmo vale para aulas (`/api/modulos/{moduloId}/aulas` e `/api/aulas/{id}`). No `CursoService`, que só usa `/api/cursos`, a constante é `'/api/cursos'`.

**Por que os módulos só são pedidos depois do curso?** Em `CursoDetalhe.carregarCurso()`, `carregarModulos()` só roda dentro do `next` da busca do curso. Se o curso não existe (404) ou o back está desligado, a primeira requisição falha, aparece **um único aviso** (`AvisoService.erro`) e a tela volta para `/cursos`. Se as duas fossem pedidas juntas, o usuário veria dois erros para o mesmo problema.

**O que a tela mostra em cada momento**
| Signal | Valor | Aparece |
|---|---|---|
| `curso()` | `null` | Spinner "Carregando curso" (tela toda) |
| `modulos()` | `null` | Dados do curso e spinner "Carregando módulos" |
| `modulos()` | lista vazia | "Nenhum módulo cadastrado." (o `@empty` do `@for`) |
| `modulos()` | com itens | Um `app-modulo-detalhe` por módulo |
| `aulas()` (dentro de cada módulo) | `null` | Spinner "Carregando aulas" |
| `aulas()` | lista vazia | "Nenhuma aula neste módulo." |
| `aulas()` | com itens | Tabela de aulas |

Se a busca de módulos ou de aulas falhar, o signal recebe `[]` (e não fica `null`), para o spinner não girar para sempre; o aviso aparece em diálogo (`erroAoCarregar`).

**Comunicação página → módulo → tabela** (`input()` desce, `output()` sobe):
```
CursoDetalhe (página)
  │  [modulo]="modulo"                      ▲  (excluir)="excluirModulo($event)"
  ▼                                         │
ModuloDetalhe (card)
  │  [aulas]="aulas"                        ▲  (editar)="editarAula($event)"
  ▼                                         │  (excluir)="excluirAula($event)"
AulasLista (tabela)
```
| Componente | Chama HTTP? | O que faz |
|---|---|---|
| `CursoDetalhe` | Sim | Busca o curso e os módulos; **exclui módulo** (`ModuloService.excluir`) |
| `ModuloDetalhe` | Sim | Busca as aulas do módulo; **exclui aula** (`AulaService.excluir`); navega para editar a aula |
| `AulasLista` | **Não** | Só mostra a tabela e avisa com `editar.emit(aula)` e `excluir.emit(aula)` |

O botão "Excluir módulo" fica no card, mas quem exclui é a página: o `ModuloDetalhe` apenas faz `excluir.emit(modulo())`. Depois de excluir, `carregarModulos()` (ou `carregarAulas()`) busca tudo de novo no back (barema C2).

**Conceitos**
| Conceito | Código | O que faz |
|---|---|---|
| Entrada obrigatória | `input.required<Modulo>()` | O pai **precisa** enviar o módulo; sem ele, o Angular acusa erro na compilação |
| Ler a entrada | `modulo().id` | `input()` é um signal: lê-se com parênteses |
| Aviso para o pai | `output<Modulo>()` e `excluir.emit(modulo())` | O card não exclui; avisa a página, que decide |
| Busca ao aparecer | `ngOnInit()` → `carregarAulas()` | Cada card busca as próprias aulas quando entra na tela |
| Repetição e lista vazia | `@for (...; track modulo.id)` + `@empty` | Repete o card por módulo; mostra a mensagem se a lista vier vazia |
| Pipe | `aula.tipo \| tipoAula` | Mostra "Vídeo" sem mudar o valor `VIDEO` que vai ao back |

### 4.2 Formulário de módulo

**Um componente, duas rotas:** `/cursos/:cursoId/modulos/novo` cria e `/cursos/:cursoId/modulos/edit/:id` edita. Como no `CursoForm`, a diferença é ter ou não o `id` na URL.

**Caminho ao salvar:** `modulo-form.html` → `ModuloForm.salvar()` → `ModuloService.salvar()` → `POST /api/cursos/{cursoId}/modulos` (sem id) ou `PUT /api/modulos/{id}` (com id) → `ModuloController` → `ModuloService` (Java) → `ModuloRepository`. Ao terminar, volta para `/cursos/:cursoId`, que busca os módulos de novo.

**Os ids vêm da URL:** `inject(ActivatedRoute).snapshot.paramMap` guarda `cursoId` (sempre) e `id` (só na edição; `null` se for módulo novo). O curso do módulo novo **não** está no formulário: vai na URL do POST (RNF27).

**F5 na edição (RNF21):** como na Parte 2, nada depende da tela anterior. Ao abrir `/cursos/1/modulos/edit/3`, o `ngOnInit` busca o módulo na API (`GET /api/modulos/3`). Se o id não existir, aparece a mensagem do 404 e a tela volta para o curso.

**Validação: front × back** (os limites do front espelham o `ModuloEntradaDTO`)
| Campo | Front (`Validators`) | Back (`ModuloEntradaDTO`) |
|---|---|---|
| `titulo` | `required`, `maxLength(100)` | `@NotBlank`, `@Size(max = 100)` |
| `ordem` | `required`, `min(1)`, `pattern('[0-9]+')` (só inteiros) | `@NotNull`, `@Positive` (`Integer`) |

**Demonstrar dado aceito no front e recusado no back (barema C3, caso b):** preencha o título só com espaços. O `Validators.required` aceita (só rejeita texto de tamanho zero), o `@NotBlank` recusa, e o snackbar mostra "Dados inválidos. Corrija os campos indicados. titulo: O título é obrigatório.". O formulário continua preenchido.

**Mensagem de erro de campo:** o `FormularioService` traduz `required`, `minlength`, `maxlength` e `min`. O `pattern` (ex.: ordem 1.5) cai em "Campo inválido.".

### 4.3 Formulário de aula (RN04)

**Duas rotas:** `/cursos/:cursoId/modulos/:moduloId/aulas/nova` e `/cursos/:cursoId/modulos/:moduloId/aulas/edit/:id`. A estrutura é a do `ModuloForm`, com mais três campos. O `moduloId` serve para criar a aula no módulo certo; o `cursoId` serve para voltar à tela do curso.

**Campos e limites** (espelham o `AulaEntradaDTO`)
| Campo | Front | Back |
|---|---|---|
| `titulo` | `required`, `maxLength(100)` | `@NotBlank`, `@Size(max = 100)` |
| `ordem` | `required`, `min(1)`, `pattern('[0-9]+')` | `@NotNull`, `@Positive` |
| `tipo` | `required` (select) | `@NotNull` no enum `TipoAula` (valor fora do enum: 400) |
| `conteudo` | `required`, `maxLength(2000)` | `@NotBlank`, `@Size(max = 2000)` |
| `duracaoMinutos` | `required`, `min(1)`, `pattern('[0-9]+')` | `@NotNull`, `@Positive` |

**Select de tipo:** `@for (tipo of tiposAula; track tipo)` cria uma `mat-option` para cada valor de `TIPOS_AULA`, e `{{ tipo \| tipoAula }}` mostra "Vídeo" e "Texto". O valor enviado ao back continua `VIDEO` ou `TEXTO`. Por isso o `TipoAulaPipe` precisa estar em `imports` do `AulaForm`.

**Textarea com contador:** o campo `conteudo` tem duas dicas (`mat-hint`): "URL do vídeo ou texto da aula" à esquerda e `{{ form.controls.conteudo.value.length }} / 2000` à direita. O título tem contador igual (`/ 100`).

**Onde a RN04 é verificada:** **sempre no back**. O `AulaService` (Java) pergunta ao banco se a ordem já existe no módulo (`existsByModuloIdAndOrdem` ao criar e `existsByModuloIdAndOrdemAndIdNot` ao editar, que permite manter a ordem que a própria aula já tinha) e responde **409**. O front **não** compara ordens: regra só no front não conta no barema (E1) e o Bruno burlaria.

**O formulário mantém o digitado:** no `error` do `salvar()`, o código faz `avisoService.erro(erro)` (a mensagem do 409 aparece no snackbar) e `salvando.set(false)`. Não navega e não chama `form.reset()`: o usuário só troca a ordem e clica em Salvar de novo.

### 4.4 Catálogo e matrícula (RF03, RF04, RN01)

**Caminho de uma busca:** `catalogo.html` (formulário) → `Catalogo.filtrar()` → `Catalogo.carregar()` → `CatalogoService.listar()` → `GET /api/catalogo?titulo=&categoria=&pagina=0&tamanho=6` → `CatalogoController` → `CatalogoService` (Java) → `CursoRepository.buscarComFiltros`.

**Caminho ao matricular:** botão "Matricular" → `CatalogoLista` (`matricular.emit(curso)`) → `Catalogo.matricular()` → `MatriculaService.matricular(aluno.id, curso.id)` → `POST /api/matriculas` com `{ alunoId, cursoId }` → `MatriculaController` → `MatriculaService` (Java) → `MatriculaRepository`.

**Arquivos novos** (em `src/app/`)
| Arquivo | Papel |
|---|---|
| `catalogo/services/catalogo-service.ts` | `listar(filtro, pagina, tamanho)`; a interface `FiltroCatalogo` (`titulo` e `categoria`, **sem status**) fica neste arquivo |
| `catalogo/catalogo/` | **Página** `/catalogo`: filtro, paginação e matrícula. É quem chama os services |
| `catalogo/catalogo-lista/` | **Lista:** só os cards. Recebe `cursos` e `bloqueado`; avisa com `matricular` |
| `matriculas/model/matricula.ts` | `Matricula` (igual ao `MatriculaSaidaDTO`) e `MatriculaEntrada` (só `alunoId` e `cursoId`) |
| `matriculas/services/matricula-service.ts` | `matricular(alunoId, cursoId)` |

Acréscimos: `app.routes.ts` (rota `catalogo`), `app.ts` (item "Catálogo" em `itensMenu`) e `inicio/inicio.ts` (`rota: '/catalogo'` no card Catálogo).

**Por que o catálogo NÃO filtra o status no front?** O `CatalogoService` (Java) **sempre** filtra por `PUBLICADO`: o status é fixado no back e não vem do cliente. Se o front mandasse `status=PUBLICADO`, a regra estaria só no front, o que não conta no barema (E1). Além disso, ela seria burlável: no Bruno, `bruno/catalogo/06 Seguranca - status na URL e ignorado` chama `/api/catalogo?status=RASCUNHO` e recebe os mesmos cursos publicados, porque o `CatalogoController` nem tem esse parâmetro. Por isso `FiltroCatalogo` não tem status.

**Por que `Curso` e `Pagina<T>` são reaproveitados?** O JSON do catálogo é o mesmo do `CursoSaidaDTO`, e a página tem o mesmo formato (`PaginaDTO`). Regra do projeto: **um model por conceito**. Criar um `CursoCatalogo` igual ao `Curso` só duplicaria campos e daria dois lugares para corrigir.

**Por que o filtro fica guardado à parte do formulário?** O `filtro` (campo `private`) só muda no `filtrar()`. Assim, quem digita um título e troca de página sem clicar em Filtrar não mistura o texto pela metade com a paginação (igual à Parte 2.4).

**Aluno atual e o botão Matricular:** a página lê `alunoAtual` do `AlunoService` (signal só de leitura) e passa para a lista `[bloqueado]="!alunoAtual() || matriculando()"`.
| Situação | `bloqueado` | Botões |
|---|---|---|
| Back desligado ou alunos ainda não carregaram (`alunoAtual()` é `null`) | `true` | Desativados |
| Matrícula sendo enviada (`matriculando()` é `true`) | `true` | Desativados (evita clique duplo) |
| Aluno carregado e nada em andamento | `false` | Ativos |

**Onde a RN01 é verificada:** no `MatriculaService` (Java), que responde **409** em dois casos: curso que não está `PUBLICADO` e aluno já matriculado no curso. O front só mostra a mensagem com `AvisoService.erro(erro)`. A metade "curso não publicado" **não aparece pelo front**, porque o catálogo só lista publicados; ela se testa pelo Bruno (`bruno/matriculas/04 Erro RN01 - curso nao publicado`). A metade "matrícula repetida" se vê no navegador: matricule o mesmo aluno duas vezes no mesmo curso.

### 4.5 Rotas: por que a ordem importa

**(a) `cursos-routes.ts`.** O Angular testa as rotas **na ordem em que estão escritas** e usa a primeira que casa. Só `'novo'` (1 segmento) concorre com `':id'` (1 segmento): se `':id'` viesse antes, `/cursos/novo` abriria o **detalhe do curso** com id `"novo"`, e o back responderia 400 ("Valor inválido para o parâmetro 'id': novo"). As rotas de módulo (3 e 4 segmentos) e de aula (5 e 6 segmentos) têm mais segmentos que `':id'` e nunca colidem com ele.

As 8 rotas, na ordem final (o caminho `''` é o `/cursos`, definido em `app.routes.ts`):
| # | Caminho | Tela | Segmentos |
|---|---|---|---|
| 1 | `''` | `Cursos` | 0 |
| 2 | `'novo'` | `CursoForm` | 1 |
| 3 | `'edit/:id'` | `CursoForm` | 2 |
| 4 | `':id'` | `CursoDetalhe` | 1 |
| 5 | `':cursoId/modulos/novo'` | `ModuloForm` | 3 |
| 6 | `':cursoId/modulos/edit/:id'` | `ModuloForm` | 4 |
| 7 | `':cursoId/modulos/:moduloId/aulas/nova'` | `AulaForm` | 5 |
| 8 | `':cursoId/modulos/:moduloId/aulas/edit/:id'` | `AulaForm` | 6 |

**(b) `app.routes.ts`.** A rota `'catalogo'` (carregada com `loadComponent`, porque é uma tela só) precisa ficar **antes** de `'**'`. O `'**'` casa com qualquer endereço e redireciona para `inicio`; uma rota colocada depois dele nunca seria alcançada, e o botão do menu levaria ao Início.

### 4.6 Onde cada regra é verificada e o mapa do barema

**Onde cada regra é verificada**
| Regra | Verificada em | Resposta | O que o front faz |
|---|---|---|---|
| RN01: curso `PUBLICADO` e matrícula única | `MatriculaService` (Java) | 409 | Só `AvisoService.erro(erro)` |
| RN04: ordem de aula única no módulo | `AulaService` (Java) | 409 | Só `AvisoService.erro(erro)`; o formulário mantém o digitado |
| RN04: excluir aula (ou módulo com aula) que algum aluno já concluiu | Back: chave estrangeira de `aula_concluida`; o `TratadorGlobalExcecoes` a transforma em 409 com mensagem genérica ("Operação não permitida...") | 409 | Só `AvisoService.erro(erro)` |
| Catálogo só com curso `PUBLICADO` | `CatalogoService` (Java) | (filtra a consulta) | Nada: nem manda o status |

Nenhuma dessas regras é conferida no front. Ele pode ajudar (campo obrigatório, botão desativado), mas **quem garante é o back**.

**Mapa dos critérios do barema na Parte 4**
| Critério | Onde aparece |
|---|---|
| A1 pastas e rotas | Pasta por funcionalidade (`modulos/`, `aulas/`, `catalogo/`, `matriculas/`), página separada da lista, 8 rotas de Cursos na ordem certa; F5 funciona em `/cursos/1`, `/cursos/1/modulos/edit/3` e nas rotas de aula (os ids vêm da URL) |
| A2 navegação | Botão "Módulos e aulas" na lista de cursos; Voltar e Cancelar; salvar ou excluir devolve à tela do curso já atualizada; "Catálogo" no menu e no card do Início |
| B1 visual | Mesmos componentes e classes `btn-primary`, `btn-warn` e `btn-accent` das outras telas |
| B2 responsivo | Cards do catálogo em grade `auto-fit`; tabela de aulas rola dentro de `.rolagem` (a página não rola de lado) |
| B3 acessibilidade | `aria-label` nos botões ("Editar aula X", "Matricular em X") e nos spinners; rótulo e `mat-error` em cada campo |
| B4 feedback | Spinner, lista vazia, snackbar de sucesso, confirmação antes de excluir, contadores de caracteres, pipe `tipoAula` |
| C1 API | HTTP só nos 4 services novos; `API` em constante; interfaces iguais aos DTOs; CRUD completo da 2ª entidade (módulos e aulas) |
| C2 atualização | `carregarModulos()` e `carregarAulas()` depois de excluir; filtro e paginação feitos no back; F5 mantém a tela |
| C3 erros | (a) regra: ordem de aula repetida (409) e matrícula repetida (409); (b) dado inválido: título só com espaços; (c) back desligado: aviso em português, tela utilizável e "Matricular" desativado |

**Se algo der errado**
| Sintoma | Causa provável |
|---|---|
| `/cursos/novo` dá erro de parâmetro ("Valor inválido para o parâmetro 'id': novo") | `':id'` está antes de `'novo'` em `cursos-routes.ts` |
| O botão do menu leva ao Início | A rota não existe, ou foi escrita depois de `'**'` em `app.routes.ts` |
| `No pipe found with name 'tipoAula'` | Faltou `TipoAulaPipe` em `imports` do componente (`AulaForm` ou `AulasLista`) |
| "Matricular" desativado | Sem aluno atual (o back está desligado, ou a lista de alunos não carregou) |
| Aviso de conexão | Back desligado, ou o front foi ligado com `ng serve` em vez de `npm start` (sem proxy) |
| Coluna nova da tabela de aulas não aparece | O nome dela não foi incluído na lista `colunas` de `aulas-lista.ts` |

### 4.7 Exemplos de alteração ao vivo (critério C4)

**(1) *"Mostre a soma dos minutos das aulas no cabeçalho do módulo"***

Arquivos: `modulos/modulo-detalhe/modulo-detalhe.ts` e `modulo-detalhe.html`.

No `.ts`, acrescente `computed` ao import e crie o signal calculado logo depois de `aulas`:
```ts
import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
```
```ts
  /** Soma das durações das aulas do módulo, em minutos. Recalcula sozinha quando aulas() muda. */
  protected readonly totalMinutos = computed(() =>
    (this.aulas() ?? []).reduce((soma, aula) => soma + aula.duracaoMinutos, 0),
  );
```
No `.html`, dentro do `mat-card-header`, abaixo do título:
```html
<mat-card-header>
  <h2 mat-card-title>{{ modulo().ordem }}. {{ modulo().titulo }}</h2>
  <p mat-card-subtitle>Duração total: {{ totalMinutos() }} min</p>
</mat-card-header>
```
**Por que atualiza sozinho:** `computed` lê o signal `aulas()`. Ao excluir (ou criar) uma aula, `carregarAulas()` faz `aulas.set(...)` de novo, e a soma é recalculada e redesenhada sem código extra. Enquanto as aulas carregam (`aulas()` é `null`), o `?? []` faz a soma valer 0.

Conferir no navegador: `/cursos/1`; cada card mostra "Duração total: N min". Exclua uma aula e a soma diminui.
Caminho: `modulo-detalhe.html` → `totalMinutos()` ← `aulas()` ← `ModuloDetalhe.carregarAulas()` → `AulaService.listarPorModulo()` → `GET /api/modulos/{id}/aulas` → proxy → `AulaController` → `AulaService` (Java) → `AulaRepository`. A conta é só no front: o back já manda `duracaoMinutos` em cada aula.

**(2) *"Acrescente uma coluna na tabela de aulas"*** (ex.: o conteúdo da aula, campo que o `Aula` já tem)

Arquivos: `aulas/aulas-lista/aulas-lista.html` e `aulas-lista.ts`. O model e o back não mudam: o campo já vem no JSON.

Antes, em `aulas-lista.ts`:
```ts
protected readonly colunas = ['ordem', 'titulo', 'tipo', 'duracaoMinutos', 'acoes'];
```
Depois:
```ts
protected readonly colunas = ['ordem', 'titulo', 'tipo', 'conteudo', 'duracaoMinutos', 'acoes'];
```
No `aulas-lista.html`, um novo bloco (por exemplo, depois do `matColumnDef="tipo"`):
```html
<ng-container matColumnDef="conteudo">
  <th mat-header-cell *matHeaderCellDef>Conteúdo</th>
  <td mat-cell *matCellDef="let aula">{{ aula.conteudo }}</td>
</ng-container>
```
A **posição** da coluna na tela é a ordem do nome dentro de `colunas`, e não a ordem dos blocos no HTML. Para outro campo existente (`id`, `moduloId`), o procedimento é o mesmo. O conteúdo pode ter até 2000 caracteres; se a tabela ficar larga, ela rola dentro do card (`.rolagem`).

Conferir no navegador: `/cursos/1`; a coluna "Conteúdo" aparece em todas as tabelas de aulas.
Caminho: `aulas-lista.html` ← `[aulas]` ← `ModuloDetalhe.aulas()` ← `AulaService.listarPorModulo()` → `GET /api/modulos/{id}/aulas` (a mesma chamada de antes).

**(3) *"Mude o tamanho da página do catálogo"***

Arquivos: `catalogo/catalogo/catalogo.ts` e `catalogo.html`.

Antes (`catalogo.ts`): `private tamanhoPagina = 6;` e (`catalogo.html`): `[pageSizeOptions]="[6, 12, 24]"`.
Depois (para 9 cursos por página):
```ts
private tamanhoPagina = 9;
```
```html
[pageSizeOptions]="[9, 12, 24]"
```
O número inicial deve estar na lista de opções do paginador. **Limite:** o back aceita no máximo **50** (`@Max(50)` no `CatalogoController`); acima disso responde 400 "Parâmetro inválido. O tamanho máximo da página é 50." e o diálogo de erro aparece.

Conferir no navegador: `/catalogo`; a primeira página tem 9 cards e o paginador mostra "9" como opção. Na aba Rede (F12), a chamada sai com `tamanho=9`.
Caminho: `Catalogo.tamanhoPagina` → `CatalogoService.listar()` → `GET /api/catalogo?...&tamanho=9` → proxy → `CatalogoController` → `CatalogoService` (Java) → `CursoRepository.buscarComFiltros`.

**Outros pedidos curtos**
- *"Mude o texto da lista vazia"*: `cursos/curso-detalhe/curso-detalhe.html` ("Nenhum módulo cadastrado."), `modulos/modulo-detalhe/modulo-detalhe.html` ("Nenhuma aula neste módulo.") ou `catalogo/catalogo/catalogo.html` ("Nenhum curso publicado encontrado."). Só o texto do `<p class="lista-vazia">`.
- *"Mude o rótulo do botão Matricular"*: `catalogo/catalogo-lista/catalogo-lista.html`, o texto entre as tags do `<button>` e, para o leitor de tela dizer o mesmo, o `aria-label`.
- *"Mude o rótulo ou o ícone do botão de módulos e aulas"*: `cursos/cursos-lista/cursos-lista.html`, no botão com `(click)="detalhar.emit(curso)"` (`title`, `aria-label` e `<mat-icon>list</mat-icon>`).


---

## Parte 6 — Jornada do Aluno (front-end)

### 6.1 Arquivos novos e reaproveitamento

A Parte 6 implementa as três telas do aluno usando o mesmo padrão de `cursos/` e `shared/` e reaproveitando `ModuloService` e `AulaService` da Parte 4:

| Pasta / Arquivo | Papel |
|---|---|
| `meus-cursos/` (`MeuCurso`, `MeusCursosService`, `MeusCursosLista`, `MeusCursos`) | Lista os cursos matriculados do aluno atual com barra de progresso e situação (`SituacaoPipe`) |
| `shared/pipes/situacao-pipe.ts` | Converte `EM_ANDAMENTO` → `Em andamento` e `CONCLUIDO` → `Concluído` |
| `quiz/` (`Questao`, `RespostaQuestao`, `ResultadoQuiz`, `QuizService`, `Quiz`) | Exibe as questões do módulo, envia respostas para o back e mostra acertos, nota e aprovação |
| `sala-aula/` (`Progresso`, `ProgressoService`, `ModuloAulas`, `SalaAula`) | Mostra os módulos e aulas do curso, permite marcar aula concluída e abre o quiz do módulo |

Nenhum cálculo de progresso, situação, nota ou aprovação fica no front-end: tudo vem pronto da API.

### 6.2 Por que usamos `effect()` e `buscarMatricula`

- **`effect()` nas três telas:** quando o usuário dá F5, `AlunoService.alunoAtual()` começa `null` até a resposta de `GET /api/alunos` chegar; além disso, o aluno pode ser trocado na barra superior a qualquer momento. O `effect()` no `constructor()` dispara `carregar(aluno.id)` automaticamente sempre que `alunoAtual()` muda. Antes disso, o `@if (!alunoAtual())` no HTML exibe `"Escolha um aluno na barra superior."` para não deixar o spinner girando se o back-end estiver desligado.
- **`buscarMatricula(alunoId, matriculaId)`:** a API não possui `GET /api/matriculas/{id}`. Por isso, o `MeusCursosService` busca a lista de matrículas do aluno e procura a matrícula da URL com `find()`. Se não pertencer ao aluno atual, a tela exibe `"Esta matrícula não é do aluno atual."` e interrompe o carregamento.

### 6.3 Formulário dinâmico do Quiz (`formBuilder.record`)

Como cada módulo pode ter qualquer quantidade de questões, o `Quiz` usa `this.formBuilder.record<string>({})` em vez de `group` fixo. Quando as questões chegam da API, cada questão ganha um controle obrigatório identificado pelo próprio `questao.id`:

```ts
this.form.setControl(String(questao.id), this.formBuilder.control('', Validators.required));
```

Enquanto faltar alguma resposta, `form.invalid` permanece verdadeiro e o botão **Enviar respostas** fica desativado. Ao clicar em **Refazer quiz**, `form.reset()` limpa as seleções e `resultado.set(null)` volta para as perguntas.

### 6.4 Progresso sem recarregar a página

Na `SalaAula`, `progresso` e `concluidas` são `signal`s. Ao clicar em **Marcar como concluída**, `ModuloAulas` emite o evento `concluir` para `SalaAula`, que chama `ProgressoService.marcarConcluida(matriculaId, aula.id)`. Quando o back responde com o `Progresso` atualizado, basta fazer:

```ts
this.progresso.set(resposta.progresso);
this.concluidas.set([...this.concluidas(), aula.id]);
```

A barra de progresso, a marcação `· Concluída` no cabeçalho da aula e o botão desativado atualizam na hora, sem F5.

### 6.5 Exemplos de alteração ao vivo

1. **Mudar o texto da situação em Meus cursos:** em `shared/pipes/situacao-pipe.ts`, alterar a string retornada no `switch` (ex.: `'CONCLUIDO'` → `'Finalizado'`).
2. **Mostrar a duração ou ordem na lista de Meus cursos:** adicionar o nome da coluna em `colunas` no `meus-cursos-lista.ts` e o respectivo `<ng-container matColumnDef="...">` no `meus-cursos-lista.html`.
3. **Destacar a nota de aprovação ou mudar o texto do botão na Sala de aula:** editar `quiz/quiz/quiz.html` (usando `res.aprovado`) ou `sala-aula/modulo-aulas/modulo-aulas.html` (texto do botão `"Marcar como concluída"`).
