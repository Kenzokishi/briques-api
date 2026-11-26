# briques-api

[![CI](https://github.com/Kenzokishi/briques-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Kenzokishi/briques-api/actions/workflows/ci.yml)

API em Java do [Controle de briques](https://github.com/Kenzokishi/controle-de-briques), o app que fiz para um revendedor de peças de computador. O app original guarda tudo no navegador. Esta API leva as mesmas regras para um servidor com banco de dados e login.

<img src="docs/swagger.png" alt="Documentação da API no Swagger" width="100%">

## As regras do negócio

Na revenda de peças, quase nenhuma venda é simples:

- **Rolo:** o cliente paga parte com uma peça. A peça entra no estoque com custo igual ao valor que foi dado a ela e fica ligada à venda de origem.
- **Fiado:** parte do dinheiro fica para depois. A API guarda cada pagamento e calcula o saldo.
- **Desmonte:** um kit vira peças avulsas, e o custo do kit é dividido entre elas pelo valor estimado de cada uma. A última peça fica com a diferença dos centavos, para a soma bater.
- **Lucro de verdade:** lucro = valor da venda − custo do item − taxas. Ele só conta como **confirmado** quando todo o dinheiro entrou e as peças do rolo já foram vendidas. Antes disso, fica **a confirmar**.

## Endpoints

| Método | Rota | O que faz |
| --- | --- | --- |
| POST | `/auth/login` | Entra e recebe um token JWT |
| GET | `/itens` | Estoque, do item mais antigo para o mais novo (filtros por status e categoria) |
| POST | `/itens` | Registra uma compra |
| POST | `/itens/{id}/desmontar` | Desmonta um kit em peças |
| POST | `/vendas` | Registra uma venda, com rolos e pagamento parcial |
| GET | `/vendas?fiado=true` | Vendas que ainda têm saldo a receber |
| POST | `/vendas/{id}/pagamentos` | Registra um pagamento do fiado |
| GET | `/relatorios/mes?mes=2026-11` | Faturamento, lucro confirmado e a confirmar, fiado e estoque parado há mais de 30 dias |

A documentação completa fica em `/docs` (Swagger).

## Stack

Java 21, Spring Boot 3 (Web, Data JPA, Validation, Security), JWT com o resource server do Spring Security, PostgreSQL, Flyway, springdoc-openapi, JUnit 5 com MockMvc, Docker e GitHub Actions.

## Rodar com Docker

```bash
cp .env.example .env    # defina APP_SENHA e APP_JWT_SEGREDO
docker compose up -d --build
```

- API: http://localhost:8080
- Documentação: http://localhost:8080/docs

O Flyway cria as tabelas na primeira subida (`src/main/resources/db/migration`).

## Rodar sem Docker

Precisa do Java 21, do Maven e de um PostgreSQL com o banco `briques`.

```bash
export APP_SENHA=minha-senha
export APP_JWT_SEGREDO=um-texto-aleatorio-com-pelo-menos-32-caracteres
mvn spring-boot:run
```

O arquivo [`requests.http`](requests.http) tem as chamadas prontas para testar no VS Code ou no IntelliJ.

## Testes

```bash
mvn verify
```

São 14 testes:
- unitários para a divisão de custo do desmonte e para as contas de lucro, saldo e situação;
- de integração, com MockMvc e um PostgreSQL de verdade (`DATABASE_URL_TEST`): login, validação, venda com rolo e fiado até o lucro ser confirmado, venda duplicada, pagamento acima do saldo, desmonte e relatório do mês com estoque parado.

O relógio da aplicação é um `Clock` injetado, então os testes usam uma data fixa. No GitHub Actions, o CI sobe um PostgreSQL, roda o `mvn verify` e testa o build da imagem Docker.

## Estrutura

```
src/main/java/br/com/kenzokishi/briques/
  auth/        login e emissão do token
  config/      segurança, JWT, relógio e OpenAPI
  item/        estoque, compra e desmonte (Rateio.java divide o custo)
  venda/       vendas, rolos, pagamentos (Negocio.java faz as contas)
  relatorio/   resumo do mês
  comum/       erros e respostas no padrão Problem Details
```

## Licença

MIT
