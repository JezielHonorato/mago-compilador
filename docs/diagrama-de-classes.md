# Diagrama de classes

O diagrama representa as classes principais do código, suas hierarquias e as
associações usadas nos fluxos de conta, partida, loja e persistência.

```mermaid
classDiagram
    class Main
    class Console
    class Menu {
        -Console console
        -ArquivoUsuarios arquivoUsuarios
        -Usuario usuarioLogado
    }
    class MenuUsuario
    class MenuItem
    class MenuMonstro
    class MenuPartida {
        -Console console
        -Usuario usuarioLogado
        ~Personagem personagem
    }
    class MenuLoja

    class Entidade {
        <<abstract>>
        -int id
    }
    class Criatura {
        <<abstract>>
        -String nome
        -int vidaMaxima
        -int vida
        -int ataque
        -int defesa
        +estaVivo() boolean
        +receberAtaque(int poder) int
        +curar(int quantidade) int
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
        +atacar(Criatura alvo) int
        +usarHabilidadeEspecial(Criatura alvo) int
        +ganharExperiencia(int xp)
    }
    class Guerreiro
    class Mago
    class Ladino
    class Monstro {
        -boolean chefe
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
    class Sala {
        -TipoSala tipo
        -TipoSala tipoRevelado
        +revelarTipo() TipoSala
    }
    class Loja {
        -Personagem personagem
        -List~Item~ ofertas
        +getOfertas() List~Item~
        +comprar(Item) ResultadoCompra
    }
    class Inventario {
        -int CAPACIDADE = 8
        -List~Item~ itens
    }
    class TipoSala {
        <<enumeration>>
    }
    class ResultadoCompra {
        <<enumeration>>
    }

    class Item {
        <<abstract>>
        -String nome
        -int valor
        -Raridade raridade
        +usar(Personagem) String
    }
    class Arma {
        -int dano
        -int nivelRequerido
        -TipoArma tipoArma
    }
    class Armadura {
        -int defesa
        -int nivelRequerido
    }
    class Pocao {
        -int cura
    }
    class Raridade {
        <<enumeration>>
    }
    class TipoArma {
        <<enumeration>>
    }
    class TipoPersonagem {
        <<enumeration>>
    }

    class Usuario {
        <<abstract>>
        -String login
        -String credencial
        +logar(String login, String senha) boolean
        +migrarCredencialLegada() boolean
    }
    class Aventureiro {
        -int pontuacaMaxima
        -int partidasJogadas
    }
    class Mestre
    class Perfil {
        <<enumeration>>
    }

    class Arquivo~T~ {
        <<abstract>>
        -Path arquivo
        -Map dados
        -boolean arquivoCarregado
        +carregarArquivo()
        +adicionar(T) T
        +atualizar(T)
        +remover(int id)
        +listar() List~T~
    }
    class ArquivoUsuarios
    class ArquivoItem
    class ArquivoMonstro

    class GuildaException
    class ArgumentoInvalidoException
    class EquipamentoInvalidoException
    class EstadoIlegalException
    class ItemNaoEncontradoException
    class RuntimeException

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

    Arquivo~T~ <|-- ArquivoUsuarios : T = Usuario
    Arquivo~T~ <|-- ArquivoItem : T = Item
    Arquivo~T~ <|-- ArquivoMonstro : T = Monstro

    RuntimeException <|-- GuildaException
    GuildaException <|-- ArgumentoInvalidoException
    GuildaException <|-- EquipamentoInvalidoException
    GuildaException <|-- EstadoIlegalException
    GuildaException <|-- ItemNaoEncontradoException

    Main --> Menu
    Main --> ArquivoUsuarios
    Main --> ArquivoItem
    Main --> ArquivoMonstro
    Main ..> Console : cria e compartilha
    Main ..> Mestre : configura primeiro acesso
    Main ..> Usuario : migra credenciais
    Menu *-- Console
    Menu --> ArquivoUsuarios
    Menu "1" --> "0..1" Usuario : usuarioLogado
    Menu ..> MenuUsuario
    Menu ..> MenuItem
    Menu ..> MenuMonstro
    Menu ..> MenuPartida
    Menu ..> Aventureiro : cadastro

    MenuUsuario --> Console
    MenuUsuario --> Usuario
    MenuUsuario --> ArquivoUsuarios
    MenuUsuario ..> Aventureiro
    MenuUsuario ..> Mestre
    MenuItem --> Console
    MenuItem --> Usuario
    MenuItem ..> ArquivoItem
    MenuItem ..> Arma
    MenuItem ..> Armadura
    MenuItem ..> Pocao
    MenuItem ..> Raridade
    MenuItem ..> TipoArma
    MenuMonstro --> Console
    MenuMonstro --> Usuario
    MenuMonstro ..> ArquivoMonstro
    MenuMonstro ..> Monstro

    MenuPartida --> Console
    MenuPartida --> Usuario
    MenuPartida "1" --> "0..1" Personagem : personagem atual
    MenuPartida ..> Partida
    MenuPartida ..> Aventureiro
    MenuPartida ..> TipoPersonagem
    MenuPartida ..> Sala
    MenuPartida ..> Monstro
    MenuPartida ..> Item
    MenuPartida ..> MenuLoja
    MenuPartida ..> ArquivoItem
    MenuPartida ..> ArquivoMonstro
    MenuLoja --> Console
    MenuLoja --> Personagem
    MenuLoja *-- Loja
    MenuLoja ..> ArquivoItem
    MenuLoja ..> ResultadoCompra

    Partida "1" --> "1" Aventureiro
    Partida "1" --> "1" Personagem
    Partida "1" *-- "0..3" Sala : opções disponíveis
    Partida "1" *-- "0..4" Sala : salas pendentes
    Partida "1" --> "0..1" Sala : salaAtual
    Partida --> Estado
    Sala --> TipoSala
    Loja "1" --> "1" Personagem : comprador
    Loja "1" o-- "0..3" Item : ofertas
    Loja --> ResultadoCompra

    Personagem "1" *-- "1" Inventario
    Personagem --> Arma : equipada
    Personagem --> Armadura : equipada
    Personagem ..> TipoPersonagem : criar
    Personagem ..> Item : usa e encontra
    Inventario "1" o-- "0..8" Item
    Item --> Raridade
    Item ..> Personagem : usar
    Arma --> TipoArma
    Pocao ..> Inventario : remove item consumido
    TipoPersonagem --> TipoArma : armas aceitas
    Aventureiro --> Perfil
    Aventureiro ..> ArquivoUsuarios : registrar
    Mestre --> Perfil

    ArquivoUsuarios ..> Usuario
    ArquivoUsuarios ..> Aventureiro
    ArquivoUsuarios ..> Mestre
    ArquivoItem ..> Item
    ArquivoItem ..> Arma
    ArquivoItem ..> Armadura
    ArquivoItem ..> Pocao
    ArquivoMonstro ..> Monstro
    Arquivo~T~ "1" o-- "0..*" T : registros
```
