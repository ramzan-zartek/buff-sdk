# Sprotbuff Android SDK

## Content

* Modules
* Flavors
* Architecture
* UI Toolkit
* DI
* Sockets
* SDK Components

## Modules

SDK contains 2 main modules: `sdk` and `ui`. `sdk` module contains all the infrastructure and business/data logic and classes: DI, Http client, Socket connections, Repositories, Datastores, Models, Analytics, e.t.c.

## Flavors

SDK has 3 flavors: `dev`, `staging`, `production`.

If u want to build an apk for all flavors run this bash:

For Debug:
```bash
./gradlew assembleDebug
```

For Releae:
```bash
./gradlew assembleRelease
```

If u need to build flavor, add prefix before build variant. For example for `dev`:
```bash
./gradlew assembleDevDebug
```

## Architecture

SDK is built using the Model-View-ViewModel (MVVM) architecture, which promotes a clean separation of concerns and enhances maintainability and testability. In this section, we briefly explain the main components of MVVM and their roles in our project.

### Model
The Model component represents the data and business logic of the application. It is responsible for fetching, storing, and processing data, as well as communicating with various data sources (e.g., databases, APIs, or external services). In our project, the Model includes classes like `User`, `Repository`, and `DatabaseHelper`.

### View
The View component is responsible for displaying the data and receiving user inputs. It is comprised of the user interface (UI) elements, such as Activities, Fragments, and custom views. In our project, you will find classes like `BuffView`, `ComposeDecor`, and `BuffCompose`. The View components observe the ViewModel for any data changes and update the UI accordingly, while also forwarding user interactions to the ViewModel.

### ViewModel
The ViewModel acts as a bridge between the Model and View components. It exposes the data from the Model in a way that is easily consumable by the View, without the View having any direct knowledge of the Model. The ViewModel also contains the UI-related logic, such as handling user input and updating the Model as needed. In our project, you'll find classes like `BuffViewModel`, `GroupViewModel`, and `SettingsViewModel`.

By using the MVVM architecture in our Android project, we can achieve a modular, scalable, and easily testable codebase. Each component has a specific responsibility, ensuring a clear separation of concerns, which in turn makes the code easier to maintain and update.

## UI Toolkit

SDK is using Jetpack Compose as UI Toolkit. Jetpack Compose is a modern toolkit for building native Android UI using a declarative approach. In this project, we utilize Jetpack Compose to simplify UI development, improve code readability, and enhance the overall maintainability of our codebase. This section briefly explains some key aspects of Jetpack Compose, such as themes and styles.

### Themes

Themes in Jetpack Compose are used to define a consistent look and feel throughout the application. They specify various attributes like colors, typography, and shapes that can be easily applied to UI components. In our project, you'll find the main theme file in the `themes` package, named `Theme.kt`. This file contains the `BuffTheme` function, which sets up the default theme and applies it to the UI components.

```kotlin
    BuffTheme(
        colorTheme = colorTheme,
        displaySize = displaySize,
        language = language, 
        orientation = configuration.orientation
    )
```

Internally it is using `MaterialTheme`.

We have multiple static themes, that are chosen by streams: Default, World cup, Rugby world cup. These are defined in enum class `ColorTheme`. You can find color values for all themese inside `Palletes` object.

## DI

Koin is a lightweight and pragmatic dependency injection (DI) framework for Kotlin. In this project, we use Koin to manage dependencies and their lifecycles, making our code more modular and maintainable. This section briefly explains how we use Koin in our project.

Project has multiple modules defined: `commonModule`, `networkModule`, `dataModule`, `viewModelModule`, `storeModule`. We are heavily using scopes to setup dependencies for concrete streams, using its id as an identifier. You can find extension functions to handle scoped injections:

```Kotlin
fun KoinComponent.getOrCreateStreamScope(stream: StreamSummary): StreamScope {
    val streamScope = StreamScope(
        gameId = stream.gameIds.firstOrNull().orEmpty(),
        streamId = stream.id,
        leaderBoardId = stream.leaderboardIds
    )
    return getKoin().getOrCreateScope(
        scopeId = streamScope.scopeId,
        qualifier = named(Constants.Koin.STREAM_SCOPE),
    ).get(parameters = { parametersOf(streamScope) })
}

internal inline fun <reified T : Any> KoinComponent.getStreamScoped(
    streamId: String,
    qualifier: Qualifier? = null,
): T = getKoin().getScope(scopeId = streamId).get(
    parameters = streamScopeParameters(scopeId = streamId),
    qualifier = qualifier,
)

internal inline fun <reified T : Any> KoinComponent.injectStreamScoped(
    streamId: String,
    qualifier: Qualifier? = null,
    mode: LazyThreadSafetyMode = KoinPlatformTools.defaultLazyMode(),
): Lazy<T> = lazy(mode) { getStreamScoped(streamId = streamId, qualifier = qualifier) }
```

## Sockets

SDK relises on socket connections. Most of the messages are received from sockets and sdk has to react to it and fetch additional data from our API. Project is using Centrifugo v4 to handle connections and messages. All basic staff is handled in `SocketChannelManager` class.

## SDK Components

### BuffSDK 

Public singleton object that takes care of SDK initialization, which includes: storing parameters like `context`, `clientAccount`, `anonymousLogin`, `tvMode` and so on. You can check out what each parameter does in the code. Initialization sets up Koin DI Graph, Database, Timber and so on.

```kotlin
@JvmStatic
fun initialize(
    context: Context,
    clientAccount: String,
    enableDebugMode: Boolean = BuildConfig.DEBUG,
    anonymousLogin: Boolean = false,
    tvMode: Boolean = false,
    qrCodeVisibleDuration: Int = 0,
    qrCodeVisibleFrequency: Int = 0
)
```

### BuffView

Main public view for our SDK. This is where all the presentation happens: Leaderboard, Groups, Profile, Settings, Auth; There is separate space dedicated for buffs that SDK receives through sockets.
