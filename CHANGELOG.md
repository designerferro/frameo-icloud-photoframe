# 1.6.2 (versionCode 15)

- Acesso remoto HTTP às configurações sazonais, com as mesmas preferências do menu da moldura.
- Pré-visualização das onze animações no painel remoto, carregadas uma de cada vez.

# 1.6.1 (versionCode 14)

- Ativação individual de Natal, Reis, Carnaval e 1.º de dezembro no menu **Sazonal**. As quatro celebrações vêm ativas por omissão. A demonstração continua disponível para todas.

# 1.6.0 (versionCode 13)

- Três cenas sem texto para a Restauração a 1 de dezembro, com os 40 Conjurados, a troca das bandeiras e a defenestração no Paço da Ribeira, e D. Filipa de Vilhena a armar os filhos cavaleiros. O Natal começa a 2 de dezembro.
- Duas cenas na terça-feira de Carnaval, com carro alegórico, bombos e cabeçudos.
- **Sazonal → Demonstração** reproduz todas as cenas da celebração escolhida, em qualquer data, e retoma a apresentação no fim.

# 1.5.0 (versionCode 12)

- Modo de Natal ativo por omissão de 1 de dezembro a 6 de janeiro, com três cenas aleatórias.
- Modo de Reis de 7 a 13 de janeiro, com três corridas dos Reis Magos e estrela no canto superior direito.
- Regresso automático à apresentação normal a 14 de janeiro. Frequência, intensidade e ativação ajustáveis no menu **Natal e Reis**.

# 1.4.1 (versionCode 11)

Única nova funcionalidade: toque na metade direita avança; na esquerda recua na sequência atual, em fotografias e filmes. Inclui margens dos filmes e mantém toque prolongado para o menu.

# 1.4.0 (versionCode 10)

Horário diário configurável para desligar e ligar o ecrã com root, no menu local e no acesso remoto. Inclui intervalos noturnos, alarme de despertar e reposição após reinício/mudança da hora. Desativado por omissão.

# Histórico

## 1.3.3 — versionCode 9

- Instalação root por sessão Android, enviando o APK privado pela entrada padrão e evitando `INSTALL_FAILED_INVALID_URI`.
- Confirmação de sucesso apenas após concluir a sessão; abandono das sessões em caso de erro.
- Pedidos repetidos deixam de substituir o estado da atualização por uma mensagem de ocupação.
- Após substituição do APK, o estado confirma a instalação concluída.

## 1.3.2 — versionCode 8

- Espera de até dois minutos para iniciar sessão e alterar credenciais HTTP em molduras mais lentas.
- Mensagem de processamento e botão desativado durante o pedido.
- Em caso de tempo excedido, indica que as novas credenciais podem já estar guardadas.
- Mantém PBKDF2, sessões e as credenciais existentes, sem reduzir a proteção da palavra-passe.

## 1.3.1 — versionCode 7

- Gravação de áudio e vídeo intercalados, evitando bloqueios do gravador MP4 no Android 6.
- Deteção de B-frames antes de gravar diretamente em Android anterior a API 25; conversão para H.264 sem B-frames compatível.
- Estado de sincronização atualizado ao consultar, descarregar e preparar filmes, sem manter o erro anterior durante uma nova tentativa.
- Mensagem de falha DNS mais clara, mantendo a repetição após um minuto e a cópia local.
- Regressão com filmes sintéticos mais longos, áudio como primeira faixa e H.264 com/sem B-frames.

## 1.3.0 — versionCode 6

- Administração HTTP na LAN, com página incluída no APK e serviço Android em primeiro plano.
- Login inicial admin / admin; alteração obrigatória do utilizador e palavra-passe antes de configurar.
- Sessões, hash PBKDF2, limites de tentativas/pedidos e proteção de origem/CSRF.
- Configurações e ações do menu disponíveis no navegador; URL guardado do álbum nunca devolvido.
- Ordem Aleatório ou Por data da fotografia, para fotografias e filmes, também offline.
- Datas guardadas no manifesto, migração da cache anterior e preservação da sequência em sincronizações sem alterações.
- Sem integração Home Assistant.

## 1.2.1 — versionCode 5

- A configuração nunca preenche o campo com o URL/token guardado do álbum.
- Nova ligação introduzida em campo vazio e mascarado; guardar vazio mantém o álbum existente.
- `.gitignore` local que ignora a si próprio, sem o publicar; verificações adaptadas.
- Prompt com o utilizador GitHub definido uma só vez e restantes referências parametrizadas.

## 1.2.0 — versionCode 4

- Fotografias e filmes na mesma apresentação offline.
- Preparação MP4/H.264 local, ajustada ao ecrã quando necessário, com áudio AAC.
- Duração máxima de 30 segundos por omissão, configurável até ao teto calculado pelo espaço disponível.
- Volume persistente de 0 a 10; 0 sem som e 10 máximo.
- Downloads de filmes para ficheiro com orçamento de armazenamento.
- Autoria integral do código pelo Codex destacada na apresentação pública.

## 1.1.1 — versionCode 3

- Preparação de instalação root em pasta exclusiva e privada, com limpeza automática.
- Ação para apagar álbum e cache; limpeza selecionada por defeito ao mudar de álbum.
- Removida a importação de álbuns/fotografias embutidos de protótipos antigos.
- Falhas de sincronização registam apenas o tipo de erro, sem URLs de álbum.
- Pesquisa de secrets na fonte/histórico e documentação sem registos pessoais de utilização.

## 1.1.0 — versionCode 2

- APK público sem álbum, fotografias ou credenciais; configuração do álbum na moldura.
- Atualizações por GitHub Releases, comparação por versionCode e reinstalação manual da mesma versão.
- Validação SHA-256, identidade do pacote e assinatura antes de instalar.
- Instalação automática com root; instalador Android com confirmação quando não há root.
- Retoma da apresentação após substituir o pacote.
- Fotografia inteira sobre fundo suave ou preenchimento com recorte; orientação automática, horizontal ou vertical.
- Ferramentas Python para Windows, GNU/Linux e macOS; instruções manuais.
- Autoria técnica Codex e prompt de recriação incluído.

## 1.0 — versionCode 1

Protótipo local: apresentação offline, álbum incluído na compilação e sincronização direta com iCloud. Não distribuído como release pública.
