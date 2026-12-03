# Duelo Pokémon

Projeto Java 25 com Swing, Spring JDBC e MySQL. Abra o `pom.xml` como projeto Maven no IntelliJ.

## Como executar

1. Inicie o MySQL. Para preparar um banco novo, execute os scripts em ordem pelo MySQL Workbench ou pelo terminal a partir da pasta do projeto. Se você já usou a versão anterior, execute apenas `sql/03-golpes-por-nivel.sql` para adicionar o aprendizado por nível.

   ```sh
   mysql -u root -p < sql/01-criar-banco.sql
   mysql -u root -p < sql/02-inserir-dados.sql
   mysql -u root -p < sql/03-golpes-por-nivel.sql
   ```

2. Na configuração de execução do IntelliJ, informe as variáveis que forem diferentes da sua instalação:

   | Variável | Valor padrão |
   | --- | --- |
   | `POKEMON_DB_URL` | `jdbc:mysql://localhost:3306/pokemon` |
   | `POKEMON_DB_USUARIO` | usuário definido em `ConexaoBd.java` |
   | `POKEMON_DB_SENHA` | vazia |

3. Execute `org.example.Main`. Clique em **Criar conta** e depois em **Entrar**. Adicione seis Pokémon diferentes pelo nome e clique em **Batalhar**. Você pode digitar `Nidoran-f` e `Nidoran-m` para escolher as duas espécies.
