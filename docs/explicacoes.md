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
