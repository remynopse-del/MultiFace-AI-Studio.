# Free browser automation and Google Drive retrieval

This document replaces the assumption that TinyFish is required. TinyFish is optional; it is not a dependency of Val Spritefy.

## Recommended free stack

| Need | Free/open-source option | Where it runs | Notes |
|---|---|---|---|
| Deterministic browser actions | [Playwright](https://github.com/microsoft/playwright) | Local PC, Linux server, CI | Best default for repeatable clicks, downloads, screenshots and authenticated browser contexts. Apache-2.0. |
| AI-directed browser actions | [Browser Use](https://github.com/browser-use/browser-use) and the user's fork [remynopse-del/browser-use](https://github.com/remynopse-del/browser-use) | Local Python environment | MIT-licensed agent framework. Bring a local browser and an LLM; hosted Browser Use Cloud is optional and paid. |
| Natural-language browser layer | [Stagehand](https://github.com/browserbase/stagehand) | Local Node/Python/Go environment | MIT-licensed library; can use a local browser. Hosted Browserbase is optional and may cost money. |
| Crawling and extraction | [Crawlee](https://github.com/apify/crawlee) | Local/server/CI | Apache-2.0. Good for public pages, queues, retries and structured extraction; not a substitute for a logged-in browser profile by itself. |
| Self-hosted agent API | [OpenBrowse](https://github.com/lujstn/openbrowse) | Your own server/VPS | MIT-licensed, self-hosted Browser Use-compatible API. Compute and hosting are still your responsibility. |
| Browser automation testing | [BrowserGym](https://github.com/ServiceNow/BrowserGym) | Local/server | Research/evaluation framework, not a turnkey consumer automation service. |

### Decision

1. Use Playwright for reliable scripted tasks and file downloads.
2. Add Browser Use only when a task needs an AI agent to interpret a page and choose actions.
3. Use Crawlee for public-site research at scale.
4. Use OpenBrowse only if a persistent self-hosted browser API is actually needed.
5. Never make a paid cloud browser, proxy, CAPTCHA service, or hosted LLM a required dependency.

## Important limitation: free code does not mean free compute

These projects are free/open-source, but the browser still needs a machine to run on. GitHub Actions can run automation in CI, subject to current GitHub usage limits. A local computer is free if already available. A free cloud notebook can be useful for one-off jobs, but sessions can expire and are not a reliable always-on service. Do not promise permanent free cloud hosting.


## Additional current alternatives found during repository review

- [Microsoft Playwright MCP](https://github.com/microsoft/playwright-mcp): Apache-2.0 MCP server that exposes browser navigation and page inspection to an agent. It runs against a browser you provide; it is not a hosted cloud browser.
- [Browserable](https://github.com/browserable/browserable): open-source, self-hostable browser-agent project. Its setup expects Docker and a configured LLM / remote browser API, so it is not automatically zero-cost.
- [Scrapling](https://github.com/D4Vinci/Scrapling): Python scraping framework; useful for public-page extraction, but not a replacement for a logged-in user browser by itself.
- [Crawl4AI](https://github.com/unclecode/crawl4ai): open-source crawler / extraction framework for public research and structured extraction.

### Cost and device reality

The user's own Browser Use fork is MIT-licensed according to its repository README, but its README also describes paid Browser Use Cloud browser hours and paid hosted agent/model usage. The free path is the open-source library with a locally available browser and a local model (for example, Ollama on a computer that can host it). A local LLM still requires suitable hardware and storage.

For this Android-first project, do not make a local desktop browser agent a required app dependency. Use:
- GitHub REST / repository connector for repository work where possible.
- GitHub Actions standard runners for public-repository builds and packaging.
- Playwright MCP / Browser Use only for browser tasks that genuinely need a browser.
- TinyFish only as an optional fallback, not a required dependency.

GitHub documents standard hosted Actions runners as free for public repositories; private repositories instead use plan quotas and may incur charges. Artifact storage and retention limits still apply.

## Google Drive ZIP retrieval

The user has supplied a Drive file link with file ID:

`1tbOTFLy3XamKne33XJRDsjMo5wrA38qV`

Preferred retrieval order:

1. If the file is shared as **Anyone with the link — Viewer**, try the official Drive download endpoint:
   `https://drive.google.com/uc?export=download&id=1tbOTFLy3XamKne33XJRDsjMo5wrA38qV`
2. If Google presents a large-file confirmation page, use a real browser session (Playwright/Browser Use) and click the confirmation control. Do not bypass Google sign-in, access controls, or abuse protections.
3. If the file is private, use Google's official Drive API with user-authorized OAuth consent. Do not ask for or store the user's Google password.
4. If the current environment has no authenticated Google session and the file is not public, pause and request a supported transfer method. Do not claim the archive was downloaded.

A browser agent cannot inherit TinyFish's saved Google cookies automatically. Browser profiles and OAuth grants are separate credentials and must be authorized in the environment that runs the replacement.

## Safe browser automation rules

- Use only the user's authorized account and files.
- Keep cookies, OAuth tokens and browser storage out of Git, logs and screenshots.
- Do not defeat CAPTCHAs, Cloudflare checks, sign-in walls, or site restrictions.
- Prefer official APIs and direct downloads over browser clicking.
- Verify downloaded file type, size and ZIP integrity before inspecting it.
- Never overwrite or delete Drive files unless the user explicitly asks.

## Val Spritefy pipeline — free-first implementation order

1. **Android/local deterministic core:** image import, crop, pixel grid, palette quantisation, dithering, alpha cleanup, frame alignment, sheet packing and ZIP manifest. No cloud or AI key required.
2. **Person segmentation:** evaluate the user's MediaPipe and rembg forks; choose the lightest viable on-device option for the Galaxy A32, otherwise offer a manual mask and optional remote processing.
3. **Video extraction:** reuse the user's video2spritesheet pipeline concepts, but implement Android-friendly frame extraction and CPU post-processing; do not require a desktop-only tool.
4. **Pose and animation:** use sprite-pose-agent as a pose editor/reference and evaluate deterministic rigging before AI redraw. Preserve the original reference and let users reject frames.
5. **Optional generation:** connect ComfyUI as a provider adapter only. Heavy models run remotely; deterministic export must work without them.
6. **Validation/export:** shared dimensions, palette, baseline/pivot, true alpha, sprite sheet, individual PNG frames and ZIP + JSON manifest.

## Status

- The user's GitHub account already contains a fork named `remynopse-del/browser-use`.
- The main Android repository is `remynopse-del/MultiFace-AI-Studio.`; the Val Spritefy specification is on branch `feature/val-spritefy`.
- This file is research and implementation guidance. It does not claim that Browser Use, Playwright, or Spritefy has been installed or integrated into the Android application.
- The Drive ZIP has not been downloaded or verified by this document.
