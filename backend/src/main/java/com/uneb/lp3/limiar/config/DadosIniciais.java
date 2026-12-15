package com.uneb.lp3.limiar.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.uneb.lp3.limiar.model.Aluno;
import com.uneb.lp3.limiar.model.Aula;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Instrutor;
import com.uneb.lp3.limiar.model.Matricula;
import com.uneb.lp3.limiar.model.Modulo;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.model.enums.TipoAula;
import com.uneb.lp3.limiar.repository.AlunoRepository;
import com.uneb.lp3.limiar.repository.AulaRepository;
import com.uneb.lp3.limiar.repository.CursoRepository;
import com.uneb.lp3.limiar.repository.InstrutorRepository;
import com.uneb.lp3.limiar.repository.MatriculaRepository;
import com.uneb.lp3.limiar.repository.ModuloRepository;

/**
 * Carga de dados iniciais (RNF08): roda sozinha toda vez que o servidor sobe.
 * Como o banco é em memória, os dados são recriados a cada execução.
 *
 * <p>Cada integrante acrescenta aqui os dados da sua parte, sempre com
 * 5 ou mais registros por entidade principal (barema F1), incluindo casos
 * que violam regras para a demonstração (ex.: curso em RASCUNHO, que não aceita matrícula).</p>
 */
@Configuration
public class DadosIniciais {

    /**
     * {@code CommandLineRunner}: o Spring executa este código logo depois de iniciar.
     * Os repositories chegam como parâmetros (injeção de dependência).
     *
     * @param instrutorRepository grava os instrutores
     * @param cursoRepository     grava os cursos
     * @param alunoRepository     grava os alunos
     * @param moduloRepository    grava os módulos (Integrante 4)
     * @param aulaRepository      grava as aulas (Integrante 4)
     * @param matriculaRepository grava as matrículas (Integrante 4)
     * @return o código de carga, executado pelo Spring na inicialização
     */
    @Bean
    CommandLineRunner carregarDados(InstrutorRepository instrutorRepository,
                                    CursoRepository cursoRepository,
                                    AlunoRepository alunoRepository,
                                    ModuloRepository moduloRepository,
                                    AulaRepository aulaRepository,
                                    MatriculaRepository matriculaRepository) {
        return args -> {

            // ---------------- Instrutores (Integrante 3) ----------------
            Instrutor aurora = instrutorRepository.save(novoInstrutor("Aurora Valente", "aurora@limiar.com"));
            Instrutor bruno = instrutorRepository.save(novoInstrutor("Bruno Ferraz", "bruno@limiar.com"));
            Instrutor celia = instrutorRepository.save(novoInstrutor("Célia Duarte", "celia@limiar.com"));
            Instrutor davi = instrutorRepository.save(novoInstrutor("Davi Montenegro", "davi@limiar.com"));
            Instrutor elisa = instrutorRepository.save(novoInstrutor("Elisa Rocha", "elisa@limiar.com"));

            // ---------------- Cursos (Integrante 3) ----------------
            // Variedade de status para demonstrar as regras:
            // PUBLICADO aceita matrícula; RASCUNHO e ARQUIVADO não (RN01).
            cursoRepository.save(novoCurso("Primeiros passos no RPG de mesa",
                    "O que é RPG, como funcionam os dados, as fichas e o papel de cada jogador.",
                    6, CategoriaCurso.FUNDAMENTOS, StatusCurso.PUBLICADO, aurora));
            cursoRepository.save(novoCurso("Mestrando sua primeira mesa",
                    "Como preparar e conduzir uma sessão do início ao fim.",
                    10, CategoriaCurso.MESTRAGEM, StatusCurso.PUBLICADO, bruno));
            cursoRepository.save(novoCurso("Criando personagens memoráveis",
                    "Motivações, histórico e interpretação de personagens.",
                    8, CategoriaCurso.PERSONAGENS, StatusCurso.PUBLICADO, celia));
            cursoRepository.save(novoCurso("Construção de mundos",
                    "Como criar cenários coerentes: mapas, culturas e conflitos.",
                    12, CategoriaCurso.CENARIOS, StatusCurso.PUBLICADO, davi));
            cursoRepository.save(novoCurso("Sistemas de regras: do d20 ao narrativo",
                    "Comparação entre sistemas de RPG e como escolher o ideal para a mesa.",
                    9, CategoriaCurso.SISTEMAS, StatusCurso.RASCUNHO, elisa));
            cursoRepository.save(novoCurso("Improviso para mestres",
                    "Técnicas para reagir às escolhas inesperadas dos jogadores.",
                    5, CategoriaCurso.MESTRAGEM, StatusCurso.ARQUIVADO, bruno));

            // ---------------- Alunos (Integrante 3) ----------------
            // Usados no seletor de "aluno atual" do front-end (não há login).
            alunoRepository.save(novoAluno("Ana Lima", "ana@aluno.com"));
            alunoRepository.save(novoAluno("Caio Mendes", "caio@aluno.com"));
            alunoRepository.save(novoAluno("Helena Souza", "helena@aluno.com"));
            alunoRepository.save(novoAluno("Igor Santana", "igor@aluno.com"));
            alunoRepository.save(novoAluno("Lara Nogueira", "lara@aluno.com"));

            // ---------------- Integrante 4: módulos, aulas e matrículas ----------------
            // Os cursos foram salvos acima sem variável; buscamos pelo id (1 a 4 são PUBLICADOS).
            Curso primeirosPassos = cursoRepository.findById(1L).orElseThrow();
            Curso mestrando = cursoRepository.findById(2L).orElseThrow();
            Curso personagens = cursoRepository.findById(3L).orElseThrow();
            Curso mundos = cursoRepository.findById(4L).orElseThrow();

            // Módulos (ids 1 a 6)
            Modulo oQueERpg = moduloRepository.save(novoModulo("O que é RPG", 1, primeirosPassos));
            Modulo dadosEFichas = moduloRepository.save(novoModulo("Dados e fichas", 2, primeirosPassos));
            Modulo preparando = moduloRepository.save(novoModulo("Preparando a sessão", 1, mestrando));
            Modulo conduzindo = moduloRepository.save(novoModulo("Conduzindo a mesa", 2, mestrando));
            Modulo motivacoes = moduloRepository.save(novoModulo("Motivações e histórico", 1, personagens));
            Modulo mapas = moduloRepository.save(novoModulo("Mapas e geografia", 1, mundos));

            // Aulas (ids 1 a 9). RN04: a ordem não se repete dentro do mesmo módulo.
            aulaRepository.save(novaAula("Boas-vindas à taverna", 1, TipoAula.VIDEO,
                    "https://www.youtube.com/watch?v=limiar-boas-vindas", 8, oQueERpg));
            aulaRepository.save(novaAula("Jogadores e mestre", 2, TipoAula.TEXTO,
                    "Numa mesa de RPG, os jogadores interpretam personagens e o mestre narra o mundo e as consequências.",
                    10, oQueERpg));
            aulaRepository.save(novaAula("Conhecendo os dados", 1, TipoAula.VIDEO,
                    "https://www.youtube.com/watch?v=limiar-dados", 12, dadosEFichas));
            aulaRepository.save(novaAula("Preenchendo a ficha", 2, TipoAula.TEXTO,
                    "A ficha reúne atributos, perícias, equipamentos e a história do personagem.",
                    15, dadosEFichas));
            aulaRepository.save(novaAula("Sessão zero", 1, TipoAula.TEXTO,
                    "Antes da campanha, combine com o grupo o tom, os limites e as expectativas de cada um.",
                    10, preparando));
            aulaRepository.save(novaAula("Roteiro flexível", 2, TipoAula.VIDEO,
                    "https://www.youtube.com/watch?v=limiar-roteiro", 14, preparando));
            aulaRepository.save(novaAula("Ritmo e descrição", 1, TipoAula.VIDEO,
                    "https://www.youtube.com/watch?v=limiar-ritmo", 16, conduzindo));
            aulaRepository.save(novaAula("O que move seu personagem", 1, TipoAula.TEXTO,
                    "Todo personagem precisa de um desejo, um medo e um motivo para estar na aventura.",
                    9, motivacoes));
            aulaRepository.save(novaAula("Desenhando o primeiro mapa", 1, TipoAula.VIDEO,
                    "https://www.youtube.com/watch?v=limiar-mapas", 18, mapas));

            // Matrículas (ids 1 a 6), só em cursos PUBLICADOS (RN01).
            // Ana já está no curso 1: matriculá-la de novo dá 409 (teste do Bruno).
            // Os cursos 1 a 4 têm matrícula: excluí-los dá 409 (RN04).
            Aluno ana = alunoRepository.findById(1L).orElseThrow();
            Aluno caio = alunoRepository.findById(2L).orElseThrow();
            Aluno helena = alunoRepository.findById(3L).orElseThrow();
            Aluno igor = alunoRepository.findById(4L).orElseThrow();
            Aluno lara = alunoRepository.findById(5L).orElseThrow();

            matriculaRepository.save(novaMatricula(ana, primeirosPassos, LocalDate.now().minusDays(20)));
            matriculaRepository.save(novaMatricula(ana, personagens, LocalDate.now().minusDays(15)));
            matriculaRepository.save(novaMatricula(caio, primeirosPassos, LocalDate.now().minusDays(10)));
            matriculaRepository.save(novaMatricula(helena, mestrando, LocalDate.now().minusDays(7)));
            matriculaRepository.save(novaMatricula(igor, personagens, LocalDate.now().minusDays(5)));
            matriculaRepository.save(novaMatricula(lara, mundos, LocalDate.now().minusDays(2)));

            // ---------------- Integrante 5: questões, aulas concluídas e resultados ----------------
        };
    }

    // ---------------- Métodos auxiliares ----------------
    // Só montam o objeto preenchido; quem grava no banco é o repository.save(...) acima.
    // Os Integrantes 4 e 5 podem criar os seus no mesmo formato (ex.: novoModulo, novaAula).

    /**
     * Monta um instrutor (sem salvar).
     *
     * @param nome  nome do instrutor
     * @param email e-mail do instrutor (único)
     * @return instrutor preenchido, pronto para o {@code save}
     */
    private Instrutor novoInstrutor(String nome, String email) {
        Instrutor instrutor = new Instrutor();
        instrutor.setNome(nome);
        instrutor.setEmail(email);
        return instrutor;
    }

    /**
     * Monta um aluno (sem salvar).
     *
     * @param nome  nome do aluno
     * @param email e-mail do aluno (único)
     * @return aluno preenchido, pronto para o {@code save}
     */
    private Aluno novoAluno(String nome, String email) {
        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setEmail(email);
        return aluno;
    }

    /**
     * Monta um curso (sem salvar).
     *
     * @param titulo       título do curso
     * @param descricao    descrição do curso
     * @param cargaHoraria carga horária, em horas
     * @param categoria    categoria do curso
     * @param status       status inicial (permite criar cursos já PUBLICADOS ou ARQUIVADOS para a demonstração)
     * @param instrutor    instrutor já salvo
     * @return curso preenchido, pronto para o {@code save}
     */
    private Curso novoCurso(String titulo, String descricao, int cargaHoraria,
                            CategoriaCurso categoria, StatusCurso status, Instrutor instrutor) {
        Curso curso = new Curso();
        curso.setTitulo(titulo);
        curso.setDescricao(descricao);
        curso.setCargaHoraria(cargaHoraria);
        curso.setCategoria(categoria);
        curso.setStatus(status);
        curso.setInstrutor(instrutor);
        return curso;
    }

    /**
     * Monta um módulo (sem salvar). Integrante 4.
     *
     * @param titulo título do módulo
     * @param ordem  posição do módulo no curso
     * @param curso  curso já salvo
     * @return módulo preenchido, pronto para o {@code save}
     */
    private Modulo novoModulo(String titulo, int ordem, Curso curso) {
        Modulo modulo = new Modulo();
        modulo.setTitulo(titulo);
        modulo.setOrdem(ordem);
        modulo.setCurso(curso);
        return modulo;
    }

    /**
     * Monta uma aula (sem salvar). Integrante 4.
     *
     * @param titulo         título da aula
     * @param ordem          posição da aula no módulo (única no módulo, RN04)
     * @param tipo           VIDEO ou TEXTO
     * @param conteudo       URL do vídeo ou texto da aula
     * @param duracaoMinutos duração em minutos
     * @param modulo         módulo já salvo
     * @return aula preenchida, pronta para o {@code save}
     */
    private Aula novaAula(String titulo, int ordem, TipoAula tipo, String conteudo,
                          int duracaoMinutos, Modulo modulo) {
        Aula aula = new Aula();
        aula.setTitulo(titulo);
        aula.setOrdem(ordem);
        aula.setTipo(tipo);
        aula.setConteudo(conteudo);
        aula.setDuracaoMinutos(duracaoMinutos);
        aula.setModulo(modulo);
        return aula;
    }

    /**
     * Monta uma matrícula (sem salvar). Integrante 4.
     *
     * @param aluno         aluno já salvo
     * @param curso         curso já salvo (PUBLICADO)
     * @param dataMatricula data da matrícula
     * @return matrícula preenchida, pronta para o {@code save}
     */
    private Matricula novaMatricula(Aluno aluno, Curso curso, LocalDate dataMatricula) {
        Matricula matricula = new Matricula();
        matricula.setAluno(aluno);
        matricula.setCurso(curso);
        matricula.setDataMatricula(dataMatricula);
        return matricula;
    }
}
