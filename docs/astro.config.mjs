// @ts-check
import { defineConfig } from "astro/config";
import starlight from "@astrojs/starlight";
import starlightThemeObsidian from "starlight-theme-obsidian";
import rehypeExternalLinks from "rehype-external-links";
import externalLinkIcon from "./src/assets/externalLinkIcon.js";
import { fontHeadTags } from "./src/assets/headlinks.js";

// https://astro.build/config
export default defineConfig({
  // site: "", // deployment URL
  base: "docs",
  markdown: {
    rehypePlugins: [[rehypeExternalLinks, externalLinkIcon]],
  },
  integrations: [
    starlight({
      head: [...fontHeadTags],
      plugins: [
        starlightThemeObsidian({
          graph: false,
          backlinks: false,
        }),
      ],
      favicon: "favicon.ico",
      customCss: ["./src/assets/custom.css"],
      tableOfContents: { minHeadingLevel: 2, maxHeadingLevel: 6 },
      credits: true,
      lastUpdated: true,
      title: "Bloom",
      components: {
        Pagination: "./src/components/Pagination.astro",
        PageFrame: "./src/components/PageFrame.astro",
      },
      editLink: {
        baseUrl: "https://github.com/glennhenry/Bloom/edit/main/",
      },
      social: [
        {
          icon: "github",
          label: "GitHub",
          href: "https://github.com/glennhenry/Bloom",
        },
      ],
      sidebar: [
        { label: "Intro", slug: "index" },
        {
          label: "User Documentation",
          collapsed: false,
          items: [{ label: "Overview", slug: "overview" }],
        },
        {
          label: "Developer Documentation",
          collapsed: true,
          items: [
            { label: "Introduction", slug: "introduction" },
            { label: "Package Structure", slug: "package-structure" },
            { label: "Cafe", slug: "cafe" },
            { label: "Session", slug: "session" },
            { label: "Profile", slug: "profile" },
            { label: "Data Modelling", slug: "data-modelling" },
            { label: "Attendance", slug: "attendance" },
            { label: "Games", slug: "games" },
            { label: "Activity", slug: "activity" },
            { label: "Radio", slug: "radio" },
            { label: "Lobby", slug: "lobby" },
            { label: "News", slug: "news" },
            { label: "Authoring", slug: "authoring" },
          ],
        },
      ],
    }),
  ],
});
