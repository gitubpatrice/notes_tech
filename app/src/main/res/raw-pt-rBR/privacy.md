# Política de privacidade — Notes Tech

_Última atualização: 11 de dezembro de 2026_

## Em uma frase

O Notes Tech não coleta, não transmite nem armazena nenhum dado em servidores remotos. Tudo fica no seu celular, e o banco de dados é criptografado em repouso.

## Detalhes

### Dados tratados

- **Suas notas em Markdown**: criadas e mantidas exclusivamente no seu celular, em um banco de dados SQLite criptografado pelo **SQLCipher** com uma chave única gerada localmente (KEK de 32 bytes) armazenada no **Android Keystore**.
- **Cofres por pasta**: cada cofre que você ativa usa uma **frase-senha** ou um **PIN** próprio, derivado por meio do **Argon2id RFC 9106** (m=64MB, t=3 para a frase-senha; mais leve para o PIN, o que é compensado por uma selagem no Keystore vinculada ao dispositivo). O conteúdo das notas bloqueadas é criptografado com **AES-256-GCM**, com AAD vinculado ao `note_id`. Antes do Android 9, o Android não consegue vincular essa selagem ao desbloqueio do celular: o aplicativo então só oferece uma frase-senha para um novo cofre, e um cofre com PIN criado anteriormente deixa de resistir, em um celular apreendido, a uma busca pelo seu código.
- **Tags e cor de uma nota de cofre**: o aplicativo não permite adicionar tags a uma nota de cofre; as que uma nota tinha antes de entrar em um cofre, e a sua cor, ficam no banco de dados criptografado pelo SQLCipher, mas **fora da criptografia própria do cofre** — só o título e o conteúdo estão protegidos por ela. Nas listas, uma nota de cofre nunca mostra suas tags, e só mostra sua cor enquanto esse cofre está aberto.
- **Bloqueio do aplicativo (opcional)**: o PIN em si nunca é armazenado. O que fica guardado é um valor derivado dele com **Argon2id** e vinculado por **HMAC-SHA256** a uma chave do **Android Keystore** que nunca sai do celular — por isso ele não pode ser verificado em nenhum outro lugar. Após cinco PINs errados, cada nova tentativa espera mais (30 segundos, dobrando até uma hora); tentativas erradas nunca apagam nada. O **desbloqueio por impressão digital ou rosto** é feito inteiramente pelo Android: o Notes Tech não recebe nenhum dado biométrico, apenas a confirmação de que uma chave do Keystore foi autorizada a funcionar, e só a biometria forte (Classe 3) é aceita.
- **Links de retorno `[[Título]]`**: índice invertido local, nunca transmitido.
- **Backup criptografado (opcional)**: um arquivo `.ntbackup` que você mesmo cria, no local que escolher pelo seletor de documentos do Android. Ele contém suas pastas e notas, lixeira incluída, criptografadas com **AES-256-GCM** sob uma chave derivada pelo **Argon2id** (m=64MB, t=3) de um código que o aplicativo sorteia e você anota, ou de uma frase-senha sua — o Notes Tech não guarda nenhum dos dois. Ele é gravado primeiro, já criptografado, no armazenamento privado do aplicativo, depois copiado para o local que você escolheu e apagado do armazenamento do aplicativo. As notas de um cofre com frase-senha continuam criptografadas com a frase-senha dele no arquivo. Um cofre com PIN só vai junto se estiver aberto, com a chave dele: no arquivo, só o segredo do backup o protege; um cofre fechado fica de fora. A restauração adiciona o que está faltando e não substitui nada.
- **Notas importadas e compartilhadas**: os arquivos Markdown ou de texto — ou um ZIP com eles — que você escolhe no seletor de documentos do Android, e os textos ou arquivos que você compartilha com o Notes Tech a partir de outro aplicativo, viram notas comuns nas suas pastas, nunca em um cofre. Eles são lidos uma vez, no celular; os originais ficam intactos e nada é guardado além das notas criadas. No máximo 500.000 caracteres por nota.
- **Notas lacradas (opcional)**: uma nota que você escolhe compartilhar lacrada é criptografada em um arquivo `.ntnote` — **AES-256-GCM** sob uma chave derivada pelo **Argon2id** (m=64MB, t=3) de um código que o aplicativo sorteia, mostra uma vez e não guarda em lugar nenhum. O arquivo é gravado no armazenamento privado do aplicativo e depois entregue ao aplicativo que você escolher para enviá-lo; você passa o código por outro meio. O nome do arquivo não revela nada da nota. Uma nota lacrada que você recebe é lida uma vez do arquivo que você abre com o Notes Tech, e só vira uma nota — da Caixa de entrada, nunca de um cofre — depois que você digita o código dela.
- **Envio rápido**: a partir de um bloco de configurações rápidas, de um atalho do ícone do aplicativo ou do widget da tela inicial, ele grava uma nota na Caixa de entrada sem desbloquear o aplicativo; não lê nem mostra nada do que o aplicativo guarda.
- **Widget da tela inicial (opcional)**: três botões — nova nota, ditar, envio rápido —, os mesmos dos atalhos do ícone do aplicativo. Ele não mostra nada das suas notas: é desenhado pela tela inicial, fora do aplicativo, do seu bloqueio e do modo de emergência.
- **Notas com prazo de validade (opcional)**: apagadas de vez quando o prazo acaba — na próxima abertura do aplicativo ou ao voltar à lista —, ou ao serem fechadas depois da leitura, se você escolheu "Após a leitura". Elas não entram nem no backup criptografado nem na exportação.
- **Versões anteriores de uma nota**: cada vez que você termina de escrever em uma nota, o texto que ela tinha antes é guardado junto dela — as suas últimas 20 versões, no mesmo banco de dados criptografado; as de uma nota de cofre são criptografadas pelo cofre, como a própria nota. Elas não entram nem no backup criptografado nem na exportação, e uma nota com prazo de validade não guarda nenhuma.
- **Impressão e PDF**: "Imprimir ou salvar como PDF" entrega o texto da nota ao sistema de impressão do Android, depois ao serviço e à impressora que você escolher — uma impressora de rede o recebe desse serviço, não do Notes Tech, que continua sem nenhuma permissão de Internet —, ou a um arquivo PDF **sem criptografia**, onde você o salvar. A pré-visualização de impressão é uma tela do Android: ela não é protegida contra capturas de tela como o aplicativo pode ser. O Android mostra o nome do trabalho (fila de impressão, notificação): o da exportação, tirado do título; para uma nota de cofre, um nome que não diz nada do seu título. Uma nota com prazo de validade não pode ser impressa.
- **Teclado**: o aplicativo pede ao teclado que não aprenda o que você digita (uma configuração, ativada por padrão). É um pedido, que um teclado pode ignorar; o que um teclado guarda por conta própria está fora do alcance de qualquer aplicativo.
- **Modelo de ditado por voz (Whisper `.bin`)**: você mesmo o obtém — o aplicativo mostra o nome do arquivo e a origem dele — e depois o importa pelo seletor de documentos do Android. O Notes Tech não tem permissão de Internet e **não oferece nenhuma forma de baixar nada**. O SHA-256 do modelo é verificado na importação e antes de cada carregamento.
- **Áudio captado durante o ditado**: gravado em um arquivo temporário no armazenamento privado do aplicativo — o mecanismo de transcrição lê um arquivo, não há como evitar isso — e depois **apagado assim que a transcrição é retornada**. Ele também é apagado na inicialização do aplicativo e pelo modo de emergência, para que um desligamento repentino não deixe nada para trás.
- **Configurações (tema, ordenação, ditado ativado, bloqueio automático do cofre, opções do bloqueio do aplicativo)**: armazenadas sem criptografia nas preferências locais (nenhum dado sensível).

### Dados NÃO tratados

- **Nenhuma telemetria**, nenhuma análise de uso, nenhum relatório de falhas de terceiros.
- **Nenhuma publicidade**, nenhum rastreador.
- **Nenhuma conta de usuário**, nenhuma conexão com serviços online.

### Permissões do Android solicitadas

O Notes Tech **NÃO solicita a permissão `INTERNET`**. O aplicativo é tecnicamente incapaz de se comunicar com um servidor remoto. Essa ausência pode ser verificada no `AndroidManifest.xml` do repositório do código-fonte (`tools:node="remove"` em INTERNET e ACCESS_NETWORK_STATE).

As permissões ativas são estritamente utilitárias:
- `RECORD_AUDIO` (ditado: o áudio é gravado em um arquivo temporário privado e depois apagado assim que a transcrição é retornada).
- `USE_BIOMETRIC` e `USE_FINGERPRINT` (desbloqueio opcional do bloqueio do aplicativo por impressão digital ou rosto; declaradas pela biblioteca biométrica do AndroidX — `USE_FINGERPRINT` é o nome que a mesma permissão tem no Android 8 e anteriores).

Essas são as **únicas** permissões solicitadas. Escolher um arquivo — o modelo de ditado, notas a importar, um backup — passa pelo seletor de documentos do Android, que não exige nenhuma.

### Modo de emergência

O menu **Configurações → Modo de emergência** apaga de uma só vez:
- o banco de dados SQLite criptografado (todas as notas),
- a KEK do SQLCipher (irrecuperável),
- as chaves do Keystore associadas aos cofres com PIN,
- as chaves do Keystore do bloqueio do aplicativo (verificação do PIN e desbloqueio biométrico),
- os cofres por pasta (frases secretas e PINs),
- a área de transferência, onde uma nota copiada fica sem criptografia — mas não o histórico que um teclado pode guardar dela, que nenhum aplicativo consegue alcançar,
- os arquivos de exportação e as gravações de ditado, os únicos arquivos sem criptografia do aplicativo,
- o modelo Whisper instalado na área isolada do aplicativo,
- as preferências (exceto `db_encrypted_v1` e `secure_window_enabled`, mantidas para a coerência na reinicialização).

O modo de emergência não alcança um backup criptografado salvo fora do aplicativo, onde quer que você o tenha colocado: exclua-o você mesmo. Também não alcança um PDF que você salvou, nem um trabalho de impressão já entregue ao Android.

O apagamento **não é atômico**, e a ordem das etapas foi pensada em função disso: a chave de criptografia é destruída **antes** dos apagamentos longos, depois vêm os arquivos sem criptografia e, por fim, o resto. Um desligamento repentino a qualquer instante deixa, portanto, o estado mais seguro que se podia alcançar naquele instante — na pior das hipóteses, um banco de dados reduzido a ruído. A tela final informa o que falhou e **se algo legível pode ter ficado**.

### Seus direitos

Seus dados ficam no seu celular, sob seu controle exclusivo, e o responsável pela publicação não tem nenhuma forma de acessá-los e, portanto, não trata nenhum dado pessoal seu. É o que a CNIL, a autoridade francesa de proteção de dados, descreve como "software simplesmente disponibilizado ao usuário", ao qual o GDPR não se aplica (recomendação sobre aplicativos móveis, seção 3.3). Você continua no controle dos seus dados e pode, a qualquer momento:
- exportar suas notas em Markdown ou ZIP (`Configurações → Exportar todas as minhas notas`),
- fazer um backup criptografado delas e restaurá-lo (`Configurações → Backup criptografado`),
- excluir uma nota permanentemente, pela lixeira ou com um toque longo na lista de notas,
- excluir todos os dados pelo modo de emergência,
- desinstalar o aplicativo — o Android excluirá automaticamente todos os dados privados.

### Suboperadores

**Nenhum.** O Notes Tech não usa nenhum serviço de terceiros durante a execução.

### Modelo de ditado por voz

- **Whisper** (modelos `.bin` de `ggerganov/whisper.cpp`): licença MIT.

O arquivo que você carrega fica no seu celular. O Notes Tech apenas o executa localmente, usando o mecanismo `whisper.cpp` **incluído no aplicativo** — a licença MIT dele está reproduzida nos termos de uso.

### Idioma

Esta política foi redigida em francês; as versões em outros idiomas são traduções. Em caso de divergência, **prevalece a versão em francês**.

### Contato

Para qualquer dúvida: **contact@files-tech.com**

O responsável pela publicação não recebe nenhum dado do aplicativo. Só chega até ele um e-mail que você decida lhe escrever: ele é usado apenas para responder a você, guardado pelo tempo da conversa e depois apagado. Você pode pedir acesso a ele ou a exclusão dele no mesmo endereço, e fazer uma reclamação à CNIL, a autoridade francesa de proteção de dados (www.cnil.fr), se achar que seus direitos não estão sendo respeitados.

---

O Notes Tech é publicado por **Patrice Haltaya**. Código-fonte publicado sob a licença **Apache 2.0**.
