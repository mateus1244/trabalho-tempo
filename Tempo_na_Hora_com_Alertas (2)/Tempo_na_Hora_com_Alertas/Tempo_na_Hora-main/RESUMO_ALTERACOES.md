# Resumo das Alterações - Sistema de Alertas Personalizados

## Data: 08/12/2025

## Objetivo
Implementar sistema de alertas personalizados que permite ao usuário configurar notificações quando condições climáticas específicas forem atingidas, como temperatura acima de 30°C ou qualidade do ar ruim.

## Arquivos Criados

### 1. Model
- **`model/Alerta.java`**
  - Entidade JPA para armazenar alertas personalizados
  - Campos: id, nome, tipo, condição, valorReferencia, cidade, ativo, dataCriacao, dataUltimoDisparo, mensagemPersonalizada

### 2. Repository
- **`repository/AlertaRepository.java`**
  - Interface de repositório Spring Data JPA
  - Métodos customizados: `findByAtivoTrue()`, `findByCidadeAndAtivoTrue()`

### 3. Service
- **`service/AlertaService.java`**
  - Lógica de negócio para gerenciamento de alertas
  - Métodos principais:
    - `criarAlerta()`: Cria novo alerta
    - `listarTodosAlertas()`: Lista todos os alertas
    - `listarAlertasAtivos()`: Lista apenas alertas ativos
    - `buscarAlertaPorId()`: Busca alerta específico
    - `alterarStatusAlerta()`: Ativa/desativa alerta
    - `excluirAlerta()`: Remove alerta
    - `verificarAlertas()`: Verifica se algum alerta foi disparado

### 4. Controller
- **`controller/AlertaController.java`**
  - API REST para gerenciamento de alertas
  - Endpoints:
    - `POST /alertas` - Criar alerta
    - `GET /alertas` - Listar todos
    - `GET /alertas/ativos` - Listar ativos
    - `GET /alertas/{id}` - Buscar por ID
    - `PATCH /alertas/{id}/status` - Alterar status
    - `DELETE /alertas/{id}` - Excluir

### 5. DTOs
- **`dto/AlertaDTO.java`**
  - DTO para criação de alertas com validações
  
- **`dto/PrevisaoComAlertasDTO.java`**
  - DTO para resposta combinando previsão e alertas disparados

### 6. Documentação
- **`SISTEMA_ALERTAS.md`**
  - Documentação completa do sistema de alertas
  - Exemplos de uso e integração
  
- **`exemplos_teste_alertas.md`**
  - Guia prático de testes com exemplos de requisições
  - Cenários de teste detalhados

- **`RESUMO_ALTERACOES.md`** (este arquivo)
  - Resumo de todas as alterações realizadas

## Arquivos Modificados

### 1. `service/PrevisaoService.java`
**Alterações:**
- Adicionado campo `AlertaService alertaService` para injeção de dependência
- Modificado construtor para receber `AlertaService`
- Atualizado método `mapearESalvarPrevisao()` para verificar alertas após salvar previsão
- Adicionada lógica de impressão de alertas disparados no console

**Linhas modificadas:**
- Linha 17-19: Adicionado campo `alertaService`
- Linha 28-32: Modificado construtor
- Linha 74-86: Adicionada verificação de alertas

### 2. `controller/PrevisaoController.java`
**Alterações:**
- Adicionado import de `PrevisaoComAlertasDTO` e `AlertaService`
- Adicionado campo `AlertaService alertaService` para injeção de dependência
- Modificado construtor para receber `AlertaService`
- Criado novo endpoint `GET /previsoes/consultar-com-alertas`

**Linhas modificadas:**
- Linha 3-6: Adicionados imports
- Linha 19-25: Adicionado campo e modificado construtor
- Linha 83-97: Novo endpoint para consulta com alertas

## Funcionalidades Implementadas

### 1. Criação de Alertas Personalizados
- Usuário pode criar alertas com condições específicas
- Suporte para tipos: TEMPERATURA, UMIDADE, QUALIDADE_AR (preparado para futuro)
- Condições: MAIOR_QUE, MENOR_QUE, IGUAL_A
- Mensagens personalizadas opcionais

### 2. Gerenciamento de Alertas
- Listar todos os alertas ou apenas os ativos
- Buscar alerta específico por ID
- Ativar/desativar alertas sem excluí-los
- Excluir alertas permanentemente

### 3. Verificação Automática
- Alertas são verificados automaticamente a cada consulta de previsão
- Sistema compara valores atuais com condições configuradas
- Registra data do último disparo

### 4. Notificações
- Alertas disparados são exibidos no console do servidor
- Endpoint específico retorna alertas junto com a previsão
- Suporte para mensagens personalizadas

## Tipos de Alertas Suportados

### TEMPERATURA
- Monitora temperatura em graus Celsius
- Exemplo: "avisar quando temperatura > 30°C"

### UMIDADE
- Monitora umidade relativa do ar (%)
- Exemplo: "avisar quando umidade < 30%"

### QUALIDADE_AR (Preparado para futuro)
- Estrutura pronta para integração com APIs de qualidade do ar
- Exemplo: "avisar quando qualidade do ar estiver ruim"

## Exemplos de Uso

### Criar Alerta de Temperatura Alta
```json
POST /alertas
{
  "nome": "Alerta de Calor",
  "tipo": "TEMPERATURA",
  "condicao": "MAIOR_QUE",
  "valorReferencia": 30.0,
  "cidade": "São Paulo",
  "mensagemPersonalizada": "⚠️ Temperatura acima de 30°C!"
}
```

### Consultar Previsão com Alertas
```
GET /previsoes/consultar-com-alertas?cidade=São Paulo
```

### Resposta com Alertas Disparados
```json
{
  "previsao": { ... },
  "alertasDisparados": [
    "⚠️ Temperatura acima de 30°C!"
  ],
  "temAlertas": true
}
```

## Validações Implementadas

- Nome do alerta: 3-100 caracteres
- Cidade: 2-100 caracteres
- Tipo: deve ser válido (TEMPERATURA, UMIDADE, QUALIDADE_AR)
- Condição: deve ser válida (MAIOR_QUE, MENOR_QUE, IGUAL_A)
- Valor de referência: obrigatório e não nulo

## Integração com Sistema Existente

O sistema foi integrado de forma **não invasiva**:
- Não quebra funcionalidades existentes
- Endpoints antigos continuam funcionando normalmente
- Novo endpoint opcional para consulta com alertas
- Verificação automática transparente ao usuário

## Banco de Dados

Nova tabela criada automaticamente pelo JPA:
```sql
CREATE TABLE alerta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    condicao VARCHAR(50) NOT NULL,
    valor_referencia DOUBLE NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL,
    data_ultimo_disparo DATETIME,
    mensagem_personalizada VARCHAR(500)
);
```

## Melhorias Futuras Sugeridas

1. **Notificações Externas**
   - Integração com email (JavaMail)
   - SMS via Twilio
   - Push notifications

2. **Qualidade do Ar**
   - Integração com API de qualidade do ar
   - Índice AQI (Air Quality Index)

3. **Dashboard Web**
   - Interface visual para gerenciar alertas
   - Gráficos de histórico de disparos

4. **Alertas Avançados**
   - Múltiplas condições combinadas (AND/OR)
   - Alertas baseados em previsão futura
   - Alertas recorrentes com horários específicos

5. **Histórico**
   - Tabela de histórico de disparos
   - Relatórios de alertas disparados

## Como Testar

1. Inicie a aplicação Spring Boot
2. Acesse o Swagger UI: `http://localhost:8080/swagger-ui.html`
3. Crie um alerta usando POST `/alertas`
4. Consulte a previsão usando GET `/previsoes/consultar-com-alertas`
5. Verifique os alertas disparados na resposta e no console

## Observações Técnicas

- Utiliza Spring Data JPA para persistência
- Lombok para redução de boilerplate
- Bean Validation para validações
- Swagger/OpenAPI para documentação da API
- Arquitetura em camadas (Controller → Service → Repository)
- Injeção de dependências via construtor

## Compatibilidade

- Spring Boot 3.x
- Java 17+
- JPA/Hibernate
- MySQL/H2/PostgreSQL (qualquer banco suportado pelo JPA)

## Status

✅ **Implementação Completa**
- Todos os arquivos criados e modificados
- Sistema totalmente funcional
- Documentação completa
- Exemplos de teste fornecidos
