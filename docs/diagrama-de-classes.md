# Diagrama de Classes UML

O diagrama representa todas as classes e enums implementados em `src/` e
`excecao/`, além das hierarquias, associações, multiplicidades e dependências
dos fluxos de autenticação, partida, loja, persistência, ranking e relatórios.

```mermaid
classDiagram
    direction LR

    class Entidade {
        <<abstract>>
        -int id
        +getId() int
        +setId(int)
    }

    class Criatura {
        <<abstract>>
        -String nome
        -int vidaMaxima
        -int vida
        -int ataque
        -int defesa
        +estaVivo() boolean
        +receberAtaque(int) int
        +curar(int) int
        +calcularAtaque()* int
        +calcularDefesa()* int
    }

    class Personagem {
        <<abstract>>
        -int nivel
        -int experiencia
        -int ouro
        -int energia
        -int energiaMaxima
        -Inventario inventario
        -Arma armaEquipada
        -Armadura armaduraEquipada
        +atacar(Criatura) int
        +ganharExperiencia(int)
        +equipar(Arma) boolean
        +equipar(Armadura) boolean
        +usarItem(Item) String
        +statusPoder()* String
    }

    class Guerreiro {
        -int furia
        -int furiaMaxima
        +nomeHabilidadeEspecial() String
    }

    class Mago {
        -int mana
        -int manaMaxima
        +nomeHabilidadeEspecial() String
    }

    class Ladino {
        -int combo
        -int comboMaximo
        +nomeHabilidadeEspecial() String
    }

    class Monstro {
        -boolean chefe
        +isChefe() boolean
        +setChefe(boolean)
    }

    class TipoPersonagem {
        <<enumeration>>
        GUERREIRO
        MAGO
        LADINO
        -String nome
        -Set~TipoArma~ tipos
        +getNome() String
        +getTipos() Set~TipoArma~
    }

    class Inventario {
        -int CAPACIDADE = 8
        -List~Item~ itens
        +adicionarItem(Item) String
        +removerItem(Item) String
        +getItens() List~Item~
    }

    class Sala {
        -TipoSala tipo
        -TipoSala tipoRevelado
        +getTipo() TipoSala
        +revelarTipo() TipoSala
    }

    class TipoSala {
        <<enumeration>>
        COMBATE
        CHEFE
        LOJA
        DESCANSO
        TESOURO
        MISTERIOSA
        VAZIA
    }

    class Partida {
        -Aventureiro jogador
        -Personagem personagem
        -LocalDateTime inicio
        -List~Sala~ salasDisponiveis
        -List~Sala~ salasPendentes
        -Sala salaAtual
        -int andar
        -int ouro
        -int salasEscolhidas
        -Estado estado
        +prepararAndar()
        +concluirSala()
        +cancelarSala()
        +registrarVitoriaChefe()
        +avancarAndar()
        +encerrar()
    }

    class Estado {
        <<enumeration>>
        ESCOLHENDO_SALAS
        AGUARDANDO_CHEFE
        CHEFE_DERROTADO
        ENCERRADA
    }

    class Loja {
        -Personagem personagem
        -List~Item~ ofertas
        +getOfertas() List~Item~
        +comprar(Item) ResultadoCompra
    }

    class ResultadoCompra {
        <<enumeration>>
        COMPRADO
        OURO_INSUFICIENTE
        INVENTARIO_CHEIO
    }

    class RegistroPartida {
        -int aventureiroId
        -String aventureiroLogin
        -String nomePersonagem
        -String classePersonagem
        -int nivel
        -int andarAlcancado
        -int vidaFinal
        -int vidaMaxima
        -int ataque
        -int defesa
        -int quantidadeItens
        -int ouro
        -int pontuacao
        -String resultado
        -String dataHoraInicio
        -String dataHoraFim
        +criarDePartida(Partida, String)$ RegistroPartida
        +calcularPontuacao(int, int, int, int)$ int
    }

    class Item {
        <<abstract>>
        -String nome
        -int valor
        -Raridade raridade
        +usar(Personagem)* String
        +descricao()* String
    }

    class Arma {
        -TipoArma tipoArma
        -int dano
        -int nivelRequerido
        +usar(Personagem) String
    }

    class Armadura {
        -int defesa
        -int nivelRequerido
        +usar(Personagem) String
    }

    class Pocao {
        -int cura
        +usar(Personagem) String
    }

    class Raridade {
        <<enumeration>>
        COMUM
        RARO
        EPICO
        LENDARIO
        -int poderMaximo
        -int valorMinimo
    }

    class TipoArma {
        <<enumeration>>
        ESPADA
        MACHADO
        CAJADO
        ADAGA
        ARCO
    }

    class Usuario {
        <<abstract>>
        -String login
        -String credencial
        +logar(String, String) boolean
        +migrarCredencialLegada() boolean
        +getPerfil()* Perfil
    }

    class Aventureiro {
        -int pontuacaMaxima
        -int partidasJogadas
        +atualizarEstatisticas(int)
        +registrarAventureiro(ArquivoUsuarios, String, String)$ Aventureiro
    }

    class Mestre

    class Perfil {
        <<enumeration>>
        AVENTUREIRO
        MESTRE
    }

    class Main
    class Console

    class Menu {
        -Console console
        -ArquivoUsuarios arquivoUsuarios
        -ArquivoPartidas arquivoPartidas
        -Usuario usuarioLogado
        +exibirMenu()
    }

    class MenuUsuario {
        -Console console
        -Usuario usuarioLogado
        -ArquivoUsuarios arquivoUsuarios
        +exibir()
    }

    class MenuItem {
        -Console console
        -Usuario usuarioLogado
        +exibir()
    }

    class MenuMonstro {
        -Console console
        -Usuario usuarioLogado
        +exibir()
    }

    class MenuLoja {
        -Console console
        -Personagem personagem
        -Loja loja
        +exibir()
    }

    class MenuPartida {
        -Console console
        -Usuario usuarioLogado
        -ArquivoUsuarios arquivoUsuarios
        -ArquivoPartidas arquivoPartidas
        -Personagem personagem
        +exibir()
    }

    class MenuRelatorios {
        -Console console
        -Usuario usuarioLogado
        -ArquivoUsuarios arquivoUsuarios
        -ArquivoPartidas arquivoPartidas
        +exibir()
    }

    class Arquivo~T~ {
        <<abstract>>
        -Path arquivo
        -String nomeEntidade
        -Map~Integer,T~ dados
        -boolean arquivoCarregado
        +carregarArquivo()
        +adicionar(T) T
        +atualizar(T)
        +remover(int)
        +buscar(int) T
        +listar() List~T~
        +serializar(T)* String
        +desserializar(String[])* T
    }

    class ArquivoUsuarios {
        +buscarPorLogin(String) Optional~Usuario~
    }

    class ArquivoItem
    class ArquivoMonstro

    class ArquivoPartidas {
        +listarPorAventureiro(int) List~RegistroPartida~
    }

    class GuildaException {
        <<exception>>
    }

    class ArgumentoInvalidoException {
        <<exception>>
    }

    class EquipamentoInvalidoException {
        <<exception>>
    }

    class EstadoIlegalException {
        <<exception>>
    }

    class ItemNaoEncontradoException {
        <<exception>>
    }

    class RuntimeException {
        <<Java>>
    }

    Entidade <|-- Criatura
    Criatura <|-- Personagem
    Criatura <|-- Monstro
    Personagem <|-- Guerreiro
    Personagem <|-- Mago
    Personagem <|-- Ladino

    Entidade <|-- Item
    Item <|-- Arma
    Item <|-- Armadura
    Item <|-- Pocao

    Entidade <|-- Usuario
    Usuario <|-- Aventureiro
    Usuario <|-- Mestre

    Entidade <|-- RegistroPartida

    Arquivo~T~ <|-- ArquivoUsuarios
    Arquivo~T~ <|-- ArquivoItem
    Arquivo~T~ <|-- ArquivoMonstro
    Arquivo~T~ <|-- ArquivoPartidas

    GuildaException <|-- ArgumentoInvalidoException
    GuildaException <|-- EquipamentoInvalidoException
    GuildaException <|-- EstadoIlegalException
    GuildaException <|-- ItemNaoEncontradoException
    RuntimeException <|-- GuildaException

    Main "1" *-- "1" Console
    Main "1" --> "1" ArquivoUsuarios
    Main "1" --> "1" ArquivoItem
    Main "1" --> "1" ArquivoMonstro
    Main "1" --> "1" ArquivoPartidas
    Main "1" --> "1" Menu

    Menu "1" *-- "1" Console
    Menu "1" --> "1" ArquivoUsuarios
    Menu "1" --> "1" ArquivoPartidas
    Menu "1" --> "0..1" Usuario : usuarioLogado
    Menu ..> MenuUsuario
    Menu ..> MenuItem
    Menu ..> MenuMonstro
    Menu ..> MenuPartida
    Menu ..> MenuRelatorios
    Menu ..> Aventureiro : ranking e histórico
    Menu ..> RegistroPartida : ranking e histórico

    MenuUsuario "1" *-- "1" Console
    MenuUsuario "1" --> "1" Usuario
    MenuUsuario "1" --> "1" ArquivoUsuarios
    MenuUsuario ..> Aventureiro
    MenuUsuario ..> Mestre

    MenuItem "1" *-- "1" Console
    MenuItem "1" --> "1" Usuario
    MenuItem ..> ArquivoItem
    MenuItem ..> Item

    MenuMonstro "1" *-- "1" Console
    MenuMonstro "1" --> "1" Usuario
    MenuMonstro ..> ArquivoMonstro
    MenuMonstro ..> Monstro

    MenuPartida "1" *-- "1" Console
    MenuPartida "1" --> "1" Usuario
    MenuPartida "1" --> "1" ArquivoUsuarios
    MenuPartida "1" --> "1" ArquivoPartidas
    MenuPartida "1" --> "0..1" Personagem
    MenuPartida ..> Partida
    MenuPartida ..> Sala
    MenuPartida ..> Monstro
    MenuPartida ..> Item
    MenuPartida ..> RegistroPartida
    MenuPartida ..> MenuLoja
    MenuPartida ..> ArquivoItem
    MenuPartida ..> ArquivoMonstro

    MenuLoja "1" *-- "1" Console
    MenuLoja "1" --> "1" Personagem
    MenuLoja "1" *-- "1" Loja
    MenuLoja ..> ArquivoItem

    MenuRelatorios "1" *-- "1" Console
    MenuRelatorios "1" --> "1" Usuario
    MenuRelatorios "1" --> "1" ArquivoUsuarios
    MenuRelatorios "1" --> "1" ArquivoPartidas
    MenuRelatorios ..> Aventureiro
    MenuRelatorios ..> RegistroPartida

    Usuario "1" --> "1" Perfil
    Aventureiro "1" --> "0..*" RegistroPartida : aventureroId
    Personagem "1" --> "0..1" TipoPersonagem : classe selecionada

    Personagem "1" *-- "1" Inventario
    Personagem "1" --> "0..1" Arma : armaEquipada
    Personagem "1" --> "0..1" Armadura : armaduraEquipada
    Inventario "1" o-- "0..8" Item
    TipoPersonagem "1" o-- "1..5" TipoArma : compatibilidade
    Arma "1" --> "1" TipoArma
    Item "1" --> "1" Raridade

    Partida "1" --> "1" Aventureiro
    Partida "1" --> "1" Personagem
    Partida "1" *-- "0..3" Sala : opções disponíveis
    Partida "1" *-- "0..4" Sala : salas pendentes
    Partida "1" --> "0..1" Sala : salaAtual
    Partida "1" --> "1" Estado
    Sala "1" --> "1" TipoSala
    Partida ..> RegistroPartida : cria ao finalizar
    RegistroPartida ..> Personagem : captura atributos
    RegistroPartida "1" --> "1" Aventureiro : aventura registrada

    Loja "1" --> "1" Personagem : comprador
    Loja "1" o-- "0..3" Item : ofertas
    Loja "1" --> "1" ResultadoCompra

    ArquivoUsuarios "1" ..> "0..*" Usuario : registra
    ArquivoItem "1" ..> "0..*" Item : cataloga
    ArquivoMonstro "1" ..> "0..*" Monstro : cataloga
    ArquivoPartidas "1" ..> "0..*" RegistroPartida : registra
```
