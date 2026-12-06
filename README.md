# Controle de Consumo de Energia

[![CI](https://github.com/Joloano/controle-consumo-energia/actions/workflows/ci.yml/badge.svg)](https://github.com/Joloano/controle-consumo-energia/actions/workflows/ci.yml)

API REST para controlar o consumo de energia elétrica de residências. Cada residência tem
aparelhos, cada aparelho tem registros de uso, e a API estima a conta de luz do mês a partir
da **potência** dos aparelhos, das **horas de uso** e da **bandeira tarifária** vigente.

Trabalho da disciplina de Programação Orientada a Objetos para Web II (UFSM).

## Sumário

- [Tecnologias](#tecnologias)
- [Domínio](#domínio)
- [Diagramas](#diagramas)
- [Como executar](#como-executar)
- [Autenticação](#autenticação)
- [Endpoints](#endpoints)
- [Estimativa da conta](#estimativa-da-conta)
- [Regras de negócio](#regras-de-negócio)
- [Respostas de erro](#respostas-de-erro)
- [Testes](#testes)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Fluxo de desenvolvimento](#fluxo-de-desenvolvimento)

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 17 + Spring Boot 3.3.5 | Base da aplicação |
| Spring Web | Controllers REST e JSON |
| Spring Data JPA / Hibernate | Persistência |
| Bean Validation | Validação dos dados de entrada |
| Spring Security + JWT (java-jwt, Auth0) | Login, token e controle de acesso por perfil |
| Flyway | Criação e versionamento do banco |
| PostgreSQL 16 | Banco de dados |
| Lombok | Getters, setters e construtores |
| Postman / Newman | Coleção de requisições para testar a API |
| springdoc-openapi (Swagger UI) | Documentação interativa |
| JUnit 5, MockMvc e H2 | Testes de integração |
| Docker e Docker Compose | Imagem da API e containers da API e do banco |
| GitHub Actions | Build, testes e subida do Compose a cada push e pull request |

## Domínio

| Entidade | O que representa | Relacionamento |
|---|---|---|
| `Tarifa` | Valor do kWh e a bandeira tarifária vigente, com o adicional por kWh | 1 tarifa : N residências |
| `Residencia` | Casa ou apartamento cujo consumo é controlado | N residências : 1 tarifa |
| `Aparelho` | Equipamento elétrico da residência, com a potência em watts | N aparelhos : 1 residência |
| `Uso` | Horas em que um aparelho ficou ligado em um dia | N usos : 1 aparelho |

Bandeiras: `VERDE`, `AMARELA`, `VERMELHA_PATAMAR_1` e `VERMELHA_PATAMAR_2`.

O PDF com a descrição do projeto, o diagrama ER e o diagrama de classes está em
[docs/documentacao-projeto.pdf](docs/documentacao-projeto.pdf). Ele é gerado a partir dos diagramas:

```bash
python docs/pdf/gerar_documentacao.py
msedge --headless --no-pdf-header-footer --print-to-pdf=docs/documentacao-projeto.pdf docs/documentacao-projeto.html
```

## Diagramas

Os diagramas estão em [Mermaid](https://mermaid.js.org/), então o GitHub os desenha direto aqui.

### Casos de uso

```mermaid
flowchart LR
    morador(["👤 Usuário"])
    admin(["👤 Administrador"])

    subgraph sistema["API de Controle de Consumo de Energia"]
        uc1(["Manter tarifas e bandeira vigente"])
        uc2(["Manter residências"])
        uc3(["Manter aparelhos da residência"])
        uc4(["Registrar horas de uso de um aparelho"])
        uc5(["Consultar usos por aparelho"])
        uc6(["Estimar a conta do mês"])
        uc7(["Fazer login (token JWT)"])
        uc8(["Manter usuários"])
    end

    admin --- uc1
    admin --- uc8
    admin -. herda .-> morador
    morador --- uc7
    morador --- uc2
    morador --- uc3
    morador --- uc4
    morador --- uc5
    morador --- uc6

    uc6 -. include .-> uc5
    uc2 -. include .-> uc1
```

| Caso de uso | Quem usa |
|---|---|
| Fazer login (token JWT) | Usuário e administrador |
| Manter residências, aparelhos e usos | Usuário e administrador |
| Estimar a conta do mês | Usuário e administrador |
| Manter tarifas e bandeira vigente | Somente o administrador (qualquer usuário consulta) |
| Manter usuários | Somente o administrador |

### Diagrama de classes

```mermaid
classDiagram
    direction LR

    class Tarifa {
        -Long id
        -String nome
        -BigDecimal valorKwh
        -BandeiraTarifaria bandeira
        -BigDecimal adicionalBandeira
    }

    class Residencia {
        -Long id
        -String nome
        -String endereco
        -String cidade
        -String uf
        -Integer numeroMoradores
    }

    class Aparelho {
        -Long id
        -String nome
        -Integer potenciaWatts
        -CategoriaAparelho categoria
    }

    class Uso {
        -Long id
        -LocalDate data
        -BigDecimal horas
        -String observacao
    }

    class Usuario {
        -Long id
        -String nome
        -String login
        -String senha
        -Perfil perfil
        +getAuthorities()
    }

    class Perfil {
        <<enumeration>>
        ADMIN
        USUARIO
    }

    class BandeiraTarifaria {
        <<enumeration>>
        VERDE
        AMARELA
        VERMELHA_PATAMAR_1
        VERMELHA_PATAMAR_2
    }

    class CategoriaAparelho {
        <<enumeration>>
        CLIMATIZACAO
        COZINHA
        ILUMINACAO
        ENTRETENIMENTO
        LAVANDERIA
        HIGIENE
        OUTROS
    }

    class EstimativaConta {
        <<record>>
        +Long residenciaId
        +String residencia
        +int mes
        +int ano
        +BandeiraTarifaria bandeira
        +BigDecimal valorKwh
        +BigDecimal adicionalBandeira
        +BigDecimal consumoTotalKwh
        +BigDecimal valorEnergia
        +BigDecimal valorAdicionalBandeira
        +BigDecimal valorTotal
    }

    class ItemEstimativa {
        <<record>>
        +Long aparelhoId
        +String aparelho
        +Integer potenciaWatts
        +BigDecimal horasUso
        +BigDecimal consumoKwh
        +BigDecimal custoEstimado
    }

    Tarifa "1" <-- "0..*" Residencia : tarifa
    Residencia "1" <-- "0..*" Aparelho : residencia
    Aparelho "1" <-- "0..*" Uso : aparelho
    Tarifa --> BandeiraTarifaria
    Aparelho --> CategoriaAparelho
    EstimativaConta "1" *-- "0..*" ItemEstimativa : itens
    EstimativaConta ..> Residencia : calculada para
    Usuario --> Perfil
```

`EstimativaConta` e `ItemEstimativa` não são persistidas: são a resposta calculada pelo
endpoint `GET /residencias/{id}/estimativa-conta`. `Usuario` implementa `UserDetails`, do
Spring Security.

### Diagrama entidade-relacionamento

```mermaid
erDiagram
    TARIFA ||--o{ RESIDENCIA : "é aplicada a"
    RESIDENCIA ||--o{ APARELHO : possui
    APARELHO ||--o{ USO : registra

    TARIFA {
        bigint id PK
        varchar nome UK
        numeric valor_kwh
        varchar bandeira
        numeric adicional_bandeira
    }

    RESIDENCIA {
        bigint id PK
        varchar nome
        varchar endereco
        varchar cidade
        char uf
        integer numero_moradores "opcional"
        bigint tarifa_id FK
    }

    APARELHO {
        bigint id PK
        varchar nome "único por residência"
        integer potencia_watts
        varchar categoria
        bigint residencia_id FK
    }

    USO {
        bigint id PK
        bigint aparelho_id FK
        date data_uso
        numeric horas
        varchar observacao "opcional"
    }

    USUARIO {
        bigint id PK
        varchar nome
        varchar login UK
        varchar senha "BCrypt"
        varchar perfil
    }
```

A tabela `USUARIO` é independente: serve só para a autenticação.

### Sequência da estimativa da conta

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant C as ResidenciaController
    participant S as EstimativaContaService
    participant RS as ResidenciaService
    participant UR as UsoRepository
    participant DB as PostgreSQL

    Cliente->>C: GET /residencias/{id}/estimativa-conta?mes=11&ano=2026 (Bearer token)
    Note over Cliente,C: o SecurityFilter valida o token antes (401 se faltar)
    C->>S: estimar(id, mes, ano)
    S->>RS: buscarOuFalhar(id)
    RS->>DB: SELECT residencia + tarifa
    alt residência não existe
        RS-->>Cliente: RecursoNaoEncontradoException, 404
    end
    RS-->>S: Residencia (com Tarifa e bandeira)
    S->>UR: usos da residência entre o 1º e o último dia do mês
    UR->>DB: SELECT uso JOIN aparelho
    UR-->>S: List~Uso~
    S->>S: agrupa por aparelho<br/>kWh = potência (W) × horas ÷ 1000
    S->>S: energia = kWh × valorKwh<br/>bandeira = kWh × adicionalBandeira
    S-->>C: EstimativaConta
    C-->>Cliente: ResponseEntity.ok, 200 (JSON)
```

### Arquitetura em camadas

```mermaid
flowchart TB
    cliente["Cliente HTTP / Swagger UI / Postman"] --> filtro
    subgraph app["Spring Boot"]
        filtro["infra.security<br/>SecurityFilter valida o token JWT"]
        controller["controller<br/>recebe o DTO, valida (@Valid) e devolve ResponseEntity"]
        service["service<br/>regras de negócio e cálculo da estimativa"]
        repository["repository<br/>Spring Data JPA"]
        model["model<br/>entidades JPA"]
        dto["dto<br/>records Request e Response"]
        infra["infra<br/>TratadorDeErros"]
        filtro --> controller --> service --> repository
        controller -.-> dto
        service -.-> model
        repository -.-> model
        service -. exceções .-> infra
    end
    repository --> db[("PostgreSQL<br/>schema versionado com Flyway")]
```

As classes de cada camada (controller, service, repository, segurança e tratamento de erros)
estão no diagrama "Classes da aplicação" em [docs/diagramas.md](docs/diagramas.md#classes-da-aplicação).

## Como executar

### Tudo no Docker (API + banco)

```bash
docker compose up -d --build
```

O `Dockerfile` compila o projeto com Maven em uma imagem e roda o jar em outra, só com o JRE.
O `docker-compose.yml` sobe dois serviços: `db` (PostgreSQL, porta 5434 no host) e `api`
(porta 8080), que só inicia depois que o banco passa no healthcheck. Dentro da rede do Compose a API
acessa o banco por `jdbc:postgresql://db:5432/controle_consumo_energia`. Para parar: `docker compose down`
(acrescente `-v` para apagar os dados).

O CI do GitHub repete esse processo a cada pull request: sobe o Compose, faz login e confere a
estimativa dos dados de exemplo.

### Rodando a API pela IDE

**Pré-requisitos:** JDK 17 e Docker (ou um PostgreSQL já instalado).

1. Suba só o banco:

   ```bash
   docker compose up -d db
   ```

   Sobe o container `controle-consumo-energia-db` com o banco `controle_consumo_energia`
   (usuário `energia`, senha `energia`) na porta 5434.

2. Rode a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

   No Windows use `mvnw.cmd spring-boot:run`, ou abra o projeto no IntelliJ e execute `EnergiaApplication`.

3. Acesse o Swagger: <http://localhost:8080/swagger-ui.html>

Na primeira execução o Flyway cria as tabelas e insere dados de exemplo
(3 tarifas, 3 residências, 6 aparelhos e 12 usos).

A conexão pode ser alterada por variáveis de ambiente:

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5434/controle_consumo_energia` |
| `DB_USER` | `energia` |
| `DB_PASSWORD` | `energia` |
| `JWT_SECRET` | segredo de desenvolvimento (troque em produção) |

## Autenticação

A API usa Spring Security com token JWT, como na Aula 3. Todas as rotas exigem token, exceto o
login e o Swagger.

1. Faça o login em `POST /login`:

   ```json
   { "login": "admin", "senha": "admin123" }
   ```

   A resposta traz o token: `{ "token": "eyJhbGciOi...", "tipo": "Bearer" }`.

2. Envie o token no header de cada requisição: `Authorization: Bearer <token>`.
   No Swagger, clique em **Authorize** e cole o token.

| Usuário | Senha | Perfil | Pode |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | Tudo, inclusive cadastrar, alterar e excluir tarifas e cadastrar usuários |
| `usuario` | `user123` | `USUARIO` | Residências, aparelhos, usos, estimativa e consulta de tarifas |

| Situação | Status |
|---|---|
| Sem token ou token inválido/expirado | 401 |
| Login ou senha errados | 401 |
| Token válido, mas sem o perfil exigido | 403 |

Como funciona: o `AutenticacaoController` usa o `AuthenticationManager`, que busca o usuário pelo
`AutenticacaoService` (um `UserDetailsService` customizado) e confere a senha com BCrypt. O
`TokenServiceJWT` gera o token (válido por 2 horas) e o `SecurityFilter` valida o token em cada
requisição. As regras de acesso ficam no `SecurityConfig`.

## Endpoints

Os quatro recursos seguem o mesmo padrão de CRUD:

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| `POST` | `/{recurso}` | Cadastrar | 201 |
| `GET` | `/{recurso}` | Buscar todos | 200 |
| `GET` | `/{recurso}/{id}` | Buscar por id | 200 |
| `PUT` | `/{recurso}/{id}` | Atualizar | 200 |
| `DELETE` | `/{recurso}/{id}` | Excluir | 204 |

| Recurso | Rota | Filtro na listagem |
|---|---|---|
| Tarifas | `/tarifas` | |
| Residências | `/residencias` | |
| Aparelhos | `/aparelhos` | `?residenciaId=1` |
| Usos | `/usos` | `?aparelhoId=1` |

Além deles:

| Método | Rota | Descrição | Perfil |
|---|---|---|---|
| `POST` | `/login` | Login, devolve o token JWT | público |
| `POST` | `/usuarios` | Cadastrar usuário | ADMIN |
| `GET` | `/usuarios` e `/usuarios/{id}` | Consultar usuários | ADMIN |

E o endpoint de cálculo:

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/residencias/{id}/estimativa-conta` | Estimativa da conta do mês (`?mes=11&ano=2026`, opcionais) |

### Exemplos de corpo

A API recebe e devolve DTOs (`XxxRequest` e `XxxResponse`), nunca as entidades. Os relacionamentos
são informados pelo id (`tarifaId`, `residenciaId`, `aparelhoId`); na resposta voltam o id e o nome
do objeto relacionado. O `POST` devolve `201 Created` com o header `Location` apontando para o
recurso criado.

```jsonc
// POST /tarifas
{ "nome": "RGE Sul - Residencial B1", "valorKwh": 0.85, "bandeira": "AMARELA", "adicionalBandeira": 0.01885 }

// POST /residencias
{ "nome": "Casa da Família Silva", "endereco": "Rua das Acácias, 120", "cidade": "Santa Maria",
  "uf": "RS", "numeroMoradores": 4, "tarifaId": 1 }

// POST /aparelhos
{ "nome": "Chuveiro elétrico", "potenciaWatts": 5500, "categoria": "HIGIENE", "residenciaId": 1 }

// POST /usos
{ "aparelhoId": 1, "data": "2026-11-10", "horas": 1.5, "observacao": "Banhos da família" }
```

Categorias de aparelho: `CLIMATIZACAO`, `COZINHA`, `ILUMINACAO`, `ENTRETENIMENTO`, `LAVANDERIA`,
`HIGIENE` e `OUTROS`.

### Postman

A coleção [docs/postman/controle-consumo-energia.postman_collection.json](docs/postman/controle-consumo-energia.postman_collection.json)
tem todos os endpoints, organizados em pastas (Autenticação, Tarifas, Residências, Aparelhos, Usos,
Estimativa e Limpeza), com os casos de erro e testes automáticos de status.

1. No Postman, clique em **Import** e escolha o arquivo.
2. Rode **Autenticação > Login como ADMIN**: o token fica salvo na variável `token` e vai em todas as
   requisições.
3. Rode as pastas na ordem, ou a coleção inteira pelo **Run collection**: os ids criados ficam salvos
   em variáveis (`tarifaId`, `residenciaId`, `aparelhoId`, `usoId`).

O CI roda a coleção inteira com o Newman contra a API no Docker Compose.

Chamadas equivalentes para o cliente HTTP do IntelliJ ou do VS Code estão em
[docs/requisicoes.http](docs/requisicoes.http).

## Estimativa da conta

`GET /residencias/{id}/estimativa-conta` soma os usos registrados no mês para todos os aparelhos
da residência e aplica a tarifa vinculada a ela:

```text
consumo (kWh)         = potência (W) × horas de uso ÷ 1000
valor da energia      = consumo total × valor do kWh
adicional da bandeira = consumo total × adicional da bandeira
total                 = valor da energia + adicional da bandeira
```

Sem `mes` e `ano` a API considera o mês atual. O consumo é arredondado em 3 casas e os valores
em reais em 2 casas.

Com os dados de exemplo, `GET /residencias/1/estimativa-conta?mes=11&ano=2026` devolve:

```json
{
  "residenciaId": 1,
  "residencia": "Casa da Familia Silva",
  "mes": 11,
  "ano": 2026,
  "tarifa": "RGE Sul - Residencial B1",
  "bandeira": "AMARELA",
  "valorKwh": 0.85000,
  "adicionalBandeira": 0.01885,
  "consumoTotalKwh": 42.000,
  "valorEnergia": 35.70,
  "valorAdicionalBandeira": 0.79,
  "valorTotal": 36.49,
  "itens": [
    { "aparelhoId": 3, "aparelho": "Ar-condicionado 12000 BTU", "potenciaWatts": 1400, "horasUso": 14.00, "consumoKwh": 19.600, "custoEstimado": 17.03 },
    { "aparelhoId": 1, "aparelho": "Chuveiro eletrico", "potenciaWatts": 5500, "horasUso": 2.00, "consumoKwh": 11.000, "custoEstimado": 9.56 },
    { "aparelhoId": 2, "aparelho": "Geladeira", "potenciaWatts": 150, "horasUso": 72.00, "consumoKwh": 10.800, "custoEstimado": 9.38 },
    { "aparelhoId": 4, "aparelho": "Televisao 50 polegadas", "potenciaWatts": 120, "horasUso": 5.00, "consumoKwh": 0.600, "custoEstimado": 0.52 }
  ]
}
```

Conferindo: 42 kWh × R$ 0,85 = R$ 35,70 de energia e 42 kWh × R$ 0,01885 = R$ 0,79 de bandeira
amarela, total de R$ 36,49.

Para simular outra bandeira, atualize a tarifa com `PUT /tarifas/{id}` e consulte a estimativa de novo.

## Regras de negócio

| Regra | Status |
|---|---|
| Nome da tarifa é único (sem diferenciar maiúsculas de minúsculas) | 400 |
| Bandeira `VERDE` não aceita adicional; as demais exigem adicional maior que 0 | 400 |
| Tarifa vinculada a alguma residência não pode ser excluída | 400 |
| Residência com aparelhos cadastrados não pode ser excluída | 400 |
| Não pode haver dois aparelhos com o mesmo nome na mesma residência | 400 |
| Aparelho com usos registrados não pode ser excluído | 400 |
| A data do uso não pode ser futura | 400 |
| A soma das horas de um aparelho no mesmo dia não pode passar de 24 | 400 |
| Tarifa, residência ou aparelho informado no corpo precisa existir | 404 |
| Mês fora de 1 a 12 ou ano fora de 2000 a 2100 na estimativa | 400 |

As validações de campo (obrigatoriedade, tamanho, faixa de valores) ficam nos DTOs de entrada,
com Bean Validation e `@Valid` no `POST` e no `PUT`. As regras acima ficam nos services, que lançam
`RegraNegocioException` (400) ou `RecursoNaoEncontradoException` (404). A service não conhece HTTP:
quem transforma a exceção em resposta é o `TratadorDeErros`, no pacote `infra`.

## Respostas de erro

Todos os erros seguem o mesmo formato e nunca trazem o stacktrace
(`server.error.include-stacktrace=never`). Em erros de validação, `campos` traz a mensagem de cada campo:

```json
{
  "timestamp": "2026-11-15T10:30:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "caminho": "/aparelhos",
  "campos": {
    "potenciaWatts": "A potência deve ser maior que 0",
    "residenciaId": "A residência é obrigatória"
  }
}
```

## Testes

```bash
./mvnw verify
```

São 54 testes de integração com MockMvc. Eles sobem a aplicação inteira em um banco H2 em memória
no modo PostgreSQL, usando as mesmas migrations do Flyway, então não precisam de Docker.
Cobrem os CRUDs, as validações, as regras de negócio, o cálculo da estimativa e a segurança
(login, 401 sem token, 403 sem perfil). Os testes dos CRUDs usam `@WithMockUser`; o
`AutenticacaoTest` faz o fluxo real com token.

## Estrutura do projeto

```text
src/main/java/br/ufsm/energia
├── controller   recebe as requisições HTTP, chama o service e devolve ResponseEntity
├── service      regras de negócio e cálculo da estimativa
├── repository   interfaces Spring Data JPA
├── model        entidades JPA e enums
├── dto          records de entrada (Request) e saída (Response) com as validações
├── exception    exceções de negócio (RegraNegocioException, RecursoNaoEncontradoException)
└── infra        TratadorDeErros (@RestControllerAdvice) e corpo padrão de erro
    └── security SecurityConfig, SecurityFilter, TokenServiceJWT e AutenticacaoService

src/main/resources
├── application.properties
└── db/migration  V1 a V4 criam as tabelas; V5 insere os dados de exemplo; V6 cria os usuários
```

## Fluxo de desenvolvimento

O projeto foi construído em etapas, cada uma com sua issue, seu branch e seu pull request,
com o CI validando o build antes do merge:

| Etapa | Issue | Pull request |
|---|---|---|
| Diagramas de modelagem | [#1](https://github.com/Joloano/controle-consumo-energia/issues/1) | [#9](https://github.com/Joloano/controle-consumo-energia/pull/9) |
| Estrutura do projeto, erros e CI | [#2](https://github.com/Joloano/controle-consumo-energia/issues/2) | [#10](https://github.com/Joloano/controle-consumo-energia/pull/10) |
| CRUD de Tarifa | [#3](https://github.com/Joloano/controle-consumo-energia/issues/3) | [#11](https://github.com/Joloano/controle-consumo-energia/pull/11) |
| CRUD de Residencia | [#4](https://github.com/Joloano/controle-consumo-energia/issues/4) | [#12](https://github.com/Joloano/controle-consumo-energia/pull/12) |
| CRUD de Aparelho | [#5](https://github.com/Joloano/controle-consumo-energia/issues/5) | [#13](https://github.com/Joloano/controle-consumo-energia/pull/13) |
| CRUD de Uso e dados de exemplo | [#6](https://github.com/Joloano/controle-consumo-energia/issues/6) | [#14](https://github.com/Joloano/controle-consumo-energia/pull/14) |
| Estimativa da conta | [#7](https://github.com/Joloano/controle-consumo-energia/issues/7) | [#15](https://github.com/Joloano/controle-consumo-energia/pull/15) |
| Documentação final | [#8](https://github.com/Joloano/controle-consumo-energia/issues/8) | [#16](https://github.com/Joloano/controle-consumo-energia/pull/16) |
| Boas práticas REST e JPA (DTOs, ResponseEntity, exceções) | [#17](https://github.com/Joloano/controle-consumo-energia/issues/17) | [#21](https://github.com/Joloano/controle-consumo-energia/pull/21) |
| Spring Security com JWT | [#18](https://github.com/Joloano/controle-consumo-energia/issues/18) | [#22](https://github.com/Joloano/controle-consumo-energia/pull/22) |
| Docker (Dockerfile e Compose) | [#19](https://github.com/Joloano/controle-consumo-energia/issues/19) | [#23](https://github.com/Joloano/controle-consumo-energia/pull/23) |
| Coleção do Postman e PDF da documentação | [#20](https://github.com/Joloano/controle-consumo-energia/issues/20) | |

## Licença

[MIT](LICENSE)
