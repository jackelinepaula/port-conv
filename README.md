# Backend — Portal de Portabilidade de Convênio

[Repositório frontend](https://github.com/jackelinepaula/port-conv-portal)

API responsável por intermediar as operações de portabilidade de convênios de desconto em folha, realizando a comunicação com a API simulada da Central.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Maven
- Bean Validation
- JUnit
- Mockito

## Como executar o projeto

### Pré-requisitos

- Java instalado.
- Maven instalado.
- API simulada da Central em execução.

### Executando a aplicação

1. Clone o repositório:

```bash
git clone https://github.com/jackelinepaula/port-conv.git
```

2. Acesse a pasta do projeto:

```bash
cd port-conv
```

3. Execute a aplicação:

```bash
mvn spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080/api
```

### API simulada da Central

O backend depende da API simulada da Central para consultar agendas, registrar autorizações e processar solicitações de portabilidade.

O código da simulação está disponível no repositório do frontend. Ela deve estar em execução para que as operações integradas funcionem.

Endereço local da Central:

```text
http://localhost:4000
```

## Funcionalidades

- Consultar a agenda de um beneficiário.
- Registrar autorização para consulta.
- Solicitar portabilidade de convênio.
- Consultar o status de uma solicitação de portabilidade.

## Decisões técnicas

- **Separação de responsabilidades:** organização das responsabilidades entre controller, service e client, mantendo a comunicação externa isolada da lógica da aplicação.
- **Integração com a Central:** utilização de um client dedicado para comunicação com a API externa.
- **Validação de dados:** utilização de validações básicas para garantir a consistência das informações recebidas pela API.
- **Tratamento de erros:** centralização do tratamento de exceções para padronizar as respostas de erro.
- **Idempotência:** utilização da chave `Idempotency-Key` nas solicitações de portabilidade para evitar o processamento duplicado de uma mesma requisição.
- **Timeouts:** configuração de limites de tempo para as chamadas à API externa.

## Testes

Os testes automatizados utilizam JUnit e Mockito para validar os comportamentos da aplicação e suas dependências.

Para executar os testes:

```bash
mvn test
```

## Utilização de IA

A IA foi utilizada como ferramenta de apoio durante o desenvolvimento, principalmente para:

- Apoiar a compreensão detalhada dos requisitos da demanda, esclarecendo dúvidas sobre regras e comportamentos esperados.
- Revisar o código e identificar possíveis melhorias.
- Auxiliar na implementação e correção de funcionalidades.

A IA foi utilizada como ferramenta de análise e sugestão de soluções. O direcionamento do desenvolvimento, a avaliação das sugestões e a validação das implementações ficaram sob minha responsabilidade.

Todas as decisões técnicas e de implementação foram tomadas por mim.

## Melhorias futuras

- Implementar logs estruturados para registrar as operações realizadas, falhas e interações com a API da Central, facilitando o diagnóstico de problemas.
- Implementar um histórico de eventos para manter a rastreabilidade das solicitações e das mudanças de status das operações.
- Ampliar os testes automatizados para contemplar cenários de erro, incluindo falhas na comunicação com a Central.
- Aprimorar as validações dos dados recebidos, especialmente os relacionados às informações bancárias.