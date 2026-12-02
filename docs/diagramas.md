# Modelagem

Diagramas do domínio **Controle de Consumo de Energia**. Todos estão em
[Mermaid](https://mermaid.js.org/) e são renderizados diretamente pelo GitHub.

- [Casos de uso](#casos-de-uso)
- [Diagrama de classes](#diagrama-de-classes)
- [Classes da aplicação](#classes-da-aplicação)
- [Diagrama entidade-relacionamento](#diagrama-entidade-relacionamento)
- [Sequência da estimativa da conta](#sequência-da-estimativa-da-conta)
- [Arquitetura em camadas](#arquitetura-em-camadas)

## Casos de uso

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

| Caso de uso | Descrição |
|---|---|
| Fazer login | Informar login e senha e receber o token JWT usado nas demais requisições. |
| Manter usuários | Cadastrar e consultar usuários (somente o administrador). |
| Manter tarifas | Cadastrar, atualizar e excluir tarifas com o valor do kWh e a bandeira vigente (somente o administrador); qualquer usuário consulta. |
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

`EstimativaConta` e `ItemEstimativa` não são persistidas: são a resposta calculada
pelo endpoint `GET /residencias/{id}/estimativa-conta`. `Usuario` implementa a interface
`UserDetails` do Spring Security.

## Classes da aplicação

Todos os recursos seguem o mesmo padrão em camadas. Abaixo, o de `Tarifa` e as classes de
segurança e de tratamento de erros:

```mermaid
classDiagram
    direction TB

    class TarifaController {
        -TarifaService service
        +cadastrar(TarifaRequest, UriComponentsBuilder) ResponseEntity
        +listar() ResponseEntity
        +buscarPorId(Long) ResponseEntity
        +atualizar(Long, TarifaRequest) ResponseEntity
        +excluir(Long) ResponseEntity
    }
    class TarifaService {
        -TarifaRepository repository
        +cadastrar(TarifaRequest) TarifaResponse
        +listar() List
        +buscarPorId(Long) TarifaResponse
        +atualizar(Long, TarifaRequest) TarifaResponse
        +excluir(Long) void
        ~buscarOuFalhar(Long) Tarifa
    }
    class TarifaRepository {
        <<interface>>
        +existsByNomeIgnoreCaseAndIdNot(String, Long) boolean
    }
    class TarifaRequest {
        <<record>>
        +String nome
        +BigDecimal valorKwh
        +BandeiraTarifaria bandeira
        +BigDecimal adicionalBandeira
    }
    class TarifaResponse {
        <<record>>
        +Long id
        +String nome
        +BigDecimal valorKwh
        +BandeiraTarifaria bandeira
        +BigDecimal adicionalBandeira
    }
    class TratadorDeErros {
        <<RestControllerAdvice>>
        +tratarErro404()
        +tratarRegraDeNegocio()
        +tratarDadosInvalidos()
    }
    class RegraNegocioException
    class RecursoNaoEncontradoException
    class SecurityConfig {
        +filterChain(HttpSecurity) SecurityFilterChain
        +authenticationManager() AuthenticationManager
        +passwordEncoder() PasswordEncoder
    }
    class SecurityFilter {
        +doFilterInternal()
    }
    class TokenServiceJWT {
        +gerarToken(Usuario) String
        +getSubject(String) String
    }
    class AutenticacaoController {
        +login(LoginRequest) ResponseEntity
    }
    class AutenticacaoService {
        +loadUserByUsername(String) UserDetails
    }

    TarifaController --> TarifaService
    TarifaService --> TarifaRepository
    TarifaController ..> TarifaRequest
    TarifaController ..> TarifaResponse
    TarifaService ..> RegraNegocioException : lança
    TarifaService ..> RecursoNaoEncontradoException : lança
    TratadorDeErros ..> RegraNegocioException : 400
    TratadorDeErros ..> RecursoNaoEncontradoException : 404
    SecurityConfig --> SecurityFilter
    SecurityFilter --> TokenServiceJWT
    AutenticacaoController --> TokenServiceJWT
    AutenticacaoController ..> AutenticacaoService : AuthenticationManager
```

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

    USUARIO {
        bigint id PK
        varchar nome
        varchar login UK
        varchar senha "BCrypt"
        varchar perfil
    }
```

A tabela `USUARIO` é independente: serve só para a autenticação.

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

## Arquitetura em camadas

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
