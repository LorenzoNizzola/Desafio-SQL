package br.com.escola.service;

import br.com.escola.model.Aluno;
import br.com.escola.repository.AlunoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class AlunoService
{
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final AlunoRepository repository = new AlunoRepository();

    public Aluno cadastrar(String nome, String email, LocalDate dataNascimento)
    {
        if (nome == null || nome.isBlank())
        {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (email == null || !EMAIL.matcher(email.trim()).matches())
        {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        if (dataNascimento == null || !dataNascimento.isBefore(LocalDate.now()))
        {
            throw new IllegalArgumentException("A data de nascimento deve estar no passado.");
        }
        if (repository.buscarPorEmail(email.trim()).isPresent())
        {
            throw new IllegalArgumentException("Já existe um aluno com este e-mail.");
        }

        return repository.salvar(new Aluno(nome.trim(), email.trim(), dataNascimento));
    }

    public List<Aluno> listar()
    {
        return repository.listar();
    }

    public Optional<Aluno> buscarPorEmail(String email)
    {
        return repository.buscarPorEmail(email.trim());
    }
}
