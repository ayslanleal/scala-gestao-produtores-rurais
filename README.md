# 🌾 Sistema de Gestão de Produtores Rurais

Sistema completo para gerenciamento de produtores rurais, fazendas, safras e culturas plantadas, desenvolvido em **Scala** com **Play Framework**.

[![Scala](https://img.shields.io/badge/Scala-2.13.8-red.svg)](https://scala-lang.org/)
[![Play Framework](https://img.shields.io/badge/Play-2.8.19-green.svg)](https://playframework.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED.svg)](https://docker.com/)

## 📋 **Funcionalidades**

### ✅ **CRUD Completo**
- **Produtores Rurais** - Cadastro com CPF/CNPJ
- **Fazendas** - Propriedades rurais com áreas
- **Safras** - Gestão de safras anuais
- **Culturas Plantadas** - Registro por fazenda/safra

### ✅ **Validações de Negócio**
- **CPF/CNPJ** - Algoritmo completo de validação
- **Áreas** - Soma agricultável + vegetação ≤ área total
- **Estados** - Apenas UFs brasileiras válidas
- **Relacionamentos** - Integridade referencial

### ✅ **Dashboard Analytics**
- Total de fazendas cadastradas
- Total de hectares registrados
- Distribuição por estado
- Distribuição por cultura
- Uso do solo (agricultável vs vegetação)

### ✅ **Recursos Técnicos**
- **API REST** completa
- **Logs estruturados** (JSON/Logstash)
- **Validação de dados** robusta
- **Error handling** global
- **Health check** endpoint
- **Dockerizado** para deploy

## 🚀 **Instalação e Execução**

### **Pré-requisitos**
- **Docker** e **Docker Compose**
- **SBT** 1.8.2+ (opcional para desenvolvimento)
- **Java** 17+

### **Opção 1: Docker Compose (Recomendado)**

```bash
# 1. Clonar repositório
git clone https://github.com/ayslanleal/scala-gestao-produtores-rurais.git
cd gestao-produtores-rurais

# 2. Subir aplicação completa
docker compose up -d

# 3. Verificar status
docker-compose ps

# 4. Inicia o server
sbt run
```

## 📝 **Troubleshooting**

### **Problemas Comuns**

**Erro na criação dos scripts em SQL:**
```bash
# ERROR: syntax error at or near "$"
# rodar script manuael no postgres sql.
docker exec -it <container-id> psql -U postgres -d gestao_agricola
# Executar DDL's em ./conf/evolutions/default/1.sql com COMMIT;
```

**Erro de conexão com banco:**
```bash
# Verificar se PostgreSQL está rodando
docker ps | grep postgres

# Verificar logs
docker logs postgres-gestao
```

**Erro de evolution:**
```bash
# Limpar estado inconsistente
docker stop postgres-gestao && docker rm postgres-gestao
docker run -d --name postgres-gestao [...] postgres:15
```

**Conflitos de dependência:**
```bash
# Limpar cache
sbt clean
rm -rf target/ project/target/
sbt update
```


**Serviços disponíveis:**
- **API:** http://localhost:9000
- **PostgreSQL:** localhost:5432

### **Opção 2: Desenvolvimento Local**



## 🗂️ **Estrutura do Projeto**

```
gestao-produtores-rurais/
├── app/
│   ├── controllers/          # Controllers REST
│   ├── dao/                  # Data Access Objects
│   ├── models/               # Modelos de dados
│   ├── services/             # Serviços de negócio
│   └── ErrorHandler.scala   # Tratamento global de erros
├── conf/
│   ├── application.conf      # Configurações
│   ├── routes               # Rotas da API
│   ├── logback.xml          # Configuração de logs
│   └── evolutions/default/
│       └── 1.sql           # Schema do banco
├── test/                    # Testes unitários
├── docker-compose.yml       # Orquestração Docker
├── Dockerfile              # Build da aplicação
└── Makefile                # Comandos úteis
```

## 🔗 **Endpoints da API**

### **Health Check**
```http
GET /api/health
```

### **Produtores Rurais**
```http
GET    /api/produtores           # Listar todos
POST   /api/produtores           # Criar novo
GET    /api/produtores/{id}      # Buscar por ID
PUT    /api/produtores/{id}      # Atualizar
DELETE /api/produtores/{id}      # Deletar
```

### **Fazendas**
```http
GET    /api/fazendas                      # Listar todas
POST   /api/fazendas                      # Criar nova
GET    /api/fazendas/{id}                 # Buscar por ID
PUT    /api/fazendas/{id}                 # Atualizar
DELETE /api/fazendas/{id}                 # Deletar
GET    /api/produtores/{id}/fazendas      # Fazendas de um produtor
```

### **Safras**
```http
GET    /api/safras           # Listar todas
GET    /api/safras/ativas    # Listar ativas
POST   /api/safras           # Criar nova
PUT    /api/safras/{id}      # Atualizar
DELETE /api/safras/{id}      # Deletar
```

### **Culturas Plantadas**
```http
GET    /api/culturas                        # Listar todas
POST   /api/culturas                        # Criar nova
GET    /api/culturas/{id}                   # Buscar por ID
PUT    /api/culturas/{id}                   # Atualizar
DELETE /api/culturas/{id}                   # Deletar
GET    /api/fazendas/{id}/culturas          # Culturas de uma fazenda
GET    /api/safras/{id}/culturas            # Culturas de uma safra
```

### **Dashboard**
```http
GET    /api/dashboard        # Dados agregados
```

## 📊 **Exemplos de Uso**

### **Criar Produtor**
```bash
curl -X POST http://localhost:9000/api/produtores \
  -H "Content-Type: application/json" \
  -d '{
    "documento": "11144477735",
    "tipoDocumento": "CPF",
    "nome": "João Silva Santos"
  }'
```

### **Criar Fazenda**
```bash
curl -X POST http://localhost:9000/api/fazendas \
  -H "Content-Type: application/json" \
  -d '{
    "produtorId": 1,
    "nome": "Fazenda Santa Clara",
    "cidade": "Ribeirão Preto",
    "estado": "SP",
    "areaTotal": 500.00,
    "areaAgricultavel": 350.00,
    "areaVegetacao": 150.00
  }'
```

### **Dashboard**
```bash
curl http://localhost:9000/api/dashboard
```

**Resposta:**
```json
{
  "totalFazendas": 5,
  "totalHectares": 5120.50,
  "fazendasPorEstado": {
    "SP": 2,
    "MG": 1,
    "PR": 1,
    "MT": 1
  },
  "culturasPorTipo": {
    "Soja": 3100.00,
    "Milho": 1050.00,
    "Café": 80.00
  },
  "usoSolo": {
    "Agricultável": 4290.00,
    "Vegetação": 830.50
  }
}
```

## 📋 **Validações Implementadas**

### **CPF/CNPJ**
- Algoritmo completo de validação de dígitos verificadores
- Rejeição de documentos com todos os dígitos iguais
- Formatação automática (aceita com/sem máscara)

### **Áreas da Fazenda**
- Área total deve ser maior que zero
- Soma de área agricultável + vegetação ≤ área total
- Validação em tempo real nos endpoints

### **Estados Brasileiros**
- Apenas siglas válidas (SP, MG, RJ, etc.)
- Lista completa de UFs brasileiras

### **Relacionamentos**
- Verificação de existência de chaves estrangeiras
- Integridade referencial mantida

## 🔧 **Configurações**

### **Banco de Dados**
```hocon
# conf/application.conf
slick.dbs.default.profile="slick.jdbc.PostgresProfile$"
slick.dbs.default.db.driver="org.postgresql.Driver"
slick.dbs.default.db.url="jdbc:postgresql://localhost:5432/gestao_agricola"
slick.dbs.default.db.user="postgres"
slick.dbs.default.db.password="postgres"
```

### **Logs**
- Formato JSON estruturado (Logstash)
- Rotação automática de arquivos
- Níveis configuráveis por pacote
- Logs específicos por operação

### **CORS**
```hocon
play.filters.cors {
  pathPrefixes = ["/api"]
  allowedOrigins = null
  allowedHttpMethods = ["GET", "POST", "PUT", "DELETE", "OPTIONS"]
}
```

## 📈 **Monitoramento**

### **Health Check**
```bash
curl http://localhost:9000/api/health
```

### **Métricas Disponíveis**
- Status da aplicação
- Conectividade com banco
- Logs estruturados por operação
- Error tracking automático

### **Logs**
```bash
# Logs da aplicação
docker-compose logs -f app

# Logs específicos
tail -f logs/application.log
tail -f logs/errors.log
```

## 🛡️ **Segurança**

### **Validação de Entrada**
- Sanitização de todos os inputs
- Validação de tipos e formatos
- Proteção contra SQL injection (Slick ORM)

### **Error Handling**
- Tratamento global de exceções
- Logs de segurança
- Respostas padronizadas


## 📜 **Licença**

Este projeto está licenciado sob a MIT License - veja o arquivo [LICENSE](LICENSE) para detalhes.