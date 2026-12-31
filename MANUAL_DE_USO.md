# Manual de Uso — Mercearia

Este manual descreve, tela a tela, como usar o sistema Mercearia depois de
instalado (veja `INSTALACAO.md` para a instalação). Para cada tela são
descritos os campos, os botões e as mensagens que você pode ver ao usá-la.

## Sumário

1. [Login](#1-login)
2. [Menu Principal](#2-menu-principal)
3. [Clientes](#3-clientes)
4. [Fornecedores](#4-fornecedores)
5. [Funcionários](#5-funcionários)
6. [Produtos](#6-produtos)
7. [Caixa](#7-caixa)
8. [Venda](#8-venda)

---

## 1. Login

Tela inicial do sistema. Campos:

- **Usuário** — login do funcionário (cadastrado na tela de Funcionários).
- **Senha** — senha do funcionário (campo mascarado).

Botões:

- **Entrar** — valida usuário e senha. Você também pode digitar a senha e
  apertar **Enter** no teclado, que tem o mesmo efeito.
  - Se o login for correto, aparece a mensagem "Seja Bem Vindo &lt;nome do
    funcionário&gt;" e o sistema abre o Menu Principal.
  - Se usuário ou senha estiverem errados, aparece o erro **"Usuário ou senha
    estão incorretos!"**.
- **Sair** — fecha o programa.
- **Esqueci minha senha** (link de texto) — mostra um aviso para pedir uma
  nova senha a quem administra o sistema. Para redefinir a senha de um funcionário, um
  usuário com cargo Administrador ou Gerente precisa alterá-la na tela de
  Funcionários (seção 5).

## 2. Menu Principal

Depois do login, abre o Menu Principal, com atalhos para as áreas do sistema:
**Clientes**, **Produtos**, **Vendas** (que abre o Caixa) e **Funcionários**
e **Fornecedor** — os mesmos atalhos também existem no menu superior
"Principal" (Clientes, Funcionário, Fornecedor, Vendas, Produtos) e em
"Relatórios". A tela também mostra uma tabela **"Produtos esgotando em
estoque"**, listando itens com quantidade baixa.

O botão **Sair** (ícone de logout) pede confirmação ("Tem certeza que deseja
sair?") antes de fechar a sessão e voltar para a tela de Login.

**Permissões por cargo.** O que aparece habilitado no Menu Principal depende
do cargo do funcionário logado:

| Cargo             | Clientes | Funcionários | Fornecedor | Produtos / Vendas |
|--------------------|:--------:|:------------:|:----------:|:------------------:|
| Operador           | não      | não          | não        | sim                |
| Super Operador     | sim      | não          | não        | sim                |
| Administrador      | sim      | sim          | sim        | sim                |
| Gerente            | sim      | sim          | sim        | sim                |

Se o funcionário estiver cadastrado com um cargo diferente desses quatro, o
sistema bloqueia a tela e exibe: **"O Usuário informado possui um cargo
inválido. Contate um administrador do sistema para solucionar seu
cadastro."**

## 3. Clientes

### Cadastro de Cliente

Aberto pelo botão **Adicionar** (ou ao clicar em **Alterar**/duplo-clique em
um cliente na lista, para consultar). Tem duas abas:

**Aba "Dados Pessoais":**
- Nome completo
- CPF (formato `###.###.###-##`)
- RG
- Data de Nasc. (formato `dd/mm/aaaa`)
- Sexo (Masculino / Feminino)
- Celular (formato `(##)#####-####`)
- Telefone (formato `(##)####-####`)
- E-mail

**Aba "Endereço":**
- CEP (formato `##.###-###`)
- UF (lista de estados — ao escolher, a lista de Cidade é recarregada com as
  cidades daquele estado)
- Cidade
- Endereço

Botões: **Salvar**, **Cancelar**, **Imprimir** (gera um relatório em HTML do
cliente e abre no navegador padrão).

Validação ao clicar em Salvar: todos os campos acima são obrigatórios — os
que estiverem vazios ficam destacados com fundo amarelo e borda vermelha. O
CPF também é validado; se for inválido (mesmo com o campo preenchido),
aparece **"CPF Inválido"**. Nesse caso, o sistema mostra **duas mensagens em
sequência**: primeiro "CPF Inválido" e, logo em seguida (depois de fechar a
primeira), **"Existem campos vazios"** — mesmo que os outros campos estejam
todos preenchidos, já que um CPF inválido também conta como campo pendente
de correção.

### Gerência de Cliente

Lista de clientes cadastrados, com busca e ações de manutenção.

- **Pesquisar por:** combo com **"Clientes Ativos"** / **"Clientes
  Inativos"**, além de busca por **Código** ou **Nome** (o campo Nome também
  aceita Enter para disparar a busca).
- Tabela com colunas Código, Nome, CPF, Telefone, Celular.
- **Adicionar** — abre o Cadastro de Cliente para inserir um novo.
- **Alterar** — edita o cliente selecionado na tabela (é preciso selecionar
  uma linha antes; sem seleção aparece "Selecione um cliente").
- **Excluir** — não apaga o cliente, apenas o **desativa** (situação passa a
  "Inativo"). Pede confirmação: "Deseja realmente desativar &lt;cliente&gt;?".
- **Detalhes** — abre o cadastro em modo somente leitura (também disponível
  com duplo-clique na linha).
- **Ativar** — reativa um cliente inativo. Só aparece quando a busca está
  filtrando "Clientes Inativos".
- **Imprimir** / **Sair**.

O ciclo típico é: **Adicionar → (aparece na lista de Ativos) → Alterar** para
editar dados, **Excluir** para desativar, e **Ativar** (na lista de
Inativos) para reverter uma desativação.

## 4. Fornecedores

### Cadastro de Fornecedor

Também com duas abas.

**Aba "Dados Pessoais":**
- Nome completo
- CNPJ (formato `##.###.###/####-##`)
- Celular / Telefone (mesmas máscaras de Cliente)
- E-mail
- Observações (texto livre)
- Fornecedor Entrega (Não / Sim)

**Aba "Endereço":** CEP, UF, Cidade, Endereço — igual à tela de Cliente.

Botões: **Salvar**, **Cancelar**, **Imprimir**. Mesma validação de campos
obrigatórios ("Existem campos vazios") e de documento inválido (**"CNPJ
Inválido"**) da tela de Cliente — inclusive o mesmo comportamento de exibir
as duas mensagens em sequência quando o CNPJ é inválido.

### Gerência de Fornecedor

Mesmo padrão da Gerência de Cliente: busca por **Código** ou **Nome**, combo
**"Fornecedores Ativos"** / **"Fornecedores Inativos"**, e os botões
**Adicionar**, **Alterar**, **Excluir** (desativa, com confirmação "Deseja
realmente desativar..."), **Consultar** (detalhes), **Ativar** (só na lista
de inativos), **Imprimir**, **Sair**. Selecionar nenhuma linha antes de
Alterar/Excluir/Consultar mostra "Selecione um fornecedor".

> Observação: a tabela desta tela reaproveita os cabeçalhos de coluna da
> tela de Cliente — a terceira coluna aparece rotulada "CPF", mas na
> realidade mostra o CNPJ do fornecedor.

## 5. Funcionários

### Cadastro de Funcionário

Duas abas.

**Aba "Dados Pessoais":** Nome completo, CPF, RG, Data de Nasc., Sexo,
Celular, Telefone, E-mail (mesmos formatos das telas anteriores).

**Aba "Endereço e Acesso":**
- CEP, UF, Cidade, Endereço
- **Salário**
- **Login** — nome de usuário para acessar o sistema (usado na tela de
  Login).
- **Senha** — senha de acesso. As senhas são armazenadas de forma segura
  (hash BCrypt), nunca em texto puro no banco de dados.
- **Cargo** — Operador, Super Operador, Administrador ou Gerente (ver tabela
  de permissões na seção 2).

Botões: **Salvar**, **Cancelar**, **Imprimir**. A validação de campos
obrigatórios e de CPF cobre os mesmos campos da aba "Dados Pessoais"
(Nome, CPF, RG, Data de Nasc., Celular, Telefone, E-mail, CEP, Endereço);
Login, Senha, Salário e Cargo não são validados como obrigatórios pela tela.
Assim como em Cliente, um CPF inválido faz o sistema mostrar **"CPF
Inválido"** seguido de **"Existem campos vazios"** em sequência.

> **Nota sobre o campo Senha ao alterar um funcionário existente:** ao abrir
> um funcionário para **Alterar**, o campo Senha vem preenchido com o valor
> atualmente gravado (já criptografado). Se você salvar sem tocar nesse
> campo, o sistema reconhece que o valor já é um hash e **mantém a senha
> atual sem alterá-la**; só é recriptografado (e portanto trocado) o que
> você efetivamente digitar de novo ali. Ou seja, é seguro deixar o campo
> como está para não mexer na senha, ou apagá-lo e digitar uma nova senha
> para trocá-la.

### Gerência de Funcionário

Mesmo padrão das telas anteriores: busca por Código/Nome, combo
**"Funcionários Ativos"** / **"Funcionários Inativos"**, botões
**Adicionar**, **Alterar**, **Excluir** (desativa, com confirmação "Deseja
realmente desativar &lt;funcionário&gt;?"), **Detalhes**, **Ativar** (lista
de inativos), **Imprimir**, **Sair**.

## 6. Produtos

### Cadastro de Produto

Uma única aba, "Dados do Produto", com:

- Nome do Produto
- Código de Barras
- Marca
- Categoria (lista pré-cadastrada)
- Preço
- Quantidade (estoque)
- Valor da Unidade
- Unidade (lista pré-cadastrada, ex.: unidade, kg, caixa)
- Descrição (texto livre)

Botões: **Salvar**, **Cancelar**, **Imprimir**. Validação: Nome, Código de
Barras, Marca, Preço, Quantidade e Valor são obrigatórios — se algum
estiver vazio, aparece "Existem campos vazios".

### Gerência de Produto

- Busca por **Código**, **Nome do Produto** e/ou **Categoria** (combo com
  "Todos Produtos" + categorias cadastradas).
- **Adicionar**, **Alterar**, **Excluir**, **Detalhes**, **Imprimir**,
  **Sair**.
- Um botão adicional (ícone de engrenagem, sem rótulo de texto) abre a
  gerência de configurações de produto (categorias/unidades).

Diferente de Cliente/Fornecedor/Funcionário, **Produto não tem
Ativar/desativar**: o botão **Excluir** pergunta "Deseja realmente excluir
&lt;produto&gt;?" e, ao confirmar, remove o produto de fato (não é uma
desativação reversível).

### Consultar Produto

Janela de busca de produtos usada dentro da tela de Venda (botão "Consultar
Item") para localizar e selecionar um produto pelo nome e/ou categoria.
Botões **Pesquisar**, **Selecionar** (confirma o produto destacado na
tabela) e **Cancelar**.

## 7. Caixa

Tela "Controle de Caixa", acessada pelo Menu Principal (Vendas) ou pelo menu
"Principal → Vendas". Mostra duas tabelas: **Caixas** (histórico de
aberturas/fechamentos) e **Vendas** (vendas do caixa selecionado), além do
**Total de Vendas** do período aberto.

- **Abrir Caixa** — abre um novo caixa em nome do funcionário logado. Depois
  de aberto, habilita **Fechar Caixa**, **Bloquear Caixa** e **Iniciar
  Venda**, e desabilita o próprio botão Abrir Caixa (não é possível abrir
  dois caixas ao mesmo tempo).
- **Fechar Caixa** — encerra o caixa em aberto, some as vendas efetuadas
  nele. Depois de fechado, só é possível abrir um novo caixa (não é
  possível reabrir o anterior).
- **Bloquear Caixa** — trava a tela do Caixa (fica desabilitada) e abre uma
  tela de bloqueio que exige login novamente para continuar — útil para
  deixar o caixa temporariamente sem uso sem precisar fechá-lo.
- **Iniciar Venda** — abre a tela de Venda (seção 8) para registrar uma nova
  venda nesse caixa. Só fica habilitado com o caixa aberto.
- **Relatório** — gera um relatório em HTML de todos os caixas e abre no
  navegador.
- **Cancelar Venda** / **Detalhes** (na lista de vendas) — ficam habilitados
  ao clicar em uma venda na tabela.
- **Sair** — só é permitido fechar essa tela se não houver caixa em aberto;
  caso contrário aparece **"Feche o caixa primeiro!"**.

Se você tentar sair da tela do Caixa com um caixa aberto, feche-o primeiro
com **Fechar Caixa**.

## 8. Venda

Tela "Venda", aberta por **Iniciar Venda** no Caixa (só com caixa aberto).

Fluxo para adicionar um item à venda:

1. Digite ou leia (leitor de código de barras) o **Código de Barra** do
   produto e pressione **Enter**. O sistema busca o produto e adiciona uma
   linha na tabela de produtos da venda, com Nome, Preço Unitário e
   Quantidade (padrão 1).
2. Para alterar a quantidade antes de confirmar, edite o campo **Quantidade**
   — o **Preço Total** do item é recalculado automaticamente.
3. Alternativamente, use **Consultar Item** para abrir a tela "Consultar
   Produto" (seção 6) e escolher o produto por nome/categoria em vez de
   digitar o código de barras.

Outros campos e botões:

- **Valor da Compra** — soma automática de todos os itens já adicionados à
  venda.
- **Cancelar Item** — remove da venda o item selecionado na tabela. Se o
  funcionário logado **não** for Administrador, Super Operador ou Gerente
  (ou seja, for Operador), o sistema exige uma autenticação extra: abre uma
  tela de login "supervisor" e só remove o item se essa segunda autenticação
  for bem-sucedida.
- **Cancelar Venda** — fecha a tela de Venda sem registrar nada.
- **Fechar Venda** — abre a tela de **Pagamento** para concluir a venda.

### Pagamento

- **Valor da Compra** — total calculado a partir dos itens da venda.
- **Forma de Pagamento** — combo com Dinheiro, Cartão ou Cheque.
- **Valor Recebido** — quanto o cliente está pagando.
- **Troco** — calculado automaticamente (Valor Recebido − Valor da Compra,
  já considerando desconto se houver).
- **Desconto** — botão que exibe/oculta um campo para aplicar um valor de
  desconto manual sobre o troco calculado.
- **Venda sem cliente cadastrado** — checkbox marcada por padrão. Desmarque
  para habilitar a busca de um cliente já cadastrado (por Código ou Nome) e
  vinculá-lo à venda — o cliente selecionado aparece em "Cliente
  Selecionado".
- **Cancelar Venda** — cancela a venda inteira e fecha tanto a tela de
  Pagamento quanto a de Venda.
- **Fechar Venda** — grava a venda (com data/hora atual, vendedor = usuário
  logado, itens, valor total e, se selecionado, o cliente), registra-a no
  caixa em aberto e retorna para a tela do Caixa, onde a venda aparece na
  lista e o Total de Vendas é atualizado.
