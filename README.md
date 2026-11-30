# Mago Compilador

RPG de console desenvolvido em Java para a disciplina IMD0040 - Linguagem de
Programação II. Aventureiros criam um personagem, exploram salas, enfrentam
monstros e chefes e avançam por andares. Mestres podem administrar usuários,
itens e monstros.

Alunos: Luis Fellipe Ricardo Lisbôa - 20250032270; Ícaro Alencar Tavares - 20250027921; Jeziel Honorato da Silva Soares - 20250040511; Guilherme Afonso Bezerra Damasceno - 20250026488

Link: [https://github.com/JezielHonorato/mago-compilador](https://github.com/JezielHonorato/mago-compilador)

## Requisitos

- JDK 21 ou superior.
- Execução a partir da raiz do repositório, pois os arquivos de dados são
  carregados do diretório `data/`.

## Compilar e executar

```sh
mkdir -p out
javac -d out $(find src excecao -name '*.java')
java -cp out aplicacao.Main
```

## Como funciona

### Contas e menus

- A aplicação cria a primeira conta de Mestre na inicialização quando ainda não
  existe nenhuma; depois disso, somente Mestres podem criar outras contas de
  Mestre e administrar os cadastros.
- É possível criar uma conta de Aventureiro e entrar com login e senha. Novas
  senhas precisam ter pelo menos oito caracteres; elas são armazenadas com
  PBKDF2, salt aleatório e comparação em tempo constante. Credenciais antigas
  em texto simples são convertidas para hash durante a inicialização.
- O menu de Mestre permite listar, adicionar e remover usuários, itens e
  monstros. Monstros também podem ser atualizados. Cada menu administrativo
  verifica a permissão do perfil antes de exibir ou executar operações.
- A criação de uma partida pede nome e classe: Guerreiro, Mago ou Ladino.
- Cada personagem começa com 25 ouros. Ao encerrar ou terminar uma partida,
  suas informações finais são registradas em `data/partidas.txt`. O progresso
  ativo da campanha ainda não é retomado após fechar o programa.

### Partidas

- Cada andar prepara sete salas e mostra três opções de cada vez. Ao concluir
  uma sala, ela desaparece e outra opção é revelada.
- Depois de concluir três salas, o personagem enfrenta automaticamente o
  chefe. Fugir do combate não consome a sala; o chefe fica aguardando uma nova
  tentativa. Só é possível avançar depois da vitória contra o chefe.
- As salas podem conter combate, loja, tesouro, descanso, um evento misterioso
  ou estar vazias. A sala misteriosa pode revelar combate, tesouro, descanso ou
  loja; o resultado é mantido se o personagem fugir e retornar à sala.
- O combate é por turnos: o personagem pode atacar, usar sua habilidade
  especial, consumir um item ou fugir.
- Vitórias concedem experiência e ouro. Tesouros concedem entre 20 e 50 ouros;
  os ganhos de combate e chefe crescem conforme o andar.
- Ao finalizar uma jornada, o sistema salva o nome da conta e do personagem,
  classe, nível, andar alcançado, atributos, itens, ouro, pontuação, resultado
  e datas da partida.
- Aventureiros podem consultar o ranking geral e o histórico das próprias
  jornadas. Mestres podem abrir relatórios por conta e por personagem.

### Personagens, itens e loja

- Cada classe possui atributos e habilidade especial próprios. Guerreiro pode
  usar espadas e machados, Mago usa cajados e Ladino usa adagas e arcos.
- O status, a tela de combate e a loja mostram nível, experiência para o
  próximo nível e o recurso especial atual da classe (fúria, mana ou combo).
  Vitórias informam a experiência recebida e avisam quando há evolução.
- `Criatura` define comportamento comum para `Personagem` e `Monstro`, com
  regras específicas de ataque e defesa; `Item` define o contrato implementado
  por armas, armaduras e poções.
- Itens incluem armas, armaduras e poções. Armas e armaduras podem exigir um
  nível mínimo para equipar.
- A loja mostra até três itens aleatórios compatíveis com a classe (três com o
  catálogo atual). Cada item tem preço em ouro; o limite de preço das ofertas
  aumenta conforme o andar, mas o valor de cada item continua sendo o definido
  no catálogo. A compra exige ouro suficiente e espaço no inventário.

## Persistência

Os dados são armazenados em arquivos de texto separados por `|`:

- `data/usuarios.txt`: contas de Aventureiros e Mestres.
- `data/item.txt`: armas, armaduras e poções disponíveis.
- `data/monstros.txt`: criaturas usadas nos combates e como base dos chefes.
- `data/partidas.txt`: registros finais das jornadas para ranking, histórico e
  relatórios.

As classes de persistência `ArquivoUsuarios`, `ArquivoItem`, `ArquivoMonstro`
e `ArquivoPartidas` usam a base genérica `Arquivo<T>`. Os arquivos são
carregados no início da aplicação; gravações usam arquivo temporário e
substituição atômica quando suportada. IDs e chaves únicas são validados, e
falhas de leitura, formato ou gravação interrompem a operação com erro
explícito, em vez de serem ignoradas.

## Estrutura do código

- `src/aplicacao`: inicialização (`Main`).
- `src/apresentacao`: console e menus de autenticação, administração e partida.
- `src/item`: itens, equipamentos, raridades e tipos de arma.
- `src/modelo`: criaturas, inventário, salas, partida e regras da loja;
  inclui `RegistroPartida`, usado pelo ranking, histórico e relatórios.
- `src/personagem`: personagem base e classes jogáveis.
- `src/persistencia`: leitura e gravação dos arquivos em `data/`.
- `src/usuario`: usuários, perfis, Aventureiro e Mestre.
- `excecao`: exceções específicas da aplicação.
- [Diagrama de classes](docs/diagrama-de-classes.md).

## Funcionalidades ainda pendentes

- Atualização de itens pelo menu de Mestre ainda não possui implementação
  funcional.
- Retomar uma campanha ativa após fechar o programa ainda não está disponível;
  apenas o registro final da jornada é persistido.

## Regras de negócio implementadas

1. Login não diferencia maiúsculas de minúsculas; senhas sim.
2. Logins são obrigatórios, limitados a 50 caracteres e únicos sem distinção
   de caixa.
3. Apenas Aventureiros iniciam partidas; somente Mestres acessam os menus
   administrativos.
4. Uma partida exige um Aventureiro e um personagem válidos.
5. Cada andar contém exatamente sete salas e oferece no máximo três escolhas
   simultâneas.
6. Uma sala é consumida apenas após sua conclusão; fugir permite tentar de novo.
7. O chefe só aparece depois de três salas concluídas.
8. A mudança de andar só ocorre após registrar a vitória sobre o chefe.
9. Ouro, experiência, energia, vida, ataque e defesa não aceitam valores
   inválidos ou negativos.
10. Inventários têm capacidade máxima de oito itens.
11. Armas só podem ser equipadas por classes compatíveis e respeitando o nível
    requerido.
12. Compras exigem oferta ativa, ouro suficiente e espaço no inventário.
13. Uma oferta da loja é compatível com a classe e limitada pelo preço máximo
    daquele andar.
14. Itens, criaturas e contas validam campos obrigatórios e valores de domínio.
15. Repositórios rejeitam IDs duplicados, chaves únicas repetidas e operações
    de atualização/remoção sobre IDs inexistentes.
16. A vida de uma criatura permanece entre zero e sua vida máxima; dano
    ambiental não pode matar.
17. A progressão de nível consome experiência, eleva atributos e restaura os
    recursos definidos pela classe.
18. Cada partida finalizada gera um único registro com pontuação calculada por
    andar alcançado, nível, ouro e quantidade de itens.
19. O ranking combina pontuação máxima, jornadas registradas e melhor andar.
20. O histórico mostra apenas as jornadas pertencentes à conta autenticada.
21. Relatórios do Mestre agrupam jornadas por conta e por personagem.
22. Pontuação, atributos e contadores registrados não podem ser negativos.

## Funcionalidades do sistema

Além do CRUD de cadastros, estão implementadas:

1. Autenticação com senha armazenada em hash e migração de credenciais antigas.
2. Autorização por perfil de Aventureiro ou Mestre.
3. Configuração da primeira conta de Mestre.
4. Criação de personagens nas classes Guerreiro, Mago e Ladino.
5. Geração de sete salas e escolha de até três salas por andar.
6. Resultado de sala misteriosa mantido ao retornar à mesma sala.
7. Combate por turnos e possibilidade de fugir.
8. Habilidades especiais com custos e regras por classe.
9. Uso de poções e gerenciamento de inventário limitado.
10. Recompensas de ouro e experiência por combate e tesouro.
11. Progressão de nível com aumento de atributos e recursos.
12. Loja aleatória com filtros de classe, limite de preço e validação de compra.
13. Combates contra chefes após três salas concluídas.
14. Avanço de andar condicionado à vitória contra o chefe.
15. Persistência de usuários, itens, monstros e registros de partidas.
16. Ranking de aventureiros baseado em pontuação e progresso.
17. Histórico pessoal das jornadas do aventureiro autenticado.
18. Relatórios do Mestre por conta e por personagem.
19. Atualização de estatísticas da conta após finalizar uma jornada.
20. Validação de estados da partida e rollback em caso de falha ao gravar um
    cadastro.

## Regras identificadas, mas ainda não implementadas

- Salvar e retomar campanhas com validação da versão dos dados e recuperação de
  partidas interrompidas.
- Permitir atualizar itens pelo menu de Mestre, com validação de compatibilidade
  com equipamentos que já estejam em uso.
- Adicionar recuperação de senha e política de expiração/rotação de credenciais.
- Evitar que vários processos editem simultaneamente os mesmos arquivos e
  sobrescrevam alterações recentes.

## Situações que podem impactar a aplicação

1. **Situação:** dois usuários iniciam o programa ao mesmo tempo e um compra o
   único item restante compatível enquanto o outro finaliza a mesma seleção de
   oferta na tela da loja.
   **Problema:** `Loja.comprar()` verifica ouro suficiente e espaço no
   `Inventario` na instância carregada, mas duas instâncias podem validar uma
   oferta antes que `ArquivoItem` registre ou atualize o catálogo.
   **Impacto:** o mesmo catálogo pode ser interpretado de forma diferente,
   permitindo compras duplicadas ou uma oferta indisponível depois que o
   personagem já confirmou a escolha.
   **Mitigação:** adicionar versão ao registro de item e uma operação de
   reserva/compra atômica. A segunda confirmação deve ser recusada com uma
   exceção personalizada, como `ItemIndisponivelException`.
   **Classes:** `Loja`, `MenuLoja`, `Personagem`, `Inventario`, `Item`,
   `ArquivoItem`.

2. **Situação:** um aventureiro vence o chefe e, imediatamente após a
   mensagem de vitória, pressiona duas vezes a opção de avançar ou um cliente
   tenta repetir a finalização da partida.
   **Problema:** `MenuPartida` cria `RegistroPartida` e `Partida.avancarAndar()`
   muda o estado; sem identificação única da transição, uma repetição pode
   registrar a jornada duas vezes ou executar o avanço em uma referência antiga.
   **Impacto:** o ranking recebe pontuação duplicada, o histórico mostra uma
   jornada repetida e a quantidade de partidas da conta fica inconsistente.
   **Mitigação:** atribuir um identificador único à jornada e marcar uma
   transição de `CHEFE_DERROTADO` para `ESCOLHENDO_SALAS` apenas uma vez.
   Gravações duplicadas devem ser ignoradas ou rejeitadas por
   `EstadoIlegalException`, mantida em `ArquivoPartidas`.
   **Classes:** `MenuPartida`, `Partida`, `Estado`, `RegistroPartida`,
   `ArquivoPartidas`, `Aventureiro`.

3. **Situação:** o jogador está no andar 4, com três salas concluídas e o chefe
   aguardando combate, quando o processo é fechado abruptamente.
   **Problema:** `Personagem`, `Inventario`, `Sala`, `ouro` e `estado` ficam
   apenas em memória dentro de `Partida`; ao iniciar o programa novamente, esses
   dados não são carregados.
   **Impacto:** toda a campanha ativa é perdida e o jogador precisa começar
   uma nova jornada, embora o evento seja temporário.
   **Mitigação:** persistir uma cópia versionada da campanha antes e depois de
   cada sala, respeitando as transições de `Estado`; ao iniciar, validar a
   versão e restaurar apenas campanhas coerentes. Uma campanha corrompida deve
   gerar `EstadoIlegalException`.
   **Classes:** `Partida`, `Estado`, `Personagem`, `Inventario`, `Sala`,
   `MenuPartida`.

4. **Situação:** dois Mestres usam menus administrativos e um tenta atualizar
   um monstro enquanto o outro o remove do mesmo catálogo.
   **Problema:** `MenuMonstro` obtém o `Monstro` por `ArquivoMonstro.buscar()`,
   mas não guarda a versão usada na edição; `atualizar()` e `remover()` podem
   ser executados sobre estados diferentes da mesma entidade.
   **Impacto:** o Mestre pode receber sucesso ao salvar um registro removido,
   ou uma alteração antiga pode sobrescrever atributos e o tipo de chefe.
   **Mitigação:** incluir uma versão/identificador de revisão em `Monstro`;
   `ArquivoMonstro.atualizar()` deve comparar o valor esperado antes da
   substituição e lançar `ConflitoPersistenciaException` na revisão
   desatualizada. A operação pode ser repetida após recarregar o registro.
   **Classes:** `MenuMonstro`, `Monstro`, `Criatura`, `ArquivoMonstro`,
   `Arquivo<T>`.

5. **Situação:** o arquivo `usuarios.txt` é alterado manualmente para conter
   um usuário de Aventureiro com credencial vazia ou com um hash PBKDF2 incompleto.
   **Problema:** `ArquivoUsuarios.desserializar()` cria o usuário, mas dados
   inválidos não devem permitir que `Usuario.logar()` tente interpretar uma
   credencial malformada em tempo de uso.
   **Impacto:** o programa pode iniciar sem explicar o erro, impedir logins válidos
   ou aceitar uma senha de um registro legado de forma inconsistente.
   **Mitigação:** validar o perfil, o login, o formato da credencial e o número
   de campos durante `ArquivoUsuarios.carregarArquivo()`. Em caso de falha,
   interromper o carregamento com uma exceção específica, como
   `CredencialInvalidaException`, antes de mostrar o menu principal.
   **Classes:** `ArquivoUsuarios`, `Usuario`, `Aventureiro`, `Mestre`,
   `Arquivo<T>`, `Menu`.
