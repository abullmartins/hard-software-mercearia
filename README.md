# Mercearia

Sistema desktop de gestão para mercearias/mercados de pequeno porte: cadastro
de clientes, fornecedores, funcionários e produtos, controle de caixa
(abertura/fechamento) e registro de vendas no balcão.

Aplicação Java Swing, com banco de dados MySQL, originalmente desenvolvida
como projeto acadêmico e modernizada para uso comercial (dependências
atualizadas, conexão com banco externalizada e em pool, senhas com hash
seguro, e empacotamento em um único `.jar` executável).

![Tela de venda](docs/tela-venda.jpg)

O sistema nasceu em 2016, em trabalho de dupla (os créditos estão no `@author` de cada classe),
e foi modernizado em 2026. Os dados do banco de exemplo são fictícios.

## Tecnologias

- **Java 17**
- **Swing** para a interface gráfica, com tema visual [FlatLaf](https://www.formdev.com/flatlaf/)
- **MySQL 8.x** como banco de dados
- **Maven** para build e gerenciamento de dependências
- **HikariCP** para pool de conexões com o banco
- **BCrypt** (jBCrypt) para hash de senha dos funcionários
- **SLF4J + Logback** para logging (`mercearia.log`)

## Como começar

1. Siga o **[Guia de Instalação](INSTALACAO.md)** para instalar o MySQL,
   criar o banco de dados, configurar `config.properties` e gerar/rodar o
   `.jar` (`mvn clean package` → `java -jar target/mercearia-1.0.0.jar`).
2. Depois de instalado, consulte o **[Manual de Uso](MANUAL_DE_USO.md)** para
   aprender a usar cada tela do sistema: login, menu principal, clientes,
   fornecedores, funcionários, produtos, caixa e vendas.

## Estrutura do projeto

- `pom.xml` — configuração de build Maven (raiz do projeto).
- `src/main/java` — código-fonte, pacote base `br.com.hardsoftware.mercearia`
  (ponto de entrada: `br.com.hardsoftware.mercearia.control.MercadoStart`).
- `src/main/resources` — ícones/imagens da interface e configuração do
  Logback.
- `NOVObdmercado.sql` — schema e dados iniciais do banco de dados.
- `config.properties.example` — modelo do arquivo de configuração de conexão
  com o banco (copie para `config.properties` e ajuste os valores).

## Modelo de dados e outras telas

- [Modelo entidade-relacionamento](docs/modelo-de-dados.png)
- [Controle de caixa](docs/tela-caixa.jpg) e [gerência de produtos](docs/tela-produtos.jpg)

As telas são da versão original, antes da modernização visual.

## Testes

`mvn verify` compila o projeto e roda os testes que não dependem do MySQL.

## Licença

Código sob a [licença MIT](LICENSE). Projeto de fins educacionais. Ícones e bibliotecas de terceiros
seguem as licenças dos próprios autores.
