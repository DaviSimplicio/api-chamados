# API de Chamados

API REST em Java com Spring Boot para registrar e acompanhar chamados de suporte técnico.

## Problema

Uma equipe de suporte precisa registrar chamados, saber em que etapa cada um está e impedir saltos sem sentido, como fechar um chamado que nunca foi atendido ou reabrir um chamado já encerrado. A API guarda os chamados e aplica essas regras no servidor.

## Como funciona

Cada chamado tem título, descrição, prioridade (BAIXA, MEDIA ou ALTA), status e datas de criação e atualização. Todo chamado nasce com status ABERTO.

As mudanças de status permitidas são estas.

| De | Para |
| --- | --- |
| ABERTO | EM_ATENDIMENTO ou FECHADO |
| EM_ATENDIMENTO | RESOLVIDO ou ABERTO |
| RESOLVIDO | FECHADO ou EM_ATENDIMENTO |
| FECHADO | nenhum |

Qualquer outra mudança volta com erro 409 e o chamado não é alterado.

Endpoints.

| Método | Caminho | O que faz |
| --- | --- | --- |
| POST | /chamados | cria um chamado |
| GET | /chamados/{id} | busca um chamado |
| GET | /chamados | lista com filtro opcional por status e paginação |
| PATCH | /chamados/{id}/status | muda o status |

A listagem aceita os parâmetros status, pagina e tamanho. O tamanho máximo é 50.

Erros voltam em JSON com status e mensagem. Erros de validação trazem também os campos com problema. Corpo ilegível, prioridade desconhecida e filtro de status inválido voltam com 400. Chamado inexistente volta com 404.

## Requisitos

Java 21 e Maven 3.9 ou superior. O banco é o H2 em memória, então não há nada para instalar e os dados somem quando a aplicação para.

## Execução

```
mvn package
java -jar target/api-chamados-1.0.0.jar
```

A API sobe em http://localhost:8080.

## Testes

```
mvn test
```

São 14 testes. Seis testam a regra de status e a entidade sem subir o Spring. Oito sobem a aplicação com banco em memória e chamam a API de verdade com MockMvc. Cobrem criação, validação dos campos, prioridade inválida, chamado inexistente, mudança permitida, mudança proibida, filtro com paginação e filtro inválido.

## Exemplo de uso

Resultado real, com a aplicação rodando.

```
curl -X POST localhost:8080/chamados -H "Content-Type: application/json" -d '{"titulo":"Erro no login","descricao":"Cliente nao consegue entrar","prioridade":"ALTA"}'
```

```
{"id":1,"titulo":"Erro no login","descricao":"Cliente nao consegue entrar","prioridade":"ALTA","status":"ABERTO","criadoEm":"2026-12-04T09:50:24.403153710Z","atualizadoEm":"2026-12-04T09:50:24.403153710Z"}
```

Tentando pular de ABERTO para RESOLVIDO.

```
curl -X PATCH localhost:8080/chamados/1/status -H "Content-Type: application/json" -d '{"status":"RESOLVIDO"}'
```

```
{"status":409,"mensagem":"Nao e possivel mudar de ABERTO para RESOLVIDO"}
```

## Decisões

A regra de transição fica no próprio enum de status e é chamada pela entidade. Assim ela pode ser testada sem banco e sem Spring, e nenhum controller consegue pular a regra. O relógio entra como dependência do serviço para as datas poderem ser controladas em teste. Usei objetos de requisição e resposta separados da entidade, para não expor o modelo do banco. Os erros passam por um único tratador, que mantém o formato da resposta igual em todos os casos.

## Limitações

Não há autenticação, usuários, comentários nem histórico de mudanças de status. A data de atualização guarda só a última mudança. O H2 em memória perde tudo ao reiniciar, e eu não testei com PostgreSQL. Não há controle de edição simultânea, então duas mudanças de status ao mesmo tempo no mesmo chamado não têm proteção. Não criei Dockerfile.

## Próximos passos

Trocar o H2 por PostgreSQL com migrações, adicionar histórico de status e comentários, proteger a edição simultânea com versão da entidade e incluir autenticação.
