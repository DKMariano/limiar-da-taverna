package com.uneb.lp3.limiar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.uneb.lp3.limiar.model.Aluno;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Instrutor;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.repository.AlunoRepository;
import com.uneb.lp3.limiar.repository.CursoRepository;
import com.uneb.lp3.limiar.repository.InstrutorRepository;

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
     * @return o código de carga, executado pelo Spring na inicialização
     */
    @Bean
    CommandLineRunner carregarDados(InstrutorRepository instrutorRepository,
                                    CursoRepository cursoRepository,
                                    AlunoRepository alunoRepository) {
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
}
