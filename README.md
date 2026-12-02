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

## Regras do duelo

- Os dois times começam com HP cheio e duas poções que recuperam até 60 HP. Gastar uma poção ou fazer uma troca voluntária usa o turno. O adversário tenta se curar quando tem menos de 30% do HP.
- Cada Pokémon recebe até quatro golpes distintos que sua espécie aprende por nível até o 60. Entre os efeitos implementados, o jogo prioriza os golpes de dano mais recentes e completa as vagas com golpes de apoio. Um golpe que também existe como TM continua elegível se a espécie o aprender por nível. Espécies com listas naturais mais curtas, como Magikarp, têm menos golpes aprendidos.
- A velocidade define quem ataca primeiro. A precisão determina se o ataque acerta. A fórmula de dano comum usa ataque e defesa físicos ou especiais, vantagens de tipo e um bônus de 1,5× para golpear com o próprio tipo. Golpes como Night Shade causam dano fixo. Os golpes de cura recuperam até metade do HP e podem curar até cinco vezes por Pokémon durante a batalha.
- O adversário sorteia sua ação entre os golpes disponíveis quando vai atacar. Struggle aparece como opção de emergência quando o Pokémon não tem um golpe de dano aplicável ao adversário. Os golpes aprendidos continuam visíveis.
- Quando um Pokémon desmaia, o time escolhe um substituto. A partida termina quando um time fica sem Pokémon aptos. O programa guarda o resultado e usa o histórico para calcular o placar do perfil.

O SQL inclui os 151 Pokémon de Kanto e os 354 movimentos de FireRed/LeafGreen. Os atributos do nível 60 foram calculados com IV 15, EV 0 e natureza neutra. [Dados de atributos e potência](https://github.com/pret/pokefirered/tree/master/src/data) · [Dados de aprendizado e tipos](https://github.com/PokeAPI/pokeapi/tree/master/data/v2/csv)

## Imagens da arena

Os PNGs em `src/main/resources/sprites` são incluídos no aplicativo pelo Maven. As imagens usam o número da Pokédex Nacional com três dígitos. Por exemplo, `025.png` é a imagem frontal do Pikachu e `025-costas.png` é a imagem usada do lado do jogador. Quando só existe a imagem frontal, ela é usada nos dois lados.

Para usar imagens personalizadas, defina `POKEMON_SPRITES_DIR` na configuração de execução ou use uma pasta `sprites` no diretório de trabalho. A arena procura as imagens nessa pasta primeiro e usa os PNGs incluídos no aplicativo para as espécies sem imagem personalizada.
