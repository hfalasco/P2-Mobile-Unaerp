# HunterDex

Aplicativo Android sobre o universo de **Hunter x Hunter**. Mostra os principais personagens
com seu tipo de Nen, idade e afiliação.

Trabalho final da disciplina de Programação Mobile (UNAERP), feito 100% em **Jetpack Compose**
com arquitetura **MVVM** e navegação com **Navigation 3** em uma única `Activity`.

## Funcionalidades

- Lista de personagens (`LazyColumn`) carregada de forma assíncrona com coroutines.
- Busca por nome ou afiliação (sem diferenciar maiúsculas nem acentos) e filtro por tipo de Nen
  com chips em uma `LazyRow`. O `HunterListViewModel` junta a lista, a busca e o filtro com `combine`.
- Tela de detalhe do personagem (idade, afiliação, descrição e explicação do seu tipo de Nen),
  aberta pelo Navigation 3 passando o id do personagem dentro da rota `HunterDetailRoute`.
- Favoritos: a estrela no detalhe salva o personagem no arquivo `favorites.json`, no armazenamento
  interno do app (**serialização**). Ao abrir o app, o arquivo é lido de volta (**desserialização**)
  e a tela de Favoritos lista os personagens salvos, com estado vazio quando não há nenhum.
- Feedback para cada estado da operação: carregando, erro (com botão "Tentar novamente"), lista vazia e sucesso.
- Dados em JSON desserializados com `kotlinx.serialization`.
- Campos opcionais (`Int?`, `String?`, `NenType?`) tratados com valores padrão na interface.
- Ícone próprio (ícone adaptativo em vetor, com versão monocromática para os ícones temáticos do
  Android 13+): hexágono com as cores dos seis tipos de Nen e um "H" no centro. A splash screen
  usa o mesmo ícone sobre o verde do tema, e no modo escuro a janela já abre escura.

## Arquitetura (MVVM)

```
app/src/main/java/br/unaerp/hunterdex/
├── MainActivity.kt            # Única Activity: só chama o tema e a navegação
├── HunterDexApplication.kt    # Container simples de dependências (repositório)
├── data/
│   ├── model/                 # Hunter, FavoriteHunter e enum NenType (@Serializable)
│   ├── HunterRepository.kt    # Lê e desserializa hunters.json em Dispatchers.IO
│   └── FavoritesRepository.kt # Lê/grava favorites.json (encode/decode) em Dispatchers.IO
└── ui/
    ├── UiState.kt             # Loading / Empty / Error / Success
    ├── navigation/            # Rotas (NavKey) e NavDisplay do Navigation 3
    ├── components/            # Componentes reaproveitados (avatar, badge de Nen, estados)
    ├── hunters/               # Telas de lista e detalhe + seus ViewModels
    ├── favorites/             # Tela de favoritos + FavoritesViewModel
    └── theme/                 # Cores e tema Material 3
```

- **Model**: `Hunter` e `HunterRepository`.
- **ViewModel**: `HunterListViewModel` expõe um `StateFlow<UiState<...>>` e carrega os dados no `viewModelScope`.
- **View**: composables que apenas observam o estado e repassam as ações do usuário para o ViewModel.

## Pré-requisitos

- **Android Studio** (versão recente, com suporte a AGP 9.4).
- **JDK 25** — o projeto já configura o Gradle para rodar com JDK 25
  (`gradle/gradle-daemon-jvm.properties`). Se ele não estiver instalado, o Gradle baixa automaticamente.
- **Android SDK 37** (compileSdk/targetSdk 37) e um dispositivo/emulador com **Android 13 (API 33)** ou superior.

## Como compilar e executar

1. Clone o repositório:
   ```bash
   git clone <url-deste-repositorio>
   ```
2. No Android Studio, vá em **File > Open** e selecione a pasta do projeto.
3. Aguarde o **Gradle Sync** terminar.
4. Selecione um emulador ou dispositivo e clique em **Run ▶** (configuração `app`).

Pelo terminal também funciona:

```bash
./gradlew assembleDebug        # Linux/macOS
gradlew.bat assembleDebug      # Windows
```

> ### ⚠️ Deu erro ao abrir ou compilar?
> Clique em **Sync Project with Gradle Files** (ícone do elefante 🐘 no canto superior direito
> do Android Studio, ou **File > Sync Project with Gradle Files**) e rode de novo.
> Se continuar, confira em **Settings > Build, Execution, Deployment > Build Tools > Gradle**
> se o **Gradle JDK** está em **JDK 25**.

## Dados sensíveis

O app **não usa nenhuma chave de API, senha ou credencial**, então não há `secrets.properties`
para configurar. Mesmo assim, `secrets.properties` e `local.properties` estão no `.gitignore`,
e o app não escreve nenhum dado sensível no Logcat.
