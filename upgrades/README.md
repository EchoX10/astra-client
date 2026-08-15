# Atualizações do Astra Client

O arquivo `AstraClient.apk` é o build distribuído pelo botão de atualização. Ele deve ser substituído a cada versão publicada. O arquivo `version.json` é mantido pequeno para ser consultado rapidamente pelo aplicativo.

Ao publicar uma nova versão, aumente `versionCode`, atualize `versionName`, calcule o SHA-256 do APK e substitua o valor de `sha256`. O Android abrirá o instalador oficial e exigirá a confirmação do usuário.

O APK é rastreado com Git LFS porque arquivos comuns acima de 100 MiB não são aceitos pelo GitHub. A distribuição do APK deve ser autorizada pelo detentor dos direitos do conteúdo.
