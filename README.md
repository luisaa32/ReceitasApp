# ReceitasApp

Aplicativo Android de receitas brasileiras feito em **Kotlin** e **Jetpack Compose**.
Na lista, você busca receitas pelo nome, abre os detalhes de cada uma (ingredientes, modo de preparo e dica) e marca as que mais gosta como favoritas. As favoritas continuam salvas depois que o app é fechado.

## Telas

1. **Receitas**: lista (`LazyColumn`) com busca por nome e botão de favoritar em cada item.
2. **Detalhes**: imagem, tempo, rendimento, ingredientes, modo de preparo, dica e botão de favoritar.
3. **Favoritos**: lista das receitas favoritas. Dá para abrir os detalhes ou remover dos favoritos.

As três telas são composables dentro de uma única `Activity` (`MainActivity`), e a navegação é feita com **Navigation 3**.

## Pré-requisitos

- **Android Studio** recente, compatível com o Android Gradle Plugin 9.1 (Gradle 9.3.1, baixado automaticamente pelo wrapper).
- **JDK 17 ou superior.** O JDK que vem com o Android Studio funciona.
- **Android SDK 37** (compileSdk/targetSdk 37), instalável pelo SDK Manager do Android Studio.
- Emulador ou aparelho com **Android 7.0 (API 24)** ou superior.
- O app **não usa chaves de API, senhas nem internet**. Não há nenhum arquivo de configuração local para criar.

## Como compilar e executar

### Pelo Android Studio

1. Clone o repositório:
   ```bash
   git clone https://github.com/luisaa32/ReceitasApp.git
   ```
2. No Android Studio, abra a pasta `ReceitasApp` com **File > Open**.
3. Espere o *Gradle Sync* terminar. Se o Android Studio pedir para instalar o SDK 37, aceite.
4. Escolha um emulador ou aparelho e clique em **Run ▶** (configuração `app`).

### Pela linha de comando

```bash
./gradlew assembleDebug          # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # instala no emulador/aparelho conectado
```

No Windows, use `gradlew.bat` no lugar de `./gradlew`.
Se o Gradle não encontrar o SDK, crie um arquivo `local.properties` na raiz com `sdk.dir=CAMINHO_DO_SEU_ANDROID_SDK`. O Android Studio cria esse arquivo sozinho.

## Arquitetura

```
app/src/main/
├── assets/recipes.json            # dados das receitas (JSON)
└── java/com/example/receitas/
    ├── ReceitasApplication.kt     # cria o repositório (injeção de dependência manual)
    ├── model/Recipe.kt            # data classes @Serializable
    ├── data/RecipeRepository.kt   # lê/grava JSON com coroutines + kotlinx.serialization
    ├── navigation/
    │   ├── Routes.kt              # chaves de navegação (NavKey)
    │   └── AppNavigation.kt       # back stack + NavDisplay (Navigation 3)
    └── ui/
        ├── MainActivity.kt        # única Activity
        ├── UiState.kt             # Loading / Empty / Error / Success
        ├── components/            # StateContent, RecipeCard
        ├── list/                  # tela + ViewModel da lista
        ├── detail/                # tela + ViewModel dos detalhes
        ├── favorites/             # tela + ViewModel dos favoritos
        └── theme/                 # tema Material 3
```

O fluxo é **Tela (Compose) → ViewModel → Repositório**.
As telas só desenham o `uiState` exposto pelo ViewModel (`StateFlow`) e repassam as ações do usuário (buscar, favoritar, tentar novamente) para ele.
O ViewModel inicia as operações em `viewModelScope` e converte o resultado em um `UiState`.

## Como cada requisito foi atendido

| Requisito | Onde |
|---|---|
| 3 telas conectadas, só Compose, sem layouts XML | `ui/list`, `ui/detail`, `ui/favorites` (não existe pasta `res/layout`) |
| `LazyColumn` | `RecipeListScreen.kt` e `FavoritesScreen.kt` |
| `ViewModel` gerenciando estado e ações | `RecipeListViewModel`, `RecipeDetailViewModel`, `FavoritesViewModel` |
| Operação assíncrona com coroutines | `RecipeRepository`: leitura do JSON das receitas e leitura/gravação dos favoritos em `Dispatchers.IO`, chamadas a partir de `viewModelScope.launch` |
| Feedback para cada estado | `UiState` + `StateContent`: indicador de carregamento, erro com botão "Tentar novamente", estados vazios (busca sem resultado, sem favoritos, receita não encontrada) e conteúdo |
| Navigation 3 em uma única Activity | `AppNavigation.kt` (`rememberNavBackStack`, `NavDisplay`, `entryProvider`) + `MainActivity` |
| Valores opcionais (`String?`, `Int?`) | `Ingredient.quantity: String?`, `Recipe.tip: String?`, `Recipe.category: String?`, `Recipe.servings: Int?`, `getRecipe(): Recipe?`, tratados com `?.let`, `?:` e `orEmpty()` |
| `kotlinx.serialization` | Desserialização de `assets/recipes.json` em `List<Recipe>`; serialização/desserialização de `FavoritesData` em `favorites.json`; rotas `@Serializable` |
| Dados sensíveis fora do repositório | O app não usa credenciais. Mesmo assim, `secrets.properties`, `local.properties` e keystores estão no `.gitignore` |
| Dados sensíveis fora dos logs | O app não grava nada no Logcat. Os erros mostram só mensagens genéricas na tela |
