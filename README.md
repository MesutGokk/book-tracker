# Book Tracker – Personal Library & Book Search

Book Tracker is a clean, reliable, and modern Android application for managing your personal reading list and discovering new books.

Built with Java, Room Database, Retrofit, and MVVM architecture, it allows you to track books locally with full CRUD support and search for new titles online using the Open Library API.

## Features

### Local Library Management (Room DB)
- Full CRUD operations (Add, View, Edit, Delete books)
- Manage authors and link them to books
- Persistent offline storage using Room Database

### Online Book Search (Open Library API)
- Search books in real time via Open Library API
- Powered by Retrofit and MVVM architecture
- Clean search results list with quick preview and add options

### Author Management
- Dedicated screen for viewing and managing authors
- Easy navigation between books and author lists

### Modern Android Architecture
- Separation of concerns with MVVM (`ViewModel`, `DAO`, `Database`)
- Responsive XML layouts and RecyclerView adapters
- Local user preferences management via `SettingsManager`

## Screen Record


https://github.com/user-attachments/assets/1240c689-d4ec-4220-a80a-21cbc17ad50a



## Tech Stack

| Technology | Usage |
| :--- | :--- |
| **Java** | Main programming language |
| **Room Database** | Local SQLite database for books & authors |
| **Retrofit** | Networking client for Open Library API |
| **MVVM** | Architecture pattern (`ViewModel` & state handling) |
| **RecyclerView** | Efficient list rendering for books & search results |
| **XML / Material UI** | Clean and responsive user interface |

## Project Structure

```text
book-tracker/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/mesut/booktrackerjava/
│       │   │   ├── AppDatabase.java         # Room database configuration
│       │   │   ├── Author.java              # Author entity
│       │   │   ├── AuthorDao.java           # Author database access object
│       │   │   ├── AuthorsActivity.java     # Authors management screen
│       │   │   ├── Book.java                # Book entity
│       │   │   ├── BookAdapter.java         # RecyclerView adapter for library
│       │   │   ├── BookDao.java             # Book database access object
│       │   │   ├── EditBookActivity.java    # Add / Edit book screen
│       │   │   ├── MainActivity.java        # Main library screen
│       │   │   ├── OpenLibraryApi.java      # Retrofit API interface
│       │   │   ├── OpenLibraryResponse.java # API response model
│       │   │   ├── RetrofitClient.java      # Retrofit instance provider
│       │   │   ├── SearchBooksActivity.java # Online search screen
│       │   │   ├── SearchBooksAdapter.java  # Adapter for API search results
│       │   │   ├── SearchBooksViewModel.java# ViewModel for book search
│       │   │   └── SettingsManager.java     # SharedPreferences manager
│       │   ├── res/                         # Layouts, menus, colors, strings
│       │   └── AndroidManifest.xml
│       ├── test/                            # Unit tests
│       └── androidTest/                     # Instrumented tests
├── gradle/                                  # Gradle wrapper files
├── build.gradle.kts                         # Project build configuration
├── settings.gradle.kts                      # Project settings
├── README.md                                # Project documentation
└── .gitignore                               # Git ignore rules
```
## Installation

To set up the project locally:

1. **Clone the repository**

```bash
git clone https://github.com/MesutGokk/book-tracker.git
```
2. **Open the project in Android Studio**

- Launch Android Studio.

- Select Open an existing project.

- Choose the cloned folder.

3. **Build & Run**

- Connect an Android device or start an emulator.

- Click Run in Android Studio.
