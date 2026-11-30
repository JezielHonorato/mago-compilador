# Mago Compilador

RPG de console desenvolvido em Java para a disciplina IMD0040 - Linguagem de
Programação II. Aventureiros criam um personagem, exploram salas, enfrentam
monstros e chefes e avançam por andares. Mestres podem administrar usuários,
itens e monstros.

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

1. **Situação:** duas instâncias gravam o mesmo arquivo via `Arquivo<T>`.
   **Problema:** a substituição atômica evita arquivos parcialmente escritos,
   mas não serializa gravações concorrentes.
   **Impacto:** uma alteração pode sobrescrever outra e perder dados.
   **Mitigação:** manter uma única instância ativa ou migrar a persistência para
   banco de dados com transações e controle de concorrência.
2. **Situação:** o processo termina durante uma campanha gerenciada por
   `Partida`.
   **Problema:** personagem, salas e recursos existem somente em memória.
   **Impacto:** o jogador perde o progresso daquela campanha.
   **Mitigação:** implementar salvamento versionado da campanha e validar as
   transições de estado ao restaurá-la.
3. **Situação:** `Loja` recebe um catálogo pequeno ou sem itens compatíveis e
   dentro do limite de preço.
   **Problema:** não há três ofertas elegíveis para sortear.
   **Impacto:** a loja apresenta menos de três itens ou pode ficar vazia.
   **Mitigação:** validar a quantidade mínima de itens por classe e raridade ao
   publicar um catálogo, mantendo uma alternativa de reposição.
4. **Situação:** `MenuPartida` usa os atributos dos registros de `Monstro` como
   base para escalar encontros e chefes.
   **Problema:** um cadastro extremo pode produzir combates desbalanceados.
   **Impacto:** encontros podem ficar triviais ou impossíveis conforme o andar.
   **Mitigação:** definir limites de atributos e testar a curva de dificuldade
   antes de publicar alterações no catálogo.
5. **Situação:** o arquivo de usuários gerenciado por `ArquivoUsuarios` é
   copiado ou exposto.
   **Problema:** hashes PBKDF2 dificultam, mas não impedem, ataques offline.
   **Impacto:** uma senha fraca pode ser descoberta e usada para acessar a
   conta.
   **Mitigação:** restringir permissões do arquivo, exigir senhas fortes e
   preferir um serviço de identidade quando o sistema for disponibilizado em
   ambiente compartilhado.
