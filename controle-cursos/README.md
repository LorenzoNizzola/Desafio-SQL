# Sistema de Controle de Cursos

## Configuração do banco de dados

O arquivo `src/main/resources/META-INF/persistence.xml` **não contém as credenciais**. Antes de rodar, cada pessoa precisa preencher os dados do **seu próprio** PostgreSQL.

1. Crie um database vazio no seu PostgreSQL (pelo pgAdmin ou pelo `psql`). Exemplo:
   ```sql
   CREATE DATABASE escola_cursos;
   ```
   Se o nome tiver hífen, use aspas: `CREATE DATABASE "meu-banco";`.

2. Abra `src/main/resources/META-INF/persistence.xml` e preencha as propriedades:

   | Propriedade | O que colocar | Exemplo |
   |---|---|---|
   | `jakarta.persistence.jdbc.url` | `jdbc:postgresql://HOST:PORTA/NOME_DO_BANCO` | `jdbc:postgresql://localhost:5432/escola_cursos` |
   | `jakarta.persistence.jdbc.user` | usuário do seu PostgreSQL | `postgres` |
   | `jakarta.persistence.jdbc.password` | senha do seu PostgreSQL | *(a senha definida na sua instalação)* |

   A porta padrão do PostgreSQL é `5432`, mas pode ser outra na sua instalação.

### Alternativa: variáveis de ambiente

Em vez de editar o arquivo, é possível definir as variáveis abaixo, que têm prioridade sobre o `persistence.xml`:

- `DB_URL` (exemplo: `jdbc:postgresql://localhost:5432/escola_cursos`)
- `DB_USER`
- `DB_PASSWORD`

Na IDE, elas podem ser definidas em *Run Configurations* → *Environment variables*.

## Estrutura

- `model/`: entidades JPA (`Aluno`, `Curso`, `Matricula`) e o record do relatório
- `repository/`: acesso a dados com `EntityManager` e JPQL
- `service/`: regras de negócio e validações (e-mail único, matrícula duplicada etc.)
- `util/JPAUtil`: criação do `EntityManagerFactory`
- `Main`: menu de console com `Scanner`

## Modelagem

`Aluno` 1 ── N `Matricula` N ── 1 `Curso`. A relação N:N é resolvida pela entidade `Matricula`, com restrição `UNIQUE (aluno_id, curso_id)` para impedir matrícula duplicada.
