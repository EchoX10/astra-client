# Astra Updater

O `AstraUpdater.apk` é um aplicativo separado do jogo. Ele consulta `upgrades/version.json`, baixa `upgrades/AstraClient.apk`, verifica o SHA-256 e abre o instalador oficial do Android.

O updater não é embutido no APK do jogo e não tenta instalar aplicativos silenciosamente. O Android exige autorização de fontes desconhecidas e confirmação manual da instalação.
