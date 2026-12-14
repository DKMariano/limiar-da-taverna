# Limiar da Taverna — Explicações para estudo

> Material de estudo do grupo. Na apresentação, **qualquer integrante** pode ser sorteado para alterar o back e o front ao vivo, sem IA.
> Atualizado a cada parte concluída.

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