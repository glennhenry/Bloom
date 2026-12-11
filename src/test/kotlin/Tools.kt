import bloom.authoring.AccountReference
import bloom.authoring.CafeBuilder
import bloom.authoring.renderTopics
import bloom.authoring.writeToFile
import java.io.File

/**
 * The following file contains pieces of devtools and utility code.
 *
 * Access to the tools are written in tests as main function instead of
 * independent dev endpoint for simplicity.
 *
 * It should only contain interfaces, not actual tools.
 * The actual tools are written in the main packages.
 *
 * How to create the interface?
 * - Create `object` with a `main` function and annotate with `@JvmStatic`
 * - The `main` function contains the code you want to run.
 *   Use it, for example, to run certain tools with the input args.
 *
 * How to run?
 * - Click the run button next to the main function.
 * - Use from terminal like `.\gradlew runTool -Ptool=<toolname>`
 * - Optionally, supply args with `--args=...`
 */

/**
 * Generates `cafe.xml` from [CafeBuilder] DSL.
 *
 * - Require pre-generated `assets/init/accounts.xml`.
 * - Output to `assets/init/cafe.xml`
 *
 * Run: `.\gradlew runTool -Ptool=GenerateCafeXml`
 */
object GenerateCafeXml {
    @JvmStatic
    fun main(args: Array<String>) {
        val acc = AccountReference(File("assets/init/accounts.xml"))

        val cafe = CafeBuilder().apply {
            topic(
                sectionId = "kpop",
                authorId = acc.get(1),
                title = "What's your favorite K-pop group?",
                content = "I wanted to know what are people's favorite here? Let's start from myself: Kep1er 😊"
            ) {
                like(acc.get(2))
                like(acc.get(3))
                reply(acc.get(3), "There is one group that I like so much, that is Kep1er. Same as yours :)") {
                    like(acc.get(1))
                    comment(acc.get(1), "Oh nice")
                    comment(acc.get(7), "Isn't it obvious?")
                }
                reply(
                    acc.get(7),
                    "Yeah, good question. Asking everyone 'What's your favorite group' when this website is literally Kep1er headquarters."
                )
            }
            topic(
                sectionId = "kpop",
                authorId = acc.get(7),
                title = "I think this forum sucks",
                content = "It says K-pop forum yet everyone talks about Kep1er only. So lame. Group is not even good."
            ) {
                reply(acc.get(4), "Why are you always so rude?") {
                    like(acc.get(1))
                    like(acc.get(2))
                    like(acc.get(3))
                    comment(acc.get(7), "This comments have 3 likes, yet mine don't even have any. Yikes website.")
                }
                reply(acc.get(5), "Aren't you nuts saying thing like this here?") {
                    like(acc.get(1))
                }
                reply(acc.get(3), "You may bad mouth about this forum, but please don't hate Kep1er 🤬") {
                    comment(acc.get(7), "I don't hate them.")
                    comment(acc.get(3), "Then what is 'Group is not even good'?")
                    comment(acc.get(7), "Not only this website, but the users sucks too")
                }
                reply(acc.get(2), "Maybe, but you sucks more.") {
                    like(acc.get(4))
                    like(acc.get(5))
                    like(acc.get(2))
                }
                reply(acc.get(7), "Guys, chill. Only 1 comeback this year yet everyone is hyping so much here.") {
                    comment(acc.get(1), "...I'm gonna be very angry")
                    comment(acc.get(6), "What you are saying might hurt others, please stop.")
                }
                reply(acc.get(7), "No wins no awards, keep dreaming 😁")
            }
            topic(
                sectionId = "kpop",
                authorId = acc.get(4),
                title = "Kep1ian, we need your help!",
                content = "Please help voting we are in the second place please let them attend award this year please please"
            ) {
                like(acc.get(1))
                like(acc.get(2))
                like(acc.get(4))
                like(acc.get(6))
                reply(acc.get(6), "Yes, but I don't have coins anymore") {
                    like(acc.get(1))
                    like(acc.get(4))
                }
                reply(acc.get(7), "See? Asking for fandom help in kpop section.") {
                    comment(acc.get(3), "Get out of here man.")
                }
            }
            topic(
                sectionId = "kpop",
                authorId = acc.get(4),
                title = "Bias corner suggestion",
                content = "As of now, there is only Kep1er in the bias corner. It would be fun if admin add more groups section :)"
            ) {
                like(acc.get(1))
                like(acc.get(2))
                like(acc.get(6))
                reply(acc.get(7), "Agree") {
                    like(acc.get(4))
                }
                reply(acc.get(6), "Agree") {
                    like(acc.get(4))
                }
            }
            topic(
                sectionId = "releases",
                authorId = acc.get(2),
                title = "Recent release you love?",
                content = "Hello, I have been curious on what is everyone listening these days?"
            )
            topic(
                sectionId = "oldkpop",
                authorId = acc.get(3),
                title = "Can we finally talk about Kep1er here???",
                content = "Since, they are old enough (5 years). I think they are old k-pop now."
            ) {
                like(acc.get(5))
                like(acc.get(6))
                like(acc.get(2))
                reply(acc.get(6), "No, still too early. Wait 5 more years.") {
                    like(acc.get(1))
                    like(acc.get(2))
                    like(acc.get(3))
                }
            }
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
            topic(
                sectionId = "kep1er",
                authorId = acc.get(5),
                title = "New Kep1ian",
                content = "Greetings, I'm kind of new to Kep1er and this website overall. Hope we can have a good time :)"
            ) {
                like(acc.get(1))
                like(acc.get(2))
                like(acc.get(3))
                like(acc.get(4))
                like(acc.get(6))
                reply(acc.get(6), "Welcome.") {
                    like(acc.get(2))
                    like(acc.get(3))
                    like(acc.get(5))
                }
            }
        }

        renderTopics(cafe.topics, cafe.replies, cafe.topicLikes, cafe.replyLikes)
            .writeToFile("cafe.xml", "assets/init")
    }
}
