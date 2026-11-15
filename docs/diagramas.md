# Modelagem

Diagramas do domínio **Controle de Consumo de Energia**. Todos estão em
[Mermaid](https://mermaid.js.org/) e são renderizados diretamente pelo GitHub.

- [Casos de uso](#casos-de-uso)
- [Diagrama de classes](#diagrama-de-classes)
- [Diagrama entidade-relacionamento](#diagrama-entidade-relacionamento)
- [Sequência da estimativa da conta](#sequência-da-estimativa-da-conta)
- [Arquitetura em camadas](#arquitetura-em-camadas)

## Casos de uso

```mermaid
flowchart LR
    morador(["👤 Morador"])

    subgraph sistema["API de Controle de Consumo de Energia"]
        uc1(["Manter tarifas e bandeira vigente"])
        uc2(["Manter residências"])
        uc3(["Manter aparelhos da residência"])
        uc4(["Registrar horas de uso de um aparelho"])
        uc5(["Consultar usos por aparelho"])
        uc6(["Estimar a conta do mês"])
    end

    morador --- uc1
    morador --- uc2
    morador --- uc3
    morador --- uc4
    morador --- uc5
    morador --- uc6

    uc6 -. include .-> uc5
    uc2 -. include .-> uc1
```

| Caso de uso | Descrição |
|---|---|
| Manter tarifas | Cadastrar, consultar, atualizar e excluir tarifas, informando o valor do kWh e a bandeira vigente. |
| Manter residências | Cadastrar, consultar, atualizar e excluir residências, vinculando cada uma a uma tarifa. |
| Manter aparelhos | Cadastrar, consultar, atualizar e excluir os aparelhos de uma residência, com a potência em watts. |
| Registrar uso | Informar quantas horas um aparelho ficou ligado em determinado dia. |
| Estimar a conta | Calcular o consumo em kWh e o valor estimado da conta de um mês, com o adicional da bandeira. |

## Diagrama de classes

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
```

`EstimativaConta` e `ItemEstimativa` não são persistidas: são a resposta calculada
pelo endpoint `GET /residencias/{id}/estimativa-conta`.

## Diagrama entidade-relacionamento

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
```

## Sequência da estimativa da conta

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant C as ResidenciaController
    participant S as EstimativaContaService
    participant RS as ResidenciaService
    participant UR as UsoRepository
    participant DB as PostgreSQL

    Cliente->>C: GET /residencias/{id}/estimativa-conta?mes=11&ano=2026
    C->>S: estimar(id, mes, ano)
    S->>RS: buscarPorId(id)
    RS->>DB: SELECT residencia + tarifa
    alt residência não existe
        RS-->>Cliente: 404 Residência não encontrada
    end
    RS-->>S: Residencia (com Tarifa e bandeira)
    S->>UR: usos da residência entre o 1º e o último dia do mês
    UR->>DB: SELECT uso JOIN aparelho
    UR-->>S: List~Uso~
    S->>S: agrupa por aparelho<br/>kWh = potência (W) × horas ÷ 1000
    S->>S: energia = kWh × valorKwh<br/>bandeira = kWh × adicionalBandeira
    S-->>C: EstimativaConta
    C-->>Cliente: 200 OK (JSON)
```

## Arquitetura em camadas

```mermaid
flowchart TB
    cliente["Cliente HTTP / Swagger UI"] --> controller
    subgraph app["Spring Boot"]
        controller["controller<br/>recebe a requisição e valida a entrada (@Valid)"]
        service["service<br/>regras de negócio e cálculo da estimativa"]
        repository["repository<br/>Spring Data JPA"]
        model["model<br/>entidades JPA + Bean Validation"]
        controller --> service --> repository
        service -.-> model
        repository -.-> model
    end
    repository --> db[("PostgreSQL<br/>schema versionado com Flyway")]
```
