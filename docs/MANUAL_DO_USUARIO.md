# JavaQuest — Manual do Usuário

Bem-vindo ao **JavaQuest**, a plataforma web gamificada para aprender programação **Java** enfrentando desafios progressivos em uma torre de 10 andares por ciclo. Em vez de memorizar sintaxe de forma passiva, você equipa seu herói, monta blocos de código Java na arena 2.5D para derrotar inimigos e chefes, acompanha suas métricas de estudo e desbloqueia checkpoints permanentes.

---

## 1. Acesso à Plataforma (Login com Conta Google)

Ao acessar a aplicação (por padrão em `http://localhost:3000`), você é direcionado à tela **Conta do Herói** (`/login`).

- O login utiliza **autenticação Google (OAuth 2.0 via Supabase Auth)**, sem necessidade de criar ou gerenciar senhas locais.
- Clique em **Entrar com Google** para autenticar-se.
- No **primeiro acesso**, você será levado automaticamente ao fluxo guiado de **Onboarding**. Em acessos seguintes, o sistema retoma diretamente sua **Trilha Guiada** com todo o progresso preservado.

![Tela de Login — Conta do Herói](./screenshots/01-login.png)

---

## 2. Configuração Inicial (Onboarding do Herói)

No primeiro acesso (`/onboarding`), o assistente em 4 etapas personaliza sua experiência inicial:

1. **Apelido do Herói:** digite o nome exibido na arena e no ranking (até 30 caracteres; o sistema sugere seu primeiro nome da conta Google).
2. **Origem (Canal de Aquisição):** informe como conheceu o JavaQuest (YouTube, TikTok, Instagram, Indicação ou Outros).
3. **Nível de Experiência em Java:** selecione entre *Iniciante*, *Intermediário* ou *Avançado*.
4. **Escolha de Armamento Inicial:** opte entre a **Espada Rúnica** (ataque físico de curto alcance) ou o **Cajado Arcano** (ataque mágico de longa distância).

![Fluxo de Onboarding — Definição do Apelido do Herói](./screenshots/02-onboarding.png)

---

## 3. Navegação na Trilha Guiada

Após concluir o onboarding, você chega à **Trilha Guiada** (`/trilha`), que organiza o aprendizado em unidades progressivas de **10 andares por ciclo**:

- **Menu lateral esquerdo:** acesso rápido à *Trilha Guiada*, *Dicas de Java (Grimório)*, *Praticar Livre*, *Pontuação & Ligas (Ranking)*, *Perfil do Herói* e gerenciamento da conta.
- **Barra superior:** exibe seu checkpoint ativo, sequência de dias estudados (**Ofensiva/Streak**), total de **XP** e saldo atual de **Vidas (3/3)**.
- **Mapa da Torre (centro):**
  - Nós verdes com marca de verificação indicam andares concluídos.
  - O **Baú de Runas** concede recompensas extras de XP e dica ao avançar na unidade.
  - O nó dourado destacado indica sua fase atual — clique em **Começar (+25 XP)** para entrar na arena.
  - O **Andar 10** de cada ciclo apresenta o **Chefe Integrador**; ao derrotá-lo, você libera o próximo **Checkpoint permanente** (Andar 11, 21, 31...).
- **Painel lateral direito:** atalho para *Treino Livre*, posição na *Divisão Bronze*, *Missões do Dia* e resumo rápido do herói.

![Trilha Guiada — Mapa de Andares, Missões e Resumo do Herói](./screenshots/03-trilha.png)

---

## 4. Preparação Pré-Combate e Escolha de Armamento

Antes de iniciar o primeiro andar de um ciclo (`/jogar`), o modal de **Preparação** permite revisar e trocar seu armamento:

- **Espada Rúnica:** combate corpo a corpo (o herói se aproxima e aplica o golpe físico).
- **Cajado Arcano:** combate mágico de longa distância (disparo arcano direto).
- Cada nova tentativa de ciclo começa com **3/3 Vidas** e **3/3 Dicas pedagógicas**.
- **Regra importante:** depois de clicar em **Entrar no Andar**, o armamento fica travado durante aquela tentativa de ciclo até a vitória no chefe ou reinício no checkpoint.

![Modal de Preparação Pré-Combate — Confirmação de Armamento](./screenshots/04-pre-combate.png)

---

## 5. Combate na Arena 2.5D (Montagem de Blocos Java)

Na **Arena de Combate** (`/jogar`), a tela é dividida entre o cenário 2.5D animado à esquerda e o painel retrátil de código Java à direita:

1. **Barra Superior (HUD):** mostra o andamento do ciclo (*Andar 1 de 10*), seus **3 corações (vidas)**, o saldo de **Dicas (3/3)**, o **cronômetro de estudo ativo** (que pausa automaticamente após 5 minutos de inatividade), controle de áudio e botão **Ocultar/Mostrar** para expandir a arena.
2. **Objetivo do Andar:** no topo do painel direito, leia atentamente o desafio proposto (ex.: *"Declare uma variável inteira chamada dano com valor 25."*).
3. **Montagem dos Blocos:** clique ou arraste os **Blocos Embaralhados** na ordem correta para preencher o quadro **Seu Código**. Blocos distratores podem estar presentes para testar sua compreensão real.
4. **Execução do Turno:** clique em **Golpear com Espada** (ou **Disparar com Cajado**):
   - **Se o código estiver correto:** seu herói executa a animação de ataque, derrota o inimigo e libera o próximo andar.
   - **Se houver erro:** o inimigo contra-ataca, você perde **1 vida** e o botão **Pedir Dica** libera uma orientação pedagógica específica para a categoria do erro (*Sintaxe*, *Lógica*, *Método* ou *Tipo de Dado*), respeitando o limite de 1 dica por erro e 3 dicas por ciclo.
5. **Sistema Rogue-lite e Checkpoints:** caso suas vidas cheguem a zero, a tentativa é encerrada e você reinicia no último **Checkpoint permanente** (Andar 1, 11, 21...) com 3 vidas e 3 dicas restauradas e **novas variantes de desafios sorteadas** para evitar memorização mecânica.

![Arena de Combate 2.5D — Herói, Inimigo e Painel de Blocos Java](./screenshots/05-arena-combate.png)

---

## 6. Dicas de Java — Grimório de Sintaxe

A seção **Dicas de Java** (`/dicas`) funciona como um guia rápido de consulta dividido em três abas temáticas (*Variáveis & Tipos*, *Condicionais (if/else)* e *Laços & Arrays*):

- Cada cartão compara diretamente um exemplo **CERTO** (em verde) com o erro mais comum **ERRO** (em vermelho).
- Clique em **Praticar Tópico** em qualquer cartão para treinar imediatamente o conceito correspondente na arena.

![Grimório de Sintaxe — Comparativo Certo vs. Erro por Categoria](./screenshots/06-dicas-grimorio.png)

---

## 7. Praticar Livre (Treino Sem Limitações)

Na tela **Praticar Livre** (`/praticar`), você conta com **Vidas Infinitas** para revisar conteúdos sem risco de perder sua tentativa na trilha principal:

- **Revisão de Erros Recentes:** refaça desafios nos quais você perdeu corações anteriormente.
- **Modo Zen (Sem Cronômetro):** estude sem pressão de tempo e com foco na compreensão da sintaxe.
- **Sprint de Velocidade:** resolva fases em sequência para ganhar bônus de XP e bater seu recorde de tempo.
- **Escolher Tópico Específico:** selecione livremente qualquer tema ou andar da torre para treinar.

![Treino Livre — Modos de Prática com Vidas Infinitas](./screenshots/07-praticar-livre.png)

---

## 8. Pontuação & Divisões (Ranking)

Em **Pontuação & Ligas** (`/ranking`), você acompanha sua evolução semanal na **Divisão Bronze** e consulta as **Regras de Pontuação**:

- **Fase Concluída:** `+25 XP` ao derrotar o inimigo do andar.
- **Combo sem Erros:** `+15 XP` ao concluir mantendo 3/3 vidas.
- **Recorde de Velocidade:** `+10 XP` por resolução rápida.
- **Domínio de Armamento:** `+20% XP` adicional.
- **Chefão do Bloco:** `+100 XP` pela vitória no Andar 10 e liberação de checkpoint.

![Ranking — Divisão Bronze e Regras de Pontuação](./screenshots/08-ranking.png)

---

## 9. Perfil do Aventureiro e Métricas de Estudo

Na tela **Perfil do Herói** (`/perfil`), você centraliza o acompanhamento do seu aprendizado e as opções de conta:

- **Ficha do Herói:** exibe avatar 2D, apelido, conta Google verificada, armamento ativo, botão **Trocar Arma** (disponível fora de combate ativo) e botão **Sair** (encerra a sessão no backend e no Supabase Auth).
- **Indicadores de Desempenho (KPIs):** *Ofensiva Atual* (calculada no fuso horário de Brasília `America/Sao_Paulo`), *Pontuação Total (XP)*, *Tempo de Estudo Ativo* e *Precisão Java (%)*.
- **Domínio por Conceito Java:** barras de progresso por bloco de conhecimento (*Variáveis*, *Operadores*, *Condicionais* e *Laços*).
- **Insígnias Desbloqueadas:** conquistas obtidas ao longo da jornada (*Primeiro Feitiço*, *Ofensiva Ativa*, *Caçador de Bugs*, *Mestre do Bloco*).

![Perfil do Aventureiro — KPIs, Domínio por Conceito e Insígnias](./screenshots/09-perfil-metricas.png)
