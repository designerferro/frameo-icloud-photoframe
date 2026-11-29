# Photoframe — iCloud numa moldura Android

**Todo o código deste projeto foi escrito pelo Codex**, incluindo a aplicação Android, as ferramentas e esta nova versão. Orientação, publicação e manutenção: **[designerferro](https://github.com/designerferro)**.

[Descarregar a última release](https://github.com/designerferro/frameo-icloud-photoframe/releases/latest) · [Prompt de recriação](PROMPT.md) · [Compilar manualmente](docs/BUILD-MANUAL.md) · [Histórico](CHANGELOG.md)

Aplicação Android nativa, leve, para apresentar fotografias e filmes de um **Álbum partilhado público iCloud**. Compatível com Android 6/API 23 ou superior. Uma referência de compatibilidade é a Apveelveer AVE-107/RK312x; não há um método universal de desbloqueio para outras molduras. O funcionamento de arranque em versões Android mais recentes pode depender das restrições do fabricante.

O APK das Releases é genérico: **não contém fotografias, ligação a um álbum, credenciais Apple, token GitHub nem chave privada**. A ligação é introduzida na moldura e guardada no espaço privado da aplicação.

A versão **1.6.2** acrescenta as configurações sazonais e as pré-visualizações das animações ao acesso remoto.

## Fotografias e apresentação

- Mudança a cada 15 segundos; toque na metade direita avança e na esquerda recua, em fotografias e filmes, incluindo as margens do ecrã. Recuar a partir do primeiro item mostra o último da sequência atual, sem voltar a baralhar a ordem aleatória. Cada toque reinicia o tempo de apresentação; um filme selecionado começa do início.
- Toque prolongado, ou Back, abre o menu.
- Sincronização ao abrir e a cada 15 minutos enquanto a apresentação está em primeiro plano; em falha, tenta de novo em 1 minuto.
- Menu para apagar a ligação do álbum e todas as fotografias locais; ao mudar de álbum, a limpeza anterior está selecionada por defeito.
- Cache privada para apresentar as fotografias sem internet. Se a sincronização falhar ou o álbum estiver vazio, mantém a última cópia.
- Sem barras pretas acrescentadas pelo layout: fotografia inteira sobre fundo suave da própria imagem, ou preenchimento com recorte. O primeiro plano mantém a proporção.
- Orientação automática, horizontal ou vertical. A opção manual é útil em molduras sem sensor de rotação.
- Arranque via BOOT_COMPLETED e suporte como aplicação HOME no Android 6.

A configuração indica apenas se existe um álbum guardado. Nunca mostra a ligação atual: para a substituir, introduzir uma nova ligação num campo vazio e mascarado. Guardar o campo vazio conserva o álbum existente.

## Animações sazonais

Abre **Sazonal** com um toque prolongado. O calendário segue a data local da moldura e vem ligado por omissão:

- **1 de dezembro:** os 40 Conjurados a cavalo, a troca das bandeiras no Paço da Ribeira seguida da defenestração de Miguel de Vasconcelos, e D. Filipa de Vilhena a armar os filhos, que partem a cavalo com bandeiras portuguesas. As três cenas são apresentadas sem legendas.
- **2 de dezembro a 6 de janeiro:** as três cenas de Natal.
- **7 a 13 de janeiro:** as três corridas dos Reis Magos.
- **Terça-feira de Carnaval:** um carro alegórico com dançarinos e um desfile com bombos e cabeçudos.

Em **Sazonal → Demonstração**, escolhe uma celebração para ver todas as suas cenas seguidas sobre uma fotografia, mesmo fora da época. A fotografia mantém-se durante a demonstração e a apresentação retoma no fim. A demonstração usa a intensidade guardada e não altera o calendário.

Em **Celebrações ativas**, podes desmarcar Natal, Reis, Carnaval ou 1.º de dezembro individualmente. As quatro opções vêm marcadas por omissão. A opção geral **Desligado** suspende todas as animações do calendário. A demonstração continua disponível para qualquer celebração.

Podes escolher o intervalo aleatório (30–60 segundos, 1–2 minutos ou 3–5 minutos) e ajustar a intensidade. Cada cena dura até 6,5 segundos. Fora da demonstração, as fotografias continuam a avançar ao ritmo normal. As cenas param durante filmes, nos menus ou quando o ecrã adormece.

## Acesso remoto na rede interna

1. Na moldura, abrir **Acesso remoto** no menu e consultar o endereço `http://IP_DA_MOLDURA:8080`.
2. Abrir esse endereço num navegador na mesma rede. O serviço fica ativo por omissão; pode ser desligado na moldura ou na página.
3. No primeiro acesso, usar **admin / admin**. Antes de permitir qualquer configuração, a página obriga a escolher um novo utilizador diferente de `admin` (3–48 caracteres A–Z, a–z, 0–9, ponto, hífen ou sublinhado) e uma nova palavra-passe de 8–128 caracteres.
4. Iniciar sessão com as novas credenciais. A página permite substituir/apagar o álbum, sincronizar, avançar a apresentação, escolher modo/orientação/ordem, definir duração e volume, controlar atualizações automáticas, procurar ou forçar uma atualização do APK e alterar as credenciais.

Na secção **Sazonal**, podes escolher a ativação geral, as celebrações individuais, o intervalo e a intensidade. Usa **Guardar configurações sazonais** para aplicar as alterações na moldura. Em **Pré-visualizar animações**, escolhe uma das onze cenas e carrega em **Ver animação** para a veres no navegador. A pré-visualização utiliza apenas imagens incluídas no APK e não mostra fotografias do álbum.

O botão **Definições Android** abre as definições no ecrã da moldura; não disponibiliza um painel Android completo no navegador. Sem root, a instalação de um APK continua a precisar da confirmação Android local. A página pede confirmação antes de apagar o álbum ou forçar uma reinstalação.

A ligação atual do álbum nunca é devolvida em HTML/JSON; o campo remoto é vazio e mascarado e serve apenas para a substituir. Guardar vazio mantém o álbum. A página não disponibiliza as fotografias nem os ficheiros privados.

O servidor usa um serviço Android em primeiro plano, com notificação, e continua acessível quando se abrem as definições Android. Se a atividade tiver sido fechada, uma operação remota tenta reabrir a apresentação. As sessões expiram após oito horas e terminam após reinício, mudança ou reposição de credenciais. As palavras-passe são guardadas como hash PBKDF2 com salt; existem limites de tentativas, pedidos e ligações, proteção CSRF/Origin e validação do endereço de acesso.

**HTTP não cifra o tráfego.** Usar apenas numa rede interna de confiança; não encaminhar a porta para a Internet. O endereço IP pode mudar com o Wi-Fi/DHCP. Redes de convidados ou com isolamento entre clientes podem impedir o acesso. Esta versão não inclui integração Home Assistant.

Se perderes as credenciais, usar **Acesso remoto → Repor credenciais remotas** na própria moldura: volta a `admin / admin`, termina as sessões e obriga novamente à alteração no primeiro acesso, preservando o álbum. Se desativares o acesso remoto, a reativação é feita no menu local.

## Horário do ecrã

No menu **Horário do ecrã**, ou na secção equivalente da página remota, ativar a opção diária e definir **Desligar às** e **Ligar às** (HH:mm). Por exemplo, 22:00–08:00 desliga durante a noite. Usa a hora local da moldura; as horas devem ser diferentes. Fica desativado por omissão e conserva a configuração após reiniciar ou atualizar.

Requer **root autorizado para Photoframe** e suporte do equipamento aos comandos Android de dormir/despertar. Desliga realmente o painel e pausa os filmes/som, mantendo a moldura alimentada. Um alarme acorda o equipamento no fim do intervalo. Não mantém o processador acordado toda a noite. O acesso remoto continua disponível quando ativado e com rede acessível. O estado do horário indica se o comando foi executado ou se houve uma falha root; não confirma eletricamente o painel. Equipamentos sem root não têm garantia de desligar o painel. O alvo principal é Android 6; as restrições de alarmes de versões recentes podem afetar o despertar.

Guardar dentro do intervalo aplica o desligar de imediato. Para cancelar durante o descanso, desativar a opção pela página remota ou acordar manualmente a moldura e abrir o menu. Não corta a alimentação nem altera o álbum.

## Ordem de apresentação

No menu da moldura e na página remota, **Ordem de apresentação** oferece:

- **Aleatório**: baralha os itens em cada volta ao álbum e evita repetir imediatamente o último item na passagem para a volta seguinte.
- **Por data da fotografia** (por omissão): apresenta do mais antigo para o mais recente, usando a data fornecida pelo álbum iCloud, incluindo filmes. A conversão e o download não alteram essa data.

A escolha é guardada e aplica-se também à cópia offline. Uma sincronização sem alterações ao álbum conserva a sequência aleatória em curso. A cache das versões anteriores é compatível.

## Filmes: duração, resolução e som

No menu **Filmes: duração e volume**:

- Duração máxima: **30 segundos por omissão**. Filmes mais longos são preparados apenas até ao limite; os mais curtos terminam naturalmente e avançam para o item seguinte.
- O máximo permitido é calculado na própria moldura a partir do espaço livre: reserva 128 MB e destina até um quarto do restante a um filme, com uma estimativa de 2 Mbit/s de vídeo + 192 kbit/s de áudio. Aplica também o limite de duração em milissegundos do Android. Este valor é uma estimativa conservadora de armazenamento, não uma garantia de desempenho do equipamento.
- Volume: **0 = sem som; 10 = máximo**. Por omissão fica sem som. O nível é guardado e aplicado ao som multimédia da moldura.

Os filmes são descarregados diretamente do álbum e preparados na moldura, antes de entrar na apresentação. H.264 que já cabe no ecrã é guardado em MP4 sem recodificar quando o formato é suportado pela versão Android; no Android 6, filmes com B-frames são recodificados para um perfil compatível; os restantes vídeos que o Android consiga descodificar são convertidos para H.264 na resolução do ecrã ou inferior, preservando a proporção. A conversão usa o codificador Android e pode demorar aproximadamente o tempo do excerto. Não exige computador nem envia filmes para serviços de conversão.

O áudio AAC é conservado. Formatos de som incompatíveis ou vídeos que o equipamento não consiga converter são ignorados, com indicação no estado da sincronização. Não é garantido suporte universal a todos os formatos/qualidades do iCloud. Os downloads são feitos para ficheiro, com limite de espaço, sem carregar o filme inteiro na memória. A cache permite reprodução sem internet. Alterar a duração pode exigir novo download; o álbum original permanece intacto.

## Criar o álbum

Na aplicação Fotografias Apple, criar um **Álbum partilhado**, adicionar imagens e ativar **Site público** nas opções do álbum. Usar uma ligação `https://www.icloud.com/sharedalbum/#...`. Uma ligação temporária `share.icloud.com/photos/...` ou `icloudlinks` não é equivalente.

Qualquer pessoa que obtenha a ligação pública pode ver as fotografias: usar um álbum dedicado. [Instruções Apple](https://support.apple.com/en-gb/guide/icloud/mme985ae44d8/icloud).

## Instalar o APK já compilado

Não é necessário compilar para usar a aplicação. Descarregar o APK em [Releases](https://github.com/designerferro/frameo-icloud-photoframe/releases/latest). A mesma página contém `update.json` e `SHA256SUMS`.

1. Instalar [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools) para o sistema do computador e adicionar a pasta ao PATH. Em Windows, pode ser necessário o controlador USB fornecido pelo fabricante. Em GNU/Linux, pode ser necessário configurar permissões USB/udev; não correr o ADB permanentemente como root para contornar isso.
2. Ligar a moldura por USB, com ADB já disponível e autorizado.
3. Confirmar e instalar, substituindo o nome do ficheiro se a versão for diferente:

```text
adb devices -l
adb install Photoframe-v1.6.2.apk
adb shell am start -n pt.photoframe/.MainActivity
```

Se já existir uma versão assinada com a mesma chave, usar `adb install -r ...` para preservar dados. Se houver vários dispositivos, usar `adb -s NUMERO_DO_DISPOSITIVO`.

4. No primeiro arranque, introduzir a ligação pública do álbum. O menu continua acessível mesmo antes de descarregar fotografias. Wi-Fi e hora corretos são necessários para HTTPS.
5. Confirmar que a aplicação funciona **antes** de desativar o Frameo.

### Substituir o Frameo de forma reversível

Este projeto não obtém root nem disponibiliza firmware. É necessário um caminho de recuperação conhecido. Guardar os backups e informações específicos do equipamento. Não fazer flash de uma ROM apenas porque partilha o SoC.

Confirmar root e o pacote Frameo:

```text
adb shell "su -c id"
adb shell pm list packages frameo
```

O pacote Frameo pode ser `net.frameo.frame`. Se for diferente, adaptar. Para comandos com argumentos dentro de `su -c`, as aspas seguintes preservam a linha no Android tanto em PowerShell como em shells POSIX:

```text
adb shell "su -c 'pm disable-user --user 0 net.frameo.frame'"
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

Se aparecer um seletor, escolher Photoframe e Sempre. Reiniciar com `adb reboot`. Depois de configurada, a moldura funciona sem computador/USB; precisa apenas de alimentação e Wi-Fi para receber novidades.

### Reativar o Frameo

```text
adb shell "su -c 'pm enable --user 0 net.frameo.frame'"
adb shell am force-stop pt.photoframe
adb shell monkey -p net.frameo.frame -c android.intent.category.LAUNCHER 1
```

Depois de o Frameo abrir, desativar o substituto se se pretende regressar ao comportamento anterior:

```text
adb shell pm disable-user --user 0 pt.photoframe
adb reboot
```

Para reativar Photoframe: `adb shell pm enable --user 0 pt.photoframe`.

## Atualizações do APK

No menu de atualização das fotografias aparecem:

- Versão e `versionCode` instalados.
- Última release estável consultada no GitHub.
- **Procurar / forçar atualização do APK**: ignora o intervalo automático. Se já estiver instalada a mesma release, permite confirmar uma reinstalação.
- Opção para ligar/desligar as atualizações automáticas do APK.

A verificação automática ocorre ao abrir, respeitando um intervalo de 6 horas, e a cada 6 horas enquanto a apresentação está aberta. Não é um serviço de segundo plano nem atualiza com a moldura desligada. Com root, o APK verificado e privado é enviado diretamente para uma sessão do instalador Android, sem expor o ficheiro a outras aplicações. Sem root, abre a confirmação normal do instalador Android. Não se contornam autorizações do sistema.

Origem: `https://api.github.com/repos/designerferro/frameo-icloud-photoframe/releases/latest`. A aplicação valida release estável, nome/tag/repositório, SHA-256, identidade interna do pacote, versão e assinatura. Não permite downgrade nem atualização por uma chave diferente. O ContentProvider de instalação só partilha o APK verificado, com uma autorização temporária de leitura.

As versões são comparadas pelo inteiro **versionCode**. `versionName` e tag são apresentados ao utilizador. A última release guarda um `update.json` semelhante a:

```json
{
  "versionName": "1.6.2",
  "versionCode": 15,
  "repository": "designerferro/frameo-icloud-photoframe",
  "author": "Codex",
  "apk": "Photoframe-v1.6.2.apk",
  "sha256": "DIGEST_SHA256_GERADO_A_PARTIR_DO_APK",
  "minSdk": 23
}
```

## Preparar o computador: Windows, Debian/Ubuntu e macOS

Requisitos comuns: **Python 3.9+**, **JDK 17**, Android SDK **platform 23** e **build-tools 34.0.0**. Git é opcional para descarregar o código; o ZIP da release também serve. Não é necessário Gradle nem Android Studio.

| Sistema | Preparação |
|---|---|
| GNU/Linux baseado em Debian, x86_64 | Instalar Python 3, Git e unzip através do gestor da distribuição, por exemplo `sudo apt install python3 git unzip`. Instalar um JDK 17 disponível na distribuição ou o [Temurin 17 oficial](https://adoptium.net/temurin/releases/?version=17). As ferramentas nativas Android usadas aqui são para Linux x86_64. |
| Windows x64 | Instalar Python 3 e Temurin 17 dos fornecedores oficiais. Escolher instalação de Python com launcher `py`. Extrair os ficheiros para um caminho local. Usar PowerShell. |
| macOS Intel ou Apple Silicon | Instalar Python 3 e Temurin 17 adequados à arquitetura. Algumas ferramentas Android oficiais são Intel; o macOS pode pedir Rosetta no Apple Silicon. |

Downloads: [Python](https://www.python.org/downloads/) · [Temurin 17](https://adoptium.net/temurin/releases/?version=17) · [Android SDK](https://developer.android.com/tools).

Nos exemplos, **`PY` significa o comando Python 3**: `python3` em GNU/Linux/macOS e `py -3` em Windows. Substituir literalmente esse prefixo; não é uma variável de ambiente.

### Preparação com auxiliar Python

Na raiz do código:

```text
PY tools/setup.py --sdk "CAMINHO_ABSOLUTO_DO_SDK"
PY tools/build.py --sdk "CAMINHO_ABSOLUTO_DO_SDK" --jdk "CAMINHO_ABSOLUTO_DO_JDK_17" --out "PASTA_DE_SAIDA_FORA_DO_REPOSITORIO"
```

O auxiliar descarrega arquivos oficiais Google, verifica os checksums do índice oficial e organiza as pastas. Não altera variáveis globais nem aceita licenças automaticamente. Consultar as licenças dos fornecedores. O build pede a palavra-passe da chave local e cria-a se não existir.

### Preparação manual, sem executar o auxiliar

1. Instalar Python 3 e JDK 17. Confirmar `PY --version`, `java -version` e `javac -version`.
2. Descarregar [platform 23](https://dl.google.com/android/repository/platform-23_r03.zip).
3. Descarregar build-tools 34 para o computador: [GNU/Linux](https://dl.google.com/android/repository/build-tools_r34-linux.zip), [Windows](https://dl.google.com/android/repository/build-tools_r34-windows.zip) ou [macOS](https://dl.google.com/android/repository/build-tools_r34-macosx.zip).
4. Extrair a pasta `android-6.0` do primeiro ZIP para `SDK/platforms/android-23`. Dentro dessa pasta deve existir `android.jar`.
5. Extrair a pasta raiz do segundo ZIP para `SDK/build-tools/34.0.0`. Dentro devem existir `aapt`/`aapt.exe`, `zipalign`/`zipalign.exe`, `lib/d8.jar` e `lib/apksigner.jar`.
6. Extrair Platform Tools para `SDK/platform-tools` caso se queira usar ADB. As ferramentas que compilam e as ferramentas que comunicam com a moldura são distintas.
7. Passar os caminhos absolutos com `--sdk` e `--jdk`, como acima. Alternativamente, o build reconhece `ANDROID_SDK_ROOT`/`ANDROID_HOME` e `JAVA_HOME`.

Também é possível usar `sdkmanager` oficial para instalar `"platforms;android-23" "build-tools;34.0.0" "platform-tools"`, respondendo às licenças na própria ferramenta. Para compilar **sem o script de build**, o procedimento completo com comandos POSIX e PowerShell está em [docs/BUILD-MANUAL.md](docs/BUILD-MANUAL.md).

### Assinatura e ficheiros gerados

O build gera fora da árvore do código:

- `Photoframe-vX.Y.Z.apk`, assinado e verificado.
- `update.json` e `SHA256SUMS`.
- Chave local `photoframe-signing.p12`, se ainda não existir.

Para uma chave existente: `--keystore CAMINHO --alias photoframe`. Em automação, a palavra-passe pode ser fornecida pela variável `PHOTOFRAME_KEYSTORE_PASSWORD`. Nunca escrever chaves ou palavras-passe no GitHub.

**Uma compilação própria tem a sua assinatura.** Não pode ser instalada por cima de uma release oficial assinada com outra chave, nem receber atualizações oficiais automaticamente por cima. Para manter a continuidade, usar sempre a mesma chave e, num fork, adaptar a origem das atualizações. Preservar uma cópia segura da chave de publicação; não está incluída no repositório.

## Publicar uma nova release

1. Alterar `versionName` e aumentar `versionCode` em `VERSION.json` e `AndroidManifest.xml`.
2. Atualizar `CHANGELOG.md` e `docs/RELEASE-NOTES.md`.
3. Executar `PY tools/check.py --jdk CAMINHO_DO_JDK` e compilar com a mesma chave das releases anteriores.
4. Fazer commit do código. Não usar `git add .` num diretório com ficheiros pessoais: adicionar explicitamente os ficheiros de fonte.
5. Criar uma release **estável**, tag `vX.Y.Z`, e anexar APK, `update.json` e `SHA256SUMS`. O GitHub inclui os arquivos do código-fonte correspondentes à tag.

Com [GitHub CLI](https://cli.github.com/) autenticado, depois de fazer push do commit:

```text
PY tools/release.py --out "PASTA_DA_COMPILACAO"
```

Ou fazer a operação manualmente em GitHub → Releases → Draft a new release, escolher a tag/commit e anexar apenas os três ficheiros públicos. Publicar como release estável para aparecer em `/releases/latest`. A chave privada nunca é enviada por esse script.

Existe um `.gitignore` apenas local, que inclui a entrada `.gitignore` para se excluir a si próprio. Não é versionado nem publicado no GitHub. SDK, chaves e diretórios de saída devem ficar fora deste repositório. O [prompt](PROMPT.md) descreve as funcionalidades e o contexto de recriação.

## Problemas, sugestões e contributos

Encontraste um problema ou tens uma ideia? [Abre uma issue](https://github.com/designerferro/frameo-icloud-photoframe/issues/new/choose) e escolhe **Relatar um problema**, **Sugerir uma melhoria** ou **Colocar uma dúvida**. Pesquisa primeiro nas issues existentes e não publiques ligações de álbuns, fotografias pessoais ou credenciais.

Também são bem-vindas melhorias ao código e à documentação através de pull requests. Consulta o [guia de contribuição](CONTRIBUTING.md) para saber que informação incluir e como validar alterações.

## Limitações

Não é uma aplicação oficial Apple/Frameo e não substitui a atualização do Android. A sincronização usa os endpoints do site público iCloud, que podem mudar. Um álbum vazio conserva a última cópia local. Não faz flash de firmware. minSdk 23 não garante instalação em todo o Android recente: alguns sistemas bloqueiam aplicações com targetSdk antigo ou restringem arranque/instalação. O alvo principal deste projeto continua a ser Android 6. Para detalhes técnicos da versão e verificações de desenvolvimento, ver [VALIDATION.md](docs/VALIDATION.md).

### Acesso HTTP em molduras mais lentas

O início de sessão e a alteração do utilizador/palavra-passe podem demorar até dois minutos. Aguarda a resposta com o botão desativado. Nas versões 1.3.0 e 1.3.1, a página podia mostrar “A moldura não respondeu” após 15 segundos mesmo com as credenciais guardadas. Atualiza para 1.3.3 e recarrega a página; entra com os novos dados. Não é necessário apagar os dados ou repetir a preparação Android.

### Instalação automática com root no Android 6

A versão 1.3.3 envia o APK privado diretamente para uma sessão do instalador Android. Corrige `INSTALL_FAILED_INVALID_URI` das versões anteriores. Se a versão antiga não conseguir atualizar-se, instala o APK atual por ADB com `adb install -r Photoframe-v1.6.2.apk`, sem desinstalar ou apagar os dados. Uma mensagem de operação em curso significa que deves aguardar a tentativa atual.
