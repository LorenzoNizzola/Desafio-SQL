package br.com.escola;

import br.com.escola.model.Aluno;
import br.com.escola.model.Curso;
import br.com.escola.model.Matricula;
import br.com.escola.model.RelatorioEngajamento;
import br.com.escola.service.AlunoService;
import br.com.escola.service.CursoService;
import br.com.escola.service.MatriculaService;
import br.com.escola.util.JPAUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main
{

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Scanner in = new Scanner(System.in);
    private static final AlunoService alunoService = new AlunoService();
    private static final CursoService cursoService = new CursoService();
    private static final MatriculaService matriculaService = new MatriculaService();

    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    public static void main(String[] args)
    {
        HIBERNATE_LOG.setLevel(Level.WARNING);

        for (java.util.logging.Handler h : Logger.getLogger("").getHandlers())
        {
            h.setFilter(r -> r.getMessage() == null || !r.getMessage().contains("HHH10001002"));
        }

        System.out.println("Conectando ao banco de dados...");
        try
        {
            JPAUtil.getEntityManager().close();
        }
        catch (Exception e)
        {
            System.err.println("Não foi possível conectar ao PostgreSQL: " + causaRaiz(e));
            System.err.println("Verifique se o banco está no ar e as credenciais (DB_URL, DB_USER, DB_PASSWORD).");
            return;
        }

        int opcao;
        do
        {
            exibirMenu();
            opcao = lerInt("Escolha uma opção: ");
            try
            {
                executar(opcao);
            }
            catch (IllegalArgumentException e)
            {
                System.out.println("⚠ " + e.getMessage());
            }
            catch (Exception e)
            {
                System.out.println("❌ Erro inesperado: " + causaRaiz(e));
            }
        }
        while (opcao != 0);

        JPAUtil.fechar();
        System.out.println("Até logo!");
    }

    private static void exibirMenu()
    {
        System.out.println("""
                ===== SISTEMA DE CONTROLE DE CURSOS =====
                 1 - Cadastrar aluno
                 2 - Listar alunos
                 3 - Buscar aluno por e-mail
                 4 - Cadastrar curso
                 5 - Listar cursos
                 6 - Buscar curso por nome (ou parte)
                 7 - Realizar matrícula
                 8 - Listar matrículas
                 9 - Relatório de engajamento (bônus)
                 0 - Sair
                =========================================""");
    }

    private static void executar(int opcao)
    {
        switch (opcao)
        {
            case 1 -> cadastrarAluno();
            case 2 -> imprimir(alunoService.listar(), "Nenhum aluno cadastrado.");
            case 3 -> buscarAlunoPorEmail();
            case 4 -> cadastrarCurso();
            case 5 -> imprimir(cursoService.listar(), "Nenhum curso cadastrado.");
            case 6 -> buscarCursoPorNome();
            case 7 -> realizarMatricula();
            case 8 -> imprimir(matriculaService.listar(), "Nenhuma matrícula realizada.");
            case 9 -> exibirRelatorio();
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void cadastrarAluno()
    {
        String nome = lerTexto("Nome: ");
        String email = lerTexto("E-mail: ");
        LocalDate nascimento = lerData("Data de nascimento (dd/MM/aaaa): ");
        Aluno aluno = alunoService.cadastrar(nome, email, nascimento);
        System.out.println("✔ Aluno cadastrado: " + aluno);
    }

    private static void buscarAlunoPorEmail()
    {
        String email = lerTexto("E-mail: ");
        alunoService.buscarPorEmail(email).ifPresentOrElse(
                a -> System.out.println(a),
                () -> System.out.println("Nenhum aluno encontrado com esse e-mail."));
    }

    private static void cadastrarCurso()
    {
        String nome = lerTexto("Nome do curso: ");
        String descricao = lerTexto("Descrição: ");
        int carga = lerInt("Carga horária (horas): ");
        Curso curso = cursoService.cadastrar(nome, descricao, carga);
        System.out.println("✔ Curso cadastrado: " + curso);
    }

    private static void buscarCursoPorNome()
    {
        String trecho = lerTexto("Nome (ou parte): ");
        imprimir(cursoService.buscarPorNome(trecho), "Nenhum curso encontrado.");
    }

    private static void realizarMatricula()
    {
        List<Aluno> alunos = alunoService.listar();
        List<Curso> cursos = cursoService.listar();
        if (alunos.isEmpty() || cursos.isEmpty())
        {
            System.out.println("É preciso ter ao menos um aluno e um curso cadastrados.");
            return;
        }

        System.out.println("--- Alunos ---");
        alunos.forEach(System.out::println);
        Long alunoId = (long) lerInt("ID do aluno: ");

        System.out.println("--- Cursos ---");
        cursos.forEach(System.out::println);
        Long cursoId = (long) lerInt("ID do curso: ");

        Matricula m = matriculaService.matricular(alunoId, cursoId);
        System.out.println("✔ Matrícula realizada: " + m);
    }

    private static void exibirRelatorio()
    {
        List<RelatorioEngajamento> linhas = matriculaService.relatorioEngajamento();
        if (linhas.isEmpty())
        {
            System.out.println("Nenhum curso cadastrado.");
            return;
        }
        System.out.printf("%n%-30s %-10s %-14s %-12s%n", "CURSO", "ALUNOS", "MÉDIA IDADE", "ÚLT. 30 DIAS");
        System.out.println("-".repeat(70));
        for (RelatorioEngajamento r : linhas)
        {
            System.out.printf("%-30s %-10d %-14.1f %-12d%n",
                    r.curso(), r.totalAlunos(), r.mediaIdade(), r.matriculasUltimos30Dias());
        }
    }

    private static <T> void imprimir(List<T> itens, String vazio)
    {
        if (itens.isEmpty())
        {
            System.out.println(vazio);
        }
        else
        {
            itens.forEach(System.out::println);
        }
    }

    private static String lerTexto(String prompt)
    {
        System.out.print(prompt);
        return in.nextLine();
    }

    private static int lerInt(String prompt)
    {
        while (true)
        {
            System.out.print(prompt);
            try
            {
                return Integer.parseInt(in.nextLine().trim());
            }
            catch (NumberFormatException e)
            {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static LocalDate lerData(String prompt)
    {
        while (true)
        {
            System.out.print(prompt);
            try
            {
                return LocalDate.parse(in.nextLine().trim(), FORMATO_DATA);
            }
            catch (DateTimeParseException e)
            {
                System.out.println("Data inválida. Use o formato dd/MM/aaaa.");
            }
        }
    }

    private static String causaRaiz(Throwable t)
    {
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage();
    }
}
