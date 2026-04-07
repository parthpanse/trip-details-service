# 1. Criação Novo Microsserviço RouteDetails

Data: 2023-08-24

## Status

Proposta

## Contexto

Atualmente na Clickbus possuímos um serviço chamado General, que é um dos serviços do Projeto Phoenix, onde abrange
diversas funcionalidades, sendo uma delas a jornada de compra do cliente. No entanto, devido à sua arquitetura monolítica e
sua natureza legada, encontramos dificuldades para efetuar evolucões sistêmicas. Enfrentamos problemas relacionados à
concorrência no desenvolvimento devido ao compartilhamento de código e de ambiente de infraestrutura, escalabilidade e 
oportunidades (agenda) de deploy, o que cria um gargalo em todo o ciclo de desenvolvimento. Consequentemente, o tempo 
necessário para entregar valor ao cliente da ClickBus tem sido maior que o desejado.

## Decisão

Considerando os desafios mencionados, tomamos a decisão de desacoplar o General e evoluir para uma arquitetura de
microsserviço. O principal objetivo dessa ADR é abordar a separação do fluxo de detalhes da viagem (RouteDetails). Nesse
sentido o time Blade Runner trabalhou em conjunto com os especialistas em diversas reuniões para definir a abordagem em
relação ao domínio RouteDetails.

Inicialmente, tínhamos proposto migrar o endpoint do RouteDetails para o microsserviço do Routes, considerando que ambos
pertencem ao mesmo domínio. Além disso, prevíamos um reúso de código devido a forte interdependência entre os dados
gerenciados pelo Routes e o RouteDetails. Essa abordagem também apresentaria benefícios em relação à redução do número de
requisições. No entanto apesar das vantagens oferecidas pela integracão com o serviço Routes, decidimos criar um novo
projeto que inicialmente terá o endpoint do RouteDetails, essa escolha foi feita com base em considerações específicas do
projeto, visando a melhor organização e modularização das funcionalidades, além de permitir uma evolução mais granular e
focada do RouteDetails.

### Solução

``` mermaid
sequenceDiagram
  FrontEnd->>+RouteDetails: Requisição /journeys/{uuid}/info
  RouteDetails->>+Routes: Chamada para obter dados da Route
  Routes-->>-RouteDetails: Dados da Route
  RouteDetails->>+Places: Chamada para obter dados da origem
  Places-->>-RouteDetails: Dados do Place de origem
  RouteDetails->>+Places: Chamada para obter dados do destino
  Places-->>-RouteDetails: Dados do Place de destino
  RouteDetails->>+GDS: Consulta de viagem (Mapa de assentos)
  GDS-->>-RouteDetails: Dados de viagem (Mapa de assentos)
  RouteDetails->>RouteDetails: Construção da resposta
  RouteDetails->>+SNS: Publicação do screenshot do mapa de assentos
  SNS-->>-RouteDetails: Mensagem recebida
  RouteDetails-->>-FrontEnd: Resposta para o frontend
```

A proposta é a criação de um novo microsserviço, inicialmente com apenas um endpoint versionado, com o path: `/api/v4/journeys/{uuid}/info`.
Esse endpoint retornará, inicialmente, o mesmo payload do serviço atual [Apêndice 1](annexes/payload-journeys-info.json), que será posteriormente revisado
para conter apenas as informações essenciais para os front-ends.

O novo microsserviço terá as seguintes dependências:

* Routes: Será criado um endpoint para obter os dados relacionados a uma viagem [Apêndice 2](annexes/payload-journeys.json). A busca será feita pelo
UUID da viagem, que será passado pelo RouteDetails.

* GDS: O RouteDetails irá chamar a operação de viagem:
  `"op=viagem&origem=%s&destino=%s&servico=%s&data=%s&grupo=%s&conexao=%s&clientId=%s"` passando os seguintes dados:
    * origem
    * destino
    * servico
    * data
    * grupo
    * conexao
    * clientId

* Places: Decidiu-se incluir o serviço Places como dependência devido à revisão futura do payload de resposta. Essa
  abordagem permitirá a possibilidade de remoção futura da dependência com o Places (caso necessária) sem a necessidade 
  de alteração no Routes. Além disso, mantém-se os payloads mais concisos devido à granularidade dos serviços. 
  O RouteDetails irá buscar o Place pelo ID no seguinte path do Places: `"/api/v3/places/{id}"`

* SNS: Após a montagem da resposta do RouteDetails, é necessário publicar uma notificação com o screenshot do mapa de assentos
  no tópico consumido pelo time de Data.

## Consequências

Ao considerarmos as duas alternativas para o desacoplamento do RouteDetails, destacamos os prós e contras de cada
abordagem. Tanto a primeira opção que inicialmente estava sob consideração, quanto a segunda solução que é nossa proposta
final, foram avaliadas. Abaixo, descrevemos os prós e contras de cada uma das abordagens:

### Primeira Solução: Integrar RouteDetails ao serviço do Routes

- Prós
    - _Forte dependência com o Routes:_ permitindo uma integração mais coesa e direta entre os serviços;
    - _Reaproveitamento do código do Routes:_ resultando em economia de tempo e esforço de desenvolvimento;
    - _Diminuição do número de inbounds no Routes:_ melhorando potencialmente o desempenho do sistema.

- Contras
    - _Complexidade estrutural:_ integrar funcionalidades adicionais ao Routes pode aumentar a complexidade estrutural do serviço,
      dificultando sua manutenção e compreensão;
    - _Limitações tecnológicas:_ a integração com o Routes pode resultar em limitações tecnológicas para o fluxo do RouteDetails,
      isso ocorre devido à possível influência nas funcionalidades existentes e à necessidade de manter compatibilidade entre
      os dois fluxos, o que poderia comprometer a evolução do novo fluxo;
    - _Receio do time de desenvolvimento em trabalhar no código do Routes:_ por se tratar de uma parte sensível da ClickBus isso
      pode impactar a agilidade das atualizações e evoluções necessárias.

### Solução final: Criação de um novo serviço para o RouteDetails

- Prós
    - _Tecnologias diferenciadas:_ se o Routes e RouteDetails exigirem tecnologias diferentes para melhor atender às suas
      necessidades, cada serviço pode ser desenvolvido com as tecnologias mais adequadas;
    - _Nova arquitetura:_ isso permitirá focar mais no domínio do serviço, independentemente da tecnologia utilizada;
    - _Isolamento de deploy:_ evitar que novas implantações afetem um ou mais fluxos da jornada, além de implantações mais
      rápidas e rollback simplificado;
    - _Facilidade de escalabilidade e elasticidade:_ a separação permitirá dimensionar cada serviço conforme necessário.
      Se o tráfego e os requisitos de processamento forem diferentes para o Routes e RouteDetails será possível escalá-los
      independentemente.

- Contras
    - _Overhead operacional:_ provisionar, implantar e manter um novo microsserviço;
    - _Desempenho:_ a separação em serviços distintos aumentará o número de chamadas de rede entre os serviços.

### Observações

 - _Atualização dos dados da viagem pelo RouteDetails:_ O fluxo do RouteDetails, além de retornar as informações do mapa de 
assentos também realizava a atualização dos dados da viagem(Route) no banco de dados e no ElasticSearch que são bases que 
eram utilizadas pelo Routes. No entanto, devido ao fato de ser uma operação de tipo GET, a responsabilidade pela atualização
dos dados da viagem no banco de dados e no ElasticSearch foi retirada do fluxo do RouteDetails. Portanto, essa ação de 
atualização não será mais realizada pelo RouteDetails.

 - _Sobrecarga de novas chamadas em outros serviços:_ Com a introdução do novo serviço RouteDetails e a arquitetura proposta, 
será necessário fazer uma chamada ao serviço Routes. Dado que o serviço Routes é altamente requisitado, o time BladeRunner 
realizou uma análise prévia para garantir que não ocorrerá uma sobrecarga que poderia resultar em gargalos. Com base nos 
dados de uso dos recursos computacionais do serviço Routes, não prevemos problemas com a carga do novo endpoint. 
Atualmente, observamos que estamos utilizando aproximadamente 30% da memória disponível nos pods fornecidos pelo serviço 
e o uso da CPU está em torno de 15%.

## Apêndice

* [Apêndice 1: Payload RouteDetails](annexes/payload-journeys-info.json)
* [Apêndice 2: Payload novo endpoint do Routes](annexes/payload-journeys.json)