"""
Gera docs/documentacao-projeto.html a partir de docs/diagramas.md.

O HTML usa o Mermaid para desenhar os diagramas. Para gerar o PDF, rode este script e
imprima o HTML com o Chrome ou o Edge em modo headless (o README explica o comando):

    python docs/pdf/gerar_documentacao.py
    msedge --headless --print-to-pdf=docs/documentacao-projeto.pdf docs/documentacao-projeto.html
"""
import html
import pathlib
import re

DOCS = pathlib.Path(__file__).resolve().parent.parent
DIAGRAMAS = (DOCS / "diagramas.md").read_text(encoding="utf-8")


def diagrama(titulo_secao: str) -> str:
    """Devolve o primeiro bloco mermaid da seção com o título informado."""
    secao = DIAGRAMAS.split(f"## {titulo_secao}\n", 1)[1].split("\n## ", 1)[0]
    bloco = re.search(r"```mermaid\n(.*?)```", secao, re.S).group(1)
    return f'<pre class="mermaid">{html.escape(bloco)}</pre>'


CORPO = f"""
<header class="capa">
  <p class="disciplina">Programação Orientada a Objetos para Web II · UFSM</p>
  <h1>API de Controle de Consumo de Energia</h1>
  <p class="subtitulo">Descrição do projeto, diagrama entidade-relacionamento e diagrama de classes</p>
  <p class="repo">Repositório: github.com/Joloano/controle-consumo-energia</p>
</header>

<h2>1. Descrição do projeto</h2>
<p>API REST para controlar o consumo de energia elétrica de residências. Cada residência está
vinculada a uma <b>tarifa</b> (valor do kWh e bandeira tarifária vigente), possui <b>aparelhos</b>
com a potência em watts, e cada aparelho tem <b>registros de uso</b> com as horas em que ficou
ligado em cada dia. A partir desses dados a API estima a conta de luz do mês.</p>

<h3>Estimativa da conta</h3>
<p>O endpoint <code>GET /residencias/{{id}}/estimativa-conta?mes=11&amp;ano=2026</code> soma os usos
do mês de todos os aparelhos da residência e aplica a tarifa:</p>
<pre class="formula">consumo (kWh)         = potência (W) × horas de uso ÷ 1000
valor da energia      = consumo total × valor do kWh
adicional da bandeira = consumo total × adicional da bandeira
total                 = valor da energia + adicional da bandeira</pre>
<p>Exemplo com os dados iniciais: 42 kWh × R$ 0,85 = R$ 35,70 de energia, mais
42 kWh × R$ 0,01885 = R$ 0,79 de bandeira amarela, total de R$ 36,49.</p>

<h3>Tecnologias</h3>
<table>
  <tr><th>Tecnologia</th><th>Uso</th></tr>
  <tr><td>Java 17 e Spring Boot 3.3</td><td>Base da aplicação (Spring Web)</td></tr>
  <tr><td>Spring Data JPA e Hibernate</td><td>Persistência, relacionamentos <code>@ManyToOne</code></td></tr>
  <tr><td>PostgreSQL e Flyway</td><td>Banco de dados e migrations versionadas (V1 a V6)</td></tr>
  <tr><td>Bean Validation</td><td>Validação dos DTOs de entrada com <code>@Valid</code></td></tr>
  <tr><td>Spring Security e JWT</td><td>Login, token Bearer e acesso por perfil (ADMIN e USUARIO)</td></tr>
  <tr><td>springdoc-openapi</td><td>Documentação no Swagger UI</td></tr>
  <tr><td>Lombok</td><td>Getters, setters e construtores</td></tr>
  <tr><td>Docker e Docker Compose</td><td>Banco e API em containers</td></tr>
  <tr><td>Postman</td><td>Coleção com todos os endpoints para teste</td></tr>
  <tr><td>JUnit 5, MockMvc e H2</td><td>Testes de integração, rodando no GitHub Actions</td></tr>
</table>

<h3>Endpoints</h3>
<table>
  <tr><th>Método</th><th>Rota</th><th>Descrição</th><th>Acesso</th></tr>
  <tr><td>POST</td><td>/login</td><td>Login, devolve o token JWT</td><td>público</td></tr>
  <tr><td>POST, GET</td><td>/usuarios, /usuarios/{{id}}</td><td>Cadastro e consulta de usuários</td><td>ADMIN</td></tr>
  <tr><td>POST, PUT, DELETE</td><td>/tarifas, /tarifas/{{id}}</td><td>Manter tarifas e bandeira vigente</td><td>ADMIN</td></tr>
  <tr><td>GET</td><td>/tarifas, /tarifas/{{id}}</td><td>Consultar tarifas</td><td>autenticado</td></tr>
  <tr><td>CRUD</td><td>/residencias</td><td>Residências (tarifa informada por <code>tarifaId</code>)</td><td>autenticado</td></tr>
  <tr><td>CRUD</td><td>/aparelhos</td><td>Aparelhos (filtro <code>?residenciaId=</code>)</td><td>autenticado</td></tr>
  <tr><td>CRUD</td><td>/usos</td><td>Horas de uso por dia (filtro <code>?aparelhoId=</code>)</td><td>autenticado</td></tr>
  <tr><td>GET</td><td>/residencias/{{id}}/estimativa-conta</td><td>Estimativa da conta do mês</td><td>autenticado</td></tr>
</table>
<p>Respostas: <b>201</b> com header <code>Location</code> no cadastro, <b>200</b> na consulta e na
atualização, <b>204</b> na exclusão, <b>400</b> para dados inválidos e regras de negócio,
<b>401</b> sem token, <b>403</b> sem permissão e <b>404</b> para registro inexistente.</p>

<h3>Regras de negócio</h3>
<ul>
  <li>O nome da tarifa é único; a bandeira VERDE não tem adicional e as demais exigem adicional maior que 0.</li>
  <li>Tarifa vinculada a residência, residência com aparelhos e aparelho com usos não podem ser excluídos.</li>
  <li>O nome do aparelho não se repete na mesma residência.</li>
  <li>A data do uso não pode ser futura e a soma das horas de um aparelho no mesmo dia não passa de 24.</li>
</ul>

<h3>Arquitetura</h3>
<p>Camadas controller, service e repository. Os controllers recebem e devolvem DTOs
(<code>record</code> Request e Response) com <code>ResponseEntity</code>; as services aplicam as regras
e lançam <code>RegraNegocioException</code> ou <code>RecursoNaoEncontradoException</code>, que o
<code>TratadorDeErros</code> (pacote <code>infra</code>) transforma em resposta HTTP. O
<code>SecurityFilter</code> valida o token antes de cada requisição.</p>
{diagrama("Arquitetura em camadas")}

<h2 class="quebra">2. Diagrama entidade-relacionamento</h2>
<p>Tabelas criadas pelas migrations do Flyway. Cada tarifa atende várias residências, cada residência
tem vários aparelhos e cada aparelho tem vários registros de uso. A tabela de usuários é usada só
na autenticação.</p>
{diagrama("Diagrama entidade-relacionamento")}

<h2 class="quebra">3. Diagrama de classes</h2>
<h3>Domínio (pacote model)</h3>
{diagrama("Diagrama de classes")}
<p><code>EstimativaConta</code> e <code>ItemEstimativa</code> não são persistidas: são a resposta
calculada pela estimativa. <code>Usuario</code> implementa <code>UserDetails</code> do Spring Security.</p>

<h3 class="quebra">Classes da aplicação</h3>
<p>Todos os recursos seguem o mesmo padrão; abaixo, o de Tarifa, as exceções e a segurança.</p>
{diagrama("Classes da aplicação")}

<h2 class="quebra">4. Casos de uso e sequência da estimativa</h2>
{diagrama("Casos de uso")}
{diagrama("Sequência da estimativa da conta")}
"""

PAGINA = f"""<!doctype html>
<html lang="pt-BR">
<head>
<meta charset="utf-8">
<title>API de Controle de Consumo de Energia - Documentação</title>
<style>
  @page {{ size: A4; margin: 16mm 14mm; }}
  body {{ font-family: "Segoe UI", Arial, sans-serif; color: #1f2933; font-size: 11pt; line-height: 1.45; }}
  .capa {{ border-bottom: 3px solid #f2a900; padding-bottom: 10px; margin-bottom: 18px; }}
  .disciplina {{ color: #52606d; margin: 0; }}
  h1 {{ font-size: 24pt; margin: 6px 0; color: #102a43; }}
  .subtitulo {{ font-size: 13pt; margin: 0; }}
  .repo {{ color: #52606d; margin: 4px 0 0; }}
  h2 {{ color: #102a43; border-bottom: 1px solid #d9e2ec; padding-bottom: 4px; margin-top: 22px; }}
  h3 {{ color: #243b53; margin-bottom: 6px; }}
  table {{ border-collapse: collapse; width: 100%; font-size: 9.5pt; margin: 6px 0 10px; }}
  th, td {{ border: 1px solid #d9e2ec; padding: 4px 6px; text-align: left; vertical-align: top; }}
  th {{ background: #f0f4f8; }}
  code {{ background: #f0f4f8; padding: 0 3px; border-radius: 3px; font-size: 9.5pt; }}
  .formula {{ background: #f0f4f8; padding: 8px 10px; border-radius: 4px; font-size: 9.5pt; }}
  .mermaid {{ text-align: center; margin: 10px 0; }}
  .mermaid svg {{ max-width: 100%; height: auto; }}
  .quebra {{ break-before: page; }}
</style>
</head>
<body>
{CORPO}
<script src="https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js"></script>
<script>
  mermaid.initialize({{ startOnLoad: true, theme: "neutral", securityLevel: "loose",
                        flowchart: {{ useMaxWidth: true }}, er: {{ useMaxWidth: true }},
                        class: {{ useMaxWidth: true }}, sequence: {{ useMaxWidth: true }} }});
</script>
</body>
</html>
"""

destino = DOCS / "documentacao-projeto.html"
destino.write_text(PAGINA, encoding="utf-8", newline="\n")
print(f"Gerado {destino}")
