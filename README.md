# sistema-de-armaz-m
sistema de gestão de armazém. O gerente cadastra o armazém, controla o estoque de alimentos, bebidas e eletrônicos e acompanha alertas de estoque baixo e de validade. O cliente escolhe um armazém, monta o pedido, confere o valor total e o tempo estimado de espera e finaliza a compra, que atualiza o estoque automaticamente

## Sistema de Gestão de Armazém

Projeto da disciplina Programação 2 , em Java 
Dois perfis usam o sistema: o Gerente do Armazém, que controla o estoque, e o Cliente, que faz pedidos.




 Como executar

Pelo terminal, na pasta do projeto:

```
mvn clean javafx:run
```

Pela IDE  abra a pasta como projeto Maven, aguarde o download das dependências e
execute a classe `br.cesupa.armazem.Launcher`.

 Como usar

Gerente: cadastre-se com o perfil *Gerente do Armazém*, registre o armazém, cadastre e gerencie os produtos e
clique em **Salvar alterações**. Linhas vermelhas são produtos vencidos; amarelas, estoque baixo.

Cliente: cadastre-se com o perfil *Cliente*, abra um armazém, adicione produtos ao pedido, confira o total e o
tempo de espera e finalize.

Os dados ficam em `dados/armazem.dat`. Para recomeçar do zero, feche o sistema e apague esse arquivo.

## Organização



 `modelo`  Classes e regras de negócio, sem dependência de JavaFX 
 `persistencia`  Gravação em arquivo por serialização 
`controller`  Controladores das telas e navegação 
 `util`  Alertas, formatação e apoio às tabelas 
`excecao`  Exceções do sistema 

As telas (FXML)  estão em `src/main/resources`. O diagrama UML está em
[docs/diagrama-classes.md]

 Decisões de projeto

- Cada gerente administra um armazém.
- Cada produto tem uma única validade: ao reabastecer com novo lote, a validade informada passa a valer para todo o estoque.
- Um produto vencido só pode ser editado ou reabastecido se for informada uma nova validade.
- Na finalização, o item guarda preço e taxas, para que mudanças no produto não alterem pedidos antigos.
