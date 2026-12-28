# Better Fabric

Uma API fluente para registrar itens e blocos no Fabric e gerar os JSON de recursos
com o datagen. O registro do objeto acontece no carregamento do mod; os arquivos
JSON são gravados por `runDatagen` em `src/main/generated`, nunca dentro do JAR em
tempo de execução.

## Registrar conteúdo

Declare o conteúdo em `ModContent` e mantenha o registro no método
`ModContent.register()`. Esse método é chamado tanto pelo inicializador do mod
quanto pelo datagen. Os exemplos incluídos (`example_item` e `example_block`)
demonstram o fluxo e podem ser substituídos.

```java
import com.betterfabric.api.Block;
import com.betterfabric.api.CreativeTab;
import com.betterfabric.api.Item;
import com.betterfabric.api.ToolType;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

public static final Item RUBY =
        new Item("ruby")
                .maxCount(16)
                .rarity(Rarity.RARE)
                .register();

public static final Item APPLE =
        new Item("apple")
                .food(4, 0.3f)
                .register();

public static final Item CUSTOM_COAL =
        new Item("custom_coal")
                .fuel(1600)
                .register();

public static final Item RUBY_PICKAXE =
        new Item("ruby_pickaxe")
                .tool(ToolType.PICKAXE, ToolMaterial.IRON, 1.0f, -2.8f)
                .register();

public static final Block RUBY_BLOCK =
        new Block("ruby_block")
                .strength(5.0f, 6.0f)
                .requiresTool()
                .register();

public static final CreativeTab MOD_TAB =
        new CreativeTab("ruby")
                .title("Ruby")
                .icon(RUBY)
                .add(RUBY)
                .add(RUBY_PICKAXE)
                .add(RUBY_BLOCK)
                .register();
```

O namespace padrão é o `MOD_ID` definido no inicializador do projeto. Para
registrar em outro namespace, use `new Item("namespace", "nome")` ou
`new Block("namespace", "nome")`.

## Texturas

O nome cria a textura padrão esperada:

* Item `ruby`: `src/main/resources/assets/<namespace>/textures/item/ruby.png`
* Bloco `ruby_block`: `src/main/resources/assets/<namespace>/textures/block/ruby_block.png`

Coloque os PNGs nesses caminhos. Também é possível escolher qualquer textura
existente com `.texture("namespace:item/arquivo")` ou
`.texture("namespace:block/arquivo")`. O método não cria imagens: ele gera os
JSON que apontam para elas.

## Propriedades

### Item

* `.texture("namespace:item/nome")`: define a textura.
* `.maxCount(1..99)`: define o tamanho máximo do stack.
* `.durability(valor)`: define a durabilidade e força stack máximo de 1.
* `.fireproof()`: torna o item resistente ao fogo.
* `.rarity(Rarity.COMMON)`: define a raridade; use `UNCOMMON`, `RARE` ou `EPIC`
  para as outras opções.
* `.food(nutrition, saturation)`: torna o item comestível e configura a fome
  restaurada e o modificador de saturação.
* `.alwaysEdible()`: permite comer mesmo com a barra de fome cheia.
* `.consumeSeconds(segundos)`: configura o tempo para consumir um alimento.
* `.drinkAnimation()`: usa a animação de bebida em vez da de comida.
* `.fuel(ticks)`: torna o item combustível de fornalha pelo número de ticks
  informado (carvão padrão: `1600` ticks).
* `.tool(tipo, material, dano, velocidade)`: define ferramenta, durabilidade e
  modelo `handheld`. `ToolType` aceita `PICKAXE`, `AXE`, `SHOVEL`, `HOE` e `SWORD`;
  use materiais como `ToolMaterial.IRON` e `ToolMaterial.DIAMOND`.
* `.modelParent("namespace:modelo")`: sobrescreve o parent automático do modelo.
* `.resource("caminho/sem-json", json)`: substitui ou adiciona um recurso JSON
  personalizado no namespace do objeto.

`register()` retorna o próprio `com.betterfabric.api.Item`, não o tipo longo do
Minecraft. Para passar o item registrado a uma API vanilla que exija a instância
do Minecraft, use `RUBY.get()`.

### Bloco

* `.texture("namespace:block/nome")`: define a textura de todas as faces.
* `.strength(dureza, resistência)`: define dureza e resistência a explosões.
* `.requiresTool()`: exige ferramenta correta para obter drops.
* `.resource("caminho/sem-json", json)`: substitui ou adiciona um recurso JSON
  personalizado no namespace do objeto. Por exemplo, use
  `.resource("blockstates/ruby_block", "{\"variants\":{...}}")` para personalizar
  o blockstate gerado.
* `.lootTableJson(json)`: substitui o loot table padrão que faz o bloco dropar a si
  mesmo.

`register()` retorna o próprio `com.betterfabric.api.Block`. Use `RUBY_BLOCK.get()`
para acessar o bloco vanilla, ou `RUBY_BLOCK.item()` para o item correspondente.

### Abas criativas

Crie uma aba com `new CreativeTab("id")`, defina `.title("Nome")`, selecione um
ícone com `.icon(item)` ou `.icon(bloco)`, adicione conteúdo usando `.add(item)`
ou `.add(bloco)` e finalize com `.register()`. `register()` retorna o próprio
`CreativeTab`; use `.get()` para obter o `CreativeModeTab` vanilla. A tradução
`itemGroup.<namespace>.<id>` em `en_us` é gerada automaticamente.

Os caminhos de `.resource` são relativos a `assets/<namespace>/` e não incluem
`.json`. Os JSONs personalizados devem ser válidos.

## Datagen customizado

`DataGen` registra JSON arbitrário para ser gravado na próxima execução do datagen.
Os caminhos são relativos à raiz do namespace e não incluem `.json`:

```java
import com.betterfabric.api.DataGen;

DataGen.asset("meu_mod", "models/item/custom",
        "{\"parent\":\"minecraft:item/generated\"}");
DataGen.data("meu_mod", "loot_table/blocks/ruby_block",
        "{\"type\":\"minecraft:block\",\"pools\":[]}");
DataGen.language("meu_mod", "pt_br", "item.meu_mod.ruby", "Rubi");
```

Também existem as variantes `DataGen.asset("namespace:caminho", json)` e
`DataGen.data("namespace:caminho", json)`. Cada caminho é único dentro de `assets`
ou `data`; cadastrar novamente o mesmo caminho substitui o JSON anterior. Use
essa API para personalizar ou adicionar modelos, blockstates, loot tables,
receitas, tags, advancements, estruturas e outros JSONs. O conteúdo é validado ao
cadastrar.

## Gerar os JSONs

Execute:

```sh
./gradlew runDatagen
```

No Windows:

```bat
gradlew.bat runDatagen
```

O datagen gera automaticamente o modelo de item (com parent `handheld` para
ferramentas) e a definição de item para cada item; para blocos, gera também o
modelo do bloco, blockstate, definição de item, modelo do item e loot table.
Recursos são gravados em
`src/main/generated/assets/` e os loot tables em `src/main/generated/data/`. O
diretório gerado já está configurado como recurso do projeto e será incluído no build.
