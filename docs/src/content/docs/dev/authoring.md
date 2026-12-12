---
title: Authoring
slug: authoring
description: Authoring docs
---

Bloom is a lively social platform that won't work without actual social contents. For the purpose of development, testing, and environment, Bloom utilizes dummy and fake contents.

The system that needs contents:

- Account and profiles
- Cafe (topics, topics like, replies, replies like, comment)
- News

The dummy contents does not need to be realistic as it isn't used for functionality testing, instead it is used to give the taste of lively environment.

### Authoring

Creating dummy content with lorem ipsum or several manually-generated contents may not be realistic enough. But what hurts the most is the structure. While the data architecture keeps growing, dummy generation become more complex and hard to maintain.

Directly creating piece of data in form of XML or JSON is even worse — you have to manually insert UUID, timestamp, and keep tracks of counters.

#### Data Model

The purpose of dummy contents is to fill the empty database. Previously, we generated dummy contents and insert them to DB directly. This was hard to maintain and held the ability of us to integrate custom content.

A better way to store contents is in pure data formats like XML — these are easier to read and maintain. The XML hold the content, the app parses them, then insert them into DB in the part of dummy generation process.

#### Kotlin DSL

Bloom offers content authoring through Kotlin DSL builder. It is simply a builder pattern that is integrated with the higher-order function world of Kotlin.

Directly authoring content in Kotlin gives syntax check, auto-completion, and most importantly automatic counter, timestamp tick, and ID generation. It also makes the code easier to read and maintain with the declarative creation.

Example:

```kt
CafeBuilder().apply {
    topic(
        sectionId = "kep1er",
        authorId = acc.get(1),
        title = "Yujin fancam request",
        content = "Hello, I need help looking for Yujin fancam on 20261210. If anyone have it, please send me..."
    ) {
        like(acc.get(3))
        like(acc.get(5))
        reply(acc.get(2), "I'm looking for that too") {
            like(acc.get(1))
            like(acc.get(3))
            comment(acc.get(3), "Me too, please")
        }
        reply(acc.get(7), "Here's your fancam 💩")
    }
}
```

This generates a topic model together the likes, replies, and comments. `acc.get` refers to the available accounts. Those accounts are used as a reference for `authorId` in the cafe system.

Not every contents needs to be authored in Kotlin — only those with complex structure. Accounts itself are pre-generated in Kotlin and then exported to XML as static reference.

#### Exporting

The result of this cafe builder is topic, replies, and likes model. These model can be exported to XML as a static reference. Afterward, the app can read them and insert it to DB as a deterministic dummy contents.

The same content above may generate this XML:

```xml
<topic topicId="dc00785f-32a2-4325-ac60-dea5ce5a6183">
    <title>Yujin fancam request</title>
    <authorId>96bfd416-447f-0273-28bc-6f15ac15c331</authorId>
    <content>
        Hello, I need help looking for Yujin fancam on 20261210. If anyone have it, please send me...
    </content>
    <stats likes="2" replies="2" postedDate="1796818060000"/>
    <latestPost postId="85dc634f-ef83-9432-261b-8ad7595bc9cd">
        <postType>reply</postType>
        <authorId>7ca89526-561a-0fa0-ae16-403a7e571400</authorId>
        <postedDate>1796819800000</postedDate>
    </latestPost>
    <likes>
        <like userId="293a0dea-03a2-d955-479c-c941fb78edea" castedAt="1796818180000"/>
        <like userId="9eb4973b-c85b-bfa2-62f4-4d795b10f6f6" castedAt="1796818300000"/>
    </likes>
    <replies>
        <reply replyId="0db9cbbf-728d-6e18-9d7d-172ea6076b60">
            <authorId>0f9bb82e-6c8d-1bdf-db26-8bfcb2594e4d</authorId>
            <content>
                I'm looking for that too
            </content>
            <stats likes="2" postedDate="1796818900000"/>
            <likes>
                <like userId="96bfd416-447f-0273-28bc-6f15ac15c331" castedAt="1796818960000"/>
                <like userId="293a0dea-03a2-d955-479c-c941fb78edea" castedAt="1796819020000"/>
            </likes>
            <comments>
                <comment commentId="ac867213-1b4b-6b52-76bd-9334c9e7f07e">
                    <authorId>293a0dea-03a2-d955-479c-c941fb78edea</authorId>
                    <content>
                        Me too, please
                    </content>
                    <postedDate>1796819200000</postedDate>
                </comment>
            </comments>
        </reply>
        <reply replyId="85dc634f-ef83-9432-261b-8ad7595bc9cd">
            <authorId>7ca89526-561a-0fa0-ae16-403a7e571400</authorId>
            <content>
                Here's your fancam 💩
            </content>
            <stats likes="0" postedDate="1796819800000"/>
            <likes></likes>
            <comments></comments>
        </reply>
    </replies>
</topic>
```

:::caution
Although the likes, replies, and counters of topic are all semantically correct, they may not check out with accounts stats since they are pre-generated beforehand.
:::

Every exported XML from builder and those XML data needed for dummy generation is located at `assets/init`.
