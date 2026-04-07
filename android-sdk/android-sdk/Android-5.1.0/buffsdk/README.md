# Publish SDK from local machine
1. Update credentials for publishing plugin on the end of `build.gradle` file.
```
credentials {
                username = "user"
                password = "token"
            }

```
2. Bump version on the top of `build.gradle` file.
```
version '1.0.18'
```
3. Run `./gradlew publish` to distribute.

