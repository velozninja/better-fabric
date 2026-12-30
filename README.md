# Better Fabric

Uma API fluente para registrar itens, blocos, mobs, biomas e estruturas no Fabric e gerar os JSON de recursos
com o datagen. O registro do objeto acontece no carregamento do mod; os arquivos
JSON são gravados por `runDatagen` em `src/main/generated`, nunca dentro do JAR em
tempo de execução.

## Adicionar como dependência

Depois que a versão for publicada no Maven Central, adicione o repositório e a
dependência ao `build.gradle` do seu mod Fabric:

```groovy
repositories {
    mavenCentral()
}

dependencies {
    modImplementation "com.betterfabric:better-fabric:1.0.0"
}
```

Se estiver usando `build.gradle.kts`, use a sintaxe Kotlin:

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    modImplementation("com.betterfabric:better-fabric:1.0.0")
}
```

Substitua `1.0.0` pela versão desejada publicada no Maven Central e sincronize
o Gradle. Use a dependência no projeto Fabric Loom do seu mod; chamadas de
datagen devem ser feitas no entrypoint `fabric-datagen`.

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

### Mobs

Crie uma subclasse de `net.minecraft.world.entity.Mob` (ou uma de suas subclasses),
forneça uma fábrica e os atributos padrão da entidade, e registre com `Mob`:

```java
public static final Mob RUBY_GOLEM =
        new Mob("ruby_golem", RubyGolem::new)
                .category(MobCategory.MONSTER)
                .dimensions(1.0f, 2.0f)
                .attributes(RubyGolem.createAttributes())
                .fireImmune()
                .register();
```

`RubyGolem` precisa ter um construtor compatível com
`(EntityType<RubyGolem>, Level)` e um método `createAttributes()` que retorne
`Mob.createMobAttributes()` com os atributos necessários à entidade (sem chamar
`build()`).
`MobCategory` padrão é `CREATURE`; dimensões padrão são `0.6 × 1.8`.
`.clientTrackingRange(chunks)` e `.updateInterval(ticks)` ajustam a sincronização.
`register()` retorna o próprio `Mob`; use `RUBY_GOLEM.get()` para acessar o
`EntityType` registrado. Registre separadamente o renderer no
inicializador client-side para que a entidade seja renderizada no jogo.

### Biomas

Biomas são definidos como recursos de worldgen e escritos pelo datagen. Configure
clima e efeitos sem escrever JSON. Spawns, custos, carvers e features também têm
métodos próprios:

```java
import com.betterfabric.api.Biome;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.GenerationStep;

public static final ResourceKey<net.minecraft.world.level.biome.Biome> RUBY_GROVE =
        new Biome("ruby_grove")
                .climate(0.8f, 0.4f)
                .waterColor("#3F76E4")
                .grassColor("#78A832")
                .foliageColor("#59A839")
                .skyColor("#78A7FF")
                .waterFogColor("#3F76E4")
                .backgroundMusic("minecraft:music.overworld.forest", 12000, 24000)
                .spawn(MobCategory.CREATURE, "minecraft:sheep", 12, 2, 4)
                .spawnCost("minecraft:sheep", 0.12, 1.0)
                .carver("minecraft:cave")
                .feature(GenerationStep.Decoration.VEGETAL_DECORATION, "minecraft:trees_plains")
                .surfaceBlock("minecraft:podzol")
                .register();
```

`temperatureModifier(Biome.TemperatureModifier.FROZEN)` altera o comportamento
da temperatura. `effects(int, int, int, int)` define fog, água, água submersa e
céu; as cores podem ser configuradas separadamente por `waterColor`,
`foliageColor`, `dryFoliageColor`, `grassColor`, `skyColor`, `fogColor` e
`waterFogColor`. Também há `grassColorModifier("swamp")`,
`waterFogEndDistance`, `backgroundMusic`, `musicVolume`,
`creatureSpawnProbability`, `pillagerPatrols`, `snowGolemMelts` e
`increasedFireBurnout`.
Todos os setters de cor aceitam também `String` hexadecimal com seis dígitos,
com ou sem `#`, por exemplo `.grassColor("#78A832")` ou `.effects("#C0D8FF",
"#3F76E4", "#123456", "#78A7FF")`. Valores inválidos são rejeitados.

`spawn(category, entityId, weight, min, max)` aceita IDs de entidades; há uma
variante que recebe `EntityType<?>`. `spawnCost` configura custos de spawn.
`feature(step, placedFeatureId)` posiciona uma placed feature na etapa de
decoração escolhida e `carver(id)` adiciona um world carver.
Para adicionar manchas de blocos na superfície e em áreas especiais sem
escrever JSON, configure os blocos opcionais no builder:

```java
new Biome("ruby_grove")
        .surfaceBlock("meu_mod:ruby_soil")
        .riverMarginBlock("meu_mod:ruby_mud")
        .riverBottomBlock("meu_mod:ruby_gravel")
        .caveFloorBlock("meu_mod:ruby_stone")
        .caveCeilingBlock("meu_mod:ruby_crystal")
        .register();
```

`.surfaceBlock(bloco)` e os métodos de margem/fundo usam a tag `minecraft:dirt`
por padrão, duas tentativas por chunk e raio 2–5. As variantes com parâmetros
aceitam `(bloco, tagAlvo, tentativas, raioMin, raioMax)`. A margem usa o filtro
de profundidade de água rasa (`max_water_depth = 1`), então cobre bordas e água
muito rasa — não distingue especificamente rios de lagos ou costas. O fundo do
rio procura a superfície submersa com `OCEAN_FLOOR_WG` e exige água. As opções
de caverna procuram superfícies sólidas subterrâneas até 12 blocos de distância;
por padrão, o chão substitui `minecraft:stone` e o teto também substitui
`minecraft:stone`. Customize a tag-alvo usando os overloads com parâmetros.

Todos geram configured/placed features próprios do bioma e os adicionam à
geração do bioma. `surfaceDisk(id, bloco, tagAlvo, tentativas, raioMin, raioMax)`
continua disponível para criar discos personalizados na superfície. Essas
features criam manchas; não trocam uniformemente cada bloco da superfície.
`ambientSounds(json)`, `ambientParticles(json)` e
`attribute(id, json)` cobrem configurações avançadas. Os métodos `*Json`
continuam disponíveis para substituir listas e seções completas. `register()`
retorna o `ResourceKey` do bioma. Isso cria a definição, mas não adiciona o
bioma automaticamente à geração de uma dimensão existente.

Para definir o bloco superior e as camadas do terreno de forma consistente em
toda a área do bioma, é necessário configurar uma surface rule no `surface_rule`
do noise settings usado pela dimensão. Isso não é uma propriedade do JSON do
bioma; uma disk feature como `surfaceDisk` cria manchas durante a decoração,
não substitui essa regra global.

### Estruturas

Estruturas também são recursos de worldgen. Os métodos fluentes cuidam das
configurações comuns e do posicionamento; `option` e `optionsJson` permitem
passar opções específicas de qualquer tipo:

```java
import com.betterfabric.api.Structure;

public static final Structure RUBY_CACHE =
        new Structure("ruby_cache")
                .jigsaw("minecraft:ruby_cache/start", 5, 80, "WORLD_SURFACE_WG")
                .biomes("minecraft:plains", "minecraft:forest")
                .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                .terrainAdaptation(TerrainAdjustment.BEARD_THIN)
                .startHeight(0)
                .useExpansionHack()
                .randomSpread(32, 8, 123456789)
                .register();
```

`.biomes(...)` gera `tags/worldgen/biome/has_structure/<id>.json` e define
automaticamente a referência da tag no JSON da estrutura. `jigsaw(...)` preenche
as opções comuns de estruturas jigsaw; para outros tipos use `type(id)`,
`option(key, json)` ou `optionsJson(json)`. `spawnOverride(...)` define spawns
especiais dentro da estrutura. `.randomSpread(spacing, separation, salt)` e
`.concentricRings(count, distance, spread)` criam um structure set simples;
também é possível fornecer placement por JSON com `.structureSet(weight, json)`.
Sem placement, a estrutura não é distribuída naturalmente.

Para compartilhar um structure set entre várias estruturas com pesos, use
`StructureSet`:

```java
new StructureSet("ruby_sites")
        .add(RUBY_CACHE, 3)
        .add(ANOTHER_RUIN, 1)
        .randomSpread(32, 8, 123456789)
        .register();
```

`.settingsJson(json)` continua disponível como atalho para migrar configurações
completas existentes. `register()` gera os arquivos de worldgen pelo datagen e
retorna o `ResourceKey` correspondente; não registra dinamicamente conteúdo no
mundo já carregado.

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
