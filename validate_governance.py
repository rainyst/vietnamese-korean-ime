#!/usr/bin/env python3
"""Validate the portable governance bundle in the current project."""

from pathlib import Path
import sys

REQUIRED = {
    "AGENTS.md": (
        "Policy revision: 1",
        "Source commit: c0e7174d1a010140377ba146cf537dd408b76955",
        "## Project kickoff",
    ),
    "governance/core-principles.md": ("Policy revision: 1", "## Policy versioning and adoption", "## Safety and decisions"),
    "governance/feature-brief-template.md": ("## User intent", "## Agreement"),
    "governance/product-constitution-template.md": ("## Product principles", "## Known principle conflicts"),
    "governance/project-memory-template.md": ("# Project working state", "## Active workstreams"),
    "docs/adr/TEMPLATE.md": ("## Context", "## Decision", "## Consequences and risks"),
    "skills/development-governance/SKILL.md": ("## Procedure", "## Verification"),
}

def main():
    """Report missing bundle files or required content."""
    errors = []
    for filename, phrases in REQUIRED.items():
        path = Path(filename)
        if not path.is_file():
            errors.append(f"missing required file: {filename}")
            continue
        text = path.read_text(encoding="utf-8")
        errors.extend(f"{filename}: missing required content: {phrase}" for phrase in phrases if phrase not in text)
    if errors:
        print("VALIDATION: FAIL")
        print("\n".join(f"- {error}" for error in errors))
        return 1
    print("VALIDATION: PASS (portable governance bundle present)")
    return 0

if __name__ == "__main__":
    sys.exit(main())
