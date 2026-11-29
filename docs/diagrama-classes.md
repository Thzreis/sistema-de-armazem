# Diagrama UML de classes



```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String nome
        -String email
        -String senha
        +getPerfil()* Perfil
        +autenticar(email, senha) boolean
    }
    class Cliente {
        +getPerfil() Perfil
    }
    class GerenteArmazem {
        -Armazem armazem
        +possuiArmazem() boolean
        +getPerfil() Perfil
    }
    class Produto {
        <<abstract>>
        -int codigo
        -String nome
        -String descricao
        -double precoUnitario
        -double peso
        -int quantidadeEstoque
        -int estoqueMinimo
        -int tempoSeparacao
        +calcularTaxaManuseio()* double
        +exibirDetalhes()* String
        +getTipo()* TipoProduto
        +reabastecer(int quantidade) void
        +calcularPesoTotal() double
        +isEstoqueBaixo() boolean
        +isVencido() boolean
        +isDisponivel() boolean
        +getAlertas() List~String~
    }
    class ProdutoPerecivel {
        <<abstract>>
        -LocalDate dataValidade
        -double temperaturaConservacao
        +exibirDetalhes() String
        +reabastecer(int quantidade) void
        +reabastecer(int quantidade, LocalDate novaValidade) void
        +isVencido() boolean
    }
    class Alimento {
        -String categoria
        -boolean organico
        +calcularTaxaManuseio() double
        +exibirDetalhes() String
    }
    class Bebida {
        -double volume
        -boolean alcoolica
        +calcularTaxaManuseio() double
        +exibirDetalhes() String
    }
    class Eletronico {
        -int voltagem
        -int garantiaMeses
        +calcularTaxaManuseio() double
        +exibirDetalhes() String
    }
    class Fragil {
        <<interface>>
        +getTaxaEmbalagemEspecial() double
        +getInstrucoesManuseio() String
    }
    class GerenciavelEstoque {
        <<interface>>
        +adicionarProduto(Produto) void
        +atualizarProduto(int, Produto) void
        +removerProduto(int) void
        +buscarProduto(int) Produto
        +buscarProdutos(String) List~Produto~
        +reabastecerProduto(int, int) void
        +reabastecerProduto(int, int, LocalDate) void
        +getProdutos() List~Produto~
        +getProdutosDisponiveis() List~Produto~
        +getProdutosEmAlerta() List~Produto~
    }
    class Persistivel {
        <<interface>>
        +salvar(DadosSistema) void
        +carregar() DadosSistema
    }
    class Armazem {
        -String nome
        -Endereco endereco
        -double capacidadeMaxima
        -List~Produto~ produtos
        -int proximoCodigo
        +atualizarDados(nome, rua, numero, cidade, capacidade) void
        +calcularPesoOcupado() double
        +getEspacoDisponivel() double
    }
    class Endereco {
        -String rua
        -String numero
        -String cidade
    }
    class Pedido {
        -Cliente cliente
        -Armazem armazem
        -List~ItemPedido~ itens
        -StatusPedido status
        -LocalDateTime dataFinalizacao
        +adicionarItem(Produto, int) void
        +removerItem(ItemPedido) void
        +calcularTotal() double
        +calcularTempoEspera() int
        +listarInstrucoesManuseio() List~String~
        +finalizar() void
    }
    class ItemPedido {
        -Produto produto
        -int quantidade
        +calcularValor() double
        +calcularTempoSeparacao() int
    }
    class SistemaArmazem {
        -Persistivel persistencia
        -DadosSistema dados
        +cadastrarUsuario(Perfil, nome, email, senha) Usuario
        +autenticar(email, senha) Usuario
        +salvarArmazem(GerenteArmazem, nome, rua, numero, cidade, capacidade) void
        +finalizarPedido(Pedido) void
        +salvar() void
    }
    class DadosSistema {
        -List~Usuario~ usuarios
        -List~Armazem~ armazens
        -List~Pedido~ pedidos
    }
    class PersistenciaArquivo {
        -Path arquivo
        +salvar(DadosSistema) void
        +carregar() DadosSistema
    }
    class StatusPedido {
        <<enumeration>>
        ABERTO
        FINALIZADO
    }

    Usuario <|-- Cliente
    Usuario <|-- GerenteArmazem
    Produto <|-- ProdutoPerecivel
    Produto <|-- Eletronico
    ProdutoPerecivel <|-- Alimento
    ProdutoPerecivel <|-- Bebida
    Fragil <|.. Bebida
    Fragil <|.. Eletronico
    GerenciavelEstoque <|.. Armazem
    Persistivel <|.. PersistenciaArquivo

    Armazem "1" *-- "1" Endereco
    Pedido "1" *-- "0..*" ItemPedido
    Armazem "0..1" o-- "0..*" Produto
    ItemPedido "0..*" o-- "1" Produto
    Pedido "0..*" o-- "1" Cliente
    Pedido "0..*" o-- "1" Armazem
    GerenteArmazem "0..1" o-- "0..1" Armazem
    Pedido --> StatusPedido
    Pedido ..> Fragil
    SistemaArmazem o-- Persistivel
    SistemaArmazem o-- DadosSistema
    DadosSistema o-- "0..*" Usuario
    DadosSistema o-- "0..*" Armazem
    DadosSistema o-- "0..*" Pedido
```
