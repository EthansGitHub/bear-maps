# Bear Maps

A Java-powered, browser-based mapping application inspired by Google Maps. 
It supports tile rastering, smooth pan/zoom, location search with autocomplete, 
shortest-path routing, and optional turn‑by‑turn directions. 
The backend is Java (Spark/Jetty); the frontend is plain HTML/CSS/JS.

> This repository is an implementation of UC Berkeley CS61B **Project 2D: Bear Maps**. See the original spec for background and requirements. [[1](#ref-1)]

---

## Features

* **Map rastering** – dynamically selects and stitches map tiles to fill the viewport at the right resolution.
* **Smooth navigation** – click/drag panning and zoom in/out in the browser.
* **Shortest‑path routing** – computes routes between two points using an A\*‑style solver.
* **Autocomplete & search** – type partial place names to get matches; click to drop markers.
* **Turn‑by‑turn directions** – HTML directions derived from the computed route.

---

## Sample

Below is a screenshot of the map.

![](data/sample_route.png)

At the top left, a search bar lets you type in a location of interest. 
The top right displays the turn-by-turn instructions for any route you generate, 
while the route itself is highlighted in light blue on the map. To create a route, 
click once on the desired starting point and then on the destination. 
To generate a new route, click “CLEAR ROUTE” first, then repeat the process.

---

## Prerequisites

* **Java 11+ JDK** (the project has been run successfully on JDK 11)
* An IDE like IntelliJ IDEA
* The JAR dependencies in `lib/` (Spark Java, Jetty, SLF4J, JSON, etc.). Already provided.
* Map assets in `data/`, already provided:

    * `data/xml/berkeley-2019.osm.xml` – OpenStreetMap extract
    * `data/imgs/` – raster tiles (256×256 PNGs, organized by depth `d0...d7`)

The default paths used by the code (see `Constants.java`):

---

## Quick Start (IntelliJ)

1. **Open the project** (File → Open) and select the repo root.
2. **Mark the static directory** as a *Resources/Sources Root* so it’s on the classpath (IntelliJ: Project Structure → Modules → mark `static` as Sources).
3. **Add libraries**: Add all JARs under `lib/` to the project (Project Structure → Libraries → + → Java → select `lib`).
4. **Run the server**: Open `src/map/MapServer.java` and run the `main` method. You should see Spark/Jetty start on port `4567`.
5. **Open the UI**: Right‑click `static/page/map.html` → *Open in Browser* (Chrome recommended). Interact with the map (drag, zoom, search, route).

---

## How It Works (High‑Level)

* **Tiles & rastering**: The world is partitioned into 256×256 PNG tiles at multiple depths. The server chooses the minimum depth whose LonDPP ≤ the viewport’s LonDPP, collects all intersecting tiles, and returns a `render_grid` along with the exact rastered bounding box.
* **Graph & routing**: The OSM XML is ingested into a street graph. A KD‑Tree accelerates nearest‑node lookups; routes are found with A\* (`AStarSolver`).
* **Search & autocomplete**: Location names are normalized (cleaned); prefix queries return candidates, and selecting a result triggers a geo lookup by name.
* **Server**: \[Spark Java] routes under `/raster`, `/route`, `/search`, `/clear_route`; static assets are served from `static/page/`.

---

## Acknowledgements

- <a id="ref-1"></a>\[1]: Project spec and starter idea: https://fa20.datastructur.es/materials/proj/proj2d/proj2d
- <a id="ref-2"></a>\[2]: Map data: © OpenStreetMap contributors.
- <a id="ref-3"></a>\[3]: Server: Spark Java / Jetty.
