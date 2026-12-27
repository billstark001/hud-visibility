#!/usr/bin/env python3
"""Compatibility entry point for local bundle preparation. No uploads."""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from release import changelog_section, main, prepare

if __name__ == "__main__":
    sys.argv.insert(1, "bundle")
    main()
