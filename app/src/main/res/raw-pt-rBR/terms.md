# Termos de uso — Notes Tech

_Última atualização: 29 de outubro de 2026_

## Licença

O Notes Tech é um software livre publicado sob a **licença Apache 2.0**. Você pode usá-lo, modificá-lo e redistribuí-lo nos termos dessa licença. O texto completo está disponível no arquivo `LICENSE` do repositório do código-fonte (https://github.com/gitubpatrice/notes_tech).

## Uso

O aplicativo é disponibilizado **gratuitamente** por uma pessoa física, em caráter pessoal e não comercial, e é fornecido **no estado em que se encontra, sem garantia de qualquer tipo** (licença Apache 2.0, seção 7). A forma como você o usa é de **sua exclusiva responsabilidade**, assim como o conteúdo das suas notas. O ditado por voz depende de um modelo de reconhecimento automático de fala, que pode produzir transcrições imperfeitas.

## Limitações

- O Notes Tech **em nenhum caso** substitui uma orientação médica, jurídica, financeira ou profissional.
- O Whisper pode transcrever incorretamente, especialmente em ambientes barulhentos ou com termos técnicos especializados.
- O desempenho depende do seu hardware e do modelo carregado.

## Modo de emergência e perda de dados

O **modo de emergência** apaga de forma permanente e irreversível suas notas, sua chave de criptografia e seus modelos. **Nenhuma recuperação é possível** — isso é intencional. Antes de usá-lo, coloque o que você quer manter em um backup criptografado (`Configurações → Backup criptografado`) ou em uma exportação (`Configurações → Exportar todas as minhas notas`).

Uma nota **movida para a lixeira** pode ser restaurada por 30 dias. Uma nota **excluída permanentemente** — pela lixeira, ou com um toque longo na lista de notas, após uma confirmação — não passa pela lixeira e **não pode mais ser recuperada**.

Da mesma forma, **esquecer a frase-senha de um cofre torna as notas dele ilegíveis para sempre**: a frase-senha nunca é armazenada, ela apenas deriva a chave por meio do Argon2id. Não existe nenhum procedimento de recuperação.

Nos cofres com **PIN**, **5 erros seguidos acionam um apagamento automático** (exclusão da chave do Keystore). Isso segue o comportamento padrão da tela de bloqueio do Android — somente a partir do Android 9: antes dele, o Android não consegue vincular essa chave ao desbloqueio do celular, o aplicativo não cria nenhum cofre com PIN nessas versões, e um cofre com PIN criado anteriormente não mantém esse limite de cinco tentativas em um celular apreendido.

Um **backup criptografado** só abre com o código ou a frase-senha dele, que o Notes Tech não guarda: sem eles, o arquivo fica **ilegível para sempre**. O modo de emergência não alcança um backup salvo fora do aplicativo: exclua-o você mesmo.

## Modelo de ditado por voz

O aplicativo é compatível com:
- os modelos GGML `.bin` do **Whisper** — licença MIT, origem `ggerganov/whisper.cpp`

Você é responsável por cumprir essas licenças.

## Componentes de terceiros incluídos no aplicativo

O ditado por voz funciona inteiramente no seu celular, usando um mecanismo de transcrição **incluído no aplicativo**: `whisper.cpp` e `ggml`, versão 1.8.3, distribuídos sob a licença MIT. Essa licença exige que o aviso dela acompanhe cada cópia do software; por isso ele é reproduzido abaixo, em sua versão original em inglês, e o código-fonte correspondente está no repositório do código-fonte, em `app/src/main/cpp/vendor/whisper/`.

> MIT License
>
> Copyright (c) 2023-2024 The ggml authors
> Copyright (C) 2024 Intel Corporation
> Copyright (c) 2023 Jeffrey Quesnelle and Bowen Peng
>
> Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
>
> The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.
>
> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

## Dados

Todas as suas notas são armazenadas **localmente e criptografadas** no seu celular (consulte a **Política de privacidade**). O Notes Tech não envia nada pela Internet e não tem nenhuma permissão técnica para isso (nenhuma permissão `INTERNET` do Android).

## Atualizações

As atualizações são publicadas no repositório oficial do GitHub e no F-Droid. O aplicativo nunca se atualiza sozinho e nunca verifica se há atualizações: instalar uma nova versão depende de você, ou do seu cliente F-Droid, se você deixar. Uma cópia instalada pelo F-Droid só se atualiza pelo F-Droid, e uma instalada pelo GitHub, só pelo GitHub: elas não são assinadas com a mesma chave. Trocar de uma para a outra exige desinstalar, o que apaga suas notas: exporte-as antes.

## Responsabilidade

O aplicativo é fornecido gratuitamente, por uma pessoa física. Na medida permitida pela lei, o responsável pela publicação não responde por danos indiretos, nem por perda de dados causada pelo uso de funções projetadas para serem irreversíveis (modo de emergência, apagamento de um cofre com PIN após cinco códigos errados, exclusão permanente, desinstalação) ou pelo esquecimento de uma frase-senha, de um PIN ou de um código de backup (licença Apache 2.0, seção 8). Essa limitação não se aplica a culpa grave nem a dolo, nem aos danos cuja exclusão a lei proíbe.

## Lei aplicável

Termos regidos pela **lei francesa**, sem prejuízo das normas obrigatórias de proteção ao consumidor do seu país de residência. Quando a lei permitir, os tribunais franceses serão competentes em caso de litígio.

## Idioma

Estes termos foram redigidos em francês; as versões em outros idiomas são traduções. Em caso de divergência, **prevalece a versão em francês**.

## Contato

**contact@files-tech.com**

---

O Notes Tech faz parte da suíte **Files Tech**, publicada por **Patrice Haltaya**.
