#!/usr/bin/env python3
"""Fetch a puzzle page and input for the scaffold-day skill.

This script does not interpret or solve the puzzle. It only downloads the
puzzle text and the personal input, and reports whether part 2 is visible.

It follows the r/adventofcode automation guidelines: inputs are cached after
the first download, puzzle text is cached briefly, outbound requests are
throttled, and the User-Agent is built from the origin remote URL and
git config user.email.
"""

from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from html.parser import HTMLParser
from pathlib import Path

BASE_URL = "https://adventofcode.com"
COOKIE_PATH = Path(".secrets/aoc-session-cookie")
CACHE_DIR = Path(".cache/aoc")
THROTTLE_PATH = CACHE_DIR / "throttle.json"
MIN_REQUEST_INTERVAL = 2 * 60
PUZZLE_CACHE_TTL = 5 * 60


class FetchError(Exception):
    def __init__(self, message: str, status: int | None = None) -> None:
        super().__init__(message)
        self.status = status


class PuzzleText(HTMLParser):
    """Turn the puzzle HTML into readable text, skipping scripts and styles."""

    BLOCK_TAGS = {
        "article",
        "br",
        "code",
        "div",
        "h1",
        "h2",
        "h3",
        "li",
        "p",
        "pre",
        "section",
    }

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.parts: list[str] = []
        self.skip_depth = 0

    def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
        if tag in {"script", "style"}:
            self.skip_depth += 1
        elif tag in self.BLOCK_TAGS:
            self.parts.append("\n")

    def handle_endtag(self, tag: str) -> None:
        if tag in {"script", "style"}:
            if self.skip_depth:
                self.skip_depth -= 1
        elif tag in self.BLOCK_TAGS:
            self.parts.append("\n")

    def handle_data(self, data: str) -> None:
        if not self.skip_depth:
            self.parts.append(data)


def extract_text(html: str) -> str:
    parser = PuzzleText()
    parser.feed(html)
    text = "".join(parser.parts)
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    text = re.sub(r"[ \t]+\n", "\n", text)
    text = re.sub(r"\n{3,}", "\n\n", text)
    return text.strip()


def puzzle_cache_path(root: Path, year: int, day: int) -> Path:
    return root / CACHE_DIR / str(year) / f"Day{day:02d}-puzzle.txt"


def read_puzzle_cache(path: Path) -> str | None:
    try:
        if not path.exists():
            return None
        if time.time() - path.stat().st_mtime > PUZZLE_CACHE_TTL:
            return None
        text = path.read_text(encoding="utf-8").strip()
        return text or None
    except OSError:
        return None


def write_puzzle_cache(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")


def load_throttle(root: Path) -> dict[str, float]:
    path = root / THROTTLE_PATH
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return {}
    if not isinstance(data, dict):
        return {}
    return {
        key: float(value)
        for key, value in data.items()
        if isinstance(key, str) and isinstance(value, (int, float))
    }


def throttle(root: Path, kind: str) -> None:
    now = time.time()
    state = load_throttle(root)
    last = state.get(kind)
    if last is not None:
        elapsed = now - last
        if elapsed < MIN_REQUEST_INTERVAL:
            wait = int(MIN_REQUEST_INTERVAL - elapsed) + 1
            raise FetchError(
                f"Throttled: the last '{kind}' request was less than "
                f"{MIN_REQUEST_INTERVAL // 60} minutes ago. "
                f"Retry in {wait} seconds."
            )

    state[kind] = now
    path = root / THROTTLE_PATH
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(state, indent=2) + "\n", encoding="utf-8")


def find_repo_root() -> Path:
    for path in [Path.cwd(), *Path.cwd().parents]:
        if (path / "settings.gradle.kts").exists():
            return path
    raise FetchError("Could not find the repository root (settings.gradle.kts).")


def read_cookie(root: Path) -> str:
    cookie_path = root / COOKIE_PATH
    if not cookie_path.exists():
        raise FetchError(
            f"Missing {cookie_path}. Create it with a valid Advent of Code session cookie."
        )

    cookie = cookie_path.read_text(encoding="utf-8").strip()
    if not cookie:
        raise FetchError(f"{cookie_path} is empty. Add a valid session cookie.")
    return cookie


def git_output(root: Path, *args: str) -> str | None:
    try:
        result = subprocess.run(
            ["git", *args],
            cwd=root,
            capture_output=True,
            text=True,
            check=False,
        )
    except (OSError, subprocess.SubprocessError):
        return None
    if result.returncode != 0:
        return None
    output = result.stdout.strip()
    return output or None


def normalize_remote_url(remote: str) -> str | None:
    remote = remote.strip()
    if not remote:
        return None

    if "://" not in remote:
        match = re.match(r"^(?:[^@/\s]+@)?([^:/\s]+):(.+)$", remote)
        if not match:
            return None
        host, path = match.groups()
        if len(host) == 1:
            # Reject Windows drive letters such as C:\repo.
            return None
        remote = f"ssh://{host}/{path.lstrip('/')}"

    parsed = urllib.parse.urlparse(remote)
    if parsed.scheme not in {"git", "http", "https", "ssh"}:
        return None

    host = parsed.hostname
    path = parsed.path.strip("/")
    if path.lower().endswith(".git"):
        path = path[:-4]
    path = path.rstrip("/")
    if not host or path.count("/") < 1:
        return None

    return f"https://{host}/{path}"


def repository_url(root: Path) -> str:
    remote = git_output(root, "remote", "get-url", "origin")
    if remote is None:
        raise FetchError(
            "Could not infer the repository URL: no 'origin' remote found. "
            "Add one, for example: git remote add origin git@github.com:owner/repo.git"
        )

    url = normalize_remote_url(remote)
    if url is None:
        raise FetchError(
            f"Could not infer the repository URL from the 'origin' remote: {remote!r}. "
            "Use an SSH or HTTPS URL such as git@github.com:owner/repo.git."
        )
    return url


def maintainer_email(root: Path) -> str:
    email = git_output(root, "config", "--get", "user.email")
    if email is None or not re.fullmatch(r"[^@\s]+@[^@\s]+", email):
        raise FetchError(
            "Could not infer a valid email address from git config user.email. "
            "Set one with: git config user.email you@example.com"
        )
    return email


def build_user_agent(root: Path) -> str:
    return f"{repository_url(root)} by {maintainer_email(root)}"


def ensure_logged_in(text: str) -> None:
    if "[Log In]" in text or "To play, please identify yourself" in text:
        raise FetchError(
            "The Advent of Code session cookie is missing or expired. "
            "Refresh .secrets/aoc-session-cookie and run the fetcher again.",
            status=401,
        )


def fetch(url: str, cookie: str, *, root: Path, kind: str, user_agent: str) -> str:
    throttle(root, kind)
    request = urllib.request.Request(
        url,
        headers={
            "Cookie": f"session={cookie}",
            "User-Agent": user_agent,
        },
    )

    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.read().decode("utf-8")
    except urllib.error.HTTPError as error:
        body = error.read().decode("utf-8", errors="replace").strip()
        message = f"HTTP {error.code}"
        retry_after = error.headers.get("Retry-After") if error.headers else None
        if retry_after:
            message += f" (Retry-After: {retry_after})"
        if body:
            message += f": {body[:300]}"
        raise FetchError(message, status=error.code) from error
    except urllib.error.URLError as error:
        raise FetchError(f"Network error: {error.reason}") from error


def title_from(text: str, day: int) -> str:
    match = re.search(rf"---\s*Day\s+{day}:\s*(.+?)\s*---", text)
    return match.group(1).strip() if match else "Unknown"


def positive_int(value: str) -> int:
    try:
        number = int(value)
    except ValueError as error:
        raise argparse.ArgumentTypeError(f"not an integer: {value}") from error
    if number < 1:
        raise argparse.ArgumentTypeError("must be a positive integer")
    return number


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("year", type=positive_int)
    parser.add_argument("day", type=positive_int)
    parser.add_argument(
        "--force",
        action="store_true",
        help="replace the local input file if it already exists",
    )
    parser.add_argument(
        "--refresh-puzzle",
        action="store_true",
        help="ignore the cached puzzle text and download a fresh copy",
    )
    args = parser.parse_args()

    if args.day > 25:
        parser.error("day must be between 1 and 25")

    try:
        root = find_repo_root()
        cookie = read_cookie(root)
        user_agent = build_user_agent(root)

        puzzle_url = f"{BASE_URL}/{args.year}/day/{args.day}"
        day = f"{args.day:02d}"
        input_path = root / str(args.year) / "src/main/resources" / f"Day{day}.txt"
        puzzle_cache = puzzle_cache_path(root, args.year, args.day)

        puzzle_text = None if args.refresh_puzzle else read_puzzle_cache(puzzle_cache)
        if puzzle_text is None:
            puzzle_html = fetch(
                puzzle_url, cookie, root=root, kind="puzzle", user_agent=user_agent
            )
            puzzle_text = extract_text(puzzle_html)
            ensure_logged_in(puzzle_text)
            write_puzzle_cache(puzzle_cache, puzzle_text)
            puzzle_status = "fetched"
        else:
            ensure_logged_in(puzzle_text)
            puzzle_status = "cached"

        if input_path.exists() and not args.force:
            input_status = "existing"
        else:
            input_url = f"{puzzle_url}/input"
            input_text = fetch(
                input_url, cookie, root=root, kind="input", user_agent=user_agent
            ).strip()
            if not input_text:
                raise FetchError("The Advent of Code input response was empty.")
            input_path.parent.mkdir(parents=True, exist_ok=True)
            input_path.write_text(input_text, encoding="utf-8")
            input_status = "fetched"

        puzzle_text_path = puzzle_cache

    except FetchError as error:
        print(f"error: {error}", file=sys.stderr)
        return 3 if error.status in {400, 401} else 1

    part2 = "unlocked" if "--- Part Two ---" in puzzle_text else "locked"
    print(f"TITLE={title_from(puzzle_text, args.day)}")
    print(f"PART2={part2}")
    print(f"PUZZLE_TEXT={puzzle_text_path}")
    print(f"PUZZLE_STATUS={puzzle_status}")
    print(f"INPUT={input_path}")
    print(f"INPUT_STATUS={input_status}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
