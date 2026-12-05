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
[         ] | [  2  ]
[<   1   >] | [  2  ]
[         ] | [  2  ]
---------------------
[  2  ][  2  ][  2  ]
[  2  ][  2  ][  2  ]
---------------------
[3] | [3] | [3] | [3]
[3] | [3] | [3] | [3]
[3] | [3] | [3] | [3]
---------------------
[3] | [3] | [3] | [3]
[3] | [3] | [3] | [3]
[3] | [3] | [3] | [3]
```

1. The large news is supposed for general, headline, hot news. It's a slide show that can display more items.
2. The medium news around is the less hot news.
3. The small news are everything else. They are grouped according to a category. There should be a "more news on this category" button that loads a page showing the list of news for that category.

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

Every news page have a unique URL. The mechanism is similar to [cafe](/docs/cafe#topic-url) with a short UUID and Base-63 of the post's title. However for news, there will be category path, and the UUID will be placed behind with extra category code (to further reduce collision).

For example, `bloom.com/news/health/best-fruits-to-eat-in-the-morning/hl-5e60734a`

### Data model

Just like cafe's topics, the news model will keep track comment's count. Comments aren't embedded inside news, but stored in separate collection. Since comments can be replied and they don't have a limit, the child comments may be stored in another collection as well.

As of now, comments and child comments are fully text with likes/dislikes.

News' images will probably be stored similarly like users' avatars — in one directory with each news' data referencing to the path. The images are stored in their own category, and the filename is a hash.

There should be size restriction on news' images. They should be kept landscape, such as 16x9 aspect ratio with minimum size like 800x450 up to 3200x1800.

### News category

This is used for the small news. Some news category in mind:

- World `wd` (global news)
- Politics `pl`
- Finance `fc`
- Health `hl`
- Lifestyle `ls`
- Culinary `cl`
- Gossip `gs` (e.g., celeb news)
- Beauty `bt`
- Science & Technology `st`
- Entertainment `et`
- K-pop `kp`
- Movies `mv`
- Music `ms`
- Gaming `gm`
- Sports `sp`
- Others `ot` (any others uncategorized news)

Each news has a category, representing their genre of belonging. On the other hand, news also have tags, which are list of keywords that are relevant to the news.

A "Best fruits to eat in the morning" may be within the health category, but has tags like `health`, `lifestyle`, `tips`, `daily`.

### News endpoint

There should be an admin point (after role access system) that are accessible by certain users (e.g., admin, moderator, news reporter).

This endpoint is used to create and post news. News reporter can create news, edit existing news, delete their own news, while admin has access to everything.

#### news.xml

Unlike cafe's topic, news generally isn't made by every users. Only certain users, a little number of them will be able to do it.

Temporarily, we can use the resource file `news.xml` to add dummy news. They will be loaded at startup to populate the news without needing to touch the database.
