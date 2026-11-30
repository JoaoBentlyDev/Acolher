#!/usr/bin/env bash
# Cria o projeto Expo "consultorio-app" e copia os arquivos do Acolher para dentro dele.
# Uso: bash setup.sh   (rode dentro da pasta "acolher", precisa de Node 18+ e internet)
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"

npx create-expo-app@latest consultorio-app --template blank
cd consultorio-app

npx expo install @react-navigation/native @react-navigation/native-stack \
  react-native-screens react-native-safe-area-context @expo/vector-icons \
  @react-native-community/datetimepicker prop-types

# ESLint fixado na v8: o .eslintrc.js (formato legado) não é lido pelo ESLint 9+
npm install --save-dev eslint@8 prettier eslint-plugin-react eslint-plugin-react-hooks \
  eslint-plugin-react-native eslint-config-prettier

# Copia App.js, src/, .eslintrc.js e .prettierrc por cima do template
cp -R "$HERE/files/." .

echo ""
echo "Pronto! Entre na pasta e rode:  cd consultorio-app && npx expo start"
