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