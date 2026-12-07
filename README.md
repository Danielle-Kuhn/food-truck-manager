# Food Truck Manager

## Tema e finalidade
Aplicação desktop para administração de um food truck: cadastro de categorias, produtos e clientes, controle de estoque, registro e acompanhamento de pedidos, indicadores e relatórios.

## Problema e objetivo
O controle manual de pedidos, produtos e quantidades pode causar divergências de estoque, dificultar o acompanhamento das vendas e atrasar consultas gerenciais. O sistema centraliza essas operações em uma aplicação JavaFX com persistência SQLite.

## Integrante
- **Danielle Eckert Kuhn** (trabalho individual)

## Funcionalidades
- CRUD de categorias, produtos e clientes, com confirmação antes de excluir.
- Pesquisa por nome sem diferenciar maiúsculas nem acentos.
- Bloqueio da exclusão de registros em uso (categoria com produtos, cliente com pedidos, produto já vendido).
- Pedidos com cliente, vários produtos, quantidades, subtotais e total calculado.
- Atualização do status do pedido e consulta dos itens. Pedidos finalizados ou cancelados não mudam mais de status.
- Baixa automática de estoque ao salvar o pedido, validando disponibilidade e quantidade dentro da mesma transação.
- Reposição/ajuste de estoque e filtro de produtos com estoque baixo.
- Cancelamento de pedido com devolução das quantidades ao estoque, na mesma transação.
- Cadastro do administrador no primeiro acesso e login com senha armazenada usando hash PBKDF2-HMAC-SHA256 e salt individual.
- Dashboard com indicadores de pedidos, faturamento, clientes atendidos, estoque baixo e gráfico de vendas por dia.
- Relatórios com filtros por intervalo de datas, cliente e status.
- Exportação dos pedidos filtrados para CSV (UTF-8, separador ponto e vírgula).
- Validação de entradas e mensagens de confirmação, sucesso e erro.

## Primeiro acesso
Na primeira execução, o sistema pede o cadastro do usuário e da senha do administrador. Nas próximas, abre direto na tela de login. Nenhuma senha fica no código-fonte.

## Tecnologias
- Java 21
- JavaFX 21, FXML e CSS
- Maven
- Jakarta Persistence (JPA) e Hibernate ORM 6.6
- SQLite
- PBKDF2-HMAC-SHA256 (API padrão do Java) para derivação de senha

## Arquitetura
```text
src/main/java/com/food_truck/
├── controller/    # Controllers JavaFX
├── exception/     # Exceção das regras de negócio
├── model/         # Entidades JPA e enumerações
├── repository/    # Acesso a dados com EntityManager e transações
├── service/       # Regras de negócio e validações
├── security/      # Derivação e verificação de senhas
├── util/          # Alertas, navegação e formatação
└── persistencia/  # EntityManagerFactory

src/main/resources/
├── META-INF/persistence.xml
└── view/          # Telas FXML e estilo.css

docs/
├── diagrama-classes.png
├── diagrama-classes.dot
└── imagens/       # Capturas de tela
```

## Relacionamentos principais
- Uma `Categoria` possui vários `Produto`.
- Um `Cliente` possui vários `Pedido`.
- Um `Pedido` possui vários `ItemPedido`.
- Cada `ItemPedido` referencia um `Produto`.
- `Usuario` armazena as credenciais de acesso.

## Persistência e estoque
O banco local `foodtruck.db` é criado/atualizado pelo Hibernate (`hibernate.hbm2ddl.auto=update`). Ao iniciar uma base antiga, o Hibernate adiciona a coluna de estoque aos produtos; o valor padrão definido para produtos preexistentes é 100 unidades. Faça cópia de segurança antes de substituir ou alterar o arquivo. Os vínculos entre registros são conferidos pelos repositórios antes de cada exclusão. O projeto não usa JDBC diretamente: os repositórios utilizam JPA/EntityManager.

Ao registrar um pedido, o repositório carrega cliente e produtos gerenciados, confere o estoque e salva pedido, itens e baixa de estoque em uma única transação. Se ocorrer falha, a transação é revertida. Ao cancelar um pedido, as quantidades são devolvidas ao estoque dentro da transação de atualização do status.

## Pré-requisitos
- JDK 21
- Maven 3.9 ou superior

## Como configurar e executar
1. Clone o repositório e entre na pasta que contém `pom.xml`.
2. Compile:
   ```bash
   mvn clean compile
   ```
3. Execute:
   ```bash
   mvn javafx:run
   ```
4. Cadastre o administrador na primeira execução e faça login.


## Dados de exemplo (opcional)
O banco é criado vazio na primeira execução. Para carregar dados fictícios:
1. Execute o sistema uma vez, cadastre o administrador e feche.
2. Abra o arquivo `foodtruck.db` no DB Browser for SQLite.
3. Na aba "Executar SQL", execute o conteúdo de `docs/dados-exemplo.sql` e salve as modificações.

O script substitui os cadastros existentes e mantém os usuários.

## Diagrama de classes
![Diagrama de classes](docs/diagrama-classes.png)

## Capturas de tela
### Primeiro acesso
![Primeiro acesso](docs/imagens/primeiro-acesso.png)

### Dashboard
![Dashboard](docs/imagens/dashboard.png)

### Produtos
![Produtos](docs/imagens/produtos.png)

### Novo pedido
![Novo pedido](docs/imagens/novo-pedido.png)

### Pedidos cadastrados
![Pedidos cadastrados](docs/imagens/pedidos.png)

### Controle de estoque
![Controle de estoque](docs/imagens/estoque.png)

### Relatórios
![Relatórios](docs/imagens/relatorios.png)

## Vídeo de apresentação
[**Food Truck Video**
](https://youtu.be/d4JM6RjY_AQ)