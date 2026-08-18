# Programa Gestao de Compras

Este app e um sistema simples para controle de compras e suprimentos.

## O que ele faz

O programa permite cadastrar produtos, fornecedores e compras realizadas. Com esses registros, ele ajuda a acompanhar o historico de compras, valores gastos, quantidades compradas e relatorios basicos para analise.

## Funcionalidades principais

- Cadastro de produtos.
- Cadastro de fornecedores.
- Registro de compras com produto, fornecedor, quantidade, valor, data e descricao.
- Edicao e exclusao de registros.
- Filtros por data, produto e fornecedor.
- Relatorios simples de BI, como ranking de produtos, gastos mensais, curva ABC de fornecedores e visao geral das compras.

## Como funciona

Ao abrir o programa, a tela principal mostra abas para acessar as areas de compras, produtos, fornecedores e relatorios.

Primeiro, cadastre pelo menos um produto e um fornecedor. Depois disso, ja e possivel registrar compras. As informacoes ficam salvas em arquivos de dados, para que continuem disponiveis quando o programa for aberto novamente.

## Como executar

Na pasta do projeto, compile os arquivos Java:

```powershell
javac -encoding UTF-8 src\Main.java src\ui\*.java src\services\*.java src\models\*.java src\exceptions\*.java
```

Depois execute o app:

```powershell
java src.Main
```

## Observacao

Os dados do sistema sao salvos automaticamente em uma pasta local do usuario chamada `.gestao-compras-recap`.
