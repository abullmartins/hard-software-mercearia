# Guia de Instalação — Mercearia

Este guia mostra, passo a passo, como instalar e colocar o sistema Mercearia para
rodar em um computador novo: banco de dados, arquivo de configuração e execução
do programa.

## 1. Requisitos

- **Java (JRE) 17 ou superior** instalado e no `PATH`. O projeto é compilado com
  `maven.compiler.source`/`target` em 17, então uma versão mais antiga do Java
  não consegue executar o `.jar`.
- **MySQL 8.x** (servidor) instalado e em execução, local ou em outro servidor
  acessível pela rede.
- Para gerar o `.jar` a partir do código-fonte: **Apache Maven** (o projeto já
  vem com `pom.xml` na raiz). Se você recebeu apenas o arquivo
  `mercearia-1.0.0.jar` pronto, pode pular a etapa de build (seção 4).

Para checar a versão do Java instalada:

```bash
java -version
```

Se aparecer uma versão anterior à 17, instale um JDK/JRE 17+ (por exemplo, o
[Eclipse Temurin 17](https://adoptium.net/)) antes de continuar.

## 2. Instalar e configurar o MySQL

Se o MySQL ainda não estiver instalado, baixe o instalador oficial em
[https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)
(ou use o gerenciador de pacotes da sua distribuição Linux) e conclua a
instalação normalmente, definindo uma senha para o usuário `root`.

Com o MySQL rodando, conecte-se como `root` para criar o banco de dados e um
**usuário dedicado** para a aplicação (evite usar `root` no dia a dia da
aplicação):

```bash
mysql -u root -p
```

Dentro do prompt do MySQL, execute:

```sql
CREATE DATABASE bdmercado CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

CREATE USER 'mercearia_app'@'localhost' IDENTIFIED BY 'escolha-uma-senha-forte';

GRANT ALL PRIVILEGES ON bdmercado.* TO 'mercearia_app'@'localhost';

FLUSH PRIVILEGES;
```

Guarde a senha escolhida — ela será usada no arquivo `config.properties`
(seção 4). Se o MySQL estiver em outra máquina (não `localhost`), troque
`'mercearia_app'@'localhost'` por `'mercearia_app'@'%'` (ou pelo host/IP
específico que vai se conectar).

> **Nota sobre acentuação:** o `CHARACTER SET utf8mb4` acima define apenas o
> charset **padrão do banco**. Na prática, todas as tabelas criadas pelo
> `NOVObdmercado.sql` (seção 3) já vêm com `DEFAULT CHARSET=latin1` definido
> explicitamente em cada `CREATE TABLE`, o que **sobrescreve** o padrão do
> banco para essas tabelas. Ou seja, o charset efetivo de nomes, endereços e
> outros textos com acentuação é o `latin1` de cada tabela, não o `utf8mb4`
> do banco — isso já é compatível com o que a aplicação espera (a conexão em
> `Conexao.java` usa `characterEncoding=UTF-8`, mas o dado fica salvo/lido
> conforme o charset da coluna/tabela). Não é necessário alterar nada para
> o sistema funcionar; a nota é só para não estranhar caso inspecione o
> schema depois.

## 3. Importar o schema e os dados iniciais

O arquivo `NOVObdmercado.sql`, na raiz do projeto, contém as tabelas e os
dados iniciais do sistema (produtos, categorias, cidades/estados, etc.). Ele
**não cria o banco de dados** — isso já foi feito no passo anterior — apenas
popula o banco `bdmercado` que já existe.

Importe o arquivo com:

```bash
mysql -u mercearia_app -p bdmercado < NOVObdmercado.sql
```

(Se preferir, pode importar como `root` em vez do usuário da aplicação —
funciona da mesma forma, desde que o banco `bdmercado` já exista.)

Digite a senha quando solicitado. Ao final, o banco `bdmercado` terá todas as
tabelas do sistema (clientes, fornecedores, funcionários, produtos, caixa,
vendas, etc.) já com alguns dados de exemplo.

## 4. Configurar o `config.properties`

O sistema lê os dados de conexão com o banco de um arquivo `config.properties`
que **não é distribuído com o código** (ele fica de fora do controle de
versão por conter uma senha). Em vez disso, o projeto traz um arquivo de
exemplo, `config.properties.example`, na raiz do repositório.

Copie o exemplo para `config.properties`:

```bash
cp config.properties.example config.properties
```

(no Windows, `copy config.properties.example config.properties`)

Em seguida, edite `config.properties` com os valores do seu ambiente:

```properties
db.host=localhost
db.port=3306
db.name=bdmercado
db.user=mercearia_app
db.password=changeme
```

| Propriedade    | O que é                                                              |
|----------------|-----------------------------------------------------------------------|
| `db.host`      | Endereço do servidor MySQL (`localhost` se estiver na mesma máquina). |
| `db.port`      | Porta do MySQL (padrão `3306`).                                       |
| `db.name`      | Nome do banco de dados (`bdmercado`, criado no passo 2).              |
| `db.user`      | Usuário dedicado criado no passo 2 (`mercearia_app`).                 |
| `db.password`  | Senha definida para esse usuário no passo 2. **Troque `changeme`.**   |

**Importante:** esse arquivo `config.properties` precisa estar na mesma pasta
de onde você vai executar o `.jar` (é lido do diretório de trabalho atual, não
de dentro do `.jar`). Se ele não for encontrado ali, o sistema tenta usar
valores padrão embutidos (`localhost`, porta `3306`, banco `bdmercado`,
usuário `root`, sem senha) — o que normalmente falha, a menos que seu MySQL
esteja configurado exatamente assim.

## 5. Gerar e executar o `.jar`

### Se você recebeu o `.jar` pronto

Coloque `mercearia-1.0.0.jar` e `config.properties` na mesma pasta e rode, a
partir dessa pasta:

```bash
java -jar mercearia-1.0.0.jar
```

### Se você está compilando a partir do código-fonte

Na raiz do projeto (onde está o `pom.xml`), rode:

```bash
mvn clean package
```

Isso compila o projeto e gera um `.jar` executável único (com todas as
dependências embutidas — MySQL driver, HikariCP, BCrypt, FlatLaf etc.) em
`target/mercearia-1.0.0.jar`.

> **Observação (Windows/OneDrive):** se a pasta do projeto estiver dentro de
> uma pasta sincronizada pelo OneDrive, o comando `mvn clean` pode falhar ao
> tentar apagar a pasta `target/` porque o OneDrive está com algum arquivo
> temporariamente bloqueado para sincronização. Se isso acontecer, rode
> `mvn package` (sem `clean`) — o Maven sobrescreve os arquivos gerados sem
> precisar apagar a pasta antes.

> **Sobre os testes automatizados:** `mvn package` (e `mvn test`) rodam
> apenas os testes que não dependem de um MySQL real (ex.: `PasswordUtilTest`).
> Os testes `ConexaoTest` e `ClienteDaoTest` exigem um banco `bdmercado` real
> e acessível pelo `config.properties` da raiz do projeto, então ficam
> excluídos da execução padrão (veja a configuração do
> `maven-surefire-plugin` no `pom.xml`) — assim o build funciona em qualquer
> máquina, mesmo sem MySQL configurado. Se você já tem um `config.properties`
> válido e quer verificar a conectividade com o banco como parte da sua
> própria checagem de instalação, rode-os explicitamente com:
>
> ```bash
> mvn test -Dtest=ClienteDaoTest,ConexaoTest -DfailIfNoTests=false
> ```

Depois de gerado o `.jar`, copie (ou já deixe) o `config.properties` editado
na pasta `target/` — é de lá que você vai executar o programa — e rode:

```bash
cd target
java -jar mercearia-1.0.0.jar
```

Se tudo estiver certo, a tela de login do Mercearia deve abrir.

## 6. Solução de problemas comuns

**"Não foi possível conectar ao Banco de Dados" ao abrir o programa**
Essa é a mensagem de erro exibida pelo próprio sistema (título "ERRO -
Problemas na Conexão com o Banco") sempre que ele não consegue abrir a conexão
com o MySQL na inicialização. A caixa de mensagem mostra, logo abaixo, o
detalhe técnico do erro — leia-o, ele indica a causa mais provável:

- **Porta 3306 ocupada / servidor não está rodando** — a mensagem geralmente
  menciona "Connection refused" ou "communications link failure". Confirme
  que o serviço do MySQL está em execução e escutando na porta configurada em
  `db.port` (`netstat -an | find "3306"` no Windows, ou
  `sudo ss -ltnp | grep 3306` no Linux).
- **Usuário ou senha incorretos** — a mensagem menciona "Access denied for
  user". Revise `db.user` e `db.password` em `config.properties` e confirme
  que correspondem ao usuário criado no passo 2 (teste com
  `mysql -u mercearia_app -p` diretamente).
- **Nome do banco errado** — mensagem "Unknown database". Confirme que
  `db.name=bdmercado` e que o banco foi realmente criado (passo 2) e
  populado (passo 3).

**"Driver não encontrado" (`ClassNotFoundException` / `NoClassDefFoundError`
para classes do MySQL)**
O `.jar` gerado por `mvn package` já inclui o driver MySQL (Connector/J) e as
demais dependências dentro dele (é um "fat jar" único). Se esse erro
aparecer, o mais provável é que:
- o `.jar` que está sendo executado não é o de `target/mercearia-1.0.0.jar`
  gerado pelo Maven (por exemplo, um jar antigo ou gerado de outra forma); ou
- o projeto foi rodado direto de dentro de uma IDE sem as dependências do
  Maven baixadas — nesse caso, rode `mvn clean package` novamente para
  garantir que as dependências (`mysql-connector-j`, `HikariCP`, `jbcrypt`,
  `flatlaf`) foram resolvidas e embutidas.

**O `.jar` não abre nenhuma janela / fecha sozinho**
- Confirme a versão do Java com `java -version` (precisa ser 17+).
- Rode o comando `java -jar mercearia-1.0.0.jar` a partir de um terminal (não
  clicando duas vezes no arquivo) para ver mensagens de erro no console.
- Depois de qualquer tentativa de execução, verifique o arquivo
  `mercearia.log`, criado na mesma pasta onde o `.jar` foi executado — ele
  registra o resultado da tentativa de conexão com o banco
  ("Pool de conexoes inicializado com sucesso" ou "Falha ao inicializar pool
  de conexoes", com a exceção completa) e outros erros da aplicação.

**Contas de demonstração já prontas para uso (banco criado do zero)**
Um banco criado do zero a partir do `NOVObdmercado.sql` atual já vem com duas
contas de funcionário cadastradas com senha em hash BCrypt válido — você pode
logar com elas imediatamente após importar o arquivo, sem nenhum passo
adicional:

| Cargo    | Login       | Senha          |
|----------|-------------|----------------|
| Gerente  | `gerente`   | `gerente123`   |
| Operador | `operador`  | `operador123`  |

Troque essas senhas (via a própria tela de gerenciamento de funcionários) antes
de usar o sistema em produção — elas são apenas contas de demonstração.

**Login não funciona mesmo com o banco conectado**
Isso só deve acontecer se você está reaproveitando um **banco de produção
antigo**, criado antes desta correção — por exemplo, um banco importado de uma
versão anterior do `NOVObdmercado.sql` (que tinha senhas em texto puro, ou
vazias, em `tbfuncionario`) ou um banco onde um administrador inseriu uma
linha de funcionário com senha em texto puro diretamente via SQL.
`PasswordUtil.confere()` rejeita qualquer senha armazenada que não comece com
`$2` (formato BCrypt), então login com essas contas antigas falha até a senha
ser migrada para hash. **Isso não deveria acontecer com uma instalação nova a
partir do `NOVObdmercado.sql` atual** (veja a tabela de contas de demonstração
acima) — se você importou o arquivo do zero e mesmo assim não consegue logar,
é mais provável que o problema seja outro (banco errado, `config.properties`
apontando para outro schema, etc.), não a migração de senha.

Para o cenário de banco antigo, a migração é feita por uma classe utilitária
Java (`MigracaoSenhasOneShot`), que deve ser executada **uma única vez**, a
partir da raiz do projeto (onde está o `pom.xml`), com o Maven. O arquivo
`legado/migracao-senhas.sql` **não é um script SQL executável** — é só um
comentário explicando o processo; rodá-lo com
`mysql ... < legado/migracao-senhas.sql` não faz nada (nenhuma senha é
migrada).

```bash
mvn -q exec:java -Dexec.mainClass=br.com.hardsoftware.mercearia.util.MigracaoSenhasOneShot
```

Esse comando depende do plugin `exec-maven-plugin` (já declarado no
`pom.xml` do projeto) e **exige a árvore de código-fonte com Maven** — não
funciona a partir apenas do `.jar` distribuído. Se você recebeu somente o
`.jar` (sem o código-fonte) e está nesse cenário raro de banco antigo com
senha em texto puro, entre em contato com o suporte para obter ajuda com a
migração, ou obtenha o código-fonte completo do projeto para rodar o comando
acima.

Antes de rodar, faça um backup do banco (`mysqldump -u root bdmercado >
backup_antes_migracao.sql`) e confirme, depois da migração, que o login
continua funcionando com a senha antiga de cada funcionário.
