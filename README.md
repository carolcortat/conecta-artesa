<div align="center">
  <h1>🧶 ConectaArtesã</h1>
  <p><strong>Gestão criativa, controle de insumos e precificação inteligente para ateliês e empreendedoras artesanais.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17+" />
    <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot" />
    <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React" />
    <img src="https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
  </p>
</div>

---

## 📖 Sobre o Projeto

O **ConectaArtesã** é uma plataforma web *full-stack* desenvolvida como Produto Mínimo Viável (MVP) para transformar a rotina administrativa e financeira de microempreendedoras criativas e pequenos ateliês.

Muitos profissionais que trabalham com produção manual enfrentam dificuldades para calcular o custo real de suas peças — frequentemente esquecendo de contabilizar o tempo de trabalho dedicado ou perdas de matéria-prima — o que compromete sua margem de lucro e autonomia financeira. O **ConectaArtesã** resolve esse problema centralizando o controle de insumos, uma calculadora automática de preços, catálogo visual de produtos e gestão de encomendas em uma interface acolhedora e intuitiva.

---

## 🌍 Este projeto está diretamente alinhado as ODS:

* **🎯 ODS 5 — Igualdade de Gênero:** Empoderamento econômico e protagonismo feminino por meio de uma ferramenta desenhada para apoiar mulheres empreendedoras a profissionalizarem seus negócios criativos.
* **📈 ODS 8 — Trabalho Decente e Crescimento Econômico:** Fomento ao empreendedorismo sustentável, garantindo que o trabalho manual seja precificado de forma justa e gere lucro real.

---

## ✨ Funcionalidades Principais

* **📊 Dashboard (Visão Geral):** Indicadores em tempo real de faturamento concluído, volume de peças em produção, pedidos aguardando processamento e resumo de inventário.
* **🧵 Gerenciamento de Insumos:** Cadastro e controle de matérias-primas com custo unitário e quantidade disponível em estoque.
* **🧮 Calculadora Inteligente de Preços:** Cálculo automático do preço de venda.
* **🏺 Catálogo Visual de Produtos:** Exibição em grade (com fotografias) ou lista compacta, busca dinâmica, filtros por categoria (*Cerâmica, Macramê, Fibras Naturais, Acessórios*) e alertas visuais de estoque baixo.
* **📦 Gestão de Encomendas:** Registro de pedidos vinculados ao catálogo, cálculo automático de valores e acompanhamento de status (*Aguardando, Em Produção, Concluído*).

---

## 🛠️ Arquitetura e Tecnologias

* **Frontend:** ReactJS, React Router DOM e CSS customizado (Design System próprio com paleta editorial *Plum, Clay, Sage e Gold* e tipografia *Playfair Display* & *DM Sans*).
* **Backend:** Java 17+, Spring Boot, Spring Web e Spring Data JPA (API RESTful).
* **Banco de Dados:** MySQL (`conecta_artesa`).

---

## 🚀 Como Executar Localmente

### Pré-requisitos

Certifique-se de ter instalado em sua máquina:
* [Java JDK 17+](https://adoptium.net/)
* [Maven](https://maven.apache.org/) (ou utilize o wrapper `./mvnw` incluído no projeto)
* [Node.js 18+](https://nodejs.org/) e `npm`
* [MySQL Server](https://dev.mysql.com/downloads/)

### 1. Configurar o Banco de Dados

Acesse o seu servidor MySQL local e crie o banco de dados:

```sql
CREATE DATABASE conecta_artesa;
```

As tabelas serão criadas automaticamente pelo Hibernate ao iniciar a API.

### 2. Configurar as variáveis de ambiente

Nenhuma senha fica no código. As configurações vêm de variáveis de ambiente, e cada parte do projeto tem um arquivo `.env.example` como modelo.

**Backend** — dentro da pasta `backend/`, copie o modelo e preencha a senha do seu MySQL:

```bash
cd backend
cp .env.example .env
```

| Variável | Obrigatória | Padrão | Para que serve |
|---|---|---|---|
| `SPRING_DATASOURCE_PASSWORD` | Sim | — | Senha do usuário do MySQL |
| `SPRING_DATASOURCE_URL` | Não | `jdbc:mysql://localhost:3306/conecta_artesa` | Endereço do banco |
| `SPRING_DATASOURCE_USERNAME` | Não | `root` | Usuário do MySQL |
| `CORS_ALLOWED_ORIGINS` | Não | `http://localhost:3000` | Endereço(s) do frontend autorizados a chamar a API (separados por vírgula) |
| `UPLOAD_DIR` | Não | `uploads` | Pasta das imagens enviadas |
| `PORT` | Não | `8080` | Porta da API |

**Frontend** — só é necessário se o backend não estiver em `http://localhost:8080`:

```bash
cd frontend
cp .env.example .env
```

| Variável | Padrão | Para que serve |
|---|---|---|
| `REACT_APP_API_URL` | `http://localhost:8080` | Endereço da API do backend |

> Os arquivos `.env` estão no `.gitignore` e não vão para o GitHub. Em produção, defina as mesmas variáveis no painel da hospedagem (e, no frontend, antes de gerar o build, pois o valor é gravado no código final).

### 3. Iniciar o Backend (Spring Boot)

Abra o terminal na pasta do backend e execute:

```bash
./mvnw spring-boot:run
```
*(No Windows, você pode usar `mvnw.cmd spring-boot:run` ou `mvn spring-boot:run`)*

A API estará rodando em: `http://localhost:8080`

### 4. Iniciar o Frontend (ReactJS)

Em um novo terminal, acesse a pasta do frontend, instale as dependências e inicie o servidor:

```bash
cd frontend
npm install
npm start
```

A aplicação abrirá automaticamente no navegador em: `http://localhost:3000`

---

## 🗺️ Roadmap (Próximos Passos Pós-MVP)

* [ ] **Vitrine Digital Pública:** Link compartilhável para clientes visualizarem o catálogo e solicitarem orçamentos via WhatsApp.
* [ ] **Autenticação e Multiusuário:** Sistema de login seguro para múltiplos ateliês e cooperativas.
* [ ] **Baixa Automática de Estoque:** Desconto automático de insumos e produtos prontos ao registrar encomendas.
* [ ] **Módulo Financeiro Avançado:** Controle de fluxo de caixa, despesas fixas e relatórios mensais.

---

## 👩‍💻 Autoria

Desenvolvido por **Caroline da Silva Cortat**.**
