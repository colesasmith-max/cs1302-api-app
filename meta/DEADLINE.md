# Deadline

## Part 1.1: App Description

Field Notes is a JavaFX app with two tabs. In **Open Library**, you can
search by title or author. The app shows up to five results with the book
title, author, first publication year, and edition count. In **PokéAPI**,
you can search by Pokémon name or Pokédex number. The app shows the
Pokémon's sprite when available, along with its types, height, and weight.

Each tab has a custom search form and a custom results panel. You can
switch tabs and run more searches without restarting the app. To open
Field Notes on Odin, run `./run.sh` from the project directory.

Private GitHub repository: https://github.com/colesasmith-max/cs1302-api-app

## Part 1.2: APIs

### API 1 — Open Library Search

Example request:

```text
https://openlibrary.org/search.json?title=The+Hobbit&fields=title,author_name,first_publish_year,edition_count&limit=5
```

Example response excerpt:

```json
{
  "docs": [
    {
      "title": "The Hobbit",
      "author_name": ["J.R.R. Tolkien"],
      "first_publish_year": 1937,
      "edition_count": 482
    }
  ]
}
```

Open Library does not require an API key. Its default rate limit is one
request per second for unidentified clients. Field Notes caches successful
searches during the session and shows a 1.1-second cooldown after a search
finishes.

[Open Library API documentation](https://openlibrary.org/dev/docs/api/search)

### API 2 — PokéAPI

Example request:

```text
https://pokeapi.co/api/v2/pokemon/charizard/
```

Example response excerpt:

```json
{
  "id": 6,
  "name": "charizard",
  "height": 17,
  "weight": 905,
  "types": [
    {"slot": 1, "type": {"name": "fire"}},
    {"slot": 2, "type": {"name": "flying"}}
  ],
  "sprites": {
    "front_default": "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png"
  }
}
```

PokéAPI does not require authentication or publish a fixed request limit.
Its fair use policy asks apps to cache responses. Field Notes caches
successful lookups and their sprites during the session. The API gives
height in decimeters and weight in hectograms, which the app converts to
meters and kilograms.

[PokéAPI documentation](https://pokeapi.co/docs/v2)

## Part 2: New

One thing I learned from testing the app was how differently two APIs can
structure their responses. When I searched for Alex Rider, Open Library
returned a list of books. When I searched for Charizard, PokéAPI returned
one profile with nested fields for its types and sprite. I also saw why it
helps to read the API documentation before displaying the results.
Charizard's height comes back as 17, which means 1.7 meters.

## Part 3: Retrospect

If I started over, I would test both API endpoints on Odin before working
on the interface. I would try a search that works and one that has no
match for each API. That would help me check what fields are available and
decide how the app should handle missing data before designing the results
panels.
