---
title: News
slug: news
description: News docs
---

Bloom news is one of the system within Bloom internet.

### News feed

It delivers standard news element like MSN.

Illustration:

```txt
[         ] |  [ 2 ]
[<   1   >] |
[         ] |  [ 2 ]
--------------------
[ 2 ][ 2 ] [ 3 ] __
[ 2 ][ 2 ] [ 3 ] __
[ 2 ][ 2 ] [ 3 ] __
            browse
[ 2 ][ 2 ][ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
  browse 
[ 2 ][ 2 ][ 2 ][ 2 ]
[ 2 ][ 2 ] [ 3 ] __
[ 2 ][ 2 ] [ 3 ] __
[ 2 ][ 2 ] [ 3 ] __
            browse
[ 2 ][ 2 ][ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
[ 3 ] __  [ 2 ][ 2 ]
  browse 
[ 2 ][ 2 ][ 2 ][ 2 ]
--------------------
other categories
```

The feed is designed for long scroll but not unlimited. When user runs out of news, they can simply refresh the feed.

Feed consists of headline, standard, and category news. The standard and category news alternate every 10 news cards.

1. The (1) large news is supposed for general, headline, hot news. It's a slide show that can display more items.
2. The (2) standard news around is the less hot news. Some live beside the large news, some along the list below — some of those can be substituted with advertisements.
3. The (3) small news are category section. Unlike headline or standard news, they are grouped according to their category. They also display short description instead of just title. There should be a "browse more news on this category" button that loads a page showing the list of news for that category. On each category, there should be a maximum amount of 3 news.

There should be 4 category section, which results in total of 40 standard news. The 4 categories are randomly picked on server-side. Under everything, there exists all categories of news as a list of link that redirects to their own category feed.

While building the feed, there shouldn't be a duplicate news. If the news are insufficient, the category section may be filled with less news and the feed may end early.

#### Templating

In the HTML/CSS we can think of each category as a template. Each template consists of 10 standard news and 1 category section. The template takes input of that exactly.

The layout is hardcoded for simplicity. While filling the feed, if the input is insufficient, it can be left empty. If the previous template is already insufficient, then the feed ends early.

There are two template: one is variation where category is on the right side, and the other is where its on the left side.

#### News category feed

While the news feed provides everything from headline, standard news, and a category-based section, the news category feed is a list of a specific news category. This feed is opened when clicking the "browse more news on this category" button.

This feed is rather simple — a flat vertical list of news.

### News page

The news page, like the feed, is embed directly into the Bloom overall view (with topbar and sidebar).

Every news has:

- Unique ID
- News category
- List of tags
- Title
- Image as thumbnail
- The article itself; at current specification, this is just texts
- Published at timestamp
- Comment section with likes/dislikes, sortable based on most likes, recent, oldest, with a flat reply structure.

Every news page have a unique URL. The mechanism is similar to [cafe](/docs/cafe#topic-url) with a short UUID and Base-63 of the post's title. However for news, it will include category and the UUID will be placed behind.

For example, `bloom.com/news/health/best-fruits-to-eat-in-the-morning/5e60734a`

### Data model

Just like cafe's topics, the news model will keep track comment's count. Comments aren't embedded inside news, but stored in separate collection. Since comments can be replied and they don't have a limit, the child comments may be stored in another collection as well.

As of now, comments and child comments are fully text with likes/dislikes.

News' images will probably be stored similarly like users' avatars — in one directory with each news' data referencing to the path. The images are stored in their own category, and the filename is a hash.

There should be size restriction on news' images. They should be kept landscape, such as 16x9 aspect ratio with minimum size like 800x450 up to 3200x1800.

### News category

This is used for the small news. Some news category in mind:

- World (global news)
- Politics
- Finance
- Health
- Lifestyle
- Culinary
- Gossip (e.g., celeb news)
- Beauty
- Science & Technology
- Entertainment
- K-pop
- Movies
- Music
- Gaming
- Sports
- Others (any others uncategorized news)

Each news has a category, representing their genre of belonging. On the other hand, news also have tags, which are list of keywords that are relevant to the news.

A "Best fruits to eat in the morning" may be within the health category, but has tags like `health`, `lifestyle`, `tips`, `daily`.

### News endpoint

There should be an admin point (after role access system) that are accessible by certain users (e.g., admin, moderator, news reporter).

This endpoint is used to create and post news. News reporter can create news, edit existing news, delete their own news, while admin has access to everything.

#### news.xml

Unlike cafe's topic, news generally isn't made by every users. Only certain users, a little number of them will be able to do it.

Temporarily, we can use the resource file `news.xml` to add dummy news. They will be loaded at startup to populate the news without needing to touch the database.
