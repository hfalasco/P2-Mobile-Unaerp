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
- Hexágono do Nen no detalhe: desenhado com `Canvas`, mostra os seis tipos e quanto o personagem
  aproveita de cada um (100% no próprio tipo, 80% nos vizinhos, 60% a duas casas e 40% no oposto).
  O polígono cresce a partir do centro com `Animatable`, e o TalkBack lê as porcentagens.
- Teste de Nen (botão "Teste de Nen" na lista): 7 perguntas de personalidade, com as alternativas
  embaralhadas a cada tentativa e transição animada entre as perguntas (`AnimatedContent`). No fim,
  a Adivinhação da Água mostra um copo desenhado com `Canvas` que reage conforme o tipo: transborda
  (Intensificação), forma bolhas (Transformação), muda de cor (Emissão), cria cristais
  (Materialização), faz a folha girar (Manipulação) ou fica com as cores de todos os tipos
  (Especialização). Depois aparecem o tipo, o hexágono e os personagens com o mesmo tipo.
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
│   ├── NenQuiz.kt             # Perguntas do Teste de Nen e a regra que escolhe o resultado
│   └── FavoritesRepository.kt # Lê/grava favorites.json (encode/decode) em Dispatchers.IO
└── ui/
    ├── UiState.kt             # Loading / Empty / Error / Success
    ├── navigation/            # Rotas (NavKey) e NavDisplay do Navigation 3
    ├── components/            # Componentes reaproveitados (avatar, badge de Nen, hexágono, estados)
    ├── hunters/               # Telas de lista e detalhe + seus ViewModels
    ├── favorites/             # Tela de favoritos + FavoritesViewModel
    ├── quiz/                  # Teste de Nen, NenQuizViewModel e o copo da Adivinhação da Água
    └── theme/                 # Cores e tema Material 3
```

- **Model**: `Hunter` e `HunterRepository`.
- **ViewModel**: `HunterListViewModel` expõe um `StateFlow<UiState<...>>` e carrega os dados no `viewModelScope`.
- **View**: composables que apenas observam o estado e repassam as ações do usuário para o ViewModel.

## Pré-requisitos

- **Android Studio Panda 2 (2025.3.2) ou mais novo** (o projeto usa Android Gradle Plugin 9.1 e Gradle 9.9;
  versões mais antigas do Android Studio não abrem o projeto).
- **JDK 25** — o projeto já configura o Gradle para rodar com JDK 25
  (`gradle/gradle-daemon-jvm.properties`). Se ele não estiver instalado, o Gradle baixa automaticamente.
- **Android SDK Platform 37** (compileSdk/targetSdk 37), instalado pelo **SDK Manager** do Android Studio.
- Um dispositivo ou emulador com **Android 13 (API 33)** ou superior.
- Internet na primeira compilação, para o Gradle baixar as dependências.

## Como compilar e executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/hfalasco/P2-Mobile-Unaerp.git
   ```
2. No Android Studio, vá em **File > Open** e selecione a pasta `P2-Mobile-Unaerp`.
3. Aguarde o **Gradle Sync** terminar (na primeira vez pode levar alguns minutos).
4. Selecione um emulador ou dispositivo e clique em **Run ▶** (configuração `app`).

Não há nenhuma configuração local para fazer: o app não usa chaves nem senhas.

### Pelo terminal (opcional)

Fora do Android Studio, o Gradle precisa saber onde está o Android SDK. Abrir o projeto uma vez
no Android Studio já resolve isso (ele cria o `local.properties` sozinho). Sem abrir, defina a
variável `ANDROID_HOME` antes de compilar:

```powershell
# Windows (PowerShell)
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleDebug
```

```bash
# Linux/macOS
export ANDROID_HOME="$HOME/Android/Sdk"      # macOS: $HOME/Library/Android/sdk
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Para rodar os testes unitários (afinidade do hexágono do Nen e resultado do Teste de Nen):

```powershell
.\gradlew.bat testDebugUnitTest
```

## ⚠️ Deu erro? Soluções

| Erro | O que fazer |
| --- | --- |
| Qualquer erro logo ao abrir o projeto ou no Gradle Sync | Clique em **Sync Project with Gradle Files** (ícone do elefante 🐘 no canto superior direito, ou **File > Sync Project with Gradle Files**) e rode de novo. |
| `The project is using an incompatible version (AGP 9.4...) of the Android Gradle plugin` | O Android Studio está desatualizado. Atualize em **Help > Check for Updates** e abra o projeto de novo. |
| Erro mencionando JDK/Java ou `toolchain` | Em **Settings > Build, Execution, Deployment > Build Tools > Gradle**, deixe o **Gradle JDK** em **JDK 25** (se não houver, use **Download JDK...** e escolha a versão 25). Depois faça o Sync. |
| `Failed to find target with hash string 'android-37'` ou pedido para aceitar licenças do SDK | Abra **Tools > SDK Manager**, marque **Android 37** na aba *SDK Platforms*, clique em **Apply** e aceite as licenças. Depois faça o Sync. |
| `Permission denied` ao rodar `./gradlew` (Linux/macOS) | Dê permissão de execução ao script com `chmod +x gradlew` e rode de novo. |
| `SDK location not found` (só pelo terminal) | Defina `ANDROID_HOME` como mostrado em [Pelo terminal](#pelo-terminal-opcional), ou abra o projeto uma vez no Android Studio. |
| O botão **Run ▶** está desabilitado ou não há dispositivo | Crie um emulador em **Tools > Device Manager > Create Virtual Device** com Android 13 (API 33) ou superior. |

## Onde cada requisito do trabalho está

| Requisito | Onde |
| --- | --- |
| 3+ telas em Compose, sem XML de layout | `HunterListScreen`, `HunterDetailScreen`, `FavoritesScreen`, `NenQuizScreen` (não existe `res/layout`) |
| `LazyColumn` / `LazyRow` | Lista de hunters e de favoritos (`LazyColumn`); chips de tipo de Nen (`LazyRow`) |
| ViewModel | `HunterListViewModel`, `HunterDetailViewModel`, `FavoritesViewModel`, `NenQuizViewModel` (estado em `StateFlow`) |
| Coroutines | Leitura de `hunters.json` e leitura/gravação de `favorites.json` em `Dispatchers.IO`, chamadas no `viewModelScope` |
| Feedback de estados | `UiState` (Loading / Empty / Error / Success) tratado com `when` em todas as telas |
| Navigation 3, uma Activity | `MainActivity` + `ui/navigation/AppNavigation.kt` (`NavDisplay` e rotas `NavKey`) |
| Valores opcionais | `Hunter.age: Int?`, `affiliation: String?`, `nenType: NenType?`, `getHunter(): Hunter?` com `?:` e `?.let` |
| kotlinx.serialization | `hunters.json` desserializado; `favorites.json` serializado e desserializado; rotas `@Serializable` |

## Dados sensíveis

O app **não usa nenhuma chave de API, senha ou credencial**, então não há `secrets.properties`
para configurar. Mesmo assim, `secrets.properties` e `local.properties` estão no `.gitignore`,
e o app não escreve nenhum dado sensível no Logcat.
