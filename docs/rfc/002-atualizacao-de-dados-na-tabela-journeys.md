# 1. Atualização de dados na tabela Routes.

Data: 2023-08-01

## Status
Proposta

## Contexto
A algumas semanas atrás [relatamos um bug onde enviavamos a informação de horários e datas erradas em viagens do tipo escala](https://nexusgo.atlassian.net/browse/SRCH-677), esse problema já foi resolvido no route info do general ([PR #2522](https://github.com/NovaStar/orionbus-platform-general-microservices/pull/2522)) e agora devemos fazer esse fix para evitar que o problema volte a acontecer.
Atualmente no general o funcionamento é o seguinte:
``` mermaid
sequenceDiagram
  FrontEnd->>+BFF: Requisição mapa de assentos
  BFF->>+RouteDetails: Requisição /journeys/{uuid}
  RouteDetails->>+DB Platform: Consulta para obter dados da route
  RouteDetails->>+GDS: Consulta de viagem (Mapa de assentos)
  GDS-->>-RouteDetails: Dados de viagem (Mapa de assentos)
  RouteDetails->>+DB Platform: Atualização da route usando os dados do mapa de assentos
  RouteDetails->>RouteDetails: Construção da resposta
  RouteDetails->>+SNS: Publicação do screenshot do mapa de assentos
  SNS-->>-RouteDetails: Mensagem recebida
  RouteDetails-->>-BFF: Resposta mapa de assentos 
  BFF-->>-FrontEnd: Resposta para o frontend
```


#### Problema
Atualmente o serviço *journeys* gera os dados da tabela 'journeys' durante as consultas nos endpoints de busca. Contudo, em situações de viagens do tipo escalas, ocorre a criação de registros com informações incorretas. Isso se deve ao fato de que, durante as consultas, o *journeys* utiliza exclusivamente o endpoint *consultaComConexao* do GDS. Para viagens com escalas, essa consulta não retorna todos os dados necessários para cada etapa da escala. Consequentemente, o *journeys* acaba usando os mesmos dados para ambas as pernas da escala, resultando em horários e datas da viagem incoerentes.

#### Por que fazemos dessa forma?
Tivemos que seguir desse modo pois o retorno do GDS no endpoint *consultaComConexao* engloba a viagem toda em si, e não todas as etapas dela. Exemplo:
##### Consulta no endpoint *consultaComConexao*
```xml
<resumo-viagem servico="CN1924293" grupo="SMART">
    <saida dia="0" hora="20:10"/>
    <chegada dia="2" hora="17:10"/>
    <assentos-livres>11</assentos-livres>
    <empresa>EXPRESSO TRANSPORTE</empresa>
    <preco>676.51</preco>
    <classe>EXECUTIVO</classe>
    <vende>true</vende>
    <bpe>true</bpe>
    <conexao>
        <servico-conexao>CN1924293</servico-conexao>
        <localidade-conexao>416</localidade-conexao>
        <dia-conexao>1</dia-conexao>
        <bpe>true</bpe>
    </conexao>
    <embarqueCelular>false</embarqueCelular>
</resumo-viagem>
```

este payload xml é da rota Ribeirão Preto x Feira de Santana, com uma escala em Goiânia, porém o horário e data de saída e chegada contempla somente a viagem em si, e não cada etapa dela. Conseguimos os horários de cada etapa no routeinfo, onde é buscada cada etapa singularmente. Exemplo:
##### Consulta no endpoint *Viagem* (Primeira Perna da Escala)
```xml
<viagem origem="44288" destino="49738" data="2024-01-12" servico="CN1924293"
grupo="SMART" extra="">
	<saida dia="0" hora="20:10"/>
	<chegada dia="1" hora="08:30"/>
	<empresa>EXPRESSO TRANSPORTE</empresa>
	<destino>49738</destino>
	<moeda>R$</moeda>
	<preco>193.86</preco>
	<layout>
		# Mapa de assentos
	</layout>
</viagem>
```
##### Consulta no endpoint *Viagem* (Segunda Perna da Escala)
```xml
<viagem origem="49738" destino="48451" data="2024-01-13" servico="CN1924293"
grupo="SMART" extra="">
	<saida dia="0" hora="11:00"/>
	<chegada dia="1" hora="17:10"/>
	<empresa>RAPIDO FEDERAL</empresa>
	<destino>48451</destino>
	<moeda>R$</moeda>
	<preco>482.65</preco>
	<layout>
		# Mapa de assentos
	</layout>
</viagem>
```
Nessa consulta conseguimos ver os horários de cada etapa da viagem, e atualizar singularmente cada perna com os dados corretos, evitando incoerência na informação enviado ao cliente. Os dados para atualizar já vem na consulta feita pelo routeinfo ao GDS e os dados são reutilizados
## Solução

A solução seria criar um endpoint no journeys que receberia os dados a serem atualizados e atualizaria os dados, o route-info ficaria responsável por fazer uma requisição para o endpoint enviando os dados que ele recebe do mapa de assentos, o payload dessa requisição seria:

##### `/journeys/{uuid}/schedule` <- Endpoint do tipo *PUT* 
```json
{
    "departure": {
        "date": "yyyy-mm-dd",
        "time": "hh:mm:ss"
    },
    "arrival": {
        "date": "yyyy-mm-dd",
        "time": "hh:mm:ss"
    }
}
```
Desse modo o journeys teria os dados necessários para atualizar os campos incorretos. Essa chamada seria executada de forma assíncrona, sem causar impactos no tempo de resposta do route-info;
## Consequências
### Prós
A implementação dessa solução garante a separação de responsabilidades, deixando a atualização dos dados da tabela *journeys* para o serviço com essa responsabilidade, nao adicionando nenhuma dependencia direta ao routeinfo, uma vez que a chamada HTTP é feita de forma assíncrona não haverá impactos no desempenho do serviço.
### Contras
Seguindo com essa alternativa temos um possível problema, casos em que o dado não é atualizado ou o *journeys* não está disponível. A indisponibilidade do journeys ou a falta de atualização do dado não irá travar o fluxo de funcionamento do *routeinfo*, mas isso pode causar inconsistência nos dados que a api de *orders* irá utilizar, uma vez que, já que os dados não foram atualizados a tabela ainda estará com o dado desatualizado, desencadeando no mesmo problema que tinhamos anteriormente, a criação de orders com a data incorreta.
