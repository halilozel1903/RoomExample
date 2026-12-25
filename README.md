# Room Example

[![CI](https://github.com/halilozel1903/RoomExample/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/RoomExample/actions/workflows/ci.yml)

A small list of people that shows how to read, add, change, delete and search rows with Room, with Jetpack Compose on top.

[Room](https://developer.android.com/training/data-storage/room) is the SQLite library of Android Jetpack. It checks every SQL query when the app is compiled, so a typing mistake in a query is a build error and not a crash.

## Screenshots

| People | Search | Edit |
| :---: | :---: | :---: |
| <img src="docs/screenshots/people.png" width="220" alt="People"> | <img src="docs/screenshots/search.png" width="220" alt="Search"> | <img src="docs/screenshots/edit.png" width="220" alt="Edit"> |

## The three parts of Room

| Part | Here | What it does |
| --- | --- | --- |
| Entity | [`Person`](app/src/main/java/com/halil/ozel/roomexample/data/Person.kt) | A class that is a table. Each object is a row |
| DAO | [`PersonDao`](app/src/main/java/com/halil/ozel/roomexample/data/PersonDao.kt) | The queries, as functions |
| Database | [`PersonDatabase`](app/src/main/java/com/halil/ozel/roomexample/data/PersonDatabase.kt) | Opens the file and hands out the DAO |

The search returns a `Flow`. Room runs the query again when the table changes, so the list on the screen is always right without any extra code:

```kotlin
@Query("SELECT * FROM person WHERE person_name LIKE '%' || :name || '%' ORDER BY person_name COLLATE NOCASE")
fun search(name: String): Flow<List<Person>>
```

The app starts with ten people from [`people.db`](app/src/main/assets/people.db), which `createFromAsset` copies on the first start. Their ages are examples and are not up to date.

The [tests](app/src/test/java/com/halil/ozel/roomexample) run the queries against that file with Robolectric, so they need no phone.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/RoomExample.git
cd RoomExample
./gradlew installDebug
```

## Support

If this project helped you, you can [buy me a coffee](https://www.buymeacoffee.com/halilozel1903).

## License

MIT, see [LICENSE](LICENSE).
