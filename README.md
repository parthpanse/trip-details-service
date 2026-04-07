# Route Details Service

Este serviço faz parte da jornada de busca no momento da compra de passagens. Sua responsabilidade principal é 
disponibilizar informações detalhadas sobre o mapa de assentos do ônibus.

### Requisitos

- JDK 21
- Maven

### Principais dependências

- [Spring Boot 3.1.5](https://spring.io/projects/spring-boot)
- [Springdoc OpenAPI 2.2.0](https://springdoc.org/)
- [Logstash Logback Encoder 7.4](https://springdoc.org/)
- [Janino 3.1.10](https://github.com/janino-compiler/janino)

### Prfconização de código

Este projeto utiliza o Spotless para manter a formatação de código Java consistente. Os seguintes comandos podem
ser utilizados para verificar e aplicar as configurações de formatação:

- Verificar formatação:

```make spotless-check```

- Aplicar formatação:

```make spotless-apply```

### Configurações

As configurações do serviço são gerenciadas de acordo com o ambiente:

- **Configuração local**: Para configurações locais, utilize o arquivo `application.config`
- **Ambientes de Dev, Staging e Live**: Para os ambientes de desenvolvimento, staging e produção, as configurações
são gerenciadas usando os arquivos `values.yaml` e `credentials.yaml` nos charts do Helm. O arquivo `values.yaml` contém as
configurações não sensíveis e o arquivo `credentials.yaml` é utilizado para informações sensíveis.

### Documentação do serviço

- A documentação do serviço está disponível em: ```http://localhost:8087/swagger-ui.html```

