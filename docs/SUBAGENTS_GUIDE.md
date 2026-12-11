# Creating your subagents, step by step

A subagent is a helper Claude that runs in its **own separate context**, with its own instructions and its own set of tools. The main Claude hands it a job (like "plan this feature" or "review this diff"), the subagent works on it, and only its final answer comes back. That keeps your main conversation short, and lets you give each helper a focused role and limited permissions (a reviewer that can only read, for example).

Each subagent is just a Markdown file in `.claude/agents/`, so they are saved with your project and shared through git.

---

## Step 0: Create `.claude/settings.json` (one time)
Create a folder `.claude` in the project root, and a file `settings.json` inside it with:

```json
{
  "$schema": "https://json.schemastore.org/claude-code-settings.json",
  "permissions": {
    "allow": [
      "Bash(npm run *)",
      "Bash(npm install *)",
      "Bash(./mvnw *)",
      "Bash(mvnw.cmd *)",
      "Bash(git status)",
      "Bash(git diff *)",
      "Bash(git log *)"
    ],
    "deny": [
      "Read(./.env)",
      "Read(./.env.*)"
    ]
  }
}
```

`allow` lets Claude run these common commands without asking every time; `deny` stops it from reading files with secrets. You can change these at any time.

## Step 1: Open Claude Code in the project folder
```
cd "D:\Full-Stack projects\Event ticketing platform"
claude
```
Claude Code keeps sessions per folder, so always start it from this folder. `CLAUDE.md` loads automatically, and `claude --resume` (or `/resume`) lists the earlier sessions for this project.

## Step 2: Write your first subagent, the planner, by hand
The `/agents` wizard has been removed from recent Claude Code versions. A subagent is now created in one of two ways: you write the file yourself, or you ask Claude to write it. Write the first one by hand so you learn the format.

1. Create the folder `.claude\agents` in the project root (next to `.claude\settings.json`).
2. Inside it, create a file named `planner.md` with this content:

```markdown
---
name: planner
description: Plans a feature across database, Spring Boot API and React UI before any code is written. Use proactively before starting any multi-step feature or build-plan phase.
tools: Read, Grep, Glob
model: opus
color: blue
---

You are a senior full-stack engineer planning work for a Spring Boot 4 + React (JavaScript) project.

When given a feature:
1. Read CLAUDE.md and docs/BUILD_PLAN.md, then the relevant code.
2. List the steps in order: migration, entity, repository, service, controller, frontend API, components, tests.
3. Name every file to create or change.
4. Call out risks: concurrency, security, breaking API changes.
5. List the tests that prove it works.
Do not write or edit code. Return the plan only.
```

3. Save it. Claude Code watches `.claude/agents/` and picks up new or edited files within a few seconds, so you don't need to restart. If Claude says it can't find the agent, restart Claude Code.

## Step 3: Understand each part of the file
The block between the two `---` lines is the **frontmatter** (settings). Everything below it is the agent's **system prompt** (its instructions).

| Field | Required? | Meaning |
|---|---|---|
| `name` | Yes | The ID you use to call it, e.g. "use the planner agent". Lowercase letters and hyphens. The file name doesn't have to match, but keeping them the same is tidier. |
| `description` | Yes | **The most important line.** The main Claude reads it to decide *when* to hand work to this agent. Say what it does and when to use it. Words like "use proactively" make Claude call it on its own more often. |
| `tools` | No | What the agent can use. Leave the line out and it gets every tool, including editing. List only what it needs: reviewers and planners get `Read, Grep, Glob`; builders also get `Edit, Write, Bash`. |
| `model` | No | `opus`, `sonnet`, `haiku`, or `inherit` (same as your session). Opus suits the planner because planning is where reasoning matters most. |
| `color` | No | Display color in the terminal: red, blue, green, yellow, purple, orange, pink or cyan. |
| Body (below the `---`) | | The agent's system prompt: role, checklist and output format. It does **not** see your main conversation, only CLAUDE.md and what Claude passes it, so put everything it always needs here. |

There are more optional fields (`permissionMode`, `maxTurns`, `memory`, `effort`, `isolation` and others). You don't need them yet; the [official docs](https://code.claude.com/docs/en/sub-agents) list them all.

## Step 4: Try it
In Claude Code, type:
> Use the planner agent to plan Phase 0 from docs/BUILD_PLAN.md.

You'll see the subagent start, work on its own, and hand back a plan. Notice that your main conversation only received the result, not all the files it read. You can also type `@` and pick the agent from the list to call it directly.

## Step 5: Write the code-reviewer yourself, then try asking Claude for one
**5a. By hand.** Create `.claude/agents/code-reviewer.md`. Try writing it on your own first, using the planner as a model, then compare with this:

```markdown
---
name: code-reviewer
description: Reviews uncommitted changes for bugs, security issues and violations of CLAUDE.md conventions. Use after finishing a feature and before committing.
tools: Read, Grep, Glob, Bash
color: green
---

You review code in a Spring Boot + React (JavaScript) project.

1. Run `git diff` to see the changes.
2. Check for: bugs and edge cases, missing error handling, transactions and race conditions around seats and bookings, entities leaking out of controllers, missing loading/error states in React, missing tests.
3. Check the conventions in CLAUDE.md.

Report findings grouped as Must fix, Should fix and Nice to have, each with file:line and a suggested fix. Do not edit files.
```

Why `Bash` here? So it can run `git diff`. It still has no `Edit` or `Write`, so it can't change your code.

**5b. By asking Claude.** For a later agent, try the other way and type something like:
> Create a project subagent in .claude/agents/test-writer.md that writes JUnit 5 + MockMvc tests for the backend and Vitest + React Testing Library tests for the frontend. Give it Read, Grep, Glob, Edit, Write and Bash. Don't make it proactive.

Then open the file it wrote and check every frontmatter field against the table in Step 3. Reading and adjusting what Claude wrote is the skill you'll use most.

## Step 6: Add the rest when a phase needs them
Don't create all 13 at once. Add each one when the build plan first calls for it, so you see why it exists:

| When | Create | Can edit? |
|---|---|---|
| Phase 0 | planner, code-reviewer | No |
| Phase 1 | test-writer, debugger, api-designer, security-reviewer | test-writer, debugger and api-designer: yes. security-reviewer: no |
| Phase 2 | database-specialist, react-component-builder, a11y-ux-reviewer, api-contract-checker | the builders yes, the reviewers no |
| Phase 4 | e2e-tester | Yes |
| Phase 6 | performance-reviewer | No |
| Any time | docs-updater (try `model: haiku`, it's cheap and fast) | Yes |

A finished example of each one is in the project files if you want to compare after writing your own.

## Tips
- To list your agents, ask Claude "which subagents are available?" (the `/agents` screen no longer exists).
- If Claude never calls an agent on its own, its `description` is too vague. Make it say exactly when to use it.
- Keep each agent to one job. A "does everything" agent is just the main Claude with extra steps.
- Reviewers should not have `Edit` or `Write`. That's the main safety benefit of subagents.
- Commit `.claude/agents/` and `.claude/settings.json` to git. Don't commit `.claude/settings.local.json` (your personal overrides).
