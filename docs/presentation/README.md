# Presentation

- [`slides.md`](slides.md): the Marp source, with speaker notes in HTML comments.
- [`slides.pdf`](slides.pdf): the exported slides.
- [`demo-script.md`](demo-script.md): the two-minute demo script.

## Regenerate

Run from the repository root. Marp CLI needs Chrome or Edge; if it cannot find one, set `CHROME_PATH` first (for example `$env:CHROME_PATH = "C:\Program Files\Google\Chrome\Application\chrome.exe"`). `--allow-local-files` lets Marp load the portraits referenced by relative path.

```powershell
# PDF
npx -y @marp-team/marp-cli@4.5.1 docs/presentation/slides.md --pdf --allow-local-files -o docs/presentation/slides.pdf

# HTML preview with speaker notes (presenter view: press P in the browser)
npx -y @marp-team/marp-cli@4.5.1 docs/presentation/slides.md --html --allow-local-files -o "$env:TEMP\slides.html"
```
