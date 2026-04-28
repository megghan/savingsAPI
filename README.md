Savings app



SAVINGS API
Documentação de Domínio e Requisitos

💡 O Que é?
A Savings API é uma solução de Gestão Financeira Inteligente desenvolvida para auxiliar no controle de gastos e na sugestão de investimentos. O diferencial do sistema é o foco em Priorização, permitindo que o usuário categorize suas despesas e receitas para receber insights sobre sua saúde financeira.

🏗️ Arquitetura e Tecnologias
O projeto segue uma arquitetura modular baseada em Feature, facilitando a escalabilidade e manutenção.

Linguagem: Java 21

Framework: Spring Boot 3

Banco de Dados: PostgreSQL (H2 para ambiente de teste)

Segurança: Spring Security + JWT (JSON Web Token)

Persistência: Spring Data JPA + Hibernate

Documentação: Swagger (OpenAPI 3)

Auxiliares: Lombok, OpenCSV

🚀 Como Rodar
Pré-requisitos
Java 21 instalado.

Maven 3.x.

Instalação
Clone o repositório:

Bash
git clone https://github.com/seu-usuario/savings-api.git
Navegue até a pasta do projeto e instale as dependências:

Bash
mvn clean install
Execute a aplicação:

Bash
mvn spring-boot:run
A aplicação estará disponível em http://localhost:8080.

📑 Documentação (Swagger)
Para visualizar os endpoints disponíveis, as estruturas de dados (DTOs) e realizar testes manuais, acesse:
http://localhost:8080/swagger-ui.html

Nota: Para testar os endpoints de Ingestão e Transações, é necessário realizar o login no endpoint /auth/login e utilizar o Token no botão Authorize do Swagger.

🔄 Fluxo de Dados: Ingestão de CSV
Abaixo, o fluxo simplificado de como o sistema processa grandes volumes de dados financeiros:

Usuário envia arquivo .csv via POST /ingestao/csv.

Security Filter valida o Token JWT e identifica o usuário.

IngestaoService realiza o parse do arquivo utilizando a biblioteca OpenCSV.

Mapper converte cada linha em uma TransactionEntity, associando-a ao usuário logado.

Repository realiza o saveAll no banco de dados.

🛠️ Principais Módulos
Auth: Gerenciamento de usuários e segurança.

Ingestao: Processamento em lote de dados históricos via CSV.

Inteligência: Realiza calculos de gastos do usuario. quanto ele gasta por mes em cada uma das prioridades e categorias

