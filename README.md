# Player Health Bar (Forge 1.8.9, client-side)

## Compilar pelo GitHub
1. Crie um repositorio e envie o CONTEUDO desta pasta (build.gradle.kts deve ficar na raiz).
2. Confira se `.github/workflows/build.yml` foi enviado (pastas ocultas as vezes ficam de fora no upload pelo site; use "Add file > Create new file" e digite o caminho).
3. Abra Actions > Build > execucao concluida > Artifacts > PlayerHealthBar-jar.
4. Extraia o zip e coloque `PlayerHealthBar-1.0.0.jar` em `.minecraft/mods`.

Local: `./gradlew build` (Gradle roda em JDK 17; o mod compila com JDK 8). Saida em `build/libs`.

## Build
Usa Essential (Architectury) Loom no lugar do ForgeGradle 2.1, que depende de Gradle antigo e
costuma falhar hoje. O JAR gerado e um mod Forge 1.8.9 normal.

## Configuracoes
Mods > Player Health Bar > Config, ou `config/playerhealthbar.cfg`.

## Quando a barra aparece
- Voce atacou o jogador E o cliente viu o dano nele em ate 1,5 s.
- Voce levou dano E aquele jogador deu um golpe mirando em voce, a ate 6 blocos, com ate 300 ms de diferenca.

## Limitacoes
- Se a entidade ficar no maximo, o mod usa a vida do placar (abaixo do nome ou Tab), quando o servidor a publica.
  Sem isso, apos 3 golpes sem mudanca, mostra "HP ?".
- O cliente nao recebe quem causou seu dano. O caso acima e uma correlacao: se outro dano (queda, fogo)
  coincidir com um golpe mirado em voce, a barra pode ativar.
- Arco, snowball, vara de pesca e pocoes nao ativam o combate (alvo/autor nao sao confirmados).
- Se outra pessoa bater no alvo logo apos seu ataque sem dano, o dano dela pode confirmar o seu.
- A vida exibida e a que o servidor envia. Alguns servidores enviam valores falsos ou fixos; o mod nao
  tem como detectar isso. Valores impossiveis (negativos, NaN, acima do maximo) ocultam a barra.
- Coracoes de absorcao nao sao somados.
- Aliados = mesmo time do scoreboard (ocultar e opcional, desligado por padrao).
- Para diagnosticar, ative `debug` no config: ao atacar, o chat mostra os dados do alvo.
- OptiFine: sem integracao especial; teste com shaders, pois podem alterar as cores.
- Confira as regras do servidor: alguns proibem mods de HP.
