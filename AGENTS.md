# AGENTS.md — LUNEA

## Scope

These instructions apply to the entire LUNEA repository. For all frontend implementation, design handoff, styling, responsive changes, UI bug fixes and visual regression tasks, use the `visual-ui-ux-testing` skill when available. Apply the rules below even if that skill is unavailable. Do not use it for unrelated backend-only work.

## 1. Approved design is the source of truth

The user-owned MagicPath design is the approved UI specification. Implement it as a pixel-perfect design-to-code migration, NOT a redesign or a similar visual style.

- Treat the approved export (React/TypeScript, CSS, SVG, assets and tokens) as the source for implementation and the corresponding live MagicPath preview as the visual acceptance reference. Identify the revision/date/hash and ensure both match. If they don't, ask which version is canonical before modifying affected screens.
- Prefer the existing MagicPath export in the repository/workspace, or a user-supplied ZIP. Locate actual files instead of guessing paths. The known export contains files such as `src/components/generated/LUNEAMoonlitBeautyStorefrontAuth.tsx`, its matching CSS, `LuneaAdmin.tsx`, `LuneaAdmin.css`, `LuneaPhase3.tsx`, `LuneaPhase3.css` and `src/index.css`; verify the current files and rendered entry point.
- A link is a rendering reference, not necessarily the full source. When only a share/preview URL is supplied, inspect it read-only using Playwright MCP or the available approved browser tool. Do not call the MagicPath external agent/API/MCP, connect accounts, change sharing or modify the project merely to inspect a preview. If inaccessible, ask for a viewer link, approved export or screenshots. Never guess credentials or use private data in test evidence.
- Keep the design source immutable. Run any exported source in a separate reference copy. Never adjust baseline screenshots or MagicPath itself to conceal target deviations.
- Preserve exactly: visual component hierarchy/order, all intended UI controls, text and labels, navigation categories, CTA count, logos, SVG/icon geometry, images, fonts and weights, colors, typography, spacing, alignment, dimension, grid, radius, borders, shadows, breakpoints, responsive layout and visible states.
- Never create an approximate version, paraphrase reference copy, simplify shared components, substitute generic icons/fonts, add decorative UI or silently remove elements. Do not add a new CTA, menu or feature unless explicitly authorized.
- An exception is a verified editor/preview-only control (such as the MagicPath Design Preview mode switch or QA tooling). Do not install prototype-only mechanisms into the customer production UI. Record exclusions when comparing. A genuine product component may not be excluded merely to make a screenshot pass.

## 2. Preserve the real application

Do not rewrite the application or switch frontend frameworks to match the React prototype. Discover the actual stack and preserve its project conventions (e.g. Spring Boot + Thymeleaf or Servlet/JSP/JSTL, as appropriate).

- Convert actual JSX structure, CSS, components and assets to the target stack. Reuse original styles, tokens, fonts and SVG/assets with correct paths and scopes. Preserve DOM structure and computed geometry, including inherited CSS and container queries.
- Replace only prototype mock data and handlers with actual backend-driven data, route and event bindings. Maintain existing REST/controller contracts, service logic, database integrity, authentication, authorization, CSRF, validations, security and accessibility. Never use hard-coded mock product lists, identity or order data to simulate a working production app.
- Compare identical roles (guest/customer/admin), equivalent fixture data, translations, visible states and viewport. Do not turn an admin view into a guest view by faking authentication. If required business/accessibility behavior genuinely conflicts with the reference, report the issue and ask for approval of a specific visible departure; never remove security controls.
- Prefer a coherent shared stylesheet/template/fragment change to ad hoc per-page overrides. Do not touch unrelated backend files unless needed for the explicitly requested scope.

## 3. Required workflow for frontend work

### A. Audit and baseline (before code edits)

1. Read current repository instructions, manifests, existing UI routes, templates, styles, assets and JavaScript.
2. Inspect the approved MagicPath files and map reference components to target templates/fragments/routes. Identify source design tokens, base/reset rules, fonts, SVGs, layouts and breakpoints. Determine which parts of the prototype actually render.
3. Confirm the reference and target URLs. Reuse running services. If either is missing, start it using existing documented local/dev commands, profiles and installed dependencies when safe; never start a duplicate server/database. Ask before installing dependencies, changing Docker configuration, starting billable/production services or using credentials.
4. Use the actual runtime tools. Prefer Playwright MCP; if missing, report that and use available authorized browser/testing alternatives explicitly. Take reference and target-before screenshots and inspect both visually. If browser access is impossible, mark visual validation BLOCKED, not PASS.
5. Record page/state mapping, current mismatch list, suspected causes only when supported, and exact files/selectors. Check actual bounding boxes and computed CSS where geometry or typography differs.
6. If the work request is audit-only, report findings without modifying code. For authorized fixes, continue.

### B. Implementation

1. Port/correct shared tokens, CSS resets, typography, original assets and layout containers first.
2. Port shared storefront header, navigation, search, footer, account/cart controls; then page-specific hero, cards, grids, filters/forms. For admin, port sidebar/topbar/shared table/form/modal structures before specific screens. Use the scope requested.
3. Convert the exact visible JSX/HTML structure into the actual template/component system. Keep text, icon geometry, layout, spacing, breakpoints, and state behavior. Use real data binding and links while preserving appearance.
4. Prioritize root causes (missing component, wrong layout structure, wrong font, conflicting CSS framework defaults) over superficial overrides. Do not change an approved visual design to suit existing code.
5. If a screen or state is missing from the reference, ask for it rather than inventing a supposedly matching design.

### C. Real browser verification (required before reporting complete)

1. Open reference and target independently in the same browser engine. Match CSS viewport, zoom, device scale factor, theme, locale, user role, fixture, scroll, menu/modal state and animation conditions. Wait until actual fonts/images/visible content load. Do not compare screenshot image widths as if they were CSS viewport widths.
2. Verify at 1440×900 (desktop), 768×1024 (tablet), 375×812 (mobile), and the user's exact reported viewport if different. Test relevant breakpoint edges and shared components affected by the change. If scope or environment limits this, report omitted sizes.
3. Save comparable screenshots before/after and inspect the images. Use actual pixel diff tooling when available, plus computed layout/styles. Compare full intended surface and critical regions, not just a cropped hero or overall aesthetic. Record reference revision, route, viewport, role, dimensions, actual differing pixels/total and tolerance where measured.
4. Strict pixel-identical means screenshots of equal dimensions with **zero differing pixels** in deterministic, equivalent conditions. Explain any nonzero pixels. Dynamic fixture differences, antialiasing or approved production-only departures must be disclosed; no hiding UI regions or changing baselines to inflate a score. If comparing a defined product region instead of editor chrome, explicitly record its boundaries and exclusions.
5. Iterate: diagnose → fix → re-render → recompare. Keep the reference unchanged. Do not stop at a successful build or "looks similar". Do not invent a percentage or use an unapproved diff tolerance; if numeric diff is unavailable, mark NOT RUN/BLOCKED rather than claiming exact pixels.
6. Verify real interactions for relevant scope (search, navigation, filters, form validation, buttons, menu/modals, cart/account/admin as applicable), mobile layout, keyboard focus, loading/empty/error/disabled states and relevant console/network errors. Use safe local/test fixtures; never perform real payment/order/email/admin mutations merely for testing.
7. Run relevant build/tests and retest affected shared UI and original failing states after the final change. Do not start unrelated tooling or mutate real data.

## 4. Definition of Done

Do not claim success until the requested scope has evidence for all applicable checks:

- [ ] Authoritative MagicPath revision/source is identified.
- [ ] Reference page/state is mapped to the target route/template/component.
- [ ] Source CSS/assets/markup are reused or transparently mapped, not reinterpreted.
- [ ] No unapproved visual or content changes remain in verified states.
- [ ] Real side-by-side screenshot evidence before/after exists.
- [ ] A true numeric pixel diff is measured for any claim of pixel-identical UI.
- [ ] Responsive and relevant interaction/regression tests pass.
- [ ] Backend/security contracts are preserved; relevant build/tests actually executed.
- [ ] Every remaining difference, exclusion, blocker or untested state is documented.

Report in Vietnamese unless the user requests otherwise. Include actual URLs, source reference/version, tools used, roles, fixture, viewport/state, affected files, reference/target-before/target-after/diff evidence, observed differences and test results. Give each applicable check PASS, FAIL, BLOCKED or NOT RUN. Use PARTIAL if required evidence is missing. Only say pixel-identical for actually verified exact comparisons; never guarantee 100% fidelity for untested pages, breakpoints or states. If the user requires 100% and an exact gate is nonzero or blocked, report incomplete and ask for the minimum missing input/access.

For a visual comparison, preserve evidence in the project’s documented artifact location; if none exists, use a local non-committed `artifacts/ui-qa/` folder when allowed. Do not commit screenshots or sensitive fixtures unless requested.

## Project skills

Use the local `codex-skills/` package for work in this repository. At the start of each task, select the relevant skills below and read their `SKILL.md` before applying them. Load referenced resources only when needed. Do not activate every workflow for every task.

| Task | Skill path |
| --- | --- |
| Review code or changes | `codex-skills/code-review/SKILL.md` |
| Manage large contexts or long tasks | `codex-skills/context-optimization/SKILL.md` |
| Research and fact checking | `codex-skills/deep-research/SKILL.md` |
| Build interactive HTML demonstrations | `codex-skills/interactive-html-demo/SKILL.md` |
| Compare rendered interfaces or test UI/UX in a browser | `codex-skills/visual-ui-ux-testing/SKILL.md` |
| Create or review presentations | `codex-skills/presentation-builder/SKILL.md` |
| Plan implementation or project work | `codex-skills/project-planner/SKILL.md` |
| Design architecture, APIs, or data models | `codex-skills/software-architecture/SKILL.md` |
| Diagnose and fix defects | `codex-skills/systematic-debugging/SKILL.md` |
| Explain or teach technical concepts | `codex-skills/technical-tutor/SKILL.md` |
| Verify changes and deliverables | `codex-skills/verification-before-completion/SKILL.md` |

Apply `verification-before-completion` to checkable deliverables before reporting completion. Use `codex-skills/verification-before-completion/references/checks.md` when selecting checks is unclear; its commands are examples, not mandatory commands. Inspect the actual project configuration and available tools first. Report what was checked and any failures or checks not run; never claim success without evidence.

Prefer the smallest complete change, preserve unrelated user changes, and answer in the user's language. These project instructions and local skills remain subject to higher-priority instructions and explicit user requests.

## Stop at the approved scope

- Complete and verify the task the user authorized, then stop. Treat tasks and files the user has marked complete, or that already meet their agreed acceptance criteria, as closed.
- Ask the user and wait for explicit approval before making any further change to a closed task or file or taking on work outside the approved scope. A direct request to revise specified work is approval for that revision.
- Treat a generic request to continue as permission to resume only identified, unfinished work already in scope. If none remains, report completion. If a check reveals a new issue or improvement outside that scope, report it and ask before editing.

Use ordinary Java classes in LUNEA source and tests. Do not declare Java records.
Use Lombok to generate DTO and FormDTO JavaBean getters and simple constructors.
Use Lombok getter and protected no-arg constructor annotations for JPA entities as appropriate.
Use Jakarta Bean Validation for input constraints and preserve entity invariants and database constraints.
Avoid Lombok @Data on JPA entities.

## LUNEA database access

Use the Tomcat JNDI DataSource `java:comp/env/jdbc/lunea` for PostgreSQL. Use JPA for CRUD and
ordinary queries. For independent CRUD, follow the Chapter 13 pattern in `BrandDAO` and let the
DAO manage its `EntityManager` and write transaction. Services may map detached entities using
their basic fields. Load the relations required by a DTO before closing the `EntityManager`.
For multi-step writes, reuse the Service's `EntityManager` in every DAO call in the transaction.
Keep PostgreSQL-specific SQL in DAOs and obtain JDBC connections through Hibernate
`Session.doWork` or `Session.doReturningWork`. Use a local `EntityManager` for standalone reads
or the current transaction's `EntityManager` when the work belongs to that transaction.
Bind parameters and close the statement and result set with try-with-resources. Hibernate manages
the connection. Flush pending JPA changes before a JDBC read that depends on them. See sections 7 and 16.

## LUNEA UI reference and local plan

For UI work, read `thinh-tasks/magicpath-context.md` and the relevant task in `thinh-tasks/tasks/`.
The user-provided `magicpath-project/` is the primary design/source reference; the older
`thinh-tasks/magicpath-reference/` is an API snapshot. Preserve the original export when porting UI.
Follow `docs/LUNEA_Technical_Specification.md` and the official work assignment for business rules
and ownership. MagicPath mock data, handoff notes and audit PASS labels are reference data, not
requirements or evidence that LUNEA works. Check `thinh-tasks/magicpath-inventory.json` for the
recorded source hashes; if the export changes, reread affected source and update the local plan.

## LUNEA local application startup

Application URL: http://localhost:8080/lunea

Local development startup is authorized for frontend work. Prefer IntelliJ MCP with the
existing **LUNEA** Smart Tomcat run configuration. If it is unavailable, use the
Tomcat startup workflow in `docs/HUONG_DAN_CHAY_DU_AN.md`. Check for a running
instance first. Preserve the database, existing environment variables and development
profiles. Start only required and authorized Docker Compose dependencies.

After frontend edits, reload or restart when needed and retest the application URL.
Stop the application instance started for the task after verification and leave any
pre-existing instance running.
