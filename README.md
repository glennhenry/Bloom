# Bloom

<img src="bloom.png" alt="My bias world logo" width="200">

## About

**Bloom** is a social portal platform. Inspired by the look and culture of old-school websites, forum, and services from the late 2000s and 2010s, Bloom attempts to replicate the forgotten internet culture in which people and information are connected across a range of services The project seek to discover the engineering aspect behind them and explore old-school web design.

_Bloom is a fan-made community project and is not affiliated or endorsed by any of the used brands. It's used only as a reference and to add personal meaning._

Latest progress:

<img src="1.png" alt="website image" style="border:1px black solid;" width=500/>

<img src="2.png" alt="website image" style="border:1px black solid;" width=500/>

<img src="3.png" alt="website image" style="border:1px black solid;" width=500/>

<img src="4.png" alt="website image" style="border:1px black solid;" width=500/>

<img src="5.png" alt="website image" style="border:1px black solid;" width=500/>

_(posts are artifically generated to illustrate the contents of the platform)_

Still establishing the core system...

Made with [Encore](https://github.com/glennhenry/Encore).

# Setup

1. Run the server as instructed below.
2. Go to `http://localhost:8080/backstage` and head to the command section.
3. Execute the command 'setupdb' to setup the database for cafe compatibility.

# Server Manual

## Requirements

This server can be run on any platform. To run the server, you need to install:

- **Java 27** ([JDK 27 Oracle](https://www.oracle.com/java/technologies/javase/jdk27-archive-downloads.html)).
- **MongoDB Community Edition v9.0+** ([MongoDB](https://www.mongodb.com/try/download/community)).

## Setup

This guide assumes default settings set from the `venue.xml` file.

1. Before running the server, ensure MongoDB is running on `mongodb://localhost:27017`
2. Run the server with the command:

```bash
.\gradlew run
```

- HTTP server runs on `127.0.0.1:8080`
- Socket server runs on `127.0.0.1:7777`

You can also run the server from IntelliJ IDE run plugin on `Application.kt`.

## Build

To build the server, simply run the `build.bat/sh` script. Relevant assets will be copied and output will be in `deploy/`. Run the deployment server using `java -jar bloom.jar`.

For manual build:

```bash
.\gradlew shadowJar
```

Server will be available on the same port as development mode. The documentation website, if built, will be available on `127.0.0.1:8080/docs`.

## Configuration

Various server settings can be configured from `venue.xml`. Secret version of the variables can be set from `venue.secret.xml`.

Every variables can be overriden from OS environment variables. For example, in PowerShell (Windows):

```ps1
$env:ENCORE_DEVMODE = "false"
$env:ENCORE_SERVER_HOST = "127.0.0.1"
java -jar bloom.jar
```

More information in [Venue.kt](https://github.com/glennhenry/Encore/blob/main/src/main/kotlin/encore/venue/Venue.kt)

## Backstage

The backstage is an interface to various developer tools. The framework provides a logger and command system. Implementation may extend as needed.

Exclusive to `127.0.0.1:8080/backstage` (open image to see it larger):

<img src="backstage.png" alt="backstage preview" width="600px"/>

## Docs

Empty documentation template ([built with Starlight](https://starlight.astro.build/), based on [sl-obsidian-starter](https://github.com/glennhenry/sl-obsidian-starter)) is available on `docs/`

To run the documentation website, you need to install:

- **Node v18.20.8 or v20.3.0, v22.0.0+**

Run the website locally on development mode by:

```bash
cd docs
npm install
npm run dev
```

Docs runs on `http://localhost:4321/docs`.

For more info on setup and configuration, please see
the [official Starlight documentation](https://starlight.astro.build/getting-started/).

### How to add new page:

1. A page must be `.md` file and is enforced to have this on top of them (frontmatter):

```
---
title: Subfolder Example
slug: folderA/folderB/example
description: example
---
```

2. Replace the title appropriately. The description is optional; you can set it to be the same as the title. Any images or videos should be placed in `src/assets/`.
3. The slug is produced from the directory structure. For instance, this page is named `example.md` and is under the `folderB` within the `folderA`.
4. Next, add the page to the sidebar.
   1. Begin by editing the `astro.config.mjs`.
   2. Follow the existing sidebar link
      format. [More details on official documentation](https://starlight.astro.build/guides/sidebar/).

## Structure

<details>
<summary>Open</summary>

```text
.
├── src/main/kotlin/
│   ├── bootstrap/                  # Framework startup and bootstrap components
│   ├── encore/                     # Core framework source
│   │   ├── account/                # Account management system
│   │   ├── acts/                   # Scheduled task system
│   │   ├── annotation/             # Custom application annotations
│   │   ├── auth/                   # Authentication components
│   │   ├── backstage/              # Developer tooling utilities
│   │   ├── context/                # Dependency container
│   │   ├── datastore/              # Persistence and database components
│   │   ├── definition/             # Domain rules and data abstractions
│   │   ├── extra/                  # Server extra data service
│   │   ├── fancam/                 # Logging system
│   │   ├── presence/               # User activity and presence tracking
│   │   ├── route/                  # REST API system
│   │   ├── security/               # Security components
│   │   ├── serialization/          # Serialization utilities
│   │   ├── session/                # User session management
│   │   ├── subunit/                # Service-repository layer abstractions
│   │   ├── time/                   # Centralized time utilities
│   │   ├── utils/                  # General utility functions
│   │   ├── venue/                  # Configuration system
│   │   ├── websocket/              # WebSocket communication components
│   │   ├── EncoreConfig.kt         # Encore configuration
│   │   └── EncoreIdentity.kt       # Encore version and flavor metadata
│   ├── bloom/                      # Implementation source
│   │   └─────────────────────────── See docs
│   └── Application.kt              # Application entry point and wiring
│
├── src/test/kotlin/
│   ├── encoreTest/                 # Framework test suite
│   ├── example/                    # Example implementation samples
│   ├── projectTest/                 # Server implementation test suite
│   ├── testUtils/                  # Test utilities and helpers
│   ├── InitMongo.kt                # MongoDB test initialization
│   └── Playground.kt               # Quick experimentation and test runner
│
├── .logs/                          # Runtime log files
├── assets/                         # Game files and assets
├── backstage/                      # Developer tool assets
├── docs/                           # Documentation skeleton
├── deploy/                         # Build output directory
├── build.bat / build.sh            # Build scripts
├── venue.xml                       # Framework and application configuration
└── venue.secret.xml                # Secret configuration
```

</details>
