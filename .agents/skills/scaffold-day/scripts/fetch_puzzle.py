#!/usr/bin/env python3
"""Fetch a puzzle page and input for the scaffold-day skill.

This script does not interpret or solve the puzzle. It only downloads the
puzzle text and the personal input, and reports whether part 2 is visible.
"""

from __future__ import annotations

import argparse
import re
import sys
import tempfile
import urllib.error
import urllib.request
from html.parser import HTMLParser
from pathlib import Path

BASE_URL = "https://adventofcode.com"
USER_AGENT = "advent-of-code-kotlin scaffold-day/1.0"
COOKIE_PATH = Path(".secrets/aoc-session-cookie")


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


def fetch(url: str, cookie: str) -> str:
    request = urllib.request.Request(
        url,
        headers={
            "Cookie": f"session={cookie}",
            "User-Agent": USER_AGENT,
        },
    )

    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.read().decode("utf-8")
    except urllib.error.HTTPError as error:
        body = error.read().decode("utf-8", errors="replace").strip()
        message = f"HTTP {error.code}"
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
    args = parser.parse_args()

    if args.day > 25:
        parser.error("day must be between 1 and 25")

    try:
        root = find_repo_root()
        cookie = read_cookie(root)

        puzzle_url = f"{BASE_URL}/{args.year}/day/{args.day}"
        puzzle_html = fetch(puzzle_url, cookie)
        puzzle_text = extract_text(puzzle_html)

        logged_out = (
            "[Log In]" in puzzle_text
            or "To play, please identify yourself" in puzzle_text
        )
        if logged_out:
            raise FetchError(
                "The Advent of Code session cookie is missing or expired. "
                "Refresh .secrets/aoc-session-cookie and run the fetcher again.",
                status=401,
            )

        day = f"{args.day:02d}"
        input_path = root / str(args.year) / "src/main/resources" / f"Day{day}.txt"

        if input_path.exists() and not args.force:
            input_status = "existing"
        else:
            input_url = f"{puzzle_url}/input"
            input_text = fetch(input_url, cookie).strip()
            if not input_text:
                raise FetchError("The Advent of Code input response was empty.")
            input_path.parent.mkdir(parents=True, exist_ok=True)
            input_path.write_text(input_text, encoding="utf-8")
            input_status = "fetched"

        with tempfile.NamedTemporaryFile(
            mode="w",
            prefix=f"aoc-{args.year}-{day}-",
            suffix=".txt",
            delete=False,
            encoding="utf-8",
        ) as puzzle_file:
            puzzle_file.write(puzzle_text)
            puzzle_text_path = Path(puzzle_file.name)

    except FetchError as error:
        print(f"error: {error}", file=sys.stderr)
        return 3 if error.status in {400, 401} else 1

    part2 = "unlocked" if "--- Part Two ---" in puzzle_text else "locked"
    print(f"TITLE={title_from(puzzle_text, args.day)}")
    print(f"PART2={part2}")
    print(f"PUZZLE_TEXT={puzzle_text_path}")
    print(f"INPUT={input_path}")
    print(f"INPUT_STATUS={input_status}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
