# 🛒 GoCart

<div align="center">

  
  **Aplicativo Android para gerenciamento de listas de compras e carrinho de compras**
  
  [![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
  [![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
  [![API](https://img.shields.io/badge/API-26%2B-brightgreen.svg)](https://android-arsenal.com/api?level=26)
  [![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
</div>

---

## 📋 Sobre o Projeto

GoCart é um aplicativo Android desenvolvido em Kotlin que facilita o gerenciamento de listas de compras e carrinho de compras. Com uma interface limpa baseada em Material Design, o app permite que usuários organizem suas compras de forma eficiente, adicionem produtos ao carrinho e finalizem suas compras com facilidade.

### ✨ Funcionalidades Principais

- 🔐 **Autenticação de Usuários**
  - Sistema completo de login e registro
  - Validação robusta de email e senha
  - Gerenciamento seguro de sessões

- 📝 **Gerenciamento de Listas de Compras**
  - Criação e edição de múltiplas listas
  - Adicionar imagens personalizadas às listas (câmera ou galeria)
  - Organização por categorias

- 🛍️ **Catálogo de Produtos**
  - Navegação por produtos organizados por categoria
  - Busca e filtros de produtos
  - Visualização detalhada com preços e descrições

- 🛒 **Carrinho de Compras**
  - Adicionar/remover produtos
  - Ajustar quantidades
  - Cálculo automático de totais

- 💳 **Checkout**
  - Finalização de compras
  - Resumo detalhado do pedido

- 📸 **Suporte a Imagens**
  - Captura de fotos via câmera
  - Seleção de imagens da galeria
  - Armazenamento local de imagens

---

## 🚀 Tecnologias Utilizadas

### Linguagem e Framework
- **Kotlin** 2.0.21
- **Android SDK** (Min: 26 / Target: 36)

### Bibliotecas Principais
- **AndroidX Core KTX** - Extensões Kotlin para Android
- **Material Components** - Design moderno seguindo Material Design 3
- **ViewBinding** - Binding seguro de views
- **Gson** 2.10.1 - Serialização/deserialização JSON
- **ConstraintLayout** - Layouts responsivos e flexíveis
- **FileProvider** - Compartilhamento seguro de arquivos

### Arquitetura
- **MVVM Pattern** - Separação de responsabilidades
- **Data Layer** - Gerenciamento centralizado de dados
- **SharedPreferences** - Persistência local de dados

---

## 🛠️ Instalação e Configuração

### Pré-requisitos

- Android Studio Hedgehog | 2023.1.1 ou superior
- JDK 11 ou superior
- Android SDK 26 ou superior
- Gradle 8.12.3

### Passos para Instalação

1. **Clone o repositório**
   \`\`\`bash
   git clone https://github.com/seu-usuario/goCart.git
   cd goCart
   \`\`\`

2. **Abra o projeto no Android Studio**
   - File → Open → Selecione a pasta do projeto

3. **Sincronize as dependências**
   - O Android Studio irá sincronizar automaticamente
   - Ou execute: `./gradlew build`

4. **Configure um emulador ou conecte um dispositivo físico**
   - Emulador: Tools → Device Manager → Create Device
   - Dispositivo físico: Ative o modo desenvolvedor e depuração USB

5. **Execute o aplicativo**
   - Clique no botão "Run" (▶️) ou pressione `Shift + F10`

---

## 🔧 Configuração de Permissões

O aplicativo requer as seguintes permissões:

- **CAMERA** - Para capturar fotos de produtos/listas
- **READ_EXTERNAL_STORAGE** - Para acessar imagens da galeria (Android ≤ 12)
- **READ_MEDIA_IMAGES** - Para acessar imagens da galeria (Android 13+)

---

**Vitor Moreira Nascimento** - **Victor Vicentini**  

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.
